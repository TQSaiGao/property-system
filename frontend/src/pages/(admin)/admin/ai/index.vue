<script setup lang="ts">
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Input } from "@/components/ui/input";
import { Textarea } from "@/components/ui/textarea";
import { chat, getAiAdminConfig, setConfig, stream } from "@/client";
import { client } from "@/client/client.gen";
import { useMutation, useQuery } from "@tanstack/vue-query";
import { Bot, Database, Eye, Save, ServerCog, Wrench } from "lucide-vue-next";
import { ref } from "vue";
import { useI18n } from "vue-i18n";

type JsonObject = Record<string, unknown>;
type AiAdminConfigExtra = {
  providerType?: string;
  baseUrl?: string;
  apiKey?: string;
};

const mcpApiKey = ref("");
const { locale } = useI18n();

const aiDefaultProvider = ref("qwen");
const aiProviderType = ref("openai-compatible");
const aiBaseUrl = ref("https://dashscope.aliyuncs.com/compatible-mode/v1");
const aiApiKey = ref("");
const aiDefaultModel = ref("qwen-plus-latest");
const aiDefaultTemperature = ref("0.2");
const aiSystemPrompt = ref("");
const aiQuickTipsRaw = ref("这个月物业费怎么交？\n报修提交后多久会处理？\n帮我总结最近公告重点");
const aiToolGetOwnerFeesDesc = ref("根据业主手机号查询费用记录");
const aiToolSubmitRepairDesc = ref("创建新的报修工单");
const aiToolGetAnnouncementsDesc = ref("获取最新公告，支持关键字检索");
const aiRepairClassifyEnabled = ref(true);
const aiRepairClassifyPrompt = ref("");
const aiEmbeddingModel = ref("text-embedding-v4");
const aiVisionEnabled = ref(true);
const aiVisionModel = ref("qwen3-vl-plus");
const configOutput = ref("");

const chatMessage = ref("帮我总结最近公告重点。");
const chatHistoryRaw = ref("[]");
const chatOutput = ref("");

const streamMessage = ref("我手机号是13800138000，帮我查下费用。");
const streamHistoryRaw = ref("[]");
const streamOutput = ref("");
const streaming = ref(false);

const mcpPayloadRaw = ref(`{
  "jsonrpc": "2.0",
  "id": 1,
  "method": "tools/list",
  "params": {}
}`);
const mcpOutput = ref("");

// Embedding debug
const embeddingTestText = ref("厨房水管漏水，需要紧急维修");
const embeddingOutput = ref("");
const embeddingBusy = ref(false);

// Vision debug
const visionTestImageUrl = ref("");
const visionOutput = ref("");
const visionBusy = ref(false);

const aiConfigQuery = useQuery({
  queryKey: ["ai-admin-config"],
  enabled: false,
  retry: 0,
  queryFn: async () => {
    const response = await getAiAdminConfig({});
    if (response.error) throw response.error;
    if (!response.data) throw new Error("AI 配置为空");
    return response.data;
  },
});

function asPretty(value: unknown): string {
  if (typeof value === "string") return value;
  try {
    return JSON.stringify(value, null, 2);
  } catch {
    return String(value);
  }
}

function parseHistory(raw: string): Array<{ role: string; content: string }> {
  try {
    const parsed = JSON.parse(raw) as Array<{ role: string; content: string }>;
    return Array.isArray(parsed) ? parsed : [];
  } catch {
    return [];
  }
}

function quickTipsAsJsonString() {
  const tips = aiQuickTipsRaw.value
    .split("\n")
    .map((item) => item.trim())
    .filter((item) => item.length > 0);
  return JSON.stringify(tips);
}

async function loadAiConfig() {
  configOutput.value = "";
  try {
    const result = await aiConfigQuery.refetch();
    const data = result.data;
    if (!data) {
      configOutput.value = asPretty(result.error ?? "AI 配置为空");
      return;
    }

    aiDefaultProvider.value = data.defaultProvider ?? "";
    const extra = data as typeof data & AiAdminConfigExtra;
    aiProviderType.value = extra.providerType ?? "";
    aiBaseUrl.value = extra.baseUrl ?? "";
    aiApiKey.value = extra.apiKey ?? "";
    aiDefaultModel.value = data.defaultModel ?? "";
    aiDefaultTemperature.value = String(data.defaultTemperature ?? 0.2);
    aiSystemPrompt.value = data.systemPrompt ?? "";
    aiQuickTipsRaw.value = (data.quickTips ?? []).join("\n");
    aiToolGetOwnerFeesDesc.value = data.toolGetOwnerFeesDesc ?? "";
    aiToolSubmitRepairDesc.value = data.toolSubmitRepairDesc ?? "";
    aiToolGetAnnouncementsDesc.value = data.toolGetAnnouncementsDesc ?? "";
    aiRepairClassifyEnabled.value = data.repairClassifyEnabled ?? true;
    aiRepairClassifyPrompt.value = data.repairClassifyPrompt ?? "";
    aiEmbeddingModel.value = data.embeddingModel ?? "text-embedding-v4";
    aiVisionEnabled.value = data.visionEnabled ?? true;
    aiVisionModel.value = data.visionModel ?? "qwen3-vl-plus";
    configOutput.value = "已加载 AI 配置";
  } catch (error) {
    configOutput.value = asPretty(error);
  }
}

async function saveAiConfig() {
  configOutput.value = "";
  try {
    await saveAiConfigMutation.mutateAsync();
    configOutput.value = "AI 配置保存成功";
  } catch (error) {
    configOutput.value = asPretty(error);
  }
}
const saveAiConfigMutation = useMutation({
  mutationFn: async () => {
    const updates: Array<{ key: string; value: string }> = [
      { key: "ai_default_provider", value: aiDefaultProvider.value.trim() },
      { key: "ai_provider_type", value: aiProviderType.value.trim() },
      { key: "ai_base_url", value: aiBaseUrl.value.trim() },
      { key: "ai_api_key", value: aiApiKey.value.trim() },
      { key: "ai_default_model", value: aiDefaultModel.value.trim() },
      { key: "ai_default_temperature", value: aiDefaultTemperature.value.trim() },
      { key: "ai_system_prompt", value: aiSystemPrompt.value },
      { key: "ai_quick_tips", value: quickTipsAsJsonString() },
      { key: "ai_tool_get_owner_fees_desc", value: aiToolGetOwnerFeesDesc.value.trim() },
      { key: "ai_tool_submit_repair_desc", value: aiToolSubmitRepairDesc.value.trim() },
      { key: "ai_tool_get_announcements_desc", value: aiToolGetAnnouncementsDesc.value.trim() },
      { key: "ai_repair_classify_enabled", value: String(aiRepairClassifyEnabled.value) },
      { key: "ai_repair_classify_prompt", value: aiRepairClassifyPrompt.value },
      { key: "ai_embedding_model", value: aiEmbeddingModel.value.trim() },
      { key: "ai_vision_enabled", value: String(aiVisionEnabled.value) },
      { key: "ai_vision_model", value: aiVisionModel.value.trim() },
    ];

    for (const item of updates) {
      const result = await setConfig({
        path: { key: item.key },
        body: { value: item.value },
      });

      if (result.error) {
        throw new Error(`更新失败: ${item.key}\n${asPretty(result.error)}`);
      }
    }
  },
});

async function sendChat() {
  chatOutput.value = "";
  try {
    const data = await chatMutation.mutateAsync();
    chatOutput.value = asPretty(data);
  } catch (error) {
    chatOutput.value = asPretty(error);
  }
}
const chatMutation = useMutation({
  mutationFn: async () => {
    const response = await chat({
      body: {
        message: chatMessage.value.trim(),
        history: parseHistory(chatHistoryRaw.value),
        locale: locale.value,
        provider: aiDefaultProvider.value.trim() || undefined,
        model: aiDefaultModel.value.trim() || undefined,
        temperature: Number(aiDefaultTemperature.value),
      },
    });

    if (response.error) throw response.error;
    return response.data;
  },
});

async function sendStream() {
  streamOutput.value = "";
  streaming.value = true;

  let streamError: unknown = null;
  try {
    await streamMutation.mutateAsync();
  } catch (error) {
    streamError = error;
  } finally {
    streaming.value = false;
  }

  if (streamError) {
    streamOutput.value += `[ERROR]\n${asPretty(streamError)}\n`;
  }
}
const streamMutation = useMutation({
  mutationFn: async () => {
    let streamError: unknown = null;
    const result = await stream({
      body: {
        message: streamMessage.value.trim(),
        history: parseHistory(streamHistoryRaw.value),
        locale: locale.value,
        provider: aiDefaultProvider.value.trim() || undefined,
        model: aiDefaultModel.value.trim() || undefined,
        temperature: Number(aiDefaultTemperature.value),
      },
      responseValidator: async () => {},
      sseMaxRetryAttempts: 1,
      onSseError: (error) => {
        streamError = error;
      },
      onSseEvent: (event) => {
        const eventName = event.event ?? "message";
        const payload = event.data;
        const line =
          `[${new Date().toLocaleTimeString()}] event=${eventName}\n` + asPretty(payload) + "\n";
        streamOutput.value += line + "\n";
      },
    });

    for await (const _ of result.stream) {
      // handled by onSseEvent
    }
    if (streamError) {
      throw streamError instanceof Error ? streamError : new Error(String(streamError));
    }
  },
});

async function sendMcp() {
  mcpOutput.value = "";
  try {
    mcpOutput.value = asPretty(await mcpMutation.mutateAsync());
  } catch (error) {
    mcpOutput.value = asPretty(error);
  }
}
const mcpMutation = useMutation({
  mutationFn: async () => {
    const payload = JSON.parse(mcpPayloadRaw.value) as JsonObject;
    const headers: Record<string, string> = {
      "Content-Type": "application/json",
    };
    if (mcpApiKey.value.trim()) headers["X-MCP-API-Key"] = mcpApiKey.value.trim();

    const response = await client.post({
      url: "/mcp",
      headers,
      body: payload,
      parseAs: "text",
    });

    if (response.error) throw response.error;
    return response.data;
  },
});

async function backfillEmbeddings() {
  embeddingOutput.value = "正在提交回填任务...";
  embeddingBusy.value = true;
  try {
    const res = await client.post({ url: "/admin/ai/embeddings/backfill", parseAs: "json" });
    if (res.error) throw res.error;
    const data = res.data as { submitted: number };
    embeddingOutput.value = `✅ 已提交 ${data.submitted} 条公告的 Embedding 回填任务（异步执行，请稍候）`;
  } catch (error) {
    embeddingOutput.value = `❌ 回填失败\n${asPretty(error)}`;
  } finally {
    embeddingBusy.value = false;
  }
}

async function testEmbedding() {
  if (!embeddingTestText.value.trim()) return;
  embeddingOutput.value = "正在生成 Embedding...";
  embeddingBusy.value = true;
  try {
    const res = await client.post({
      url: "/admin/ai/embeddings/test",
      body: { text: embeddingTestText.value.trim() },
      parseAs: "json",
    });
    if (res.error) throw res.error;
    const data = res.data as {
      success: boolean;
      dimensions: number;
      preview: number[];
      error?: string;
    };
    if (!data.success) {
      embeddingOutput.value = `❌ ${data.error}`;
    } else {
      embeddingOutput.value = `✅ 维度：${data.dimensions}\n前 8 个值：[${data.preview.map((v) => v.toFixed(6)).join(", ")}]`;
    }
  } catch (error) {
    embeddingOutput.value = `❌ 请求失败\n${asPretty(error)}`;
  } finally {
    embeddingBusy.value = false;
  }
}

async function testVision() {
  if (!visionTestImageUrl.value.trim()) return;
  visionOutput.value = "正在调用视觉模型...";
  visionBusy.value = true;
  try {
    const res = await client.post({
      url: "/admin/ai/vision/test",
      body: { imageUrl: visionTestImageUrl.value.trim() },
      parseAs: "json",
    });
    if (res.error) throw res.error;
    const data = res.data as {
      success: boolean;
      category?: string;
      priorityHint?: string;
      error?: string;
    };
    if (!data.success) {
      visionOutput.value = `❌ ${data.error}`;
    } else {
      visionOutput.value = `✅ 识别结果\n分类：${data.category}\n优先级建议：${data.priorityHint}`;
    }
  } catch (error) {
    visionOutput.value = `❌ 请求失败\n${asPretty(error)}`;
  } finally {
    visionBusy.value = false;
  }
}

loadAiConfig();
</script>

<template>
  <div class="flex flex-col gap-6 p-6 max-w-7xl mx-auto w-full">
    <div
      class="rounded-xl border border-cyan-200/60 bg-gradient-to-br from-cyan-50/60 via-background to-background p-6 dark:border-cyan-500/20 dark:from-cyan-500/10"
    >
      <div class="flex items-center gap-3">
        <div
          class="flex size-10 items-center justify-center rounded-xl bg-cyan-50 dark:bg-cyan-500/20"
        >
          <Bot class="size-5 text-cyan-600 dark:text-cyan-400" />
        </div>
        <div>
          <h1 class="text-2xl font-bold tracking-tight">AI 调试控制台</h1>
          <p class="text-muted-foreground text-sm mt-0.5">
            调试 Chat / Streaming / MCP，并直接维护模型与 Prompt 配置
          </p>
        </div>
      </div>
    </div>

    <Card>
      <CardHeader>
        <CardTitle class="flex items-center gap-2"
          ><Save class="size-4" />AI 运行配置（数据库）</CardTitle
        >
      </CardHeader>
      <CardContent class="grid grid-cols-1 md:grid-cols-2 gap-3">
        <div class="space-y-2">
          <label class="text-sm text-muted-foreground">默认 Provider</label>
          <Input v-model="aiDefaultProvider" placeholder="qwen / deepseek / openai" />
        </div>
        <div class="space-y-2">
          <label class="text-sm text-muted-foreground">Provider Type</label>
          <Input v-model="aiProviderType" placeholder="openai-compatible" />
        </div>
        <div class="space-y-2 md:col-span-2">
          <label class="text-sm text-muted-foreground">AI Base URL</label>
          <Input v-model="aiBaseUrl" placeholder="https://..." />
        </div>
        <div class="space-y-2 md:col-span-2">
          <label class="text-sm text-muted-foreground">AI API Key</label>
          <Input v-model="aiApiKey" type="password" placeholder="sk-..." />
        </div>
        <div class="space-y-2">
          <label class="text-sm text-muted-foreground">默认 Model</label>
          <Input v-model="aiDefaultModel" placeholder="qwen-plus-latest" />
        </div>
        <div class="space-y-2">
          <label class="text-sm text-muted-foreground">默认 Temperature</label>
          <Input v-model="aiDefaultTemperature" placeholder="0.2" />
        </div>
        <div class="space-y-2 md:col-span-2">
          <label class="text-sm text-muted-foreground">System Prompt (ai_system_prompt)</label>
          <Textarea v-model="aiSystemPrompt" class="min-h-32" />
        </div>
        <div class="space-y-2 md:col-span-2">
          <label class="text-sm text-muted-foreground">用户侧 Message Tips（每行一条）</label>
          <Textarea v-model="aiQuickTipsRaw" class="min-h-24" />
        </div>
        <div class="space-y-2">
          <label class="text-sm text-muted-foreground">Tool Prompt: get_owner_fees 描述</label>
          <Input v-model="aiToolGetOwnerFeesDesc" />
        </div>
        <div class="space-y-2">
          <label class="text-sm text-muted-foreground">Tool Prompt: submit_repair 描述</label>
          <Input v-model="aiToolSubmitRepairDesc" />
        </div>
        <div class="space-y-2 md:col-span-2">
          <label class="text-sm text-muted-foreground">Tool Prompt: get_announcements 描述</label>
          <Input v-model="aiToolGetAnnouncementsDesc" />
        </div>

        <div class="md:col-span-2 border-t pt-3">
          <p class="text-sm font-medium mb-3">AI 能力配置</p>
        </div>
        <div class="space-y-2 flex items-center gap-3">
          <label class="text-sm text-muted-foreground whitespace-nowrap"
            >报修分类（ai_repair_classify_enabled）</label
          >
          <input type="checkbox" v-model="aiRepairClassifyEnabled" class="size-4" />
        </div>
        <div class="space-y-2 flex items-center gap-3">
          <label class="text-sm text-muted-foreground whitespace-nowrap"
            >视觉识别（ai_vision_enabled）</label
          >
          <input type="checkbox" v-model="aiVisionEnabled" class="size-4" />
        </div>
        <div class="space-y-2">
          <label class="text-sm text-muted-foreground">Embedding Model (ai_embedding_model)</label>
          <Input v-model="aiEmbeddingModel" placeholder="text-embedding-v4" />
        </div>
        <div class="space-y-2">
          <label class="text-sm text-muted-foreground">Vision Model (ai_vision_model)</label>
          <Input v-model="aiVisionModel" placeholder="qwen3-vl-plus" />
        </div>
        <div class="space-y-2 md:col-span-2">
          <label class="text-sm text-muted-foreground"
            >报修分类 Prompt (ai_repair_classify_prompt)</label
          >
          <Textarea
            v-model="aiRepairClassifyPrompt"
            class="min-h-24"
            placeholder="你是一个物业报修智能分类助手..."
          />
        </div>

        <div class="flex gap-2 md:col-span-2">
          <Button @click="loadAiConfig">从后端加载</Button>
          <Button @click="saveAiConfig">保存到后端</Button>
          <Button variant="outline" @click="configOutput = ''">清空输出</Button>
        </div>
        <Textarea
          :model-value="configOutput"
          class="min-h-24 md:col-span-2 font-mono text-xs"
          readonly
        />
      </CardContent>
    </Card>

    <div class="grid grid-cols-1 xl:grid-cols-2 gap-4">
      <Card>
        <CardHeader>
          <CardTitle class="flex items-center gap-2">
            <Wrench class="size-4" />
            Chat (普通)
          </CardTitle>
        </CardHeader>
        <CardContent class="space-y-3">
          <div class="space-y-2">
            <label class="text-sm text-muted-foreground">Message</label>
            <Textarea v-model="chatMessage" class="min-h-24" />
          </div>
          <div class="space-y-2">
            <label class="text-sm text-muted-foreground">History (JSON Array)</label>
            <Textarea v-model="chatHistoryRaw" class="min-h-24" />
          </div>
          <div class="flex gap-2">
            <Button @click="sendChat">发送</Button>
            <Button variant="outline" @click="chatOutput = ''">清空输出</Button>
          </div>
          <Textarea :model-value="chatOutput" class="min-h-52 font-mono text-xs" readonly />
        </CardContent>
      </Card>

      <Card>
        <CardHeader>
          <CardTitle class="flex items-center gap-2">
            <ServerCog class="size-4" />
            Chat (SSE 流式)
          </CardTitle>
        </CardHeader>
        <CardContent class="space-y-3">
          <div class="space-y-2">
            <label class="text-sm text-muted-foreground">Message</label>
            <Textarea v-model="streamMessage" class="min-h-24" />
          </div>
          <div class="space-y-2">
            <label class="text-sm text-muted-foreground">History (JSON Array)</label>
            <Textarea v-model="streamHistoryRaw" class="min-h-24" />
          </div>
          <div class="flex gap-2">
            <Button :disabled="streaming" @click="sendStream">{{
              streaming ? "请求中..." : "开始流式请求"
            }}</Button>
            <Button variant="outline" @click="streamOutput = ''">清空输出</Button>
          </div>
          <Textarea :model-value="streamOutput" class="min-h-52 font-mono text-xs" readonly />
        </CardContent>
      </Card>
    </div>

    <Card>
      <CardHeader>
        <CardTitle>MCP JSON-RPC 调试</CardTitle>
      </CardHeader>
      <CardContent class="space-y-3">
        <div class="space-y-2">
          <label class="text-sm text-muted-foreground">X-MCP-API-Key</label>
          <Input v-model="mcpApiKey" placeholder="可空" />
        </div>
        <div class="space-y-2">
          <label class="text-sm text-muted-foreground">Payload</label>
          <Textarea v-model="mcpPayloadRaw" class="min-h-36 font-mono text-xs" />
        </div>
        <div class="flex gap-2">
          <Button @click="sendMcp">发送 MCP 请求</Button>
          <Button variant="outline" @click="mcpOutput = ''">清空输出</Button>
        </div>
        <Textarea :model-value="mcpOutput" class="min-h-44 font-mono text-xs" readonly />
      </CardContent>
    </Card>

    <div class="grid grid-cols-1 xl:grid-cols-2 gap-4">
      <Card>
        <CardHeader>
          <CardTitle class="flex items-center gap-2">
            <Database class="size-4" />
            Embedding 调试
          </CardTitle>
        </CardHeader>
        <CardContent class="space-y-3">
          <div class="space-y-2">
            <label class="text-sm text-muted-foreground">测试文本</label>
            <Textarea
              v-model="embeddingTestText"
              class="min-h-20"
              placeholder="输入要测试 Embedding 的文本..."
            />
          </div>
          <div class="flex flex-wrap gap-2">
            <Button :disabled="embeddingBusy" @click="testEmbedding">
              {{ embeddingBusy ? "处理中..." : "测试 Embedding" }}
            </Button>
            <Button variant="destructive" :disabled="embeddingBusy" @click="backfillEmbeddings">
              {{ embeddingBusy ? "提交中..." : "一键回填所有公告 Embedding" }}
            </Button>
            <Button variant="outline" @click="embeddingOutput = ''">清空输出</Button>
          </div>
          <Textarea :model-value="embeddingOutput" class="min-h-28 font-mono text-xs" readonly />
        </CardContent>
      </Card>

      <Card>
        <CardHeader>
          <CardTitle class="flex items-center gap-2">
            <Eye class="size-4" />
            Vision 调试
          </CardTitle>
        </CardHeader>
        <CardContent class="space-y-3">
          <div class="space-y-2">
            <label class="text-sm text-muted-foreground">图片 URL</label>
            <Input v-model="visionTestImageUrl" placeholder="https://..." />
          </div>
          <p class="text-xs text-muted-foreground">
            可先通过管理员上传图片获取 URL，再粘贴到此处测试视觉识别效果。
          </p>
          <div class="flex gap-2">
            <Button :disabled="visionBusy || !visionTestImageUrl.trim()" @click="testVision">
              {{ visionBusy ? "识别中..." : "测试视觉识别" }}
            </Button>
            <Button variant="outline" @click="visionOutput = ''">清空输出</Button>
          </div>
          <Textarea :model-value="visionOutput" class="min-h-28 font-mono text-xs" readonly />
        </CardContent>
      </Card>
    </div>
  </div>
</template>

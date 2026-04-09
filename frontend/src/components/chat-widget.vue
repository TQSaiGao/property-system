<script setup lang="ts">
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Input } from "@/components/ui/input";
import { getAiPublicConfig, stream, type AiChatHistoryMessage } from "@/client";
import { client } from "@/client/client.gen";
import { AUTH_STORAGE_KEY } from "@/consts";
import { useMutation, useQuery } from "@tanstack/vue-query";
import DOMPurify from "dompurify";
import { Bot, MessageCircle, Send, Sparkles, UserRound, X } from "lucide-vue-next";
import MarkdownIt from "markdown-it";
import { nextTick, onMounted, ref, watch } from "vue";
import { useI18n } from "vue-i18n";

interface ChatMessage {
  id: number;
  role: "user" | "assistant";
  text: string;
  time: string;
}

const isOpen = ref(false);
const isTyping = ref(false);
const input = ref("");
const messages = ref<ChatMessage[]>([]);
const messageWrapRef = ref<HTMLElement | null>(null);
const { t, locale } = useI18n();
const markdown = new MarkdownIt({
  html: false,
  linkify: true,
  breaks: true,
});

const quickPrompts = ref<string[]>([]);
const historyQuery = useQuery({
  queryKey: ["ai-chat-history"],
  enabled: false,
  retry: 0,
  queryFn: async () => {
    const token = getAuthToken();
    if (!token) return [] as ChatMessage[];

    const response = await client.get<unknown>({
      url: "/me/ai/chat/history",
    });
    if (response.error) throw response.error;
    const data = response.data as { messages?: unknown[] } | undefined;
    return normalizeServerMessages(data?.messages).slice(-80);
  },
});
const saveHistoryMutation = useMutation({
  mutationFn: async (payload: Array<Pick<ChatMessage, "id" | "role" | "text" | "time">>) => {
    const token = getAuthToken();
    if (!token) return;

    await client.put({
      url: "/me/ai/chat/history",
      body: {
        messages: payload,
      },
    });
  },
});
const quickTipsQuery = useQuery({
  queryKey: ["ai-public-config"],
  retry: 1,
  queryFn: async () => {
    const response = await getAiPublicConfig({});
    if (response.error) throw response.error;
    const body = response.data;
    return body?.quickTips?.filter((x) => typeof x === "string" && x.trim().length > 0) ?? [];
  },
});
watch(
  () => quickTipsQuery.data.value,
  (tips) => {
    quickPrompts.value = tips ?? [];
  },
  { immediate: true },
);

function now() {
  return new Date().toLocaleTimeString([], {
    hour: "2-digit",
    minute: "2-digit",
  });
}

function scrollToBottom() {
  nextTick(() => {
    if (!messageWrapRef.value) return;
    messageWrapRef.value.scrollTop = messageWrapRef.value.scrollHeight;
  });
}

function getAuthToken() {
  const raw = localStorage.getItem(AUTH_STORAGE_KEY);
  if (!raw) return null;

  try {
    const auth = JSON.parse(raw) as { token?: string };
    return auth.token ?? null;
  } catch {
    return null;
  }
}

function normalizeServerMessages(value: unknown): ChatMessage[] {
  if (!Array.isArray(value)) return [];
  return value
    .map((item): ChatMessage | null => {
      if (!item || typeof item !== "object") return null;
      const role = (item as { role?: unknown }).role;
      const text = (item as { text?: unknown }).text;
      const id = (item as { id?: unknown }).id;
      const time = (item as { time?: unknown }).time;
      if ((role !== "user" && role !== "assistant") || typeof text !== "string") {
        return null;
      }
      return {
        id: typeof id === "number" ? id : Date.now(),
        role,
        text,
        time: typeof time === "string" && time.trim() ? time : now(),
      };
    })
    .filter((item): item is ChatMessage => item !== null);
}

async function loadHistory() {
  const token = getAuthToken();
  if (!token) return;

  try {
    const result = await historyQuery.refetch();
    messages.value = (result.data ?? []).slice(-80);
  } catch {
    // ignore history loading error
  }
}

async function saveHistory() {
  const token = getAuthToken();
  if (!token) return;

  const payload = messages.value
    .filter((item) => item.text.trim().length > 0)
    .slice(-80)
    .map((item) => ({
      id: item.id,
      role: item.role,
      text: item.text,
      time: item.time,
    }));

  try {
    await saveHistoryMutation.mutateAsync(payload);
  } catch {
    // ignore history saving error
  }
}

function appendUserMessage(text: string) {
  messages.value.push({
    id: Date.now(),
    role: "user",
    text,
    time: now(),
  });
}

function appendAssistantPlaceholder() {
  const id = Date.now() + 1;
  messages.value.push({
    id,
    role: "assistant",
    text: "",
    time: now(),
  });
  return id;
}

function appendAssistantText(id: number, text: string) {
  const target = messages.value.find((message) => message.id === id);
  if (!target) return;

  target.text += text;
  scrollToBottom();
}

function setAssistantText(id: number, text: string) {
  const target = messages.value.find((message) => message.id === id);
  if (!target) return;

  target.text = text;
  scrollToBottom();
}

function normalizeMarkdownInput(text: string) {
  return text.replaceAll("＊", "*").replace(/\\([*_`~[\]()])/g, "$1");
}

function renderAssistantMarkdown(text: string) {
  const normalized = normalizeMarkdownInput(text);
  const rendered = markdown.render(normalized).replace(/\*\*([^*]+)\*\*/g, "<strong>$1</strong>");
  return DOMPurify.sanitize(rendered);
}

function buildHistory() {
  return messages.value
    .filter((item) => item.text.trim().length > 0)
    .slice(-12)
    .map(
      (item): AiChatHistoryMessage => ({
        role: item.role,
        content: item.text,
      }),
    );
}

function readEventDataText(payload: unknown) {
  if (typeof payload === "string") return payload;
  if (payload && typeof payload === "object" && "text" in payload) {
    const text = (payload as { text?: unknown }).text;
    return typeof text === "string" ? text : "";
  }
  return "";
}

async function streamAssistantReply(
  prompt: string,
  history: AiChatHistoryMessage[],
  assistantId: number,
) {
  const token = getAuthToken();
  if (!token) throw new Error(t("chat-widget.login-required"));

  let sseError: unknown = null;

  const sse = await stream({
    body: {
      message: prompt,
      history,
      locale: locale.value,
    },
    // The generated schema for this endpoint currently maps to SseEmitter,
    // but actual SSE payload is { text } / { message } events.
    responseValidator: async () => {},
    sseMaxRetryAttempts: 1,
    onSseError: (error) => {
      sseError = error;
    },
    onSseEvent: (event) => {
      const payload = event.data;
      const eventName = event.event ?? "message";
      const text = readEventDataText(payload);

      if (eventName === "delta") {
        if (text) appendAssistantText(assistantId, text);
        return;
      }

      if (eventName === "message" || eventName === "chunk" || eventName === "token") {
        if (text) appendAssistantText(assistantId, text);
        return;
      }

      if (eventName === "done") {
        const target = messages.value.find((item) => item.id === assistantId);
        if (!target) return;
        if (!target.text && text) {
          // Fallback for backends that only return final content in done event.
          setAssistantText(assistantId, text);
        }
        return;
      }

      if (eventName === "error") {
        const message =
          payload && typeof payload === "object" && "message" in payload
            ? String((payload as { message?: unknown }).message ?? t("chat-widget.service-error"))
            : t("chat-widget.service-error");
        sseError = new Error(message);
      }
    },
  });

  for await (const _ of sse.stream) {
    // streaming side effects handled in onSseEvent
  }

  if (sseError) {
    throw sseError instanceof Error ? sseError : new Error(t("chat-widget.service-error"));
  }
}
const streamReplyMutation = useMutation({
  mutationFn: (input: { prompt: string; history: AiChatHistoryMessage[]; assistantId: number }) =>
    streamAssistantReply(input.prompt, input.history, input.assistantId),
});

async function sendMessage(raw?: string) {
  const content = (raw ?? input.value).trim();
  if (!content || isTyping.value) return;

  const history = buildHistory();
  appendUserMessage(content);
  input.value = "";
  saveHistory();
  scrollToBottom();

  const assistantId = appendAssistantPlaceholder();
  isTyping.value = true;

  try {
    await streamReplyMutation.mutateAsync({
      prompt: content,
      history,
      assistantId,
    });

    const target = messages.value.find((item) => item.id === assistantId);
    if (target && !target.text) {
      setAssistantText(assistantId, t("chat-widget.empty-reply"));
    }
  } catch (error) {
    const message = error instanceof Error ? error.message : t("chat-widget.service-unavailable");
    setAssistantText(assistantId, `${t("chat-widget.request-failed")}${message}`);
  } finally {
    isTyping.value = false;
    await saveHistory();
    scrollToBottom();
  }
}

onMounted(() => {
  (async () => {
    await loadHistory();
    quickTipsQuery.refetch().catch(() => undefined);
    if (messages.value.length === 0) {
      messages.value = [
        {
          id: 1,
          role: "assistant",
          text: t("chat-widget.welcome"),
          time: now(),
        },
      ];
      await saveHistory();
    }
  })();
});
</script>

<template>
  <div
    class="pointer-events-none fixed bottom-[calc(5.5rem+env(safe-area-inset-bottom))] right-4 z-50 md:bottom-6 md:right-6 flex flex-col items-end"
  >
    <Card
      v-if="isOpen"
      class="pointer-events-auto mb-3 w-[min(92vw,24rem)] border-primary/20 bg-background/95 shadow-2xl backdrop-blur min-h-96"
    >
      <CardHeader class="pb-2">
        <div class="flex items-start justify-between gap-3">
          <div>
            <CardTitle class="flex items-center gap-2 text-base">
              <Sparkles class="size-4 text-primary" />
              {{ t("chat-widget.title") }}
            </CardTitle>
          </div>

          <Button variant="ghost" size="icon" class="size-7" @click="isOpen = false">
            <X class="size-4" />
          </Button>
        </div>
      </CardHeader>

      <CardContent class="space-y-3 flex flex-col flex-1">
        <div ref="messageWrapRef" class="max-h-1/2 space-y-2 overflow-y-auto flex-1">
          <div
            v-for="message in messages"
            :key="message.id"
            class="flex items-start gap-2"
            :class="message.role === 'user' ? 'flex-row-reverse' : ''"
          >
            <div
              class="mt-0.5 flex size-6 shrink-0 items-center justify-center rounded-full"
              :class="
                message.role === 'user'
                  ? 'bg-primary/15 text-primary'
                  : 'bg-emerald-100 text-emerald-600 dark:bg-emerald-500/20 dark:text-emerald-400'
              "
            >
              <UserRound v-if="message.role === 'user'" class="size-3.5" />
              <Bot v-else class="size-3.5" />
            </div>

            <div
              class="max-w-[80%] rounded-xl px-3 py-2 text-sm leading-relaxed"
              :class="
                message.role === 'user'
                  ? 'bg-primary text-primary-foreground'
                  : 'bg-background border'
              "
            >
              <p v-if="message.role === 'user'" class="whitespace-pre-wrap break-words">
                {{ message.text }}
              </p>
              <div
                v-else
                class="prose prose-sm max-w-none break-words dark:prose-invert"
                v-html="renderAssistantMarkdown(message.text)"
              />
              <p
                class="mt-1 text-[10px]"
                :class="
                  message.role === 'user' ? 'text-primary-foreground/70' : 'text-muted-foreground'
                "
              >
                {{ message.time }}
              </p>
            </div>
          </div>

          <div v-if="isTyping" class="text-xs text-muted-foreground px-1">
            {{ t("chat-widget.typing") }}
          </div>
        </div>

        <div class="flex flex-wrap gap-1.5">
          <Badge
            v-for="prompt in quickPrompts"
            :key="prompt"
            variant="outline"
            class="cursor-pointer text-xs hover:bg-accent"
            @click="sendMessage(prompt)"
          >
            {{ prompt }}
          </Badge>
        </div>

        <div class="flex items-center gap-2">
          <Input
            v-model="input"
            :placeholder="t('chat-widget.input-placeholder')"
            :disabled="isTyping"
            @keydown.enter.prevent="sendMessage()"
          />

          <Button size="icon" :disabled="isTyping || !input.trim()" @click="sendMessage()">
            <Send class="size-4" />
          </Button>
        </div>
      </CardContent>
    </Card>

    <Button
      class="pointer-events-auto size-12 rounded-full shadow-xl"
      :class="isOpen ? 'bg-primary/90' : ''"
      @click="isOpen = !isOpen"
    >
      <MessageCircle class="size-5" />
    </Button>
  </div>
</template>

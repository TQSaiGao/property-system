<script setup lang="ts">
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/components/ui/dialog";
import { Input } from "@/components/ui/input";
import { Skeleton } from "@/components/ui/skeleton";
import { Textarea } from "@/components/ui/textarea";
import { useUserRepairs, type RepairResponse } from "@/hooks/use-user-repairs";
import { ClipboardList, ImageUp, Sparkles, Star, WandSparkles, Wrench } from "lucide-vue-next";
import { computed, ref } from "vue";
import { useI18n } from "vue-i18n";
import { toast } from "vue-sonner";

const { t, locale } = useI18n();

const { repairs: apiRepairs, rateRepair, submitRepair, uploadImage } = useUserRepairs();

const allRepairs = computed<RepairResponse[]>(() => apiRepairs.data.value ?? []);

const activeTab = ref<"ALL" | "PENDING" | "IN_PROGRESS" | "RESOLVED" | "CLOSED">("ALL");

const filteredRepairs = computed(() => {
  if (activeTab.value === "ALL") return allRepairs.value;
  return allRepairs.value.filter((r) => r.status === activeTab.value);
});

const tabs = [
  { key: "ALL", label: t("user-repairs.tab-all") },
  { key: "PENDING", label: t("user-repairs.tab-pending") },
  { key: "IN_PROGRESS", label: t("user-repairs.tab-in-progress") },
  { key: "RESOLVED", label: t("user-repairs.tab-resolved") },
  { key: "CLOSED", label: t("user-repairs.tab-closed") },
] as const;

function statusVariant(status: string): "default" | "secondary" | "destructive" | "outline" {
  if (status === "RESOLVED") return "default";
  if (status === "IN_PROGRESS") return "secondary";
  return "outline";
}

function priorityVariant(priority: string): "default" | "secondary" | "destructive" | "outline" {
  if (priority === "URGENT") return "destructive";
  if (priority === "HIGH") return "secondary";
  return "outline";
}

function statusBorderClass(status: string) {
  if (status === "PENDING") return "border-l-amber-500";
  if (status === "IN_PROGRESS") return "border-l-blue-500";
  if (status === "RESOLVED") return "border-l-green-500";
  return "border-l-muted-foreground/30";
}

function fmtDate(s: string) {
  return new Date(s).toLocaleDateString(locale.value);
}

const aiTitle = ref("");
const aiDescription = ref("");
const aiCategory = ref<string | null>(null);
const aiPriority = ref<string | null>(null);
const aiImageId = ref<number | null>(null);
const aiImagePreviewUrl = ref<string | null>(null);
const aiImageName = ref("");
const aiBusy = ref(false);

function onImagePicked(event: Event) {
  const target = event.target as HTMLInputElement;
  const file = target.files?.[0];
  if (!file) return;

  aiImageName.value = file.name;
  aiImageId.value = null;
  aiImagePreviewUrl.value = null;

  aiBusy.value = true;
  uploadImage
    .mutateAsync(file)
    .then((data) => {
      aiImageId.value = data.id;
      aiImagePreviewUrl.value = data.url;
      toast.success("图片上传成功，提交工单时将触发 AI 识图");
    })
    .catch(() => {
      toast.error("图片上传失败");
    })
    .finally(() => {
      aiBusy.value = false;
    });
}

async function submitRepairRequest() {
  if (!aiTitle.value.trim()) {
    toast.warning("请先填写报修标题");
    return;
  }

  aiBusy.value = true;
  try {
    const repair = await submitRepair.mutateAsync({
      title: aiTitle.value.trim(),
      description: aiDescription.value.trim() || undefined,
      imageId: aiImageId.value ?? undefined,
    });

    aiCategory.value = repair.aiCategory ?? null;
    aiPriority.value = repair.aiPriorityHint ?? null;

    aiTitle.value = "";
    aiDescription.value = "";
    aiImageId.value = null;
    aiImagePreviewUrl.value = null;
    aiImageName.value = "";
    activeTab.value = "ALL";
    toast.success("报修工单已提交，AI 正在后台分类处理");
  } catch {
    toast.error("提交失败，请稍后重试");
  } finally {
    aiBusy.value = false;
  }
}

const rateTarget = ref<RepairResponse | null>(null);
const ratingScore = ref(5);
const ratingComment = ref("");

function openRate(repair: RepairResponse) {
  rateTarget.value = repair;
  ratingScore.value = 5;
  ratingComment.value = "";
}

async function submitRating() {
  if (!rateTarget.value) return;
  const id = rateTarget.value.id;
  rateTarget.value = null;
  try {
    await rateRepair.mutateAsync({
      id,
      body: { rating: ratingScore.value, comment: ratingComment.value || undefined },
    });
    toast.success(t("user-repairs.rating-success"));
  } catch {
    toast.error(t("user-repairs.rating-error"));
  }
}
</script>

<template>
  <div class="flex w-full max-w-7xl flex-col gap-6 p-6 mx-auto">
    <div
      class="rounded-xl border border-violet-200/60 bg-gradient-to-br from-violet-50/60 via-background to-background p-6 dark:border-violet-500/20 dark:from-violet-500/10"
    >
      <div class="flex items-center gap-3">
        <div
          class="flex size-10 items-center justify-center rounded-xl bg-violet-50 dark:bg-violet-500/20"
        >
          <Wrench class="size-5 text-violet-600 dark:text-violet-400" />
        </div>
        <div>
          <h1 class="text-2xl font-bold tracking-tight">{{ $t("user-repairs.title") }}</h1>
          <p class="text-muted-foreground text-sm mt-0.5">{{ $t("user-repairs.description") }}</p>
        </div>
      </div>
    </div>

    <Card class="border-primary/20 bg-gradient-to-br from-primary/10 via-background to-background">
      <CardHeader class="pb-3">
        <CardTitle class="flex items-center gap-2 text-base">
          <WandSparkles class="size-4 text-primary" />
          AI 报修助手
        </CardTitle>
        <p class="text-xs text-muted-foreground">
          填写报修信息后提交，AI 将自动识别分类与优先级。支持上传现场图片触发视觉识别。
        </p>
      </CardHeader>
      <CardContent class="space-y-3">
        <div class="grid gap-3 md:grid-cols-2">
          <div class="space-y-2">
            <label class="text-xs text-muted-foreground">报修标题</label>
            <Input v-model="aiTitle" placeholder="例如：厨房漏水、电梯异响..." />
          </div>

          <div class="space-y-2">
            <label class="text-xs text-muted-foreground">现场图片（可选，触发 AI 视觉识别）</label>
            <div class="flex items-center gap-2">
              <input
                type="file"
                accept="image/*"
                class="file:text-foreground placeholder:text-muted-foreground selection:bg-primary selection:text-primary-foreground dark:bg-input/30 border-input h-9 w-full min-w-0 rounded-md border bg-transparent px-3 py-1 text-sm shadow-xs transition-[color,box-shadow] outline-none file:inline-flex file:h-7 file:border-0 file:bg-transparent file:text-sm file:font-medium"
                @change="onImagePicked"
              />
              <ImageUp
                v-if="aiBusy && !aiImageId"
                class="size-4 text-muted-foreground animate-pulse shrink-0"
              />
            </div>
            <p
              v-if="aiImageName"
              class="text-xs truncate"
              :class="aiImageId ? 'text-green-600 dark:text-green-400' : 'text-muted-foreground'"
            >
              {{ aiImageId ? "已上传：" : "上传中：" }}{{ aiImageName }}
            </p>
          </div>
        </div>

        <div class="space-y-2">
          <label class="text-xs text-muted-foreground">问题描述</label>
          <Textarea
            v-model="aiDescription"
            :rows="3"
            placeholder="补充故障现象、发生时间、影响范围..."
          />
        </div>

        <div class="flex flex-wrap items-center gap-2">
          <Button :disabled="aiBusy || submitRepair.isPending.value" @click="submitRepairRequest">
            <Sparkles class="size-4 mr-1" />
            {{ submitRepair.isPending.value ? "提交中..." : "提交报修" }}
          </Button>
        </div>

        <div v-if="aiCategory || aiPriority" class="rounded-lg border bg-muted/30 p-3">
          <p class="text-xs text-muted-foreground mb-2">AI 识别结果（上次提交）</p>
          <div class="flex flex-wrap gap-2">
            <Badge v-if="aiCategory" variant="outline">分类：{{ aiCategory }}</Badge>
            <Badge v-if="aiPriority" :variant="priorityVariant(aiPriority)"
              >优先级：{{ aiPriority }}</Badge
            >
          </div>
        </div>
      </CardContent>
    </Card>

    <div class="flex gap-1 bg-muted/60 p-1 rounded-lg w-fit overflow-x-auto">
      <button
        v-for="tab in tabs"
        :key="tab.key"
        class="px-4 py-1.5 text-sm font-medium rounded-md transition-all whitespace-nowrap"
        :class="
          activeTab === tab.key
            ? 'bg-background shadow-sm text-foreground'
            : 'text-muted-foreground hover:text-foreground'
        "
        @click="activeTab = tab.key"
      >
        {{ tab.label }}
      </button>
    </div>

    <div v-if="apiRepairs.isPending.value" class="space-y-3">
      <Skeleton v-for="i in 4" :key="i" class="h-24 w-full rounded-xl" />
    </div>

    <div
      v-else-if="filteredRepairs.length === 0"
      class="flex flex-col items-center justify-center py-16 gap-3 text-center"
    >
      <div
        class="flex size-16 items-center justify-center rounded-2xl bg-muted/60 border-2 border-dashed border-muted-foreground/20"
      >
        <ClipboardList class="size-7 text-muted-foreground/40" />
      </div>
      <p class="text-muted-foreground font-medium">{{ $t("user-repairs.no-data") }}</p>
    </div>

    <div v-else class="space-y-3">
      <div
        v-for="repair in filteredRepairs"
        :key="repair.id"
        class="rounded-xl border bg-card p-4 space-y-2.5 border-l-4 transition-shadow hover:shadow-sm"
        :class="statusBorderClass(repair.status)"
      >
        <div class="flex items-start justify-between gap-3">
          <p class="font-semibold text-sm leading-snug flex-1 min-w-0">{{ repair.title }}</p>
          <div class="flex items-center gap-2 shrink-0">
            <Badge :variant="priorityVariant(repair.priority)" class="text-xs">
              {{ $t(`admin.repair.priority.${repair.priority.toLowerCase()}`) }}
            </Badge>
          </div>
        </div>

        <div class="flex items-center gap-2 flex-wrap">
          <Badge :variant="statusVariant(repair.status)" class="text-xs">
            {{ $t(`admin.repair.status.${repair.status.toLowerCase().replace("_", "-")}`) }}
          </Badge>
          <span v-if="repair.handlerName" class="text-xs text-muted-foreground">
            {{ $t("user-repairs.handler-label") }}：{{ repair.handlerName }}
          </span>
          <span class="text-xs text-muted-foreground ml-auto">{{ fmtDate(repair.createdAt) }}</span>
        </div>

        <div
          v-if="repair.status === 'RESOLVED' || repair.status === 'CLOSED'"
          class="pt-0.5 flex items-center gap-2"
        >
          <span v-if="repair.rating" class="flex items-center gap-1 text-xs">
            <span class="text-yellow-500">{{ "★".repeat(repair.rating) }}</span>
            <span class="text-muted-foreground">{{ repair.rating }}/5</span>
            <span v-if="repair.ratingComment" class="text-muted-foreground ml-1"
              >· {{ repair.ratingComment }}</span
            >
          </span>
          <Button
            v-else-if="repair.status === 'RESOLVED'"
            size="sm"
            variant="outline"
            class="h-7 text-xs px-3"
            @click="openRate(repair)"
          >
            <Star class="size-3 mr-1" />
            {{ $t("user-repairs.rate") }}
          </Button>
        </div>
      </div>
    </div>
  </div>

  <Dialog
    :open="!!rateTarget"
    @update:open="
      (v) => {
        if (!v) rateTarget = null;
      }
    "
  >
    <DialogContent class="max-w-sm">
      <DialogHeader>
        <DialogTitle>{{ $t("user-repairs.rating-dialog-title") }}</DialogTitle>
        <DialogDescription>{{ $t("user-repairs.rating-dialog-description") }}</DialogDescription>
      </DialogHeader>

      <div class="space-y-4">
        <div>
          <p class="text-sm font-medium mb-2">{{ $t("user-repairs.rating-score") }}</p>
          <div class="flex gap-1">
            <button
              v-for="n in 5"
              :key="n"
              class="text-2xl transition-colors"
              :class="n <= ratingScore ? 'text-yellow-400' : 'text-muted-foreground/30'"
              @click="ratingScore = n"
            >
              ★
            </button>
          </div>
        </div>

        <div>
          <p class="text-sm font-medium mb-2">{{ $t("user-repairs.rating-comment") }}</p>
          <Textarea
            v-model="ratingComment"
            :placeholder="$t('user-repairs.rating-comment-placeholder')"
            :rows="3"
          />
        </div>
      </div>

      <DialogFooter>
        <Button variant="outline" @click="rateTarget = null">
          {{ $t("user-repairs.rating-cancel") }}
        </Button>
        <Button :disabled="rateRepair.isPending.value" @click="submitRating">
          {{ $t("user-repairs.rating-confirm") }}
        </Button>
      </DialogFooter>
    </DialogContent>
  </Dialog>
</template>

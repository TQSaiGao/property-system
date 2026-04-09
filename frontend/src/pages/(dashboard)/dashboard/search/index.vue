<script setup lang="ts">
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import { Input } from "@/components/ui/input";
import { Skeleton } from "@/components/ui/skeleton";
import { useSearch, type SearchResultType } from "@/hooks/use-search";
import DOMPurify from "dompurify";
import { Bell, ClipboardList, CreditCard, Search, Sparkles } from "lucide-vue-next";
import { computed, ref, watch } from "vue";
import { useI18n } from "vue-i18n";
import { useRoute, useRouter } from "vue-router";

const { locale } = useI18n();
const route = useRoute();
const router = useRouter();

const keyword = ref("");

watch(
  () => route.query.q,
  (value) => {
    keyword.value = typeof value === "string" ? value : "";
  },
  { immediate: true },
);

function submitSearch() {
  const q = keyword.value.trim();
  router.replace({ path: "/dashboard/search", query: q ? { q } : {} });
}

const { results, isLoading } = useSearch(keyword);

const activeType = ref<"all" | SearchResultType>("all");

const filteredResults = computed(() =>
  activeType.value === "all"
    ? results.value
    : results.value.filter((item) => item.type === activeType.value),
);

const typeCount = computed(() => ({
  all: results.value.length,
  announcement: results.value.filter((r) => r.type === "announcement").length,
  repair: results.value.filter((r) => r.type === "repair").length,
  fee: results.value.filter((r) => r.type === "fee").length,
}));

const hasKeyword = computed(() => keyword.value.trim().length > 0);

function fmtDate(value?: string) {
  if (!value) return "-";
  return new Date(value).toLocaleString(locale.value);
}

function safeHtml(html: string) {
  return DOMPurify.sanitize(html);
}

function typeLabel(type: SearchResultType) {
  if (type === "announcement") return "公告";
  if (type === "repair") return "报修";
  return "费用";
}

function typeIcon(type: SearchResultType) {
  if (type === "announcement") return Bell;
  if (type === "repair") return ClipboardList;
  return CreditCard;
}

function typeVariant(type: SearchResultType): "default" | "secondary" | "destructive" | "outline" {
  if (type === "announcement") return "outline";
  if (type === "repair") return "secondary";
  return "default";
}
</script>

<template>
  <div class="mx-auto flex w-full max-w-7xl flex-col gap-4 px-4 pb-4 pt-4 md:gap-6 md:px-6 md:pb-6">
    <Card class="border-primary/20 bg-gradient-to-br from-primary/10 via-background to-background">
      <CardHeader class="pb-3">
        <CardTitle class="flex items-center gap-2 text-lg">
          <Search class="size-5 text-primary" />
          全局搜索
        </CardTitle>
        <CardDescription>统一检索公告、报修、费用</CardDescription>
      </CardHeader>
      <CardContent class="space-y-3">
        <form class="flex flex-col gap-2 sm:flex-row" @submit.prevent="submitSearch">
          <div class="relative flex-1">
            <Search
              class="pointer-events-none absolute left-2.5 top-1/2 size-4 -translate-y-1/2 text-muted-foreground"
            />
            <Input v-model="keyword" class="pl-8" placeholder="例如：电梯停运、漏水、未缴费账单" />
          </div>
          <Button type="submit">
            <Sparkles class="mr-1 size-4" />
            搜索
          </Button>
        </form>

        <div class="flex flex-wrap gap-2">
          <Button
            size="sm"
            :variant="activeType === 'all' ? 'default' : 'outline'"
            @click="activeType = 'all'"
          >
            全部 {{ typeCount.all }}
          </Button>
          <Button
            size="sm"
            :variant="activeType === 'announcement' ? 'default' : 'outline'"
            @click="activeType = 'announcement'"
          >
            公告 {{ typeCount.announcement }}
          </Button>
          <Button
            size="sm"
            :variant="activeType === 'repair' ? 'default' : 'outline'"
            @click="activeType = 'repair'"
          >
            报修 {{ typeCount.repair }}
          </Button>
          <Button
            size="sm"
            :variant="activeType === 'fee' ? 'default' : 'outline'"
            @click="activeType = 'fee'"
          >
            费用 {{ typeCount.fee }}
          </Button>
        </div>
      </CardContent>
    </Card>

    <!-- 未输入关键词 -->
    <div
      v-if="!hasKeyword"
      class="rounded-xl border border-dashed p-8 text-center text-sm text-muted-foreground"
    >
      输入关键词开始搜索。
    </div>

    <!-- 加载中 -->
    <div v-else-if="isLoading" class="space-y-3">
      <div v-for="i in 4" :key="i" class="rounded-xl border bg-card p-4 space-y-2">
        <div class="flex gap-2">
          <Skeleton class="h-5 w-12" />
          <Skeleton class="h-5 w-24" />
        </div>
        <Skeleton class="h-4 w-2/3" />
        <Skeleton class="h-3 w-full" />
      </div>
    </div>

    <!-- 无结果 -->
    <div
      v-else-if="filteredResults.length === 0"
      class="rounded-xl border border-dashed p-8 text-center text-sm text-muted-foreground"
    >
      没有匹配结果，建议换更自然的描述词。
    </div>

    <!-- 结果列表 -->
    <div v-else class="space-y-3">
      <article
        v-for="item in filteredResults"
        :key="`${item.type}-${item.id}`"
        class="rounded-xl border bg-card p-4"
      >
        <div class="flex items-start justify-between gap-3">
          <div class="min-w-0 flex-1">
            <div class="mb-1 flex items-center gap-2">
              <component :is="typeIcon(item.type)" class="size-4 text-muted-foreground" />
              <Badge :variant="typeVariant(item.type)">{{ typeLabel(item.type) }}</Badge>
            </div>
            <h3 class="truncate text-sm font-semibold">{{ item.title }}</h3>
            <!-- 公告：渲染富文本，隐藏图片 -->
            <div
              v-if="item.type === 'announcement'"
              class="mt-1 text-sm text-muted-foreground line-clamp-2 prose prose-sm max-w-none dark:prose-invert [&_img]:hidden"
              v-html="safeHtml(item.content)"
            />
            <p v-else class="mt-1 text-sm text-muted-foreground line-clamp-2">
              {{ item.content || "-" }}
            </p>
          </div>
          <span class="shrink-0 text-xs text-muted-foreground">{{ fmtDate(item.createdAt) }}</span>
        </div>
      </article>
    </div>
  </div>
</template>

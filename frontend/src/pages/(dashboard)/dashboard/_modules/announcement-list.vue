<script setup lang="ts">
import { Badge } from "@/components/ui/badge";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Dialog, DialogContent, DialogHeader, DialogTitle } from "@/components/ui/dialog";
import { Separator } from "@/components/ui/separator";
import { Skeleton } from "@/components/ui/skeleton";
import type { AnnouncementDashboardInfo } from "@/hooks/use-stats";
import DOMPurify from "dompurify";
import { Bell } from "lucide-vue-next";
import { computed, ref } from "vue";
import { useI18n } from "vue-i18n";

const props = defineProps<{
  announcements: AnnouncementDashboardInfo[] | undefined;
  loading: boolean;
}>();

const { t, locale } = useI18n();

const selected = ref<AnnouncementDashboardInfo | null>(null);

const typeLabel = computed<Record<string, string>>(() => ({
  NOTICE: t("admin.announcement.type.notice"),
  URGENT: t("admin.announcement.type.urgent"),
  EVENT: t("admin.announcement.type.event"),
}));

const typeVariant: Record<string, "default" | "secondary" | "destructive" | "outline"> = {
  NOTICE: "outline",
  URGENT: "destructive",
  EVENT: "secondary",
};

const sourceAnnouncements = computed(() => props.announcements ?? []);

function fmtDate(s?: string) {
  if (!s) return "-";
  return new Date(s).toLocaleDateString(locale.value);
}

const sanitizedContent = computed(() => {
  if (!selected.value?.content) return "";
  return DOMPurify.sanitize(selected.value.content);
});
</script>

<template>
  <Card>
    <CardHeader class="pb-2">
      <div class="flex items-center justify-between gap-2">
        <CardTitle class="text-base flex items-center gap-2">
          <div
            class="flex size-8 items-center justify-center rounded-lg bg-orange-50 dark:bg-orange-500/20"
          >
            <Bell class="size-4 text-orange-600 dark:text-orange-400" />
          </div>
          {{ $t("dashboard.announcements") }}
        </CardTitle>
      </div>
    </CardHeader>

    <CardContent>
      <div v-if="loading" class="space-y-3">
        <Skeleton v-for="i in 3" :key="i" class="h-10 w-full" />
      </div>

      <div v-else-if="!sourceAnnouncements.length" class="text-sm text-muted-foreground">
        {{ $t("dashboard.no-announcements") }}
      </div>

      <div v-else class="space-y-2">
        <div
          v-for="item in sourceAnnouncements"
          :key="item.id"
          class="flex items-start gap-2 rounded-lg border border-transparent p-2.5 transition-colors cursor-pointer"
          :class="
            item.type === 'URGENT'
              ? 'bg-red-50 border-red-100 hover:bg-red-100/70 dark:bg-red-500/10 dark:border-red-500/20'
              : 'bg-muted/40 hover:bg-muted'
          "
          @click="selected = item"
        >
          <Badge :variant="typeVariant[item.type] ?? 'outline'" class="shrink-0 text-xs">
            {{ typeLabel[item.type] ?? item.type }}
          </Badge>

          <div class="min-w-0 flex-1">
            <p class="truncate text-sm font-medium">{{ item.title }}</p>
            <p class="text-xs text-muted-foreground">{{ fmtDate(item.createdAt) }}</p>
          </div>
        </div>
      </div>
    </CardContent>
  </Card>

  <Dialog
    :open="!!selected"
    @update:open="
      (v) => {
        if (!v) selected = null;
      }
    "
  >
    <DialogContent class="max-w-lg">
      <DialogHeader>
        <DialogTitle>{{ $t("dashboard.detail-announcement") }}</DialogTitle>
      </DialogHeader>
      <div v-if="selected" class="space-y-3">
        <div class="flex items-center gap-2">
          <Badge :variant="typeVariant[selected.type] ?? 'outline'" class="text-xs">
            {{ typeLabel[selected.type] ?? selected.type }}
          </Badge>
          <span class="text-xs text-muted-foreground">{{ fmtDate(selected.createdAt) }}</span>
        </div>
        <p class="font-semibold">{{ selected.title }}</p>
        <Separator />
        <div
          class="prose prose-sm max-w-none text-sm text-muted-foreground leading-relaxed dark:prose-invert [&_img]:max-w-full [&_img]:rounded-md"
          v-html="sanitizedContent"
        />
      </div>
    </DialogContent>
  </Dialog>
</template>

<script setup lang="ts">
import { Badge } from "@/components/ui/badge";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Dialog, DialogContent, DialogHeader, DialogTitle } from "@/components/ui/dialog";
import { Separator } from "@/components/ui/separator";
import { Skeleton } from "@/components/ui/skeleton";
import type { RepairDashboardInfo } from "@/hooks/use-stats";
import { Wrench } from "lucide-vue-next";
import { computed, ref } from "vue";
import { useI18n } from "vue-i18n";

defineProps<{
  repairs: RepairDashboardInfo[] | undefined;
  loading: boolean;
}>();

const { t, locale } = useI18n();

const statusLabel = computed<Record<string, string>>(() => ({
  PENDING: t("admin.repair.status.pending"),
  IN_PROGRESS: t("admin.repair.status.in-progress"),
  RESOLVED: t("admin.repair.status.resolved"),
  CLOSED: t("admin.repair.status.closed"),
}));

const statusVariant: Record<string, "default" | "secondary" | "destructive" | "outline"> = {
  PENDING: "outline",
  IN_PROGRESS: "default",
  RESOLVED: "secondary",
  CLOSED: "secondary",
};

const priorityLabel = computed<Record<string, string>>(() => ({
  LOW: t("admin.repair.priority.low"),
  NORMAL: t("admin.repair.priority.normal"),
  HIGH: t("admin.repair.priority.high"),
  URGENT: t("admin.repair.priority.urgent"),
}));

function fmtDate(s?: string) {
  if (!s) return "—";
  return new Date(s).toLocaleDateString(locale.value);
}

function fmtDateTime(s?: string) {
  if (!s) return "—";
  return new Date(s).toLocaleString(locale.value);
}

const selected = ref<RepairDashboardInfo | null>(null);
</script>

<template>
  <Card>
    <CardHeader class="pb-2">
      <CardTitle class="text-base flex items-center gap-2">
        <div
          class="flex size-8 items-center justify-center rounded-lg bg-violet-50 dark:bg-violet-500/20"
        >
          <Wrench class="size-4 text-violet-600 dark:text-violet-400" />
        </div>
        {{ $t("dashboard.recent-repairs") }}
      </CardTitle>
    </CardHeader>
    <CardContent>
      <div v-if="loading" class="space-y-2">
        <Skeleton v-for="i in 3" :key="i" class="h-12 w-full" />
      </div>
      <div v-else-if="!repairs?.length" class="text-sm text-muted-foreground">
        {{ $t("dashboard.no-repairs") }}
      </div>
      <div v-else class="divide-y">
        <div
          v-for="repair in repairs"
          :key="repair.id"
          class="flex items-center justify-between py-2.5 gap-4 cursor-pointer rounded-lg -mx-1 px-2 transition-colors"
          :class="
            repair.status === 'PENDING'
              ? 'hover:bg-amber-50/60 dark:hover:bg-amber-500/10'
              : repair.status === 'IN_PROGRESS'
                ? 'hover:bg-blue-50/60 dark:hover:bg-blue-500/10'
                : 'hover:bg-muted/50'
          "
          @click="selected = repair"
        >
          <div class="flex items-center gap-2.5 min-w-0 flex-1">
            <div class="flex size-7 shrink-0 items-center justify-center rounded-full bg-muted">
              <Wrench class="size-3.5 text-muted-foreground" />
            </div>
            <div class="min-w-0">
              <p class="text-sm font-medium truncate">{{ repair.title }}</p>
              <p class="text-xs text-muted-foreground">{{ fmtDate(repair.createdAt) }}</p>
            </div>
          </div>
          <Badge :variant="statusVariant[repair.status] ?? 'outline'" class="text-xs shrink-0">
            {{ statusLabel[repair.status] ?? repair.status }}
          </Badge>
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
    <DialogContent class="max-w-sm">
      <DialogHeader>
        <DialogTitle>{{ $t("dashboard.detail-repair") }}</DialogTitle>
      </DialogHeader>
      <div v-if="selected" class="space-y-3 text-sm">
        <p class="font-semibold text-base">{{ selected.title }}</p>
        <Separator />
        <div class="flex justify-between items-center">
          <span class="text-muted-foreground">{{ $t("admin.repair.columns.status") }}</span>
          <Badge :variant="statusVariant[selected.status] ?? 'outline'" class="text-xs">
            {{ statusLabel[selected.status] ?? selected.status }}
          </Badge>
        </div>
        <div class="flex justify-between">
          <span class="text-muted-foreground">{{ $t("dashboard.priority") }}</span>
          <span>{{ priorityLabel[selected.priority] ?? selected.priority }}</span>
        </div>
        <div class="flex justify-between">
          <span class="text-muted-foreground">{{ $t("dashboard.created-at") }}</span>
          <span>{{ fmtDateTime(selected.createdAt) }}</span>
        </div>
      </div>
    </DialogContent>
  </Dialog>
</template>

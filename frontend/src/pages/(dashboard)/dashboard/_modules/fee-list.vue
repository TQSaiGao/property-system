<script setup lang="ts">
import { Badge } from "@/components/ui/badge";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Dialog, DialogContent, DialogHeader, DialogTitle } from "@/components/ui/dialog";
import { Skeleton } from "@/components/ui/skeleton";
import type { FeeDashboardInfo } from "@/hooks/use-stats";
import { CreditCard } from "lucide-vue-next";
import { computed, ref } from "vue";
import { useI18n } from "vue-i18n";

defineProps<{
  fees: FeeDashboardInfo[] | undefined;
  loading: boolean;
}>();

const { t, locale } = useI18n();

const statusLabel = computed<Record<string, string>>(() => ({
  UNPAID: t("admin.fee.status.unpaid"),
  PAID: t("admin.fee.status.paid"),
  OVERDUE: t("admin.fee.status.overdue"),
  CANCELLED: t("admin.fee.status.cancelled"),
}));

const statusVariant: Record<string, "default" | "secondary" | "destructive" | "outline"> = {
  UNPAID: "outline",
  PAID: "default",
  OVERDUE: "destructive",
  CANCELLED: "secondary",
};

function fmtMoney(v: number) {
  return new Intl.NumberFormat(locale.value, { style: "currency", currency: "CNY" }).format(v);
}

function fmtDate(s?: string) {
  if (!s) return "—";
  return new Date(s).toLocaleDateString(locale.value);
}

function fmtDateTime(s?: string) {
  if (!s) return "—";
  return new Date(s).toLocaleString(locale.value);
}

const selected = ref<FeeDashboardInfo | null>(null);
</script>

<template>
  <Card>
    <CardHeader class="pb-2">
      <CardTitle class="text-base flex items-center gap-2">
        <div
          class="flex size-8 items-center justify-center rounded-lg bg-amber-50 dark:bg-amber-500/20"
        >
          <CreditCard class="size-4 text-amber-600 dark:text-amber-400" />
        </div>
        {{ $t("dashboard.recent-fees") }}
      </CardTitle>
    </CardHeader>
    <CardContent>
      <div v-if="loading" class="space-y-2">
        <Skeleton v-for="i in 3" :key="i" class="h-12 w-full" />
      </div>
      <div v-else-if="!fees?.length" class="text-sm text-muted-foreground">
        {{ $t("dashboard.no-fees") }}
      </div>
      <div v-else class="divide-y">
        <div
          v-for="fee in fees"
          :key="fee.id"
          class="flex items-center justify-between py-2.5 gap-4 cursor-pointer rounded-lg -mx-1 px-2 transition-colors"
          :class="
            fee.status === 'OVERDUE'
              ? 'bg-red-50/60 hover:bg-red-50 dark:bg-red-500/10 dark:hover:bg-red-500/20'
              : 'hover:bg-muted/50'
          "
          @click="selected = fee"
        >
          <div class="flex items-center gap-2.5 min-w-0 flex-1">
            <div
              class="flex size-7 shrink-0 items-center justify-center rounded-full"
              :class="fee.status === 'OVERDUE' ? 'bg-red-100 dark:bg-red-500/20' : 'bg-muted'"
            >
              <CreditCard
                class="size-3.5"
                :class="fee.status === 'OVERDUE' ? 'text-red-500' : 'text-muted-foreground'"
              />
            </div>
            <div class="min-w-0">
              <p class="text-sm font-medium">{{ fee.feeType }}</p>
              <p class="text-xs text-muted-foreground">
                {{ fee.dueDate ? `${$t("dashboard.due-date")}：${fmtDate(fee.dueDate)}` : "—" }}
              </p>
            </div>
          </div>
          <div class="flex items-center gap-3 shrink-0">
            <span class="font-bold text-base">{{ fmtMoney(fee.amount) }}</span>
            <Badge :variant="statusVariant[fee.status] ?? 'outline'" class="text-xs">
              {{ statusLabel[fee.status] ?? fee.status }}
            </Badge>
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
    <DialogContent class="max-w-sm">
      <DialogHeader>
        <DialogTitle>{{ $t("dashboard.detail-fee") }}</DialogTitle>
      </DialogHeader>
      <div v-if="selected" class="space-y-3 text-sm">
        <div class="flex justify-between">
          <span class="text-muted-foreground">{{ $t("admin.fee.columns.fee-type") }}</span>
          <span class="font-medium">{{ selected.feeType }}</span>
        </div>
        <div class="flex justify-between">
          <span class="text-muted-foreground">{{ $t("admin.fee.columns.amount") }}</span>
          <span class="font-semibold">{{ fmtMoney(selected.amount) }}</span>
        </div>
        <div class="flex justify-between items-center">
          <span class="text-muted-foreground">{{ $t("admin.fee.columns.status") }}</span>
          <Badge :variant="statusVariant[selected.status] ?? 'outline'" class="text-xs">
            {{ statusLabel[selected.status] ?? selected.status }}
          </Badge>
        </div>
        <div class="flex justify-between">
          <span class="text-muted-foreground">{{ $t("dashboard.due-date") }}</span>
          <span>{{ fmtDate(selected.dueDate) }}</span>
        </div>
        <div class="flex justify-between">
          <span class="text-muted-foreground">{{ $t("dashboard.paid-at") }}</span>
          <span>{{ fmtDateTime(selected.paidAt) }}</span>
        </div>
      </div>
    </DialogContent>
  </Dialog>
</template>

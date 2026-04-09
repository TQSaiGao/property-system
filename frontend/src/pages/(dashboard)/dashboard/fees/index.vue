<script setup lang="ts">
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/components/ui/dialog";
import { Skeleton } from "@/components/ui/skeleton";
import { useUserFees, type FeeResponse } from "@/hooks/use-user-fees";
import { CreditCard, Wallet } from "lucide-vue-next";
import { computed, ref } from "vue";
import { useI18n } from "vue-i18n";
import { toast } from "vue-sonner";

const { t, locale } = useI18n();

const { fees: feesQuery, payFee: payFeeMutation } = useUserFees();

const loading = computed(() => feesQuery.isLoading.value);
const fees = computed(() => feesQuery.data.value ?? []);

const activeTab = ref<"ALL" | "UNPAID" | "PAID" | "OVERDUE">("ALL");

const filteredFees = computed(() => {
  if (activeTab.value === "ALL") return fees.value;
  return fees.value.filter((f) => f.status === activeTab.value);
});

const tabs = [
  { key: "ALL", label: t("user-fees.tab-all") },
  { key: "UNPAID", label: t("user-fees.tab-unpaid") },
  { key: "PAID", label: t("user-fees.tab-paid") },
  { key: "OVERDUE", label: t("user-fees.tab-overdue") },
] as const;

const statusVariant: Record<string, "default" | "secondary" | "destructive" | "outline"> = {
  UNPAID: "outline",
  PAID: "default",
  OVERDUE: "destructive",
  CANCELLED: "secondary",
};

function statusBorderClass(status: string) {
  if (status === "OVERDUE") return "border-l-red-500";
  if (status === "UNPAID") return "border-l-amber-500";
  if (status === "PAID") return "border-l-green-500";
  return "border-l-muted-foreground/30";
}

function statusIconClass(status: string) {
  if (status === "OVERDUE") return "bg-red-50 dark:bg-red-500/20 text-red-500";
  if (status === "UNPAID") return "bg-amber-50 dark:bg-amber-500/20 text-amber-500";
  if (status === "PAID") return "bg-green-50 dark:bg-green-500/20 text-green-500";
  return "bg-muted text-muted-foreground";
}

function fmtMoney(v: number) {
  return new Intl.NumberFormat(locale.value, { style: "currency", currency: "CNY" }).format(v);
}

function fmtDate(s?: string) {
  if (!s) return "—";
  return new Date(s).toLocaleDateString(locale.value);
}

const payTarget = ref<FeeResponse | null>(null);

function openPay(fee: FeeResponse) {
  payTarget.value = fee;
}

async function confirmPay() {
  if (!payTarget.value) return;
  try {
    await payFeeMutation.mutateAsync(payTarget.value.id as number);
    toast.success(t("user-fees.pay-success"));
    payTarget.value = null;
  } catch {
    toast.error(t("user-fees.pay-error"));
  }
}
</script>

<template>
  <div class="flex flex-col gap-6 p-6 max-w-7xl mx-auto w-full">
    <div
      class="rounded-xl border border-amber-200/60 bg-gradient-to-br from-amber-50/60 via-background to-background p-6 dark:border-amber-500/20 dark:from-amber-500/10"
    >
      <div class="flex items-center gap-3">
        <div
          class="flex size-10 items-center justify-center rounded-xl bg-amber-50 dark:bg-amber-500/20"
        >
          <Wallet class="size-5 text-amber-600 dark:text-amber-400" />
        </div>
        <div>
          <h1 class="text-2xl font-bold tracking-tight">{{ $t("user-fees.title") }}</h1>
          <p class="text-muted-foreground text-sm mt-0.5">{{ $t("user-fees.description") }}</p>
        </div>
      </div>
    </div>

    <div class="flex gap-1 bg-muted/60 p-1 rounded-lg w-fit">
      <button
        v-for="tab in tabs"
        :key="tab.key"
        class="px-4 py-1.5 text-sm font-medium rounded-md transition-all"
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

    <!-- Skeleton -->
    <div v-if="loading" class="space-y-3">
      <Skeleton v-for="i in 4" :key="i" class="h-20 w-full rounded-xl" />
    </div>

    <!-- Empty state -->
    <div
      v-else-if="filteredFees.length === 0"
      class="flex flex-col items-center justify-center py-16 gap-3 text-center"
    >
      <div
        class="flex size-16 items-center justify-center rounded-2xl bg-muted/60 border-2 border-dashed border-muted-foreground/20"
      >
        <CreditCard class="size-7 text-muted-foreground/40" />
      </div>
      <p class="text-muted-foreground font-medium">{{ $t("user-fees.no-data") }}</p>
    </div>

    <!-- Fee cards -->
    <div v-else class="space-y-3">
      <div
        v-for="fee in filteredFees"
        :key="fee.id"
        class="rounded-xl border bg-card p-4 flex items-center gap-4 border-l-4 transition-shadow hover:shadow-sm"
        :class="statusBorderClass(fee.status)"
      >
        <!-- Icon -->
        <div
          class="flex size-10 shrink-0 items-center justify-center rounded-full"
          :class="statusIconClass(fee.status)"
        >
          <CreditCard class="size-4.5" />
        </div>

        <!-- Middle: label + date -->
        <div class="flex-1 min-w-0">
          <p class="font-semibold text-sm leading-snug">{{ fee.feeType }}</p>
          <p class="text-xs text-muted-foreground mt-0.5">
            {{ fee.dueDate ? `${$t("dashboard.due-date")}：${fmtDate(fee.dueDate)}` : "—" }}
          </p>
        </div>

        <!-- Right: amount + badge + button -->
        <div class="flex flex-col items-end gap-1.5 shrink-0">
          <p class="text-xl font-bold leading-none">{{ fmtMoney(fee.amount) }}</p>
          <Badge :variant="statusVariant[fee.status] ?? 'outline'" class="text-xs">
            {{ $t(`admin.fee.status.${fee.status.toLowerCase()}`) }}
          </Badge>
          <Button
            v-if="fee.status === 'UNPAID' || fee.status === 'OVERDUE'"
            size="sm"
            class="h-7 text-xs px-3 mt-0.5"
            @click="openPay(fee)"
          >
            {{ $t("user-fees.pay") }}
          </Button>
        </div>
      </div>
    </div>
  </div>

  <Dialog
    :open="!!payTarget"
    @update:open="
      (v) => {
        if (!v) payTarget = null;
      }
    "
  >
    <DialogContent class="max-w-sm">
      <DialogHeader>
        <DialogTitle>{{ $t("user-fees.pay-dialog-title") }}</DialogTitle>
        <DialogDescription v-if="payTarget">
          {{
            $t("user-fees.pay-dialog-description", {
              feeType: payTarget.feeType,
              amount: payTarget.amount.toFixed(2),
            })
          }}
        </DialogDescription>
      </DialogHeader>
      <DialogFooter>
        <Button variant="outline" @click="payTarget = null">
          {{ $t("user-fees.pay-cancel") }}
        </Button>
        <Button :disabled="payFeeMutation.isPending.value" @click="confirmPay">
          {{ $t("user-fees.pay-confirm") }}
        </Button>
      </DialogFooter>
    </DialogContent>
  </Dialog>
</template>

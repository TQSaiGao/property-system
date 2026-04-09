<script setup lang="ts">
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Skeleton } from "@/components/ui/skeleton";
import {
  useStatsOverview,
  useStatsFees,
  useStatsRepairs,
  type MonthlyFeeStats,
  type RepairStatusStats,
} from "@/hooks/use-stats";
import { Bell, Building2, CreditCard, Home, Users, Wrench } from "lucide-vue-next";
import { computed } from "vue";
import { useI18n } from "vue-i18n";
import { useRouter } from "vue-router";

const { t, locale } = useI18n();
const router = useRouter();
const overview = useStatsOverview();
const monthlyFees = useStatsFees();
const repairStats = useStatsRepairs();

const fmtMoney = (v: number) =>
  new Intl.NumberFormat(locale.value, {
    style: "currency",
    currency: "CNY",
    maximumFractionDigits: 0,
  }).format(v);

function monthLabel(m: string): string {
  const [year, month] = m.split("-");
  return new Date(parseInt(year), parseInt(month) - 1).toLocaleString(locale.value, {
    month: "short",
  });
}

// Bar chart helpers
const maxMonthlyVal = computed(() => {
  const data = monthlyFees.data.value ?? [];
  const max = Math.max(...data.map((m: MonthlyFeeStats) => Math.max(m.paid, m.unpaid, m.overdue)));
  return max > 0 ? max : 1;
});

function barHeight(val: number): string {
  return `${Math.max(4, (val / maxMonthlyVal.value) * 120)}px`;
}

// Pie chart helpers
const totalRepairs = computed(() =>
  (repairStats.data.value ?? []).reduce((s: number, r: RepairStatusStats) => s + r.count, 0),
);

const repairColors: Record<string, string> = {
  PENDING: "#f59e0b",
  IN_PROGRESS: "#3b82f6",
  RESOLVED: "#22c55e",
  CLOSED: "#6b7280",
};

const repairStatusLabel = computed<Record<string, string>>(() => ({
  PENDING: t("admin.repair.status.pending"),
  IN_PROGRESS: t("admin.repair.status.in-progress"),
  RESOLVED: t("admin.repair.status.resolved"),
  CLOSED: t("admin.repair.status.closed"),
}));

// SVG pie chart
function describeArc(cx: number, cy: number, r: number, startDeg: number, endDeg: number): string {
  const toRad = (d: number) => ((d - 90) * Math.PI) / 180;
  const x1 = cx + r * Math.cos(toRad(startDeg));
  const y1 = cy + r * Math.sin(toRad(startDeg));
  const x2 = cx + r * Math.cos(toRad(endDeg));
  const y2 = cy + r * Math.sin(toRad(endDeg));
  const large = endDeg - startDeg > 180 ? 1 : 0;
  return `M ${cx} ${cy} L ${x1} ${y1} A ${r} ${r} 0 ${large} 1 ${x2} ${y2} Z`;
}

const piePaths = computed(() => {
  const data = repairStats.data.value ?? [];
  const total = totalRepairs.value;
  if (total === 0) return [];
  let angle = 0;
  return data.map((r: RepairStatusStats) => {
    const slice = (r.count / total) * 360;
    const path = describeArc(60, 60, 50, angle, angle + slice);
    angle += slice;
    return {
      path,
      color: repairColors[r.status] ?? "#94a3b8",
      status: r.status,
      count: r.count,
    };
  });
});

const quickLinks = computed(() => [
  { label: t("admin-overview.goto-users"), icon: Users, to: "/admin/user" },
  {
    label: t("admin-overview.goto-buildings"),
    icon: Building2,
    to: "/admin/building",
  },
  { label: t("admin-overview.goto-owners"), icon: Home, to: "/admin/owner" },
  { label: t("admin-overview.goto-fees"), icon: CreditCard, to: "/admin/fee" },
  {
    label: t("admin-overview.goto-repairs"),
    icon: Wrench,
    to: "/admin/repair",
  },
  {
    label: t("admin-overview.goto-announcements"),
    icon: Bell,
    to: "/admin/announcement",
  },
]);
</script>

<template>
  <div class="flex flex-col gap-6 p-6 max-w-7xl mx-auto w-full">
    <!-- Header -->
    <div
      class="rounded-xl border border-slate-200/60 bg-gradient-to-br from-slate-50/60 via-background to-background p-6 dark:border-slate-500/20 dark:from-slate-500/10"
    >
      <div class="flex items-center gap-3">
        <div
          class="flex size-10 items-center justify-center rounded-xl bg-slate-100 dark:bg-slate-500/20"
        >
          <Home class="size-5 text-slate-600 dark:text-slate-400" />
        </div>
        <div>
          <h1 class="text-2xl font-bold tracking-tight">
            {{ $t("admin-overview.title") }}
          </h1>
          <p class="text-muted-foreground text-sm mt-0.5">
            {{ $t("admin-overview.description") }}
          </p>
        </div>
      </div>
    </div>

    <!-- KPI Cards -->
    <div class="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-6 gap-4">
      <Card v-if="overview.isPending.value" v-for="i in 6" :key="i">
        <CardContent class="pt-4">
          <Skeleton class="h-4 w-20 mb-2" />
          <Skeleton class="h-8 w-16" />
        </CardContent>
      </Card>
      <template v-else>
        <div class="rounded-lg border bg-card p-5 border-l-4 border-l-blue-500">
          <div
            class="flex size-8 items-center justify-center rounded-lg bg-blue-50 dark:bg-blue-500/20 mb-3"
          >
            <Home class="size-4 text-blue-600 dark:text-blue-400" />
          </div>
          <p class="text-2xl font-bold">{{ overview.data.value?.totalOwners ?? 0 }}</p>
          <p class="text-xs text-muted-foreground mt-0.5">
            {{ $t("admin-overview.total-owners") }}
          </p>
        </div>
        <div class="rounded-lg border bg-card p-5 border-l-4 border-l-emerald-500">
          <div
            class="flex size-8 items-center justify-center rounded-lg bg-emerald-50 dark:bg-emerald-500/20 mb-3"
          >
            <Building2 class="size-4 text-emerald-600 dark:text-emerald-400" />
          </div>
          <p class="text-2xl font-bold">{{ overview.data.value?.totalBuildings ?? 0 }}</p>
          <p class="text-xs text-muted-foreground mt-0.5">
            {{ $t("admin-overview.total-buildings") }}
          </p>
        </div>
        <div class="rounded-lg border bg-card p-5 border-l-4 border-l-green-500">
          <div
            class="flex size-8 items-center justify-center rounded-lg bg-green-50 dark:bg-green-500/20 mb-3"
          >
            <CreditCard class="size-4 text-green-600 dark:text-green-400" />
          </div>
          <p class="text-xl font-bold">{{ fmtMoney(overview.data.value?.monthlyFeeTotal ?? 0) }}</p>
          <p class="text-xs text-muted-foreground mt-0.5">{{ $t("admin-overview.monthly-fee") }}</p>
        </div>
        <div class="rounded-lg border bg-card p-5 border-l-4 border-l-amber-500">
          <div
            class="flex size-8 items-center justify-center rounded-lg bg-amber-50 dark:bg-amber-500/20 mb-3"
          >
            <Wrench class="size-4 text-amber-600 dark:text-amber-400" />
          </div>
          <p class="text-2xl font-bold">{{ overview.data.value?.pendingRepairs ?? 0 }}</p>
          <p class="text-xs text-muted-foreground mt-0.5">
            {{ $t("admin-overview.pending-repairs") }}
          </p>
        </div>
        <div class="rounded-lg border bg-card p-5 border-l-4 border-l-violet-500">
          <div
            class="flex size-8 items-center justify-center rounded-lg bg-violet-50 dark:bg-violet-500/20 mb-3"
          >
            <Wrench class="size-4 text-violet-600 dark:text-violet-400" />
          </div>
          <p class="text-2xl font-bold">{{ overview.data.value?.pendingWorkOrders ?? 0 }}</p>
          <p class="text-xs text-muted-foreground mt-0.5">
            {{ $t("admin-overview.pending-workorders") }}
          </p>
        </div>
        <div class="rounded-lg border bg-card p-5 border-l-4 border-l-orange-500">
          <div
            class="flex size-8 items-center justify-center rounded-lg bg-orange-50 dark:bg-orange-500/20 mb-3"
          >
            <Bell class="size-4 text-orange-600 dark:text-orange-400" />
          </div>
          <p class="text-2xl font-bold">{{ overview.data.value?.monthlyNewAnnouncements ?? 0 }}</p>
          <p class="text-xs text-muted-foreground mt-0.5">
            {{ $t("admin-overview.monthly-announcements") }}
          </p>
        </div>
      </template>
    </div>

    <!-- Charts Row -->
    <div class="grid grid-cols-1 lg:grid-cols-3 gap-4">
      <!-- Fee Trend Bar Chart -->
      <Card class="lg:col-span-2">
        <CardHeader class="pb-2">
          <CardTitle class="text-base">{{ $t("admin-overview.fee-trend") }}</CardTitle>
        </CardHeader>
        <CardContent>
          <div v-if="monthlyFees.isPending.value" class="flex items-end gap-4 h-36">
            <Skeleton v-for="i in 6" :key="i" class="flex-1 h-24" />
          </div>
          <div v-else class="flex flex-col gap-2">
            <div class="flex items-end gap-3 h-32">
              <div
                v-for="item in monthlyFees.data.value"
                :key="item.month"
                class="flex-1 flex flex-col items-center gap-0.5"
              >
                <div class="flex items-end gap-0.5 w-full">
                  <div
                    class="flex-1 bg-green-500 rounded-t-sm transition-all"
                    :style="{ height: barHeight(item.paid) }"
                    :title="`${$t('admin-overview.chart-paid')}: ${fmtMoney(item.paid)}`"
                  />
                  <div
                    class="flex-1 bg-yellow-500 rounded-t-sm transition-all"
                    :style="{ height: barHeight(item.unpaid) }"
                    :title="`${$t('admin-overview.chart-unpaid')}: ${fmtMoney(item.unpaid)}`"
                  />
                  <div
                    class="flex-1 bg-red-500 rounded-t-sm transition-all"
                    :style="{ height: barHeight(item.overdue) }"
                    :title="`${$t('admin-overview.chart-overdue')}: ${fmtMoney(item.overdue)}`"
                  />
                </div>
                <span class="text-xs text-muted-foreground">{{ monthLabel(item.month) }}</span>
              </div>
            </div>
            <!-- Legend -->
            <div class="flex items-center gap-4 text-xs text-muted-foreground">
              <span class="flex items-center gap-1">
                <span class="inline-block size-2 rounded-sm bg-green-500" />
                {{ $t("admin-overview.chart-paid") }}
              </span>
              <span class="flex items-center gap-1">
                <span class="inline-block size-2 rounded-sm bg-yellow-500" />
                {{ $t("admin-overview.chart-unpaid") }}
              </span>
              <span class="flex items-center gap-1">
                <span class="inline-block size-2 rounded-sm bg-red-500" />
                {{ $t("admin-overview.chart-overdue") }}
              </span>
            </div>
          </div>
        </CardContent>
      </Card>

      <Card>
        <CardHeader class="pb-2">
          <CardTitle class="text-base">{{ $t("admin-overview.repair-status") }}</CardTitle>
        </CardHeader>
        <CardContent>
          <div v-if="repairStats.isPending.value">
            <Skeleton class="size-28 rounded-full mx-auto" />
          </div>
          <div
            v-else-if="totalRepairs === 0"
            class="text-center text-sm text-muted-foreground py-8"
          >
            {{ $t("admin-overview.no-repair-data") }}
          </div>
          <div v-else class="flex flex-col items-center gap-3">
            <svg viewBox="0 0 120 120" class="size-28">
              <path
                v-for="slice in piePaths"
                :key="slice.status"
                :d="slice.path"
                :fill="slice.color"
                opacity="0.9"
              />
            </svg>
            <div class="flex flex-col gap-1 w-full text-xs">
              <div
                v-for="slice in piePaths"
                :key="slice.status"
                class="flex items-center justify-between"
              >
                <span class="flex items-center gap-1.5">
                  <span
                    class="inline-block size-2 rounded-sm"
                    :style="{ background: slice.color }"
                  />
                  {{ repairStatusLabel[slice.status] ?? slice.status }}
                </span>
                <span class="font-medium">{{ slice.count }}</span>
              </div>
            </div>
          </div>
        </CardContent>
      </Card>
    </div>

    <Card>
      <CardHeader class="pb-2">
        <CardTitle class="text-base">
          {{ $t("admin-overview.quick-links") }}
        </CardTitle>
      </CardHeader>

      <CardContent>
        <div class="grid grid-cols-3 sm:grid-cols-6 gap-3">
          <button
            v-for="link in quickLinks"
            :key="link.to"
            class="flex flex-col items-center gap-2.5 rounded-xl border bg-card p-4 text-sm font-medium transition-all hover:shadow-md hover:-translate-y-0.5 cursor-pointer group"
            @click="router.push(link.to)"
          >
            <div
              class="flex size-10 items-center justify-center rounded-xl bg-primary/8 text-primary transition-all group-hover:bg-primary group-hover:text-primary-foreground"
            >
              <component :is="link.icon" class="size-5" />
            </div>
            <span class="text-xs text-center">{{ link.label }}</span>
          </button>
        </div>
      </CardContent>
    </Card>
  </div>
</template>

<script setup lang="ts">
import type { BuildingResponse, FeeResponse, OwnerResponse, RepairResponse } from "@/client";
import { Button } from "@/components/ui/button";
import { Separator } from "@/components/ui/separator";
import { cn } from "@/lib/utils";
import { Building2, CreditCard, Home, Pencil, Wrench, X } from "lucide-vue-next";
import { computed } from "vue";
import { useI18n } from "vue-i18n";

const props = defineProps<{ type: string; data: unknown }>();
const emit = defineEmits<{ close: []; edit: [] }>();

const { t, locale } = useI18n();

function fmtDate(iso: string) {
  const loc = locale.value === "zh-cn" ? "zh-CN" : "en-US";
  return new Date(iso).toLocaleDateString(loc);
}

type Row = { label: string; value: string };

const rows = computed<Row[]>(() => {
  if (props.type === "building") {
    const d = props.data as BuildingResponse;

    return [
      { label: t("admin.flow.field-id"), value: String(d.id) },
      { label: t("admin.flow.field-community-name"), value: d.communityName },
      { label: t("admin.flow.field-building-no"), value: d.buildingNo },
      {
        label: t("admin.flow.field-total-floors"),
        value: t("admin.flow.node-floors", { count: d.totalFloors }),
      },
      {
        label: t("admin.flow.field-total-houses"),
        value: t("admin.flow.node-units", { count: d.totalHouses }),
      },
      ...(d.description
        ? [{ label: t("admin.flow.field-description"), value: d.description }]
        : []),
      { label: t("admin.flow.field-created-at"), value: fmtDate(d.createdAt) },
    ];
  }
  if (props.type === "owner") {
    const d = props.data as OwnerResponse;

    return [
      { label: t("admin.flow.field-id"), value: String(d.id) },
      { label: t("admin.flow.field-name"), value: d.name },
      ...(d.phone ? [{ label: t("admin.flow.field-phone"), value: d.phone }] : []),
      ...(d.email ? [{ label: t("admin.flow.field-email"), value: d.email }] : []),
      ...(d.communityName
        ? [{ label: t("admin.flow.field-community"), value: d.communityName }]
        : []),
      ...(d.buildingNo ? [{ label: t("admin.flow.field-building"), value: d.buildingNo }] : []),
      ...(d.houseNo ? [{ label: t("admin.flow.field-house-no"), value: d.houseNo }] : []),
      ...(d.idCard ? [{ label: t("admin.flow.field-id-card"), value: d.idCard }] : []),
      { label: t("admin.flow.field-created-at"), value: fmtDate(d.createdAt) },
    ];
  }
  if (props.type === "fee") {
    const d = props.data as FeeResponse;

    return [
      { label: t("admin.flow.field-id"), value: String(d.id) },
      ...(d.ownerName ? [{ label: t("admin.flow.field-owner"), value: d.ownerName }] : []),
      { label: t("admin.flow.field-fee-type"), value: d.feeType },
      { label: t("admin.flow.field-amount"), value: `¥${d.amount}` },
      {
        label: t("admin.flow.field-status"),
        value: t(`admin.fee.status.${d.status}`, d.status),
      },
      ...(d.dueDate ? [{ label: t("admin.flow.field-due-date"), value: fmtDate(d.dueDate) }] : []),
      ...(d.paidAt ? [{ label: t("admin.flow.field-paid-at"), value: fmtDate(d.paidAt) }] : []),
      ...(d.description
        ? [{ label: t("admin.flow.field-description"), value: d.description }]
        : []),
      { label: t("admin.flow.field-created-at"), value: fmtDate(d.createdAt) },
    ];
  }
  if (props.type === "repair") {
    const d = props.data as RepairResponse;

    return [
      { label: t("admin.flow.field-id"), value: String(d.id) },
      { label: t("admin.flow.field-title"), value: d.title },
      ...(d.ownerName ? [{ label: t("admin.flow.field-owner"), value: d.ownerName }] : []),
      {
        label: t("admin.flow.field-priority"),
        value: t(`admin.repair.priority.${d.priority}`, d.priority),
      },
      {
        label: t("admin.flow.field-status"),
        value: t(`admin.repair.status.${d.status}`, d.status),
      },
      ...(d.handlerName ? [{ label: t("admin.flow.field-handler"), value: d.handlerName }] : []),
      ...(d.description
        ? [{ label: t("admin.flow.field-description"), value: d.description }]
        : []),
      ...(d.resolvedAt
        ? [
            {
              label: t("admin.flow.field-resolved-at"),
              value: fmtDate(d.resolvedAt),
            },
          ]
        : []),
      { label: t("admin.flow.field-created-at"), value: fmtDate(d.createdAt) },
    ];
  }

  return [];
});

const panelTitle = computed(() => {
  const map: Record<string, string> = {
    building: t("admin.flow.detail-building"),
    owner: t("admin.flow.detail-owner"),
    fee: t("admin.flow.detail-fee"),
    repair: t("admin.flow.detail-repair"),
  };

  return map[props.type] ?? t("admin.flow.title");
});
</script>

<template>
  <div class="w-72 bg-background border-l shadow-xl z-20 flex flex-col overflow-hidden">
    <div class="flex items-center justify-between px-4 py-3 border-b shrink-0">
      <div class="flex items-center gap-2">
        <div
          :class="
            cn(
              'rounded p-1',
              type === 'building' && 'bg-indigo-100 dark:bg-indigo-900',
              type === 'owner' && 'bg-emerald-100 dark:bg-emerald-900',
              type === 'fee' && 'bg-amber-100 dark:bg-amber-900',
              type === 'repair' && 'bg-red-100 dark:bg-red-900',
            )
          "
        >
          <Building2
            v-if="type === 'building'"
            class="size-4 text-indigo-600 dark:text-indigo-400"
          />

          <Home
            v-else-if="type === 'owner'"
            class="size-4 text-emerald-600 dark:text-emerald-400"
          />

          <CreditCard
            v-else-if="type === 'fee'"
            class="size-4 text-amber-600 dark:text-amber-400"
          />

          <Wrench v-else-if="type === 'repair'" class="size-4 text-red-600 dark:text-red-400" />
        </div>

        <span class="font-semibold text-sm">{{ panelTitle }}</span>
      </div>

      <Button size="icon" variant="ghost" class="size-7" @click="emit('close')">
        <X class="size-4" />
      </Button>
    </div>

    <div class="px-4 pt-3 pb-2 shrink-0 border-t">
      <Button class="w-full gap-2" @click="emit('edit')">
        <Pencil class="size-4" />
        {{ $t("admin.flow.detail-edit") }}
      </Button>
    </div>

    <div class="flex-1 overflow-y-auto p-4">
      <div class="space-y-0">
        <template v-for="(row, i) in rows" :key="row.label">
          <div class="flex justify-between gap-2 py-2 text-sm">
            <span class="text-muted-foreground shrink-0">{{ row.label }}</span>

            <span class="text-right font-medium break-all">
              {{ row.value }}
            </span>
          </div>
          <Separator v-if="i < rows.length - 1" />
        </template>
      </div>
    </div>
  </div>
</template>
n

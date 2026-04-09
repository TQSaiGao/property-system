<script setup lang="ts">
import type { BuildingResponse } from "@/client";
import { cn } from "@/lib/utils";
import { Handle, Position } from "@vue-flow/core";
import { Building2 } from "lucide-vue-next";

defineProps<{
  data: BuildingResponse;
  selected?: boolean;
}>();
</script>

<template>
  <div
    :class="
      cn(
        'rounded-lg border-2 px-3 py-2.5 w-60 transition-shadow cursor-pointer',
        'bg-indigo-50 dark:bg-indigo-950',
        selected
          ? 'border-indigo-600 shadow-lg shadow-indigo-200 dark:shadow-indigo-900'
          : 'border-indigo-300 dark:border-indigo-700',
      )
    "
  >
    <Handle type="source" :position="Position.Right" :style="{ background: '#6366f1' }" />

    <div class="flex items-center gap-2.5">
      <div class="shrink-0 rounded bg-indigo-100 dark:bg-indigo-900 p-1.5">
        <Building2 class="size-4 text-indigo-600 dark:text-indigo-400" />
      </div>

      <div class="min-w-0">
        <p
          class="font-semibold text-sm text-indigo-900 dark:text-indigo-100 truncate leading-tight"
        >
          {{ data.communityName }}
        </p>

        <p class="text-xs text-indigo-600 dark:text-indigo-400 mt-0.5">
          {{ data.buildingNo }} · {{ $t("admin.flow.node-floors", { count: data.totalFloors }) }} ·
          {{ $t("admin.flow.node-units", { count: data.totalHouses }) }}
        </p>
      </div>
    </div>
  </div>
</template>

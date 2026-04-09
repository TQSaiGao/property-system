<script setup lang="ts">
import type { OwnerResponse } from "@/client";
import { Handle, Position } from "@vue-flow/core";
import { Home } from "lucide-vue-next";

defineProps<{
  data: OwnerResponse;
  selected?: boolean;
}>();
</script>

<template>
  <div
    :class="[
      'rounded-lg border-2 px-3 py-2.5 w-54 transition-shadow cursor-pointer',
      'bg-emerald-50 dark:bg-emerald-950',
      selected
        ? 'border-emerald-600 shadow-lg shadow-emerald-200 dark:shadow-emerald-900'
        : 'border-emerald-300 dark:border-emerald-700',
    ]"
  >
    <Handle type="target" :position="Position.Left" :style="{ background: '#6366f1' }" />

    <Handle type="source" :position="Position.Right" :style="{ background: '#10b981' }" />

    <div class="flex items-center gap-2.5">
      <div class="shrink-0 rounded bg-emerald-100 dark:bg-emerald-900 p-1.5">
        <Home class="size-4 text-emerald-600 dark:text-emerald-400" />
      </div>

      <div class="min-w-0">
        <p
          class="font-semibold text-sm text-emerald-900 dark:text-emerald-100 truncate leading-tight"
        >
          {{ data.name }}
        </p>

        <p class="text-xs text-emerald-600 dark:text-emerald-400 mt-0.5 truncate">
          <template v-if="data.houseNo">{{ data.houseNo }}</template>
          <template v-else-if="data.phone">{{ data.phone }}</template>
          <template v-else>{{ $t("admin.flow.node-no-unit") }}</template>
        </p>
      </div>
    </div>
  </div>
</template>

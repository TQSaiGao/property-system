<script setup lang="ts">
import type { RepairResponse } from "@/client";
import { Handle, Position } from "@vue-flow/core";
import { Wrench } from "lucide-vue-next";

defineProps<{
  data: RepairResponse;
  selected?: boolean;
}>();
</script>

<template>
  <div
    :class="[
      'rounded-lg border-2 px-3 py-2.5 w-50 transition-shadow cursor-pointer',
      'bg-red-50 dark:bg-red-950',
      selected
        ? 'border-red-600 shadow-lg shadow-red-200 dark:shadow-red-900'
        : 'border-red-300 dark:border-red-700',
    ]"
  >
    <Handle type="target" :position="Position.Left" :style="{ background: '#ef4444' }" />

    <div class="flex items-center gap-2">
      <div class="shrink-0 rounded bg-red-100 dark:bg-red-900 p-1.5">
        <Wrench class="size-3.5 text-red-600 dark:text-red-400" />
      </div>

      <div class="min-w-0 flex-1">
        <p class="font-medium text-xs text-red-900 dark:text-red-100 truncate leading-tight">
          {{ data.title }}
        </p>

        <div class="flex items-center justify-between mt-0.5 gap-1">
          <span
            :class="[
              'text-[10px] px-1 py-0.5 rounded font-medium',
              data.priority === 'urgent'
                ? 'bg-red-200 text-red-800 dark:bg-red-800 dark:text-red-200'
                : data.priority === 'high'
                  ? 'bg-orange-100 text-orange-700 dark:bg-orange-900 dark:text-orange-300'
                  : 'bg-red-100 text-red-700 dark:bg-red-900 dark:text-red-300',
            ]"
          >
            {{ $t(`admin.repair.priority.${data.priority}`, data.priority) }}
          </span>

          <span class="text-[10px] text-red-600 dark:text-red-400 truncate">
            {{ $t(`admin.repair.status.${data.status}`, data.status) }}
          </span>
        </div>
      </div>
    </div>
  </div>
</template>

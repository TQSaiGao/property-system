<script setup lang="ts">
import type { FeeResponse } from "@/client";
import { cn } from "@/lib/utils";
import { Handle, Position } from "@vue-flow/core";
import { CreditCard } from "lucide-vue-next";

defineProps<{
  data: FeeResponse;
  selected?: boolean;
}>();
</script>

<template>
  <div
    :class="[
      'rounded-lg border-2 px-3 py-2.5 w-50 transition-shadow cursor-pointer',
      'bg-amber-50 dark:bg-amber-950',
      selected
        ? 'border-amber-600 shadow-lg shadow-amber-200 dark:shadow-amber-900'
        : 'border-amber-300 dark:border-amber-700',
    ]"
  >
    <Handle type="target" :position="Position.Left" :style="{ background: '#f59e0b' }" />

    <div class="flex items-center gap-2">
      <div class="shrink-0 rounded bg-amber-100 dark:bg-amber-900 p-1.5">
        <CreditCard class="size-3.5 text-amber-600 dark:text-amber-400" />
      </div>

      <div class="min-w-0 flex-1">
        <p class="font-medium text-xs text-amber-900 dark:text-amber-100 truncate leading-tight">
          {{ data.feeType }}
        </p>

        <div class="flex items-center justify-between mt-0.5 gap-1">
          <span class="text-xs font-semibold text-amber-700 dark:text-amber-300">
            ¥{{ data.amount }}
          </span>

          <span
            :class="
              cn(
                'text-[10px] px-1 py-0.5 rounded font-medium',
                data.status === 'paid'
                  ? 'bg-green-100 text-green-700 dark:bg-green-900 dark:text-green-300'
                  : data.status === 'overdue'
                    ? 'bg-red-100 text-red-700 dark:bg-red-900 dark:text-red-300'
                    : 'bg-amber-100 text-amber-700 dark:bg-amber-900 dark:text-amber-300',
              )
            "
          >
            {{ $t(`admin.fee.status.${data.status}`, data.status) }}
          </span>
        </div>
      </div>
    </div>
  </div>
</template>

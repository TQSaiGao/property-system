<script setup lang="ts">
import { Button } from "@/components/ui/button";
import { useOtpRecords } from "@/hooks/use-otp-records";
import { MessageSquare, RefreshCw } from "lucide-vue-next";
import { computed, ref } from "vue";

import OtpTable from "./_modules/otp-table.vue";

const limit = ref(50);
const { records } = useOtpRecords(limit);

const activeCount = computed(
  () =>
    records.data.value?.filter((r) => !r.used && !r.verified && new Date(r.expiresAt) > new Date())
      .length ?? 0,
);
</script>

<template>
  <div class="flex flex-col gap-6 p-6 max-w-7xl mx-auto w-full">
    <div
      class="rounded-xl border border-blue-200/60 bg-gradient-to-br from-blue-50/60 via-background to-background p-6 dark:border-blue-500/20 dark:from-blue-500/10"
    >
      <div class="flex items-center justify-between gap-4 flex-wrap">
        <div class="flex items-center gap-3">
          <div
            class="flex size-10 items-center justify-center rounded-xl bg-blue-50 dark:bg-blue-500/20"
          >
            <MessageSquare class="size-5 text-blue-600 dark:text-blue-400" />
          </div>
          <div>
            <h1 class="text-2xl font-bold tracking-tight">短信验证码记录</h1>
            <p class="text-muted-foreground text-sm mt-0.5">
              查看最近的 OTP 记录，在未配置短信服务商时可从此处获取验证码
            </p>
          </div>
        </div>
        <Button
          variant="outline"
          size="icon"
          :disabled="records.isFetching.value"
          @click="records.refetch()"
        >
          <RefreshCw :class="['size-4', records.isFetching.value && 'animate-spin']" />
        </Button>
      </div>
    </div>

    <div class="grid grid-cols-2 gap-4">
      <div class="rounded-lg border bg-card p-5 border-l-4 border-l-blue-500">
        <div
          class="flex size-8 items-center justify-center rounded-lg bg-blue-50 dark:bg-blue-500/20 mb-3"
        >
          <MessageSquare class="size-4 text-blue-600 dark:text-blue-400" />
        </div>
        <p class="text-2xl font-bold">{{ records.data.value?.length ?? 0 }}</p>
        <p class="text-xs text-muted-foreground mt-0.5">最近 {{ limit }} 条记录</p>
      </div>
      <div class="rounded-lg border bg-card p-5 border-l-4 border-l-green-500">
        <div
          class="flex size-8 items-center justify-center rounded-lg bg-green-50 dark:bg-green-500/20 mb-3"
        >
          <MessageSquare class="size-4 text-green-600 dark:text-green-400" />
        </div>
        <p class="text-2xl font-bold">{{ activeCount }}</p>
        <p class="text-xs text-muted-foreground mt-0.5">待验证（未过期）</p>
      </div>
    </div>

    <div class="flex flex-col gap-0 rounded-lg border overflow-hidden">
      <OtpTable :records="records.data.value ?? []" :loading="records.isPending.value" />
    </div>
  </div>
</template>

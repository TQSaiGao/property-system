<script setup lang="ts">
import { Badge } from "@/components/ui/badge";
import { Skeleton } from "@/components/ui/skeleton";
import type { OtpRecordResponse } from "@/client";

defineProps<{
  records: OtpRecordResponse[];
  loading: boolean;
}>();

function formatDateTime(dt: string) {
  return new Date(dt).toLocaleString();
}

function isExpired(expiresAt: string) {
  return new Date(expiresAt) < new Date();
}

function statusVariant(
  record: OtpRecordResponse,
): "default" | "secondary" | "destructive" | "outline" {
  if (record.used) return "outline";
  if (record.verified) return "secondary";
  if (isExpired(record.expiresAt)) return "destructive";
  return "default";
}

function statusLabel(record: OtpRecordResponse) {
  if (record.used) return "已使用";
  if (record.verified) return "已验证";
  if (isExpired(record.expiresAt)) return "已过期";
  return "待验证";
}

function purposeLabel(purpose: string) {
  if (purpose === "REGISTER") return "注册";
  if (purpose === "RESET_PASSWORD") return "重置密码";
  return purpose;
}
</script>

<template>
  <div class="overflow-hidden">
    <div class="overflow-x-auto">
      <table class="w-full text-sm">
        <thead class="bg-muted/50 border-b">
          <tr>
            <th
              class="px-4 py-3 text-left text-xs font-semibold text-muted-foreground uppercase tracking-wide w-16"
            >
              ID
            </th>
            <th
              class="px-4 py-3 text-left text-xs font-semibold text-muted-foreground uppercase tracking-wide"
            >
              手机号
            </th>
            <th
              class="px-4 py-3 text-left text-xs font-semibold text-muted-foreground uppercase tracking-wide w-28"
            >
              验证码
            </th>
            <th
              class="px-4 py-3 text-left text-xs font-semibold text-muted-foreground uppercase tracking-wide w-28"
            >
              用途
            </th>
            <th
              class="px-4 py-3 text-left text-xs font-semibold text-muted-foreground uppercase tracking-wide w-24"
            >
              状态
            </th>
            <th
              class="px-4 py-3 text-left text-xs font-semibold text-muted-foreground uppercase tracking-wide w-44"
            >
              过期时间
            </th>
            <th
              class="px-4 py-3 text-left text-xs font-semibold text-muted-foreground uppercase tracking-wide w-44"
            >
              创建时间
            </th>
          </tr>
        </thead>
        <tbody class="divide-y">
          <template v-if="loading">
            <tr v-for="i in 8" :key="i">
              <td v-for="j in 7" :key="j" class="px-4 py-3">
                <Skeleton class="h-4 w-full" />
              </td>
            </tr>
          </template>

          <tr v-else-if="records.length === 0">
            <td colspan="7" class="px-4 py-12 text-center text-muted-foreground">暂无记录</td>
          </tr>

          <tr
            v-else
            v-for="record in records"
            :key="record.id"
            class="hover:bg-muted/30 transition-colors"
          >
            <td class="px-4 py-3">
              <span
                class="text-muted-foreground font-mono text-xs bg-muted/60 px-1.5 py-0.5 rounded"
              >
                {{ record.id }}
              </span>
            </td>
            <td class="px-4 py-3 font-mono">{{ record.phone }}</td>
            <td class="px-4 py-3">
              <span class="font-mono text-base font-bold tracking-widest">
                {{ record.otpCode }}
              </span>
            </td>
            <td class="px-4 py-3 text-muted-foreground">
              {{ purposeLabel(record.purpose) }}
            </td>
            <td class="px-4 py-3">
              <Badge :variant="statusVariant(record)" class="text-xs">
                {{ statusLabel(record) }}
              </Badge>
            </td>
            <td
              class="px-4 py-3 text-xs"
              :class="isExpired(record.expiresAt) ? 'text-destructive' : 'text-muted-foreground'"
            >
              {{ formatDateTime(record.expiresAt) }}
            </td>
            <td class="px-4 py-3 text-muted-foreground text-xs">
              {{ record.createdAt ? formatDateTime(record.createdAt) : "—" }}
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

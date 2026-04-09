<script setup lang="ts">
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Skeleton } from "@/components/ui/skeleton";
import { Pencil, Trash2 } from "lucide-vue-next";

interface FeeResponse {
  id: number;
  ownerId?: number;
  ownerName?: string;
  feeType: string;
  amount: number;
  status: string;
  dueDate?: string;
  paidAt?: string;
  description?: string;
  createdAt: string;
  updatedAt: string;
}

defineProps<{
  fees: FeeResponse[];
  loading: boolean;
}>();

const emit = defineEmits<{
  edit: [fee: FeeResponse];
  delete: [fee: FeeResponse];
}>();

function formatDate(date: string) {
  return new Date(date).toLocaleDateString();
}

function statusVariant(status: string): "default" | "secondary" | "destructive" | "outline" {
  if (status === "PAID") return "default";
  if (status === "OVERDUE") return "destructive";
  if (status === "CANCELLED") return "secondary";
  return "outline";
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
              {{ $t("admin.fee.columns.id") }}
            </th>
            <th
              class="px-4 py-3 text-left text-xs font-semibold text-muted-foreground uppercase tracking-wide"
            >
              {{ $t("admin.fee.columns.owner") }}
            </th>
            <th
              class="px-4 py-3 text-left text-xs font-semibold text-muted-foreground uppercase tracking-wide"
            >
              {{ $t("admin.fee.columns.fee-type") }}
            </th>
            <th
              class="px-4 py-3 text-left text-xs font-semibold text-muted-foreground uppercase tracking-wide w-28"
            >
              {{ $t("admin.fee.columns.amount") }}
            </th>
            <th
              class="px-4 py-3 text-left text-xs font-semibold text-muted-foreground uppercase tracking-wide w-24"
            >
              {{ $t("admin.fee.columns.status") }}
            </th>
            <th
              class="px-4 py-3 text-left text-xs font-semibold text-muted-foreground uppercase tracking-wide w-28"
            >
              {{ $t("admin.fee.columns.due-date") }}
            </th>
            <th
              class="px-4 py-3 text-right text-xs font-semibold text-muted-foreground uppercase tracking-wide w-24"
            >
              {{ $t("admin.fee.columns.actions") }}
            </th>
          </tr>
        </thead>
        <tbody class="divide-y">
          <template v-if="loading">
            <tr v-for="i in 6" :key="i">
              <td v-for="j in 7" :key="j" class="px-4 py-3">
                <Skeleton class="h-4 w-full" />
              </td>
            </tr>
          </template>

          <tr v-else-if="fees.length === 0">
            <td colspan="7" class="px-4 py-12 text-center text-muted-foreground">
              {{ $t("admin.fee.no-data") }}
            </td>
          </tr>

          <tr
            v-else
            v-for="fee in fees"
            :key="fee.id"
            class="transition-colors"
            :class="
              fee.status === 'OVERDUE'
                ? 'bg-red-50/30 hover:bg-red-50/60 dark:bg-red-500/5 dark:hover:bg-red-500/10'
                : 'hover:bg-muted/30'
            "
          >
            <td class="px-4 py-3">
              <span
                class="text-muted-foreground font-mono text-xs bg-muted/60 px-1.5 py-0.5 rounded"
                >{{ fee.id }}</span
              >
            </td>
            <td class="px-4 py-3 font-medium">{{ fee.ownerName || "—" }}</td>
            <td class="px-4 py-3">{{ fee.feeType }}</td>
            <td class="px-4 py-3 font-medium">¥{{ fee.amount.toFixed(2) }}</td>
            <td class="px-4 py-3">
              <Badge :variant="statusVariant(fee.status)" class="text-xs">
                {{ $t(`admin.fee.status.${fee.status.toLowerCase()}`) }}
              </Badge>
            </td>
            <td class="px-4 py-3 text-muted-foreground text-xs">
              {{ fee.dueDate ? formatDate(fee.dueDate) : "—" }}
            </td>
            <td class="px-4 py-3">
              <div class="flex items-center justify-end gap-1">
                <Button
                  variant="ghost"
                  size="icon"
                  class="size-8 hover:bg-primary/10 hover:text-primary"
                  @click="emit('edit', fee)"
                >
                  <Pencil class="size-3.5" />
                </Button>
                <Button
                  variant="ghost"
                  size="icon"
                  class="size-8 text-destructive hover:text-destructive hover:bg-destructive/10"
                  @click="emit('delete', fee)"
                >
                  <Trash2 class="size-3.5" />
                </Button>
              </div>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

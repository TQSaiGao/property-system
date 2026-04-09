<script setup lang="ts">
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Skeleton } from "@/components/ui/skeleton";
import { Pencil, Trash2 } from "lucide-vue-next";

interface RepairResponse {
  id: number;
  userId?: number;
  ownerName?: string;
  title: string;
  description?: string;
  status: string;
  priority: string;
  handlerId?: number;
  handlerName?: string;
  resolvedAt?: string;
  rating?: number;
  ratingComment?: string;
  ratedAt?: string;
  createdAt: string;
  updatedAt: string;
  imageId?: number;
  imageUrl?: string;
}

defineProps<{
  repairs: RepairResponse[];
  loading: boolean;
}>();

const emit = defineEmits<{
  edit: [repair: RepairResponse];
  delete: [repair: RepairResponse];
}>();

function formatDate(date: string) {
  return new Date(date).toLocaleDateString();
}

function statusVariant(status: string): "default" | "secondary" | "destructive" | "outline" {
  if (status === "RESOLVED") return "default";
  if (status === "IN_PROGRESS") return "secondary";
  if (status === "CLOSED") return "outline";
  return "outline";
}

function priorityVariant(priority: string): "default" | "secondary" | "destructive" | "outline" {
  if (priority === "URGENT") return "destructive";
  if (priority === "HIGH") return "secondary";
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
              {{ $t("admin.repair.columns.id") }}
            </th>
            <th
              class="px-4 py-3 text-left text-xs font-semibold text-muted-foreground uppercase tracking-wide"
            >
              {{ $t("admin.repair.columns.title") }}
            </th>
            <th
              class="px-4 py-3 text-left text-xs font-semibold text-muted-foreground uppercase tracking-wide"
            >
              {{ $t("admin.repair.columns.owner") }}
            </th>
            <th
              class="px-4 py-3 text-left text-xs font-semibold text-muted-foreground uppercase tracking-wide w-24"
            >
              {{ $t("admin.repair.columns.priority") }}
            </th>
            <th
              class="px-4 py-3 text-left text-xs font-semibold text-muted-foreground uppercase tracking-wide w-28"
            >
              {{ $t("admin.repair.columns.status") }}
            </th>
            <th
              class="px-4 py-3 text-left text-xs font-semibold text-muted-foreground uppercase tracking-wide"
            >
              {{ $t("admin.repair.columns.handler") }}
            </th>
            <th
              class="px-4 py-3 text-left text-xs font-semibold text-muted-foreground uppercase tracking-wide w-16"
            >
              {{ $t("admin.repair.columns.image") }}
            </th>
            <th
              class="px-4 py-3 text-left text-xs font-semibold text-muted-foreground uppercase tracking-wide w-28"
            >
              {{ $t("admin.repair.columns.rating") }}
            </th>
            <th
              class="px-4 py-3 text-left text-xs font-semibold text-muted-foreground uppercase tracking-wide w-32"
            >
              {{ $t("admin.repair.columns.created-at") }}
            </th>
            <th
              class="px-4 py-3 text-right text-xs font-semibold text-muted-foreground uppercase tracking-wide w-24"
            >
              {{ $t("admin.repair.columns.actions") }}
            </th>
          </tr>
        </thead>
        <tbody class="divide-y">
          <template v-if="loading">
            <tr v-for="i in 6" :key="i">
              <td v-for="j in 10" :key="j" class="px-4 py-3">
                <Skeleton class="h-4 w-full" />
              </td>
            </tr>
          </template>

          <tr v-else-if="repairs.length === 0">
            <td colspan="10" class="px-4 py-12 text-center text-muted-foreground">
              {{ $t("admin.repair.no-data") }}
            </td>
          </tr>

          <tr
            v-else
            v-for="repair in repairs"
            :key="repair.id"
            class="transition-colors"
            :class="
              repair.status === 'PENDING'
                ? 'hover:bg-amber-50/40 dark:hover:bg-amber-500/5'
                : 'hover:bg-muted/30'
            "
          >
            <td class="px-4 py-3">
              <span
                class="text-muted-foreground font-mono text-xs bg-muted/60 px-1.5 py-0.5 rounded"
                >{{ repair.id }}</span
              >
            </td>
            <td class="px-4 py-3 font-medium max-w-xs truncate">{{ repair.title }}</td>
            <td class="px-4 py-3 text-muted-foreground">{{ repair.ownerName || "—" }}</td>
            <td class="px-4 py-3">
              <Badge :variant="priorityVariant(repair.priority)" class="text-xs">
                {{ $t(`admin.repair.priority.${repair.priority.toLowerCase()}`) }}
              </Badge>
            </td>
            <td class="px-4 py-3">
              <Badge :variant="statusVariant(repair.status)" class="text-xs">
                {{ $t(`admin.repair.status.${repair.status.toLowerCase().replace("_", "-")}`) }}
              </Badge>
            </td>
            <td class="px-4 py-3 text-muted-foreground">{{ repair.handlerName || "—" }}</td>
            <td class="px-4 py-3">
              <a v-if="repair.imageUrl" :href="repair.imageUrl" target="_blank" rel="noopener">
                <img
                  :src="repair.imageUrl"
                  alt="repair image"
                  class="size-10 rounded object-cover border hover:opacity-80 transition-opacity"
                />
              </a>
              <span v-else class="text-xs text-muted-foreground">—</span>
            </td>
            <td class="px-4 py-3">
              <span v-if="repair.rating" class="flex items-center gap-1 text-xs">
                <span class="text-yellow-500">{{ "★".repeat(repair.rating) }}</span>
                <span class="text-muted-foreground">{{ repair.rating }}/5</span>
              </span>
              <span v-else class="text-xs text-muted-foreground">—</span>
            </td>
            <td class="px-4 py-3 text-muted-foreground text-xs">
              {{ formatDate(repair.createdAt) }}
            </td>
            <td class="px-4 py-3">
              <div class="flex items-center justify-end gap-1">
                <Button
                  variant="ghost"
                  size="icon"
                  class="size-8 hover:bg-primary/10 hover:text-primary"
                  @click="emit('edit', repair)"
                >
                  <Pencil class="size-3.5" />
                </Button>
                <Button
                  variant="ghost"
                  size="icon"
                  class="size-8 text-destructive hover:text-destructive hover:bg-destructive/10"
                  @click="emit('delete', repair)"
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

<script setup lang="ts">
import { Button } from "@/components/ui/button";
import { Skeleton } from "@/components/ui/skeleton";
import { Link, Link2Off, Pencil, Trash2 } from "lucide-vue-next";

interface OwnerResponse {
  id: number;
  name: string;
  phone?: string;
  email?: string;
  buildingId?: number;
  buildingNo?: string;
  communityName?: string;
  houseId?: number;
  houseNo?: string;
  idCard?: string;
  userId?: number;
  username?: string;
  createdAt: string;
  updatedAt: string;
}

defineProps<{
  owners: OwnerResponse[];
  loading: boolean;
}>();

const emit = defineEmits<{
  edit: [owner: OwnerResponse];
  delete: [owner: OwnerResponse];
  bind: [owner: OwnerResponse];
  unbind: [owner: OwnerResponse];
}>();

function formatDate(date: string) {
  return new Date(date).toLocaleDateString();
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
              {{ $t("admin.owner.columns.id") }}
            </th>
            <th
              class="px-4 py-3 text-left text-xs font-semibold text-muted-foreground uppercase tracking-wide"
            >
              {{ $t("admin.owner.columns.name") }}
            </th>
            <th
              class="px-4 py-3 text-left text-xs font-semibold text-muted-foreground uppercase tracking-wide"
            >
              {{ $t("admin.owner.columns.phone") }}
            </th>
            <th
              class="px-4 py-3 text-left text-xs font-semibold text-muted-foreground uppercase tracking-wide"
            >
              {{ $t("admin.owner.columns.unit") }}
            </th>
            <th
              class="px-4 py-3 text-left text-xs font-semibold text-muted-foreground uppercase tracking-wide"
            >
              {{ $t("admin.owner.columns.email") }}
            </th>
            <th
              class="px-4 py-3 text-left text-xs font-semibold text-muted-foreground uppercase tracking-wide"
            >
              {{ $t("admin.owner.columns.user") }}
            </th>
            <th
              class="px-4 py-3 text-left text-xs font-semibold text-muted-foreground uppercase tracking-wide w-32"
            >
              {{ $t("admin.owner.columns.created-at") }}
            </th>
            <th
              class="px-4 py-3 text-right text-xs font-semibold text-muted-foreground uppercase tracking-wide w-28"
            >
              {{ $t("admin.owner.columns.actions") }}
            </th>
          </tr>
        </thead>
        <tbody class="divide-y">
          <template v-if="loading">
            <tr v-for="i in 6" :key="i">
              <td v-for="j in 8" :key="j" class="px-4 py-3">
                <Skeleton class="h-4 w-full" />
              </td>
            </tr>
          </template>

          <tr v-else-if="owners.length === 0">
            <td colspan="8" class="px-4 py-12 text-center text-muted-foreground">
              {{ $t("admin.owner.no-data") }}
            </td>
          </tr>

          <tr
            v-else
            v-for="owner in owners"
            :key="owner.id"
            class="hover:bg-muted/30 transition-colors"
          >
            <td class="px-4 py-3">
              <span
                class="text-muted-foreground font-mono text-xs bg-muted/60 px-1.5 py-0.5 rounded"
                >{{ owner.id }}</span
              >
            </td>
            <td class="px-4 py-3 font-medium">{{ owner.name }}</td>
            <td class="px-4 py-3 text-muted-foreground">{{ owner.phone || "—" }}</td>
            <td class="px-4 py-3 text-muted-foreground">
              <span v-if="owner.communityName || owner.buildingNo || owner.houseNo">
                {{
                  [owner.communityName, owner.buildingNo, owner.houseNo].filter(Boolean).join(" ")
                }}
              </span>
              <span v-else>—</span>
            </td>
            <td class="px-4 py-3 text-muted-foreground">{{ owner.email || "—" }}</td>
            <td class="px-4 py-3">
              <span
                v-if="owner.username"
                class="text-xs font-medium text-green-600 dark:text-green-400 bg-green-50 dark:bg-green-500/10 px-2 py-0.5 rounded-full"
              >
                {{ owner.username }}
              </span>
              <span v-else class="text-muted-foreground">—</span>
            </td>
            <td class="px-4 py-3 text-muted-foreground text-xs">
              {{ formatDate(owner.createdAt) }}
            </td>
            <td class="px-4 py-3">
              <div class="flex items-center justify-end gap-1">
                <Button
                  v-if="owner.username"
                  variant="ghost"
                  size="icon"
                  class="size-8 text-orange-500 hover:text-orange-500 hover:bg-orange-500/10"
                  :title="$t('admin.owner.bind.unbind-title')"
                  @click="emit('unbind', owner)"
                >
                  <Link2Off class="size-3.5" />
                </Button>
                <Button
                  v-else
                  variant="ghost"
                  size="icon"
                  class="size-8 hover:bg-primary/10 hover:text-primary"
                  :title="$t('admin.owner.bind.title')"
                  @click="emit('bind', owner)"
                >
                  <Link class="size-3.5" />
                </Button>
                <Button
                  variant="ghost"
                  size="icon"
                  class="size-8 hover:bg-primary/10 hover:text-primary"
                  @click="emit('edit', owner)"
                >
                  <Pencil class="size-3.5" />
                </Button>
                <Button
                  variant="ghost"
                  size="icon"
                  class="size-8 text-destructive hover:text-destructive hover:bg-destructive/10"
                  @click="emit('delete', owner)"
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

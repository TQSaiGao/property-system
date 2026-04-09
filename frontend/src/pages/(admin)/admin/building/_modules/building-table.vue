<script setup lang="ts">
import { Button } from "@/components/ui/button";
import { Skeleton } from "@/components/ui/skeleton";
import { Home, Pencil, Trash2 } from "lucide-vue-next";
import { useRouter } from "vue-router";

interface BuildingResponse {
  id: number;
  communityName: string;
  buildingNo: string;
  totalFloors: number;
  totalHouses: number;
  description?: string;
  createdAt: string;
  updatedAt: string;
}

defineProps<{
  buildings: BuildingResponse[];
  loading: boolean;
}>();

const emit = defineEmits<{
  edit: [building: BuildingResponse];
  delete: [building: BuildingResponse];
}>();

const router = useRouter();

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
              {{ $t("admin.building.columns.id") }}
            </th>
            <th
              class="px-4 py-3 text-left text-xs font-semibold text-muted-foreground uppercase tracking-wide"
            >
              {{ $t("admin.building.columns.community-name") }}
            </th>
            <th
              class="px-4 py-3 text-left text-xs font-semibold text-muted-foreground uppercase tracking-wide"
            >
              {{ $t("admin.building.columns.building-no") }}
            </th>
            <th
              class="px-4 py-3 text-left text-xs font-semibold text-muted-foreground uppercase tracking-wide w-20"
            >
              {{ $t("admin.building.columns.total-floors") }}
            </th>
            <th
              class="px-4 py-3 text-left text-xs font-semibold text-muted-foreground uppercase tracking-wide w-24"
            >
              {{ $t("admin.building.columns.total-houses") }}
            </th>
            <th
              class="px-4 py-3 text-left text-xs font-semibold text-muted-foreground uppercase tracking-wide"
            >
              {{ $t("admin.building.columns.description") }}
            </th>
            <th
              class="px-4 py-3 text-left text-xs font-semibold text-muted-foreground uppercase tracking-wide w-32"
            >
              {{ $t("admin.building.columns.created-at") }}
            </th>
            <th
              class="px-4 py-3 text-right text-xs font-semibold text-muted-foreground uppercase tracking-wide w-24"
            >
              {{ $t("admin.building.columns.actions") }}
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

          <tr v-else-if="buildings.length === 0">
            <td colspan="8" class="px-4 py-12 text-center text-muted-foreground">
              {{ $t("admin.building.no-data") }}
            </td>
          </tr>

          <tr
            v-else
            v-for="building in buildings"
            :key="building.id"
            class="hover:bg-muted/30 transition-colors"
          >
            <td class="px-4 py-3">
              <span
                class="text-muted-foreground font-mono text-xs bg-muted/60 px-1.5 py-0.5 rounded"
                >{{ building.id }}</span
              >
            </td>
            <td class="px-4 py-3 font-medium">{{ building.communityName }}</td>
            <td class="px-4 py-3">{{ building.buildingNo }}</td>
            <td class="px-4 py-3 text-muted-foreground">{{ building.totalFloors }}</td>
            <td class="px-4 py-3 text-muted-foreground">{{ building.totalHouses }}</td>
            <td class="px-4 py-3 text-muted-foreground text-xs truncate max-w-xs">
              {{ building.description || "—" }}
            </td>
            <td class="px-4 py-3 text-muted-foreground text-xs">
              {{ formatDate(building.createdAt) }}
            </td>
            <td class="px-4 py-3">
              <div class="flex items-center justify-end gap-1">
                <Button
                  variant="ghost"
                  size="icon"
                  class="size-8 hover:bg-emerald-50 hover:text-emerald-600 dark:hover:bg-emerald-500/20 dark:hover:text-emerald-400"
                  :title="$t('admin.house.view-houses')"
                  @click="router.push(`/admin/building/${building.id}`)"
                >
                  <Home class="size-3.5" />
                </Button>
                <Button
                  variant="ghost"
                  size="icon"
                  class="size-8 hover:bg-primary/10 hover:text-primary"
                  @click="emit('edit', building)"
                >
                  <Pencil class="size-3.5" />
                </Button>
                <Button
                  variant="ghost"
                  size="icon"
                  class="size-8 text-destructive hover:text-destructive hover:bg-destructive/10"
                  @click="emit('delete', building)"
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

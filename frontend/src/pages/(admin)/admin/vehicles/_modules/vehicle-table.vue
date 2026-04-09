<script setup lang="ts">
import { Button } from "@/components/ui/button";
import { Skeleton } from "@/components/ui/skeleton";
import { Pencil, Trash2 } from "lucide-vue-next";

export interface VehicleResponse {
  id: number;
  ownerId?: number;
  ownerName?: string;
  plateNo: string;
  brand?: string;
  color?: string;
  parkingNo?: string;
  createdAt: string;
  updatedAt: string;
}

defineProps<{
  vehicles: VehicleResponse[];
  loading: boolean;
}>();

const emit = defineEmits<{
  edit: [vehicle: VehicleResponse];
  delete: [vehicle: VehicleResponse];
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
              {{ $t("admin.vehicle.columns.id") }}
            </th>
            <th
              class="px-4 py-3 text-left text-xs font-semibold text-muted-foreground uppercase tracking-wide w-32"
            >
              {{ $t("admin.vehicle.columns.plate-no") }}
            </th>
            <th
              class="px-4 py-3 text-left text-xs font-semibold text-muted-foreground uppercase tracking-wide"
            >
              {{ $t("admin.vehicle.columns.brand") }}
            </th>
            <th
              class="px-4 py-3 text-left text-xs font-semibold text-muted-foreground uppercase tracking-wide w-24"
            >
              {{ $t("admin.vehicle.columns.color") }}
            </th>
            <th
              class="px-4 py-3 text-left text-xs font-semibold text-muted-foreground uppercase tracking-wide"
            >
              {{ $t("admin.vehicle.columns.owner") }}
            </th>
            <th
              class="px-4 py-3 text-left text-xs font-semibold text-muted-foreground uppercase tracking-wide w-28"
            >
              {{ $t("admin.vehicle.columns.parking-no") }}
            </th>
            <th
              class="px-4 py-3 text-left text-xs font-semibold text-muted-foreground uppercase tracking-wide w-32"
            >
              {{ $t("admin.vehicle.columns.created-at") }}
            </th>
            <th
              class="px-4 py-3 text-right text-xs font-semibold text-muted-foreground uppercase tracking-wide w-24"
            >
              {{ $t("admin.vehicle.columns.actions") }}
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

          <tr v-else-if="vehicles.length === 0">
            <td colspan="8" class="px-4 py-12 text-center text-muted-foreground">
              {{ $t("admin.vehicle.no-data") }}
            </td>
          </tr>

          <tr
            v-else
            v-for="vehicle in vehicles"
            :key="vehicle.id"
            class="hover:bg-muted/30 transition-colors"
          >
            <td class="px-4 py-3">
              <span
                class="text-muted-foreground font-mono text-xs bg-muted/60 px-1.5 py-0.5 rounded"
                >{{ vehicle.id }}</span
              >
            </td>
            <td class="px-4 py-3 font-bold font-mono">{{ vehicle.plateNo }}</td>
            <td class="px-4 py-3">{{ vehicle.brand || "—" }}</td>
            <td class="px-4 py-3">{{ vehicle.color || "—" }}</td>
            <td class="px-4 py-3 text-muted-foreground">{{ vehicle.ownerName || "—" }}</td>
            <td class="px-4 py-3 text-muted-foreground">{{ vehicle.parkingNo || "—" }}</td>
            <td class="px-4 py-3 text-muted-foreground text-xs">
              {{ formatDate(vehicle.createdAt) }}
            </td>
            <td class="px-4 py-3">
              <div class="flex items-center justify-end gap-1">
                <Button
                  variant="ghost"
                  size="icon"
                  class="size-8 hover:bg-primary/10 hover:text-primary"
                  @click="emit('edit', vehicle)"
                >
                  <Pencil class="size-3.5" />
                </Button>
                <Button
                  variant="ghost"
                  size="icon"
                  class="size-8 text-destructive hover:text-destructive hover:bg-destructive/10"
                  @click="emit('delete', vehicle)"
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

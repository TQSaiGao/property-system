<script setup lang="ts">
import { updateOwner as updateOwnerApi } from "@/client";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Skeleton } from "@/components/ui/skeleton";
import { useBuildings } from "@/hooks/use-buildings";
import { HOUSES_QUERY_KEY, useHouses } from "@/hooks/use-houses";
import { OWNERS_QUERY_KEY } from "@/hooks/use-owners";
import { formatError } from "@/utils/fmt";
import { useMutation, useQueryClient } from "@tanstack/vue-query";
import {
  ArrowLeft,
  Building2,
  Home,
  Pencil,
  Plus,
  RefreshCw,
  Save,
  Trash2,
  X,
} from "lucide-vue-next";
import { computed, ref, watch } from "vue";
import { useI18n } from "vue-i18n";
import { useRoute, useRouter } from "vue-router";
import { toast } from "vue-sonner";

import GenerateHousesDialog from "./_modules/generate-houses-dialog.vue";
import HouseEditSheet from "./_modules/house-edit-sheet.vue";

interface HouseResponse {
  id: number;
  buildingId: number;
  floorNo: number;
  houseNo: string;
  area?: number;
  status: string;
  ownerId?: number;
  ownerName?: string;
  ownerPhone?: string;
  createdAt: string;
  updatedAt: string;
}

const { t } = useI18n();
const route = useRoute();
const router = useRouter();
const queryClient = useQueryClient();
const routeParams = computed(() => route.params as Record<string, string | string[] | undefined>);

const buildingId = computed(() => Number(routeParams.value.id));
const buildingIdRef = computed(() => buildingId.value);

const { buildings } = useBuildings();
const { houses, updateHouse, generateHouses } = useHouses(buildingIdRef);
const buildingList = computed(
  () =>
    (buildings.data.value ?? []) as Array<{
      id: number;
      communityName: string;
      buildingNo: string;
    }>,
);
const houseList = computed(() => (houses.data.value ?? []) as HouseResponse[]);

const building = computed(() => buildingList.value.find((b) => b.id === buildingId.value));

// Group houses by floor
const housesByFloor = computed(() => {
  const map = new Map<number, HouseResponse[]>();
  for (const house of houses.data.value ?? []) {
    const floor = house.floorNo;
    if (!map.has(floor)) map.set(floor, []);
    map.get(floor)!.push(house);
  }
  return Array.from(map.entries()).sort((a, b) => a[0] - b[0]);
});

const floorConfigs = computed(() =>
  housesByFloor.value.map(([floorNo, floorHouses]) => ({
    floorNo,
    units: floorHouses.length,
  })),
);
const editingFloors = ref(false);
const floorDrafts = ref<Array<{ floorNo: number; units: number }>>([]);

watch(
  floorConfigs,
  (value) => {
    if (!editingFloors.value) {
      floorDrafts.value = value.map((item) => ({ ...item }));
    }
  },
  { immediate: true, deep: true },
);

const canRemoveFloor = computed(() => floorDrafts.value.length > 1);
const floorDraftsChanged = computed(() => {
  if (floorDrafts.value.length !== floorConfigs.value.length) return true;
  return floorDrafts.value.some((item, index) => {
    const current = floorConfigs.value[index];
    return !current || current.floorNo !== item.floorNo || current.units !== item.units;
  });
});

const statusVariant = (status: string) => {
  if (status === "OCCUPIED") return "default";
  if (status === "RESERVED") return "secondary";
  return "outline";
};

const statusLabel = (status: string) => {
  if (status === "OCCUPIED") return t("admin.house.status.occupied");
  if (status === "RESERVED") return t("admin.house.status.reserved");
  return t("admin.house.status.vacant");
};

const generateOpen = ref(false);
const editOpen = ref(false);
const selectedHouseId = ref<number | null>(null);
const selectedHouse = computed<HouseResponse | null>(
  () => houseList.value.find((house) => house.id === selectedHouseId.value) ?? null,
);

const unbindOwnerFromHouse = useMutation({
  mutationFn: async (house: HouseResponse) => {
    if (!house.ownerId) throw new Error("Owner not found");
    return await updateOwnerApi({
      path: { id: house.ownerId },
      body: {
        buildingId: house.buildingId,
      },
    });
  },
  onSuccess: async () => {
    await Promise.all([
      queryClient.invalidateQueries({ queryKey: [HOUSES_QUERY_KEY] }),
      queryClient.invalidateQueries({ queryKey: [OWNERS_QUERY_KEY] }),
    ]);
  },
});

function openEdit(house: HouseResponse) {
  selectedHouseId.value = house.id;
  editOpen.value = true;
}

function startFloorEdit() {
  floorDrafts.value = floorConfigs.value.map((item) => ({ ...item }));
  if (floorDrafts.value.length === 0) {
    floorDrafts.value = [{ floorNo: 1, units: 1 }];
  }
  editingFloors.value = true;
}

function cancelFloorEdit() {
  floorDrafts.value = floorConfigs.value.map((item) => ({ ...item }));
  editingFloors.value = false;
}

function addFloorDraft() {
  const nextFloorNo = Math.max(...floorDrafts.value.map((item) => item.floorNo), 0) + 1;
  floorDrafts.value.push({ floorNo: nextFloorNo, units: 1 });
}

function removeFloorDraft(index: number) {
  if (!canRemoveFloor.value) return;
  floorDrafts.value.splice(index, 1);
}

async function submitFloorConfig(floors: Array<{ floorNo: number; units: number }>) {
  try {
    const result = await generateHouses.mutateAsync({
      buildingId: buildingId.value,
      body: { floors },
    });
    if (result.error) {
      toast.error(formatError(result.error));
      return;
    }
    toast.success(t("admin.house.generate-success"));
  } catch (error) {
    toast.error(formatError(error));
  }
}

async function handleGenerate(data: { floors: number; unitsPerFloor: number }) {
  const floors = Array.from({ length: data.floors }, (_, index) => ({
    floorNo: index + 1,
    units: data.unitsPerFloor,
  }));
  await submitFloorConfig(floors);
  generateOpen.value = false;
}

async function handleFloorSave() {
  const normalized = floorDrafts.value
    .map((item) => ({
      floorNo: Number(item.floorNo),
      units: Number(item.units),
    }))
    .sort((a, b) => a.floorNo - b.floorNo);

  const floorNoSet = new Set<number>();
  for (const item of normalized) {
    if (!Number.isInteger(item.floorNo) || item.floorNo < 1) {
      toast.error(t("admin.house.floor-no-invalid"));
      return;
    }
    if (!Number.isInteger(item.units) || item.units < 1 || item.units > 50) {
      toast.error(t("admin.house.units-invalid"));
      return;
    }
    if (floorNoSet.has(item.floorNo)) {
      toast.error(t("admin.house.floor-no-duplicate"));
      return;
    }
    floorNoSet.add(item.floorNo);
  }

  await submitFloorConfig(normalized);
  editingFloors.value = false;
}

async function handleEditSubmit(data: { area?: number; status?: string }) {
  if (!selectedHouse.value) return;
  try {
    const result = await updateHouse.mutateAsync({
      id: selectedHouse.value.id,
      body: data,
    });
    if (result.error) {
      toast.error(formatError(result.error));
      return;
    }
    toast.success(t("admin.house.update-success"));
    editOpen.value = false;
  } catch (error) {
    toast.error(formatError(error));
  }
}

async function handleUnbindOwner() {
  if (!selectedHouse.value?.ownerId) return;
  try {
    const result = await unbindOwnerFromHouse.mutateAsync(selectedHouse.value);
    if (result.error) {
      toast.error(formatError(result.error));
      return;
    }
    toast.success(t("admin.house.unbind-owner-success"));
  } catch (error) {
    toast.error(formatError(error));
  }
}
</script>

<template>
  <div class="flex flex-col gap-6 p-6 max-w-7xl mx-auto w-full">
    <!-- Header -->
    <div
      class="rounded-xl border border-emerald-200/60 bg-gradient-to-br from-emerald-50/60 via-background to-background p-6 dark:border-emerald-500/20 dark:from-emerald-500/10"
    >
      <div class="flex items-center justify-between gap-4 flex-wrap">
        <div class="flex items-center gap-3">
          <Button variant="ghost" size="icon" class="size-9 mr-1" @click="router.back()">
            <ArrowLeft class="size-4" />
          </Button>
          <div
            class="flex size-10 items-center justify-center rounded-xl bg-emerald-50 dark:bg-emerald-500/20"
          >
            <Building2 class="size-5 text-emerald-600 dark:text-emerald-400" />
          </div>
          <div>
            <h1 class="text-2xl font-bold tracking-tight">
              <template v-if="building">
                {{ building.communityName }} {{ building.buildingNo }}
              </template>
              <Skeleton v-else class="h-8 w-40 inline-block" />
            </h1>
            <p class="text-muted-foreground text-sm mt-0.5">
              {{ $t("admin.house.description") }}
            </p>
          </div>
        </div>
        <div class="flex items-center gap-2">
          <Button
            variant="outline"
            size="icon"
            :disabled="houses.isFetching.value"
            @click="houses.refetch()"
          >
            <RefreshCw :class="['size-4', houses.isFetching.value && 'animate-spin']" />
          </Button>
          <Button @click="generateOpen = true" class="w-full sm:w-auto">
            <Plus class="size-4" />
            {{ $t("admin.house.generate") }}
          </Button>
        </div>
      </div>
    </div>

    <!-- Stats -->
    <div class="grid grid-cols-2 gap-4 sm:grid-cols-4">
      <div class="rounded-lg border bg-card p-5 border-l-4 border-l-emerald-500">
        <div
          class="flex size-8 items-center justify-center rounded-lg bg-emerald-50 dark:bg-emerald-500/20 mb-3"
        >
          <Home class="size-4 text-emerald-600 dark:text-emerald-400" />
        </div>
        <p class="text-2xl font-bold">{{ houses.data.value?.length ?? 0 }}</p>
        <p class="text-xs text-muted-foreground mt-0.5">{{ $t("admin.house.stats.total") }}</p>
      </div>
      <div class="rounded-lg border bg-card p-5 border-l-4 border-l-blue-500">
        <p class="text-2xl font-bold">
          {{ houses.data.value?.filter((h) => h.status === "OCCUPIED").length ?? 0 }}
        </p>
        <p class="text-xs text-muted-foreground mt-0.5">{{ $t("admin.house.stats.occupied") }}</p>
      </div>
      <div class="rounded-lg border bg-card p-5 border-l-4 border-l-gray-400">
        <p class="text-2xl font-bold">
          {{ houses.data.value?.filter((h) => h.status === "VACANT").length ?? 0 }}
        </p>
        <p class="text-xs text-muted-foreground mt-0.5">{{ $t("admin.house.stats.vacant") }}</p>
      </div>
      <div class="rounded-lg border bg-card p-5 border-l-4 border-l-yellow-500">
        <p class="text-2xl font-bold">
          {{ houses.data.value?.filter((h) => h.status === "RESERVED").length ?? 0 }}
        </p>
        <p class="text-xs text-muted-foreground mt-0.5">{{ $t("admin.house.stats.reserved") }}</p>
      </div>
    </div>

    <div class="rounded-lg border bg-card p-4">
      <div class="flex items-center justify-between gap-3 mb-4 flex-wrap">
        <div>
          <h2 class="text-base font-semibold">{{ $t("admin.house.floor-config-title") }}</h2>
          <p class="text-sm text-muted-foreground">{{ $t("admin.house.floor-config-tip") }}</p>
        </div>
        <div class="flex items-center gap-2">
          <template v-if="editingFloors">
            <Button variant="outline" @click="addFloorDraft">
              <Plus class="size-4" />
              {{ $t("admin.house.add-floor") }}
            </Button>
            <Button variant="outline" @click="cancelFloorEdit">
              <X class="size-4" />
              {{ $t("admin.house.cancel") }}
            </Button>
            <Button
              :disabled="generateHouses.isPending.value || !floorDraftsChanged"
              @click="handleFloorSave"
            >
              <Save class="size-4" />
              {{ $t("admin.house.save-floor-config") }}
            </Button>
          </template>
          <Button v-else variant="outline" @click="startFloorEdit">
            <Pencil class="size-4" />
            {{ $t("admin.house.edit-floor-config") }}
          </Button>
        </div>
      </div>

      <div v-if="editingFloors" class="space-y-3">
        <div
          v-for="(floor, index) in floorDrafts"
          :key="`${index}-${floor.floorNo}`"
          class="grid gap-3 rounded-lg border p-3 sm:grid-cols-[1fr_1fr_auto] sm:items-end"
        >
          <div class="space-y-2">
            <label class="text-sm font-medium">{{ $t("admin.house.floor-no") }}</label>
            <Input v-model.number="floor.floorNo" type="number" min="1" max="100" />
          </div>
          <div class="space-y-2">
            <label class="text-sm font-medium">{{ $t("admin.house.units-per-floor") }}</label>
            <Input v-model.number="floor.units" type="number" min="1" max="50" />
          </div>
          <Button
            variant="ghost"
            size="icon"
            :disabled="!canRemoveFloor"
            @click="removeFloorDraft(index)"
          >
            <Trash2 class="size-4" />
          </Button>
        </div>
      </div>

      <div v-else class="flex flex-wrap gap-2">
        <div
          v-for="floor in floorConfigs"
          :key="floor.floorNo"
          class="rounded-lg border bg-muted/20 px-3 py-2 text-sm"
        >
          {{ $t("admin.house.floor", { floor: floor.floorNo }) }} · {{ floor.units }}
          {{ $t("admin.house.units-short") }}
        </div>
      </div>
    </div>

    <!-- Houses by Floor -->
    <div class="flex flex-col gap-4">
      <template v-if="houses.isPending.value">
        <div v-for="i in 3" :key="i" class="rounded-lg border p-4">
          <Skeleton class="h-5 w-24 mb-3" />
          <div class="flex flex-wrap gap-2">
            <Skeleton v-for="j in 4" :key="j" class="h-16 w-24" />
          </div>
        </div>
      </template>

      <template v-else-if="housesByFloor.length === 0">
        <div class="rounded-lg border p-12 text-center text-muted-foreground">
          {{ $t("admin.house.no-data") }}
        </div>
      </template>

      <template v-else>
        <div
          v-for="[floor, floorHouses] in housesByFloor"
          :key="floor"
          class="rounded-lg border bg-card p-4"
        >
          <h3 class="text-sm font-semibold text-muted-foreground uppercase tracking-wide mb-3">
            {{ $t("admin.house.floor", { floor }) }}
          </h3>
          <div class="flex flex-wrap gap-2">
            <button
              v-for="house in floorHouses"
              :key="house.id"
              class="flex flex-col items-center justify-center rounded-lg border p-3 w-24 gap-1 hover:bg-muted/50 transition-colors cursor-pointer text-left"
              :class="{
                'border-primary/40 bg-primary/5': house.status === 'OCCUPIED',
                'border-yellow-400/40 bg-yellow-50/50 dark:bg-yellow-500/10':
                  house.status === 'RESERVED',
              }"
              @click="openEdit(house)"
            >
              <Home class="size-4 text-muted-foreground" />
              <span class="text-xs font-medium">{{ house.houseNo }}</span>
              <Badge :variant="statusVariant(house.status)" class="text-[10px] px-1 py-0">
                {{ statusLabel(house.status) }}
              </Badge>
              <span
                v-if="house.ownerName"
                class="text-[10px] text-muted-foreground truncate w-full text-center leading-none"
              >
                {{ house.ownerName }}
              </span>
            </button>
          </div>
        </div>
      </template>
    </div>
  </div>

  <GenerateHousesDialog
    v-model:open="generateOpen"
    :loading="generateHouses.isPending.value"
    @confirm="handleGenerate"
  />

  <HouseEditSheet
    v-model:open="editOpen"
    :house="selectedHouse"
    :loading="updateHouse.isPending.value || unbindOwnerFromHouse.isPending.value"
    @unbind-owner="handleUnbindOwner"
    @submit="handleEditSubmit"
  />
</template>

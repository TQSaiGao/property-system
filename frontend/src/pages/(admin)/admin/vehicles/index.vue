<script setup lang="ts">
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { usePagination } from "@/hooks/use-pagination";
import { useVehicles } from "@/hooks/use-vehicles";
import { formatError } from "@/utils/fmt";
import { useUrlSearchParams } from "@vueuse/core";
import { Car, Plus, RefreshCw, Search } from "lucide-vue-next";
import { computed, ref } from "vue";
import { useI18n } from "vue-i18n";
import { toast } from "vue-sonner";

import UserPagination from "../user/_modules/user-pagination.vue";
import VehicleDeleteDialog from "./_modules/vehicle-delete-dialog.vue";
import VehicleFormSheet from "./_modules/vehicle-form-sheet.vue";
import VehicleTable, { type VehicleResponse } from "./_modules/vehicle-table.vue";

const { t } = useI18n();
const params = useUrlSearchParams<{ keyword?: string }>("history");
const search = ref(params.keyword ?? "");
const keyword = computed(() => params.keyword ?? "");
const { vehicles, createVehicle, updateVehicle, deleteVehicle } = useVehicles(keyword);

function handleSearch() {
  params.keyword = search.value.trim() || undefined;
}

const filteredTotal = computed(() => vehicles.data.value?.length ?? 0);
const pagination = usePagination(filteredTotal, 10);
const pagedVehicles = computed(() =>
  (vehicles.data.value ?? []).slice(pagination.start.value, pagination.end.value),
);

const formOpen = ref(false);
const deleteOpen = ref(false);
const selectedVehicle = ref<VehicleResponse | null>(null);

function openCreate() {
  selectedVehicle.value = null;
  formOpen.value = true;
}

function openEdit(vehicle: VehicleResponse) {
  selectedVehicle.value = vehicle;
  formOpen.value = true;
}

function openDelete(vehicle: VehicleResponse) {
  selectedVehicle.value = vehicle;
  deleteOpen.value = true;
}

async function handleFormSubmit(data: Record<string, unknown>) {
  try {
    if (selectedVehicle.value) {
      await updateVehicle.mutateAsync({
        id: selectedVehicle.value.id,
        body: {
          ownerId: data.ownerId as number | undefined,
          plateNo: data.plateNo as string | undefined,
          brand: data.brand as string | undefined,
          color: data.color as string | undefined,
          parkingNo: data.parkingNo as string | undefined,
        },
      });
      toast.success(t("admin.vehicle.form.update-success"));
    } else {
      await createVehicle.mutateAsync({
        ownerId: data.ownerId as number,
        plateNo: data.plateNo as string,
        brand: data.brand as string | undefined,
        color: data.color as string | undefined,
        parkingNo: data.parkingNo as string | undefined,
      });
      toast.success(t("admin.vehicle.form.create-success"));
    }
    formOpen.value = false;
  } catch (error) {
    toast.error(formatError(error));
  }
}

async function handleDelete() {
  if (!selectedVehicle.value) return;
  try {
    await deleteVehicle.mutateAsync(selectedVehicle.value.id);
    toast.success(t("admin.vehicle.delete.success"));
    deleteOpen.value = false;
    selectedVehicle.value = null;
  } catch (error) {
    toast.error(formatError(error));
  }
}
</script>

<template>
  <div class="flex flex-col gap-6 p-6 max-w-7xl mx-auto w-full">
    <div
      class="rounded-xl border border-sky-200/60 bg-gradient-to-br from-sky-50/60 via-background to-background p-6 dark:border-sky-500/20 dark:from-sky-500/10"
    >
      <div class="flex items-center justify-between gap-4 flex-wrap">
        <div class="flex items-center gap-3">
          <div
            class="flex size-10 items-center justify-center rounded-xl bg-sky-50 dark:bg-sky-500/20"
          >
            <Car class="size-5 text-sky-600 dark:text-sky-400" />
          </div>
          <div>
            <h1 class="text-2xl font-bold tracking-tight">{{ $t("admin.vehicle.title") }}</h1>
            <p class="text-muted-foreground text-sm mt-0.5">
              {{ $t("admin.vehicle.description") }}
            </p>
          </div>
        </div>
        <Button @click="openCreate" class="w-full sm:w-auto">
          <Plus class="size-4" />
          {{ $t("admin.vehicle.add") }}
        </Button>
      </div>
    </div>

    <div class="grid grid-cols-1 gap-4">
      <div class="rounded-lg border bg-card p-5 border-l-4 border-l-sky-500">
        <div
          class="flex size-8 items-center justify-center rounded-lg bg-sky-50 dark:bg-sky-500/20 mb-3"
        >
          <Car class="size-4 text-sky-600 dark:text-sky-400" />
        </div>
        <p class="text-2xl font-bold">{{ vehicles.data.value?.length ?? 0 }}</p>
        <p class="text-xs text-muted-foreground mt-0.5">{{ $t("admin.vehicle.stats.total") }}</p>
      </div>
    </div>

    <div class="flex items-center gap-2">
      <Input
        v-model="search"
        :placeholder="$t('admin.vehicle.search')"
        class="max-w-xs"
        @keyup.enter="handleSearch"
      />
      <Button variant="outline" size="icon" @click="handleSearch">
        <Search class="size-4" />
      </Button>
      <Button
        variant="outline"
        size="icon"
        :disabled="vehicles.isFetching.value"
        @click="() => vehicles.refetch()"
      >
        <RefreshCw :class="['size-4', vehicles.isFetching.value && 'animate-spin']" />
      </Button>
    </div>

    <div class="flex flex-col gap-0 rounded-lg border overflow-hidden">
      <VehicleTable
        :vehicles="pagedVehicles"
        :loading="vehicles.isLoading.value"
        @edit="openEdit"
        @delete="openDelete"
      />
      <div class="border-t bg-card px-4">
        <UserPagination
          :current-page="pagination.currentPage.value"
          :total-pages="pagination.totalPages.value"
          :page-numbers="pagination.pageNumbers.value"
          :total="filteredTotal"
          :page-size="pagination.pageSize"
          :start="pagination.start.value"
          :end="pagination.end.value"
          @set-page="pagination.setPage"
          @prev="pagination.prev"
          @next="pagination.next"
        />
      </div>
    </div>
  </div>

  <VehicleFormSheet
    v-model:open="formOpen"
    :vehicle="selectedVehicle"
    :loading="createVehicle.isPending.value || updateVehicle.isPending.value"
    @submit="handleFormSubmit"
  />
  <VehicleDeleteDialog
    v-model:open="deleteOpen"
    :vehicle="selectedVehicle"
    :loading="deleteVehicle.isPending.value"
    @confirm="handleDelete"
  />
</template>

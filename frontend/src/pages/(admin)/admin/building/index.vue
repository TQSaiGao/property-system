<script setup lang="ts">
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { useBuildings } from "@/hooks/use-buildings";
import { usePagination } from "@/hooks/use-pagination";
import { formatError } from "@/utils/fmt";
import { useUrlSearchParams } from "@vueuse/core";
import { Building2, Plus, RefreshCw, Search } from "lucide-vue-next";
import { computed, ref } from "vue";
import { useI18n } from "vue-i18n";
import { toast } from "vue-sonner";

import UserPagination from "../user/_modules/user-pagination.vue";
import BuildingDeleteDialog from "./_modules/building-delete-dialog.vue";
import BuildingFormSheet from "./_modules/building-form-sheet.vue";
import BuildingTable from "./_modules/building-table.vue";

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

const { t } = useI18n();
const params = useUrlSearchParams<{ keyword?: string }>("history");
const search = ref(params.keyword ?? "");
const keyword = computed(() => params.keyword ?? "");
const { buildings, createBuilding, updateBuilding, deleteBuilding } = useBuildings(keyword);

function handleSearch() {
  params.keyword = search.value.trim() || undefined;
}

const formOpen = ref(false);
const deleteOpen = ref(false);
const selectedBuilding = ref<BuildingResponse | null>(null);

const filteredTotal = computed(() => buildings.data.value?.length ?? 0);
const pagination = usePagination(filteredTotal, 10);

const pagedBuildings = computed(() =>
  (buildings.data.value ?? []).slice(pagination.start.value, pagination.end.value),
);

function openCreate() {
  selectedBuilding.value = null;
  formOpen.value = true;
}

function openEdit(building: BuildingResponse) {
  selectedBuilding.value = building;
  formOpen.value = true;
}

function openDelete(building: BuildingResponse) {
  selectedBuilding.value = building;
  deleteOpen.value = true;
}

async function handleFormSubmit(data: Record<string, unknown>) {
  try {
    if (selectedBuilding.value) {
      const result = await updateBuilding.mutateAsync({
        id: selectedBuilding.value.id,
        body: data as any,
      });
      if (result.error) {
        toast.error(formatError(result.error));
        return;
      }
      toast.success(t("admin.building.form.update-success"));
      formOpen.value = false;
    } else {
      const result = await createBuilding.mutateAsync(data as any);
      if (result.error) {
        toast.error(formatError(result.error));
        return;
      }
      toast.success(t("admin.building.form.create-success"));
      formOpen.value = false;
    }
  } catch (error) {
    toast.error(formatError(error));
  }
}

async function handleDelete() {
  if (!selectedBuilding.value) return;
  try {
    const result = await deleteBuilding.mutateAsync(selectedBuilding.value.id);
    if (result.error) {
      toast.error(formatError(result.error));
      return;
    }
    toast.success(t("admin.building.delete.success"));
    deleteOpen.value = false;
    selectedBuilding.value = null;
  } catch (error) {
    toast.error(formatError(error));
  }
}
</script>

<template>
  <div class="flex flex-col gap-6 p-6 max-w-7xl mx-auto w-full">
    <div
      class="rounded-xl border border-emerald-200/60 bg-gradient-to-br from-emerald-50/60 via-background to-background p-6 dark:border-emerald-500/20 dark:from-emerald-500/10"
    >
      <div class="flex items-center justify-between gap-4 flex-wrap">
        <div class="flex items-center gap-3">
          <div
            class="flex size-10 items-center justify-center rounded-xl bg-emerald-50 dark:bg-emerald-500/20"
          >
            <Building2 class="size-5 text-emerald-600 dark:text-emerald-400" />
          </div>
          <div>
            <h1 class="text-2xl font-bold tracking-tight">{{ $t("admin.building.title") }}</h1>
            <p class="text-muted-foreground text-sm mt-0.5">
              {{ $t("admin.building.description") }}
            </p>
          </div>
        </div>
        <Button @click="openCreate" class="w-full sm:w-auto">
          <Plus class="size-4" />
          {{ $t("admin.building.add") }}
        </Button>
      </div>
    </div>

    <div class="grid grid-cols-2 gap-4 sm:grid-cols-2">
      <div class="rounded-lg border bg-card p-5 border-l-4 border-l-emerald-500">
        <div
          class="flex size-8 items-center justify-center rounded-lg bg-emerald-50 dark:bg-emerald-500/20 mb-3"
        >
          <Building2 class="size-4 text-emerald-600 dark:text-emerald-400" />
        </div>
        <p class="text-2xl font-bold">{{ buildings.data.value?.length ?? 0 }}</p>
        <p class="text-xs text-muted-foreground mt-0.5">{{ $t("admin.building.stats.total") }}</p>
      </div>
    </div>

    <div class="flex items-center gap-2">
      <Input
        v-model="search"
        :placeholder="$t('admin.building.search')"
        class="max-w-xs"
        @keyup.enter="handleSearch"
      />
      <Button variant="outline" size="icon" @click="handleSearch">
        <Search class="size-4" />
      </Button>
      <Button
        variant="outline"
        size="icon"
        :disabled="buildings.isFetching.value"
        @click="buildings.refetch()"
      >
        <RefreshCw :class="['size-4', buildings.isFetching.value && 'animate-spin']" />
      </Button>
    </div>

    <div class="flex flex-col gap-0 rounded-lg border overflow-hidden">
      <BuildingTable
        :buildings="pagedBuildings"
        :loading="buildings.isPending.value"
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

  <BuildingFormSheet
    v-model:open="formOpen"
    :building="selectedBuilding"
    :loading="createBuilding.isPending.value || updateBuilding.isPending.value"
    @submit="handleFormSubmit"
  />

  <BuildingDeleteDialog
    v-model:open="deleteOpen"
    :building="selectedBuilding"
    :loading="deleteBuilding.isPending.value"
    @confirm="handleDelete"
  />
</template>

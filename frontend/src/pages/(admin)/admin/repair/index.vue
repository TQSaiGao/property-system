<script setup lang="ts">
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { usePagination } from "@/hooks/use-pagination";
import { useRepairs } from "@/hooks/use-repairs";
import { formatError } from "@/utils/fmt";
import { useUrlSearchParams } from "@vueuse/core";
import { Plus, RefreshCw, Search, Wrench } from "lucide-vue-next";
import { computed, ref } from "vue";
import { useI18n } from "vue-i18n";
import { toast } from "vue-sonner";

import UserPagination from "../user/_modules/user-pagination.vue";
import RepairDeleteDialog from "./_modules/repair-delete-dialog.vue";
import RepairFormSheet from "./_modules/repair-form-sheet.vue";
import RepairTable from "./_modules/repair-table.vue";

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
  createdAt: string;
  updatedAt: string;
}

const { t } = useI18n();
const params = useUrlSearchParams<{ keyword?: string }>("history");
const search = ref(params.keyword ?? "");
const keyword = computed(() => params.keyword ?? "");
const { repairs, createRepair, updateRepair, deleteRepair } = useRepairs(keyword);

function handleSearch() {
  params.keyword = search.value.trim() || undefined;
}

const formOpen = ref(false);
const deleteOpen = ref(false);
const selectedRepair = ref<RepairResponse | null>(null);

const pendingCount = computed(
  () => repairs.data.value?.filter((r: RepairResponse) => r.status === "PENDING").length ?? 0,
);
const inProgressCount = computed(
  () => repairs.data.value?.filter((r: RepairResponse) => r.status === "IN_PROGRESS").length ?? 0,
);

const filteredTotal = computed(() => repairs.data.value?.length ?? 0);
const pagination = usePagination(filteredTotal, 10);
const pagedRepairs = computed(() =>
  (repairs.data.value ?? []).slice(pagination.start.value, pagination.end.value),
);

function openCreate() {
  selectedRepair.value = null;
  formOpen.value = true;
}
function openEdit(repair: RepairResponse) {
  selectedRepair.value = repair;
  formOpen.value = true;
}
function openDelete(repair: RepairResponse) {
  selectedRepair.value = repair;
  deleteOpen.value = true;
}

async function handleFormSubmit(data: Record<string, unknown>) {
  try {
    if (selectedRepair.value) {
      const result = await updateRepair.mutateAsync({
        id: selectedRepair.value.id,
        body: data as any,
      });
      if (result.error) {
        toast.error(formatError(result.error));
        return;
      }
      toast.success(t("admin.repair.form.update-success"));
      formOpen.value = false;
    } else {
      const result = await createRepair.mutateAsync(data as any);
      if (result.error) {
        toast.error(formatError(result.error));
        return;
      }
      toast.success(t("admin.repair.form.create-success"));
      formOpen.value = false;
    }
  } catch (error) {
    toast.error(formatError(error));
  }
}

async function handleDelete() {
  if (!selectedRepair.value) return;
  try {
    const result = await deleteRepair.mutateAsync(selectedRepair.value.id);
    if (result.error) {
      toast.error(formatError(result.error));
      return;
    }
    toast.success(t("admin.repair.delete.success"));
    deleteOpen.value = false;
    selectedRepair.value = null;
  } catch (error) {
    toast.error(formatError(error));
  }
}
</script>

<template>
  <div class="flex flex-col gap-6 p-6 max-w-7xl mx-auto w-full">
    <div
      class="rounded-xl border border-violet-200/60 bg-gradient-to-br from-violet-50/60 via-background to-background p-6 dark:border-violet-500/20 dark:from-violet-500/10"
    >
      <div class="flex items-center justify-between gap-4 flex-wrap">
        <div class="flex items-center gap-3">
          <div
            class="flex size-10 items-center justify-center rounded-xl bg-violet-50 dark:bg-violet-500/20"
          >
            <Wrench class="size-5 text-violet-600 dark:text-violet-400" />
          </div>
          <div>
            <h1 class="text-2xl font-bold tracking-tight">{{ $t("admin.repair.title") }}</h1>
            <p class="text-muted-foreground text-sm mt-0.5">{{ $t("admin.repair.description") }}</p>
          </div>
        </div>
        <Button @click="openCreate" class="w-full sm:w-auto">
          <Plus class="size-4" />
          {{ $t("admin.repair.add") }}
        </Button>
      </div>
    </div>

    <div class="grid grid-cols-3 gap-4">
      <div class="rounded-lg border bg-card p-5 border-l-4 border-l-violet-500">
        <div
          class="flex size-8 items-center justify-center rounded-lg bg-violet-50 dark:bg-violet-500/20 mb-3"
        >
          <Wrench class="size-4 text-violet-600 dark:text-violet-400" />
        </div>
        <p class="text-2xl font-bold">{{ repairs.data.value?.length ?? 0 }}</p>
        <p class="text-xs text-muted-foreground mt-0.5">{{ $t("admin.repair.stats.total") }}</p>
      </div>
      <div class="rounded-lg border bg-card p-5 border-l-4 border-l-amber-500">
        <div
          class="flex size-8 items-center justify-center rounded-lg bg-amber-50 dark:bg-amber-500/20 mb-3"
        >
          <Wrench class="size-4 text-amber-600 dark:text-amber-400" />
        </div>
        <p class="text-2xl font-bold">{{ pendingCount }}</p>
        <p class="text-xs text-muted-foreground mt-0.5">{{ $t("admin.repair.stats.pending") }}</p>
      </div>
      <div class="rounded-lg border bg-card p-5 border-l-4 border-l-blue-500">
        <div
          class="flex size-8 items-center justify-center rounded-lg bg-blue-50 dark:bg-blue-500/20 mb-3"
        >
          <Wrench class="size-4 text-blue-600 dark:text-blue-400" />
        </div>
        <p class="text-2xl font-bold">{{ inProgressCount }}</p>
        <p class="text-xs text-muted-foreground mt-0.5">
          {{ $t("admin.repair.stats.in-progress") }}
        </p>
      </div>
    </div>

    <div class="flex items-center gap-2">
      <Input
        v-model="search"
        :placeholder="$t('admin.repair.search')"
        class="max-w-xs"
        @keyup.enter="handleSearch"
      />
      <Button variant="outline" size="icon" @click="handleSearch">
        <Search class="size-4" />
      </Button>
      <Button
        variant="outline"
        size="icon"
        :disabled="repairs.isFetching.value"
        @click="repairs.refetch()"
      >
        <RefreshCw :class="['size-4', repairs.isFetching.value && 'animate-spin']" />
      </Button>
    </div>

    <div class="flex flex-col gap-0 rounded-lg border overflow-hidden">
      <RepairTable
        :repairs="pagedRepairs"
        :loading="repairs.isPending.value"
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

  <RepairFormSheet
    v-model:open="formOpen"
    :repair="selectedRepair"
    :loading="createRepair.isPending.value || updateRepair.isPending.value"
    @submit="handleFormSubmit"
  />
  <RepairDeleteDialog
    v-model:open="deleteOpen"
    :repair="selectedRepair"
    :loading="deleteRepair.isPending.value"
    @confirm="handleDelete"
  />
</template>

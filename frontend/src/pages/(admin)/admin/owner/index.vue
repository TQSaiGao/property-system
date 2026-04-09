<script setup lang="ts">
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { useOwners } from "@/hooks/use-owners";
import { usePagination } from "@/hooks/use-pagination";
import { formatError } from "@/utils/fmt";
import { useUrlSearchParams } from "@vueuse/core";
import { Plus, RefreshCw, Search, Users } from "lucide-vue-next";
import { computed, ref } from "vue";
import { useI18n } from "vue-i18n";
import { toast } from "vue-sonner";

import UserPagination from "../user/_modules/user-pagination.vue";
import OwnerBindDialog from "./_modules/owner-bind-dialog.vue";
import OwnerDeleteDialog from "./_modules/owner-delete-dialog.vue";
import OwnerFormSheet from "./_modules/owner-form-sheet.vue";
import OwnerTable from "./_modules/owner-table.vue";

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

const { t } = useI18n();
const params = useUrlSearchParams<{ keyword?: string }>("history");
const search = ref(params.keyword ?? "");
const keyword = computed(() => params.keyword ?? "");
const { owners, createOwner, updateOwner, deleteOwner, bindOwnerToUser, unbindOwner } =
  useOwners(keyword);

function handleSearch() {
  params.keyword = search.value.trim() || undefined;
}

const formOpen = ref(false);
const deleteOpen = ref(false);
const bindOpen = ref(false);
const selectedOwner = ref<OwnerResponse | null>(null);

const filteredTotal = computed(() => owners.data.value?.length ?? 0);
const pagination = usePagination(filteredTotal, 10);

const pagedOwners = computed(() =>
  (owners.data.value ?? []).slice(pagination.start.value, pagination.end.value),
);

function openCreate() {
  selectedOwner.value = null;
  formOpen.value = true;
}

function openEdit(owner: OwnerResponse) {
  selectedOwner.value = owner;
  formOpen.value = true;
}

function openDelete(owner: OwnerResponse) {
  selectedOwner.value = owner;
  deleteOpen.value = true;
}

function openBind(owner: OwnerResponse) {
  selectedOwner.value = owner;
  bindOpen.value = true;
}

async function handleUnbind(owner: OwnerResponse) {
  try {
    const result = await unbindOwner.mutateAsync(owner.id);
    if (result.error) {
      toast.error(formatError(result.error));
      return;
    }
    toast.success(t("admin.owner.bind.unbind-success"));
  } catch (error) {
    toast.error(formatError(error));
  }
}

async function handleBind(userId: number) {
  if (!selectedOwner.value) return;
  try {
    const result = await bindOwnerToUser.mutateAsync({ id: selectedOwner.value.id, userId });
    if (result.error) {
      toast.error(formatError(result.error));
      return;
    }
    toast.success(t("admin.owner.bind.success"));
    bindOpen.value = false;
    selectedOwner.value = null;
  } catch (error) {
    toast.error(formatError(error));
  }
}

async function handleFormSubmit(data: Record<string, unknown>) {
  try {
    if (selectedOwner.value) {
      const result = await updateOwner.mutateAsync({
        id: selectedOwner.value.id,
        body: data as any,
      });
      if (result.error) {
        toast.error(formatError(result.error));
        return;
      }
      toast.success(t("admin.owner.form.update-success"));
      formOpen.value = false;
    } else {
      const result = await createOwner.mutateAsync(data as any);
      if (result.error) {
        toast.error(formatError(result.error));
        return;
      }
      toast.success(t("admin.owner.form.create-success"));
      formOpen.value = false;
    }
  } catch (error) {
    toast.error(formatError(error));
  }
}

async function handleDelete() {
  if (!selectedOwner.value) return;
  try {
    const result = await deleteOwner.mutateAsync(selectedOwner.value.id);
    if (result.error) {
      toast.error(formatError(result.error));
      return;
    }
    toast.success(t("admin.owner.delete.success"));
    deleteOpen.value = false;
    selectedOwner.value = null;
  } catch (error) {
    toast.error(formatError(error));
  }
}
</script>

<template>
  <div class="flex flex-col gap-6 p-6 max-w-7xl mx-auto w-full">
    <div
      class="rounded-xl border border-blue-200/60 bg-gradient-to-br from-blue-50/60 via-background to-background p-6 dark:border-blue-500/20 dark:from-blue-500/10"
    >
      <div class="flex items-center justify-between gap-4 flex-wrap">
        <div class="flex items-center gap-3">
          <div
            class="flex size-10 items-center justify-center rounded-xl bg-blue-50 dark:bg-blue-500/20"
          >
            <Users class="size-5 text-blue-600 dark:text-blue-400" />
          </div>
          <div>
            <h1 class="text-2xl font-bold tracking-tight">{{ $t("admin.owner.title") }}</h1>
            <p class="text-muted-foreground text-sm mt-0.5">{{ $t("admin.owner.description") }}</p>
          </div>
        </div>
        <Button @click="openCreate" class="w-full sm:w-auto">
          <Plus class="size-4" />
          {{ $t("admin.owner.add") }}
        </Button>
      </div>
    </div>

    <div class="grid grid-cols-2 gap-4">
      <div class="rounded-lg border bg-card p-5 border-l-4 border-l-blue-500">
        <div
          class="flex size-8 items-center justify-center rounded-lg bg-blue-50 dark:bg-blue-500/20 mb-3"
        >
          <Users class="size-4 text-blue-600 dark:text-blue-400" />
        </div>
        <p class="text-2xl font-bold">{{ owners.data.value?.length ?? 0 }}</p>
        <p class="text-xs text-muted-foreground mt-0.5">{{ $t("admin.owner.stats.total") }}</p>
      </div>
    </div>

    <div class="flex items-center gap-2">
      <Input
        v-model="search"
        :placeholder="$t('admin.owner.search')"
        class="max-w-xs"
        @keyup.enter="handleSearch"
      />
      <Button variant="outline" size="icon" @click="handleSearch">
        <Search class="size-4" />
      </Button>
      <Button
        variant="outline"
        size="icon"
        :disabled="owners.isFetching.value"
        @click="owners.refetch()"
      >
        <RefreshCw :class="['size-4', owners.isFetching.value && 'animate-spin']" />
      </Button>
    </div>

    <div class="flex flex-col gap-0 rounded-lg border overflow-hidden">
      <OwnerTable
        :owners="pagedOwners"
        :loading="owners.isPending.value"
        @edit="openEdit"
        @delete="openDelete"
        @bind="openBind"
        @unbind="handleUnbind"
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

  <OwnerFormSheet
    v-model:open="formOpen"
    :owner="selectedOwner"
    :loading="createOwner.isPending.value || updateOwner.isPending.value"
    @submit="handleFormSubmit"
  />
  <OwnerDeleteDialog
    v-model:open="deleteOpen"
    :owner="selectedOwner"
    :loading="deleteOwner.isPending.value"
    @confirm="handleDelete"
  />
  <OwnerBindDialog
    v-model:open="bindOpen"
    :owner="selectedOwner"
    :loading="bindOwnerToUser.isPending.value"
    @confirm="handleBind"
  />
</template>

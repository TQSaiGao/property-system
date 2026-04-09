<script setup lang="ts">
import type { RegisterRequest, UpdateUserRequest, UserResponse } from "@/client";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { usePagination } from "@/hooks/use-pagination";
import { useUsers } from "@/hooks/use-users";
import { formatError } from "@/utils/fmt";
import { useUrlSearchParams } from "@vueuse/core";
import { Plus, RefreshCw, Search, Users } from "lucide-vue-next";
import { computed, ref } from "vue";
import { useI18n } from "vue-i18n";
import { toast } from "vue-sonner";

import UserDeleteDialog from "./_modules/user-delete-dialog.vue";
import UserFormSheet from "./_modules/user-form-sheet.vue";
import UserPagination from "./_modules/user-pagination.vue";
import UserTable from "./_modules/user-table.vue";

const { t } = useI18n();
const params = useUrlSearchParams<{ keyword?: string }>("history");
const search = ref(params.keyword ?? "");
const keyword = computed(() => params.keyword ?? "");
const { users, createUser, updateUser, deleteUser } = useUsers(keyword);

function handleSearch() {
  params.keyword = search.value.trim() || undefined;
}

const formOpen = ref(false);
const deleteOpen = ref(false);
const selectedUser = ref<UserResponse | null>(null);

const filteredTotal = computed(() => users.data.value?.length ?? 0);
const pagination = usePagination(filteredTotal, 10);

const pagedUsers = computed(() =>
  (users.data.value ?? []).slice(pagination.start.value, pagination.end.value),
);

const totalUsers = computed(() => users.data.value?.length ?? 0);
const activeUsers = computed(() => users.data.value?.filter((u) => u.enabled).length ?? 0);

function openCreate() {
  selectedUser.value = null;
  formOpen.value = true;
}

function openEdit(user: UserResponse) {
  selectedUser.value = user;
  formOpen.value = true;
}

function openDelete(user: UserResponse) {
  selectedUser.value = user;
  deleteOpen.value = true;
}

async function handleFormSubmit(data: RegisterRequest | UpdateUserRequest) {
  try {
    if (selectedUser.value) {
      const result = await updateUser.mutateAsync({
        id: selectedUser.value.id,
        body: data as UpdateUserRequest,
      });
      if (result.error) {
        toast.error(formatError(result.error));
        return;
      }
      toast.success(t("admin.user.form.update-success"));
      formOpen.value = false;
    } else {
      const result = await createUser.mutateAsync(data as RegisterRequest);
      if (result.error) {
        toast.error(formatError(result.error));
        return;
      }
      toast.success(t("admin.user.form.create-success"));
      formOpen.value = false;
    }
  } catch (error) {
    toast.error(formatError(error));
  }
}

async function handleDelete() {
  if (!selectedUser.value) return;
  try {
    const result = await deleteUser.mutateAsync(selectedUser.value.id);
    if (result.error) {
      toast.error(formatError(result.error));
      return;
    }
    toast.success(t("admin.user.delete.success"));
    deleteOpen.value = false;
    selectedUser.value = null;
  } catch (error) {
    toast.error(formatError(error));
  }
}
</script>

<template>
  <div class="flex flex-col gap-6 p-6 max-w-7xl mx-auto w-full">
    <!-- Page Header -->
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
            <h1 class="text-2xl font-bold tracking-tight">{{ $t("admin.user.title") }}</h1>
            <p class="text-muted-foreground text-sm mt-0.5">{{ $t("admin.user.description") }}</p>
          </div>
        </div>
        <Button @click="openCreate" class="w-full sm:w-auto">
          <Plus class="size-4" />
          {{ $t("admin.user.add-user") }}
        </Button>
      </div>
    </div>

    <!-- Stats Cards -->
    <div class="grid grid-cols-2 gap-4 sm:grid-cols-3">
      <div class="rounded-lg border bg-card p-5 border-l-4 border-l-blue-500">
        <div
          class="flex size-8 items-center justify-center rounded-lg bg-blue-50 dark:bg-blue-500/20 mb-3"
        >
          <Users class="size-4 text-blue-600 dark:text-blue-400" />
        </div>
        <p class="text-2xl font-bold">{{ totalUsers }}</p>
        <p class="text-xs text-muted-foreground mt-0.5">{{ $t("admin.user.stats.total") }}</p>
      </div>
      <div class="rounded-lg border bg-card p-5 border-l-4 border-l-green-500">
        <div
          class="flex size-8 items-center justify-center rounded-lg bg-green-50 dark:bg-green-500/20 mb-3"
        >
          <Users class="size-4 text-green-600 dark:text-green-400" />
        </div>
        <p class="text-2xl font-bold">{{ activeUsers }}</p>
        <p class="text-xs text-muted-foreground mt-0.5">{{ $t("admin.user.stats.active") }}</p>
      </div>
      <div
        class="rounded-lg border bg-card p-5 border-l-4 border-l-muted-foreground col-span-2 sm:col-span-1"
      >
        <div class="flex size-8 items-center justify-center rounded-lg bg-muted mb-3">
          <Users class="size-4 text-muted-foreground" />
        </div>
        <p class="text-2xl font-bold">{{ totalUsers - activeUsers }}</p>
        <p class="text-xs text-muted-foreground mt-0.5">{{ $t("admin.user.stats.inactive") }}</p>
      </div>
    </div>

    <!-- Toolbar -->
    <div class="flex items-center gap-2">
      <Input
        v-model="search"
        :placeholder="$t('admin.user.search')"
        class="max-w-xs"
        @keyup.enter="handleSearch"
      />
      <Button variant="outline" size="icon" @click="handleSearch">
        <Search class="size-4" />
      </Button>
      <Button
        variant="outline"
        size="icon"
        :disabled="users.isFetching.value"
        @click="users.refetch()"
      >
        <RefreshCw :class="['size-4', users.isFetching.value && 'animate-spin']" />
      </Button>
    </div>

    <!-- User Table -->
    <div class="flex flex-col gap-0 rounded-lg border overflow-hidden">
      <UserTable
        :users="pagedUsers"
        :loading="users.isPending.value"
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

  <!-- Create/Edit Sheet -->
  <UserFormSheet
    v-model:open="formOpen"
    :user="selectedUser"
    :loading="createUser.isPending.value || updateUser.isPending.value"
    @submit="handleFormSubmit"
  />

  <!-- Delete Confirmation -->
  <UserDeleteDialog
    v-model:open="deleteOpen"
    :user="selectedUser"
    :loading="deleteUser.isPending.value"
    @confirm="handleDelete"
  />
</template>

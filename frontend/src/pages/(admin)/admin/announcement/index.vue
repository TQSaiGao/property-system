<script setup lang="ts">
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { useAnnouncements } from "@/hooks/use-announcements";
import { usePagination } from "@/hooks/use-pagination";
import { formatError } from "@/utils/fmt";
import { useUrlSearchParams } from "@vueuse/core";
import { Bell, Plus, RefreshCw, Search } from "lucide-vue-next";
import { computed, ref } from "vue";
import { useI18n } from "vue-i18n";
import { toast } from "vue-sonner";

import UserPagination from "../user/_modules/user-pagination.vue";
import AnnouncementDeleteDialog from "./_modules/announcement-delete-dialog.vue";
import AnnouncementFormSheet from "./_modules/announcement-form-sheet.vue";
import AnnouncementTable from "./_modules/announcement-table.vue";
import type { AnnouncementResponse } from "@/client";

const { t } = useI18n();
const params = useUrlSearchParams<{ keyword?: string }>();
const search = ref(params.keyword ?? "");
const keyword = computed(() => params.keyword ?? "");
const { announcements, createAnnouncement, updateAnnouncement, deleteAnnouncement } =
  useAnnouncements(keyword);

function handleSearch() {
  params.keyword = search.value.trim() || undefined;
}

const formOpen = ref(false);
const deleteOpen = ref(false);
const selectedAnnouncement = ref<AnnouncementResponse | null>(null);

const urgentCount = computed(
  () =>
    announcements.data.value?.filter((a: AnnouncementResponse) => a.type === "URGENT").length ?? 0,
);

const filteredTotal = computed(() => announcements.data.value?.length ?? 0);
const pagination = usePagination(filteredTotal, 10);
const pagedAnnouncements = computed(() =>
  (announcements.data.value ?? []).slice(pagination.start.value, pagination.end.value),
);

function openCreate() {
  selectedAnnouncement.value = null;
  formOpen.value = true;
}
function openEdit(announcement: AnnouncementResponse) {
  selectedAnnouncement.value = announcement;
  formOpen.value = true;
}
function openDelete(announcement: AnnouncementResponse) {
  selectedAnnouncement.value = announcement;
  deleteOpen.value = true;
}

async function handleFormSubmit(data: Record<string, unknown>) {
  try {
    if (selectedAnnouncement.value) {
      const result = await updateAnnouncement.mutateAsync({
        id: selectedAnnouncement.value.id,
        body: data as any,
      });
      if (result.error) {
        toast.error(formatError(result.error));
        return;
      }
      toast.success(t("admin.announcement.form.update-success"));
      formOpen.value = false;
    } else {
      const result = await createAnnouncement.mutateAsync(data as any);
      if (result.error) {
        toast.error(formatError(result.error));
        return;
      }
      toast.success(t("admin.announcement.form.create-success"));
      formOpen.value = false;
    }
  } catch (error) {
    toast.error(formatError(error));
  }
}

async function handleDelete() {
  if (!selectedAnnouncement.value) return;
  try {
    const result = await deleteAnnouncement.mutateAsync(selectedAnnouncement.value.id);
    if (result.error) {
      toast.error(formatError(result.error));
      return;
    }
    toast.success(t("admin.announcement.delete.success"));
    deleteOpen.value = false;
    selectedAnnouncement.value = null;
  } catch (error) {
    toast.error(formatError(error));
  }
}
</script>

<template>
  <div class="flex flex-col gap-6 p-6 max-w-7xl mx-auto w-full">
    <div
      class="rounded-xl border border-orange-200/60 bg-gradient-to-br from-orange-50/60 via-background to-background p-6 dark:border-orange-500/20 dark:from-orange-500/10"
    >
      <div class="flex items-center justify-between gap-4 flex-wrap">
        <div class="flex items-center gap-3">
          <div
            class="flex size-10 items-center justify-center rounded-xl bg-orange-50 dark:bg-orange-500/20"
          >
            <Bell class="size-5 text-orange-600 dark:text-orange-400" />
          </div>
          <div>
            <h1 class="text-2xl font-bold tracking-tight">{{ $t("admin.announcement.title") }}</h1>
            <p class="text-muted-foreground text-sm mt-0.5">
              {{ $t("admin.announcement.description") }}
            </p>
          </div>
        </div>
        <Button @click="openCreate" class="w-full sm:w-auto">
          <Plus class="size-4" />
          {{ $t("admin.announcement.add") }}
        </Button>
      </div>
    </div>

    <div class="grid grid-cols-2 gap-4">
      <div class="rounded-lg border bg-card p-5 border-l-4 border-l-orange-500">
        <div
          class="flex size-8 items-center justify-center rounded-lg bg-orange-50 dark:bg-orange-500/20 mb-3"
        >
          <Bell class="size-4 text-orange-600 dark:text-orange-400" />
        </div>
        <p class="text-2xl font-bold">{{ announcements.data.value?.length ?? 0 }}</p>
        <p class="text-xs text-muted-foreground mt-0.5">
          {{ $t("admin.announcement.stats.total") }}
        </p>
      </div>
      <div class="rounded-lg border bg-card p-5 border-l-4 border-l-red-500">
        <div
          class="flex size-8 items-center justify-center rounded-lg bg-red-50 dark:bg-red-500/20 mb-3"
        >
          <Bell class="size-4 text-red-600 dark:text-red-400" />
        </div>
        <p class="text-2xl font-bold">{{ urgentCount }}</p>
        <p class="text-xs text-muted-foreground mt-0.5">
          {{ $t("admin.announcement.stats.urgent") }}
        </p>
      </div>
    </div>

    <div class="flex items-center gap-2">
      <Input
        v-model="search"
        :placeholder="$t('admin.announcement.search')"
        class="max-w-xs"
        @keyup.enter="handleSearch"
      />
      <Button variant="outline" size="icon" @click="handleSearch">
        <Search class="size-4" />
      </Button>
      <Button
        variant="outline"
        size="icon"
        :disabled="announcements.isFetching.value"
        @click="announcements.refetch()"
      >
        <RefreshCw :class="['size-4', announcements.isFetching.value && 'animate-spin']" />
      </Button>
    </div>

    <div class="flex flex-col gap-0 rounded-lg border overflow-hidden">
      <AnnouncementTable
        :announcements="pagedAnnouncements"
        :loading="announcements.isPending.value"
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

  <AnnouncementFormSheet
    v-model:open="formOpen"
    :announcement="selectedAnnouncement"
    :loading="createAnnouncement.isPending.value || updateAnnouncement.isPending.value"
    @submit="handleFormSubmit"
  />
  <AnnouncementDeleteDialog
    v-model:open="deleteOpen"
    :announcement="selectedAnnouncement"
    :loading="deleteAnnouncement.isPending.value"
    @confirm="handleDelete"
  />
</template>

<script setup lang="ts">
import type { SurveyResponse } from "@/client";
import { Button } from "@/components/ui/button";
import { Dialog, DialogContent, DialogHeader, DialogTitle } from "@/components/ui/dialog";
import { Input } from "@/components/ui/input";
import { usePagination } from "@/hooks/use-pagination";
import { useSurveys } from "@/hooks/use-surveys";
import { formatError } from "@/utils/fmt";
import { BarChart2, Plus, RefreshCw, Search, Vote } from "lucide-vue-next";
import { computed, ref } from "vue";
import { useI18n } from "vue-i18n";
import { toast } from "vue-sonner";

import UserPagination from "../user/_modules/user-pagination.vue";
import SurveyDeleteDialog from "./_modules/survey-delete-dialog.vue";
import SurveyFormSheet from "./_modules/survey-form-sheet.vue";
import SurveyTable from "./_modules/survey-table.vue";

const { t } = useI18n();

const { surveys, createSurvey, updateSurvey, closeSurvey, deleteSurvey } = useSurveys();
const search = ref("");

const filteredSurveys = computed(() => {
  const list = surveys.data.value ?? [];
  const kw = search.value.trim().toLowerCase();
  if (!kw) return list;
  return list.filter((s) => s.title.toLowerCase().includes(kw));
});

const activeCount = computed(
  () => (surveys.data.value ?? []).filter((s) => s.status === "ACTIVE").length,
);
const closedCount = computed(
  () => (surveys.data.value ?? []).filter((s) => s.status === "CLOSED").length,
);

const total = computed(() => filteredSurveys.value.length);
const pagination = usePagination(total, 10);
const pagedSurveys = computed(() =>
  filteredSurveys.value.slice(pagination.start.value, pagination.end.value),
);

const formOpen = ref(false);
const deleteOpen = ref(false);
const resultsOpen = ref(false);
const selectedSurvey = ref<SurveyResponse | null>(null);

function openCreate() {
  selectedSurvey.value = null;
  formOpen.value = true;
}

function openEdit(survey: SurveyResponse) {
  selectedSurvey.value = survey;
  formOpen.value = true;
}

function openDelete(survey: SurveyResponse) {
  selectedSurvey.value = survey;
  deleteOpen.value = true;
}

function openResults(survey: SurveyResponse) {
  selectedSurvey.value = survey;
  resultsOpen.value = true;
}

async function handleClose(survey: SurveyResponse) {
  try {
    await closeSurvey.mutateAsync(survey.id);
    toast.success(t("admin.survey.close-success"));
  } catch (error) {
    toast.error(formatError(error));
  }
}

async function handleFormSubmit(data: Record<string, unknown>) {
  try {
    const payload = {
      title: data.title as string,
      description: data.description as string | undefined,
      type: data.type as string | undefined,
      endAt: data.endAt as string | undefined,
      options: data.options as string[],
    };
    if (selectedSurvey.value) {
      await updateSurvey.mutateAsync({ id: selectedSurvey.value.id, body: payload });
      toast.success(t("admin.survey.form.update-success"));
    } else {
      await createSurvey.mutateAsync(payload);
      toast.success(t("admin.survey.form.create-success"));
    }
    formOpen.value = false;
    selectedSurvey.value = null;
  } catch (error) {
    toast.error(formatError(error));
  }
}

async function handleDelete() {
  if (!selectedSurvey.value) return;
  try {
    await deleteSurvey.mutateAsync(selectedSurvey.value.id);
    toast.success(t("admin.survey.delete.success"));
    deleteOpen.value = false;
    selectedSurvey.value = null;
  } catch (error) {
    toast.error(formatError(error));
  }
}
</script>

<template>
  <div class="flex flex-col gap-6 p-6 max-w-7xl mx-auto w-full">
    <div
      class="rounded-xl border border-purple-200/60 bg-gradient-to-br from-purple-50/60 via-background to-background p-6 dark:border-purple-500/20 dark:from-purple-500/10"
    >
      <div class="flex items-center justify-between gap-4 flex-wrap">
        <div class="flex items-center gap-3">
          <div
            class="flex size-10 items-center justify-center rounded-xl bg-purple-50 dark:bg-purple-500/20"
          >
            <Vote class="size-5 text-purple-600 dark:text-purple-400" />
          </div>
          <div>
            <h1 class="text-2xl font-bold tracking-tight">{{ $t("admin.survey.title") }}</h1>
            <p class="text-muted-foreground text-sm mt-0.5">{{ $t("admin.survey.description") }}</p>
          </div>
        </div>
        <Button @click="openCreate" class="w-full sm:w-auto">
          <Plus class="size-4" />
          {{ $t("admin.survey.add") }}
        </Button>
      </div>
    </div>

    <div class="grid grid-cols-3 gap-4">
      <div class="rounded-lg border bg-card p-5 border-l-4 border-l-purple-500">
        <div
          class="flex size-8 items-center justify-center rounded-lg bg-purple-50 dark:bg-purple-500/20 mb-3"
        >
          <Vote class="size-4 text-purple-600 dark:text-purple-400" />
        </div>
        <p class="text-2xl font-bold">{{ (surveys.data.value ?? []).length }}</p>
        <p class="text-xs text-muted-foreground mt-0.5">{{ $t("admin.survey.stats.total") }}</p>
      </div>
      <div class="rounded-lg border bg-card p-5 border-l-4 border-l-green-500">
        <div
          class="flex size-8 items-center justify-center rounded-lg bg-green-50 dark:bg-green-500/20 mb-3"
        >
          <Vote class="size-4 text-green-600 dark:text-green-400" />
        </div>
        <p class="text-2xl font-bold">{{ activeCount }}</p>
        <p class="text-xs text-muted-foreground mt-0.5">{{ $t("admin.survey.stats.active") }}</p>
      </div>
      <div class="rounded-lg border bg-card p-5 border-l-4 border-l-muted-foreground">
        <div class="flex size-8 items-center justify-center rounded-lg bg-muted mb-3">
          <Vote class="size-4 text-muted-foreground" />
        </div>
        <p class="text-2xl font-bold">{{ closedCount }}</p>
        <p class="text-xs text-muted-foreground mt-0.5">{{ $t("admin.survey.stats.closed") }}</p>
      </div>
    </div>

    <div class="flex items-center gap-2">
      <Input v-model="search" :placeholder="$t('admin.survey.search')" class="max-w-xs" />
      <Button variant="outline" size="icon">
        <Search class="size-4" />
      </Button>
      <Button
        variant="outline"
        size="icon"
        :disabled="surveys.isFetching.value"
        @click="surveys.refetch()"
      >
        <RefreshCw :class="['size-4', surveys.isFetching.value && 'animate-spin']" />
      </Button>
    </div>

    <div class="flex flex-col gap-0 rounded-lg border overflow-hidden">
      <SurveyTable
        :surveys="pagedSurveys"
        :loading="surveys.isLoading.value"
        @edit="openEdit"
        @delete="openDelete"
        @close="handleClose"
        @results="openResults"
      />
      <div class="border-t bg-card px-4">
        <UserPagination
          :current-page="pagination.currentPage.value"
          :total-pages="pagination.totalPages.value"
          :page-numbers="pagination.pageNumbers.value"
          :total="total"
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

  <SurveyFormSheet
    v-model:open="formOpen"
    :survey="selectedSurvey"
    :loading="createSurvey.isPending.value || updateSurvey.isPending.value"
    @submit="handleFormSubmit"
  />
  <SurveyDeleteDialog
    v-model:open="deleteOpen"
    :survey="selectedSurvey"
    :loading="deleteSurvey.isPending.value"
    @confirm="handleDelete"
  />

  <!-- Results dialog -->
  <Dialog
    :open="resultsOpen"
    @update:open="
      (v) => {
        if (!v) {
          resultsOpen = false;
          selectedSurvey = null;
        }
      }
    "
  >
    <DialogContent class="max-w-md">
      <DialogHeader>
        <DialogTitle>{{ $t("admin.survey.results.title") }}</DialogTitle>
        <p v-if="selectedSurvey" class="text-sm text-muted-foreground">
          {{ selectedSurvey.title }}
        </p>
      </DialogHeader>

      <div v-if="selectedSurvey?.options?.length" class="space-y-3">
        <div v-for="option in selectedSurvey.options" :key="option.id" class="space-y-1">
          <div class="flex justify-between text-sm">
            <span>{{ option.content }}</span>
            <span class="text-muted-foreground">
              {{ $t("admin.survey.results.votes", { count: option.voteCount }) }}
            </span>
          </div>
          <div class="h-2 rounded-full bg-muted overflow-hidden">
            <div
              class="h-full rounded-full bg-primary"
              :style="{
                width:
                  selectedSurvey.responseCount > 0
                    ? `${Math.round((option.voteCount / selectedSurvey.responseCount) * 100)}%`
                    : '0%',
              }"
            />
          </div>
        </div>
      </div>
      <div v-else class="text-sm text-center text-muted-foreground py-6">
        <BarChart2 class="size-8 mx-auto mb-2 text-muted-foreground/40" />
        {{ $t("admin.survey.results.no-data") }}
      </div>
    </DialogContent>
  </Dialog>
</template>

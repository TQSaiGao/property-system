<script setup lang="ts">
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { useFees } from "@/hooks/use-fees";
import { usePagination } from "@/hooks/use-pagination";
import { formatError } from "@/utils/fmt";
import { useUrlSearchParams } from "@vueuse/core";
import { CreditCard, Plus, RefreshCw, Search } from "lucide-vue-next";
import { computed, ref } from "vue";
import { useI18n } from "vue-i18n";
import { toast } from "vue-sonner";

import UserPagination from "../user/_modules/user-pagination.vue";
import FeeDeleteDialog from "./_modules/fee-delete-dialog.vue";
import FeeFormSheet from "./_modules/fee-form-sheet.vue";
import FeeTable from "./_modules/fee-table.vue";

interface FeeResponse {
  id: number;
  ownerId?: number;
  ownerName?: string;
  feeType: string;
  amount: number;
  status: string;
  dueDate?: string;
  paidAt?: string;
  description?: string;
  createdAt: string;
  updatedAt: string;
}

const { t } = useI18n();
const params = useUrlSearchParams<{ keyword?: string }>("history");
const search = ref(params.keyword ?? "");
const keyword = computed(() => params.keyword ?? "");
const { fees, createFee, updateFee, deleteFee } = useFees(keyword);

function handleSearch() {
  params.keyword = search.value.trim() || undefined;
}

const formOpen = ref(false);
const deleteOpen = ref(false);
const selectedFee = ref<FeeResponse | null>(null);

const unpaidCount = computed(
  () => fees.data.value?.filter((f: FeeResponse) => f.status === "UNPAID").length ?? 0,
);
const paidCount = computed(
  () => fees.data.value?.filter((f: FeeResponse) => f.status === "PAID").length ?? 0,
);

const filteredTotal = computed(() => fees.data.value?.length ?? 0);
const pagination = usePagination(filteredTotal, 10);
const pagedFees = computed(() =>
  (fees.data.value ?? []).slice(pagination.start.value, pagination.end.value),
);

function openCreate() {
  selectedFee.value = null;
  formOpen.value = true;
}
function openEdit(fee: FeeResponse) {
  selectedFee.value = fee;
  formOpen.value = true;
}
function openDelete(fee: FeeResponse) {
  selectedFee.value = fee;
  deleteOpen.value = true;
}

async function handleFormSubmit(data: Record<string, unknown>) {
  try {
    if (selectedFee.value) {
      const result = await updateFee.mutateAsync({ id: selectedFee.value.id, body: data as any });
      if (result.error) {
        toast.error(formatError(result.error));
        return;
      }
      toast.success(t("admin.fee.form.update-success"));
      formOpen.value = false;
    } else {
      const result = await createFee.mutateAsync(data as any);
      if (result.error) {
        toast.error(formatError(result.error));
        return;
      }
      toast.success(t("admin.fee.form.create-success"));
      formOpen.value = false;
    }
  } catch (error) {
    toast.error(formatError(error));
  }
}

async function handleDelete() {
  if (!selectedFee.value) return;
  try {
    const result = await deleteFee.mutateAsync(selectedFee.value.id);
    if (result.error) {
      toast.error(formatError(result.error));
      return;
    }
    toast.success(t("admin.fee.delete.success"));
    deleteOpen.value = false;
    selectedFee.value = null;
  } catch (error) {
    toast.error(formatError(error));
  }
}
</script>

<template>
  <div class="flex flex-col gap-6 p-6 max-w-7xl mx-auto w-full">
    <div
      class="rounded-xl border border-amber-200/60 bg-gradient-to-br from-amber-50/60 via-background to-background p-6 dark:border-amber-500/20 dark:from-amber-500/10"
    >
      <div class="flex items-center justify-between gap-4 flex-wrap">
        <div class="flex items-center gap-3">
          <div
            class="flex size-10 items-center justify-center rounded-xl bg-amber-50 dark:bg-amber-500/20"
          >
            <CreditCard class="size-5 text-amber-600 dark:text-amber-400" />
          </div>
          <div>
            <h1 class="text-2xl font-bold tracking-tight">{{ $t("admin.fee.title") }}</h1>
            <p class="text-muted-foreground text-sm mt-0.5">{{ $t("admin.fee.description") }}</p>
          </div>
        </div>
        <Button @click="openCreate" class="w-full sm:w-auto">
          <Plus class="size-4" />
          {{ $t("admin.fee.add") }}
        </Button>
      </div>
    </div>

    <div class="grid grid-cols-3 gap-4">
      <div class="rounded-lg border bg-card p-5 border-l-4 border-l-amber-500">
        <div
          class="flex size-8 items-center justify-center rounded-lg bg-amber-50 dark:bg-amber-500/20 mb-3"
        >
          <CreditCard class="size-4 text-amber-600 dark:text-amber-400" />
        </div>
        <p class="text-2xl font-bold">{{ fees.data.value?.length ?? 0 }}</p>
        <p class="text-xs text-muted-foreground mt-0.5">{{ $t("admin.fee.stats.total") }}</p>
      </div>
      <div class="rounded-lg border bg-card p-5 border-l-4 border-l-amber-400">
        <div
          class="flex size-8 items-center justify-center rounded-lg bg-amber-50 dark:bg-amber-500/20 mb-3"
        >
          <CreditCard class="size-4 text-amber-500 dark:text-amber-400" />
        </div>
        <p class="text-2xl font-bold">{{ unpaidCount }}</p>
        <p class="text-xs text-muted-foreground mt-0.5">{{ $t("admin.fee.stats.unpaid") }}</p>
      </div>
      <div class="rounded-lg border bg-card p-5 border-l-4 border-l-green-500">
        <div
          class="flex size-8 items-center justify-center rounded-lg bg-green-50 dark:bg-green-500/20 mb-3"
        >
          <CreditCard class="size-4 text-green-600 dark:text-green-400" />
        </div>
        <p class="text-2xl font-bold">{{ paidCount }}</p>
        <p class="text-xs text-muted-foreground mt-0.5">{{ $t("admin.fee.stats.paid") }}</p>
      </div>
    </div>

    <div class="flex items-center gap-2">
      <Input
        v-model="search"
        :placeholder="$t('admin.fee.search')"
        class="max-w-xs"
        @keyup.enter="handleSearch"
      />
      <Button variant="outline" size="icon" @click="handleSearch">
        <Search class="size-4" />
      </Button>
      <Button
        variant="outline"
        size="icon"
        :disabled="fees.isFetching.value"
        @click="fees.refetch()"
      >
        <RefreshCw :class="['size-4', fees.isFetching.value && 'animate-spin']" />
      </Button>
    </div>

    <div class="flex flex-col gap-0 rounded-lg border overflow-hidden">
      <FeeTable
        :fees="pagedFees"
        :loading="fees.isPending.value"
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

  <FeeFormSheet
    v-model:open="formOpen"
    :fee="selectedFee"
    :loading="createFee.isPending.value || updateFee.isPending.value"
    @submit="handleFormSubmit"
  />
  <FeeDeleteDialog
    v-model:open="deleteOpen"
    :fee="selectedFee"
    :loading="deleteFee.isPending.value"
    @confirm="handleDelete"
  />
</template>

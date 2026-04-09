<script setup lang="ts">
import { Button } from "@/components/ui/button";
import { ChevronLeft, ChevronRight, MoreHorizontal } from "lucide-vue-next";

const props = defineProps<{
  currentPage: number;
  totalPages: number;
  pageNumbers: (number | null)[];
  total: number;
  pageSize: number;
  start: number;
  end: number;
}>();

const emit = defineEmits<{
  setPage: [page: number];
  prev: [];
  next: [];
}>();
</script>

<template>
  <div class="flex flex-col sm:flex-row items-center justify-between gap-3 px-1 py-2">
    <!-- Summary -->
    <p class="text-sm text-muted-foreground order-2 sm:order-1">
      {{
        $t("admin.user.pagination.summary", {
          start: total === 0 ? 0 : start + 1,
          end,
          total,
        })
      }}
    </p>

    <!-- Controls -->
    <div class="flex items-center gap-1 order-1 sm:order-2">
      <!-- Prev -->
      <Button
        variant="outline"
        size="icon"
        class="size-8"
        :disabled="currentPage === 1"
        @click="emit('prev')"
      >
        <ChevronLeft class="size-4" />
      </Button>

      <!-- Page numbers -->
      <template v-for="(page, i) in pageNumbers" :key="i">
        <!-- Ellipsis -->
        <div
          v-if="page === null"
          class="flex size-8 items-center justify-center text-muted-foreground"
        >
          <MoreHorizontal class="size-4" />
        </div>

        <!-- Page button -->
        <Button
          v-else
          :variant="page === currentPage ? 'default' : 'outline'"
          size="icon"
          class="size-8 text-xs"
          @click="emit('setPage', page)"
        >
          {{ page }}
        </Button>
      </template>

      <!-- Next -->
      <Button
        variant="outline"
        size="icon"
        class="size-8"
        :disabled="currentPage === totalPages"
        @click="emit('next')"
      >
        <ChevronRight class="size-4" />
      </Button>
    </div>
  </div>
</template>

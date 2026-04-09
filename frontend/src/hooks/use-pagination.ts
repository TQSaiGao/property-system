import { computed, ref, watch } from "vue";
import type { Ref } from "vue";

export function usePagination(total: Ref<number>, pageSize = 10) {
  const currentPage = ref(1);

  const totalPages = computed(() => Math.max(1, Math.ceil(total.value / pageSize)));

  // Reset to page 1 whenever the dataset changes (e.g. search filter applied)
  watch(total, () => {
    currentPage.value = 1;
  });

  function setPage(page: number) {
    const clamped = Math.max(1, Math.min(page, totalPages.value));
    currentPage.value = clamped;
  }

  const start = computed(() => (currentPage.value - 1) * pageSize);
  const end = computed(() => Math.min(start.value + pageSize, total.value));

  // Visible page numbers with ellipsis markers (null = ellipsis)
  const pageNumbers = computed<(number | null)[]>(() => {
    const total = totalPages.value;
    const cur = currentPage.value;

    if (total <= 7) {
      return Array.from({ length: total }, (_, i) => i + 1);
    }

    const pages: (number | null)[] = [1];

    if (cur > 3) pages.push(null); // left ellipsis

    const rangeStart = Math.max(2, cur - 1);
    const rangeEnd = Math.min(total - 1, cur + 1);

    for (let i = rangeStart; i <= rangeEnd; i++) {
      pages.push(i);
    }

    if (cur < total - 2) pages.push(null); // right ellipsis

    pages.push(total);
    return pages;
  });

  return {
    currentPage,
    totalPages,
    pageSize,
    start,
    end,
    pageNumbers,
    setPage,
    prev: () => setPage(currentPage.value - 1),
    next: () => setPage(currentPage.value + 1),
  };
}

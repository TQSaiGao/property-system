import {
  getMyFees,
  getMyRepairs,
  searchAnnouncements,
  type AnnouncementResponse,
  type FeeResponse,
  type RepairResponse,
} from "@/client";
import { useQuery } from "@tanstack/vue-query";
import { computed, type Ref } from "vue";
import { USER_FEES_QUERY_KEY } from "./use-user-fees";
import { USER_REPAIRS_QUERY_KEY } from "./use-user-repairs";

export type SearchResultType = "announcement" | "repair" | "fee";

export type SearchResultItem = {
  id: number;
  type: SearchResultType;
  title: string;
  /** 公告为原始 HTML，其余为纯文本 */
  content: string;
  createdAt?: string;
};

export const useSearch = (keyword: Ref<string>) => {
  const hasKeyword = computed(() => keyword.value.trim().length > 0);

  // 公告：后端支持 q 参数 LIKE 搜索，keyword 变化时重新请求
  const announcementsQuery = useQuery({
    queryKey: computed(() => ["search", "announcements", keyword.value.trim()]),
    queryFn: async () => {
      const res = await searchAnnouncements({ query: { q: keyword.value.trim(), semantic: true } });
      return (res.data ?? []) as AnnouncementResponse[];
    },
    enabled: hasKeyword,
  });

  // 报修：拉全量（可复用缓存），客户端 includes 过滤
  const repairsQuery = useQuery({
    queryKey: [USER_REPAIRS_QUERY_KEY],
    queryFn: async () => {
      const res = await getMyRepairs();
      return (res.data ?? []) as RepairResponse[];
    },
    enabled: hasKeyword,
  });

  // 费用：同上
  const feesQuery = useQuery({
    queryKey: [USER_FEES_QUERY_KEY],
    queryFn: async () => {
      const res = await getMyFees();
      return (res.data ?? []) as FeeResponse[];
    },
    enabled: hasKeyword,
  });

  const isLoading = computed(
    () =>
      announcementsQuery.isFetching.value ||
      repairsQuery.isPending.value ||
      feesQuery.isPending.value,
  );

  function matches(text: string) {
    return text.toLowerCase().includes(keyword.value.trim().toLowerCase());
  }

  const results = computed<SearchResultItem[]>(() => {
    if (!hasKeyword.value) return [];

    const anns: SearchResultItem[] = (announcementsQuery.data.value ?? []).map((item) => ({
      id: item.id,
      type: "announcement" as const,
      title: item.title,
      content: item.content ?? "",
      createdAt: item.createdAt,
    }));

    const repairs: SearchResultItem[] = (repairsQuery.data.value ?? [])
      .filter((item) => matches(`${item.title} ${item.description ?? ""}`))
      .map((item) => ({
        id: item.id,
        type: "repair" as const,
        title: item.title,
        content: item.description ?? "",
        createdAt: item.createdAt,
      }));

    const fees: SearchResultItem[] = (feesQuery.data.value ?? [])
      .filter((item) => matches(`${item.feeType} ${item.description ?? ""}`))
      .map((item) => ({
        id: item.id,
        type: "fee" as const,
        title: item.feeType,
        content: `金额：¥${Number(item.amount).toFixed(2)} · 状态：${item.status}`,
        createdAt: item.dueDate,
      }));

    return [...anns, ...repairs, ...fees];
  });

  return { results, isLoading };
};

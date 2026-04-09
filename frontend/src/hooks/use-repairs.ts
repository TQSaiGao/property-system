import {
  createRepair,
  deleteRepair,
  getAllRepairs,
  updateRepair,
  type CreateRepairRequest,
  type UpdateRepairRequest,
} from "@/client";
import { useMutation, useQuery, useQueryClient } from "@tanstack/vue-query";
import type { Ref } from "vue";

export const REPAIRS_QUERY_KEY = "repairs";

export const useRepairs = (keyword?: Ref<string>) => {
  const queryClient = useQueryClient();

  const repairs = useQuery({
    queryKey: [REPAIRS_QUERY_KEY, keyword],
    queryFn: async () => {
      const kw = keyword?.value?.trim();
      const res = await getAllRepairs(kw ? { query: { keyword: kw } } : undefined);

      return res.data ?? [];
    },
  });

  const createRepairMutation = useMutation({
    mutationFn: async (body: CreateRepairRequest) => {
      return await createRepair({ body });
    },
    onSuccess: () => queryClient.invalidateQueries({ queryKey: [REPAIRS_QUERY_KEY] }),
  });

  const updateRepairMutation = useMutation({
    mutationFn: async ({ id, body }: { id: number; body: UpdateRepairRequest }) => {
      return await updateRepair({ path: { id }, body });
    },
    onSuccess: () => queryClient.invalidateQueries({ queryKey: [REPAIRS_QUERY_KEY] }),
  });

  const deleteRepairMutation = useMutation({
    mutationFn: async (id: number) => {
      return await deleteRepair({ path: { id } });
    },
    onSuccess: () => queryClient.invalidateQueries({ queryKey: [REPAIRS_QUERY_KEY] }),
  });

  return {
    repairs,
    createRepair: createRepairMutation,
    updateRepair: updateRepairMutation,
    deleteRepair: deleteRepairMutation,
  };
};

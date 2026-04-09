import {
  createFee,
  deleteFee,
  getAllFees,
  updateFee,
  type CreateFeeRequest,
  type UpdateFeeRequest,
} from "@/client";
import { useMutation, useQuery, useQueryClient } from "@tanstack/vue-query";
import type { Ref } from "vue";

export const FEES_QUERY_KEY = "fees";

export const useFees = (keyword?: Ref<string>) => {
  const queryClient = useQueryClient();

  const fees = useQuery({
    queryKey: [FEES_QUERY_KEY, keyword],
    queryFn: async () => {
      const kw = keyword?.value?.trim();
      const res = await getAllFees(kw ? { query: { keyword: kw } } : undefined);

      return res.data ?? [];
    },
  });

  const createFeeMutation = useMutation({
    mutationFn: async (body: CreateFeeRequest) => {
      return await createFee({ body });
    },
    onSuccess: () => queryClient.invalidateQueries({ queryKey: [FEES_QUERY_KEY] }),
  });

  const updateFeeMutation = useMutation({
    mutationFn: async ({ id, body }: { id: number; body: UpdateFeeRequest }) => {
      return await updateFee({ path: { id }, body });
    },
    onSuccess: () => queryClient.invalidateQueries({ queryKey: [FEES_QUERY_KEY] }),
  });

  const deleteFeeMutation = useMutation({
    mutationFn: async (id: number) => {
      return await deleteFee({ path: { id } });
    },
    onSuccess: () => queryClient.invalidateQueries({ queryKey: [FEES_QUERY_KEY] }),
  });

  return {
    fees,
    createFee: createFeeMutation,
    updateFee: updateFeeMutation,
    deleteFee: deleteFeeMutation,
  };
};

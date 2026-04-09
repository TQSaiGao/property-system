import { getMyFees, payMyFee, type FeeResponse } from "@/client";
import { useMutation, useQuery, useQueryClient } from "@tanstack/vue-query";

export const USER_FEES_QUERY_KEY = "user-fees";

export type { FeeResponse };

export const useUserFees = () => {
  const queryClient = useQueryClient();

  const fees = useQuery({
    queryKey: [USER_FEES_QUERY_KEY],
    queryFn: async () => {
      const res = await getMyFees();
      return (res.data ?? []) as FeeResponse[];
    },
  });

  const payFeeMutation = useMutation({
    mutationFn: async (id: number) => {
      const res = await payMyFee({ path: { id } });
      return res.data as FeeResponse;
    },
    onSuccess: () => queryClient.invalidateQueries({ queryKey: [USER_FEES_QUERY_KEY] }),
  });

  return { fees, payFee: payFeeMutation };
};

import {
  getMyRepairs,
  rateMyRepair,
  submitMyRepair,
  uploadImageUser,
  type RateRepairRequest,
  type RepairResponse,
  type SubmitRepairRequest,
} from "@/client";
import { useMutation, useQuery, useQueryClient } from "@tanstack/vue-query";

export const USER_REPAIRS_QUERY_KEY = "user-repairs";

export type { RepairResponse };

export const useUserRepairs = () => {
  const queryClient = useQueryClient();

  const repairs = useQuery({
    queryKey: [USER_REPAIRS_QUERY_KEY],
    queryFn: async () => {
      const res = await getMyRepairs();
      return (res.data ?? []) as RepairResponse[];
    },
  });

  const rateRepairMutation = useMutation({
    mutationFn: async ({ id, body }: { id: number; body: RateRepairRequest }) => {
      const res = await rateMyRepair({ path: { id }, body });
      return res.data as RepairResponse;
    },
    onSuccess: () => queryClient.invalidateQueries({ queryKey: [USER_REPAIRS_QUERY_KEY] }),
  });

  const submitRepairMutation = useMutation({
    mutationFn: async (body: SubmitRepairRequest) => {
      const res = await submitMyRepair({ body });
      return res.data as RepairResponse;
    },
    onSuccess: () => queryClient.invalidateQueries({ queryKey: [USER_REPAIRS_QUERY_KEY] }),
  });

  const uploadImageMutation = useMutation({
    mutationFn: async (file: File) => {
      const res = await uploadImageUser({ body: { file } });
      if (res.error) throw res.error;
      return res.data as { id: number; url: string };
    },
  });

  return {
    repairs,
    rateRepair: rateRepairMutation,
    submitRepair: submitRepairMutation,
    uploadImage: uploadImageMutation,
  };
};

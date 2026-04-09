import { getMyProfile, updateMyProfile } from "@/client";
import { useMutation, useQuery, useQueryClient } from "@tanstack/vue-query";

import { useAuth } from "./use-auth";

export const PROFILE_QUERY_KEY = "profile";

export const useProfile = () => {
  const { authStorage } = useAuth();
  const queryClient = useQueryClient();

  const profile = useQuery({
    queryKey: [PROFILE_QUERY_KEY],
    queryFn: async () => {
      const res = await getMyProfile();
      return res.data ?? null;
    },
    enabled: () => !!authStorage.value?.token,
  });

  const updateProfile = useMutation({
    mutationFn: async (body: { email?: string; firstName?: string; lastName?: string }) => {
      return await updateMyProfile({ body });
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: [PROFILE_QUERY_KEY] });
    },
  });

  return { profile, updateProfile };
};

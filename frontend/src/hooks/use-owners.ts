import {
  bindOwnerToUser as bindOwnerToUserApi,
  createOwner,
  deleteOwner,
  getAllOwners,
  unbindOwner as unbindOwnerApi,
  updateOwner,
  type CreateOwnerRequest,
  type UpdateOwnerRequest,
} from "@/client";
import { HOUSES_QUERY_KEY } from "@/hooks/use-houses";
import { useMutation, useQuery, useQueryClient } from "@tanstack/vue-query";
import type { Ref } from "vue";

export const OWNERS_QUERY_KEY = "owners";

export const useOwners = (keyword?: Ref<string>) => {
  const queryClient = useQueryClient();

  const owners = useQuery({
    queryKey: [OWNERS_QUERY_KEY, keyword],
    queryFn: async () => {
      const kw = keyword?.value?.trim();
      const res = await getAllOwners(kw ? { query: { keyword: kw } } : undefined);

      return res.data ?? [];
    },
  });

  const invalidateAll = () => {
    queryClient.invalidateQueries({ queryKey: [OWNERS_QUERY_KEY] });
    queryClient.invalidateQueries({ queryKey: [HOUSES_QUERY_KEY] });
  };

  const createOwnerMutation = useMutation({
    mutationFn: async (body: CreateOwnerRequest) => {
      return await createOwner({ body });
    },
    onSuccess: invalidateAll,
  });

  const updateOwnerMutation = useMutation({
    mutationFn: async ({ id, body }: { id: number; body: UpdateOwnerRequest }) => {
      return await updateOwner({ path: { id }, body });
    },
    onSuccess: invalidateAll,
  });

  const deleteOwnerMutation = useMutation({
    mutationFn: async (id: number) => {
      return await deleteOwner({ path: { id } });
    },
    onSuccess: invalidateAll,
  });

  const bindOwnerToUserMutation = useMutation({
    mutationFn: async ({ id, userId }: { id: number; userId: number }) => {
      return await bindOwnerToUserApi({ path: { id, userId } });
    },
    onSuccess: () => queryClient.invalidateQueries({ queryKey: [OWNERS_QUERY_KEY] }),
  });

  const unbindOwnerMutation = useMutation({
    mutationFn: async (id: number) => {
      return await unbindOwnerApi({ path: { id } });
    },
    onSuccess: () => queryClient.invalidateQueries({ queryKey: [OWNERS_QUERY_KEY] }),
  });

  return {
    owners,
    createOwner: createOwnerMutation,
    updateOwner: updateOwnerMutation,
    deleteOwner: deleteOwnerMutation,
    bindOwnerToUser: bindOwnerToUserMutation,
    unbindOwner: unbindOwnerMutation,
  };
};

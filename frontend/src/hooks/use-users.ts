import {
  deleteUser as deleteUserApi,
  getAllUsers,
  register as registerApi,
  updateUser as updateUserApi,
  type RegisterRequest,
  type UpdateUserRequest,
} from "@/client";
import { useMutation, useQuery, useQueryClient } from "@tanstack/vue-query";
import type { Ref } from "vue";

export const USERS_QUERY_KEY = "users";

export const useUsers = (keyword?: Ref<string>) => {
  const queryClient = useQueryClient();

  const users = useQuery({
    queryKey: [USERS_QUERY_KEY, keyword],
    queryFn: async () => {
      const kw = keyword?.value?.trim();
      const res = await getAllUsers(kw ? { query: { keyword: kw } } : undefined);

      return res.data ?? [];
    },
  });

  const createUser = useMutation({
    mutationFn: async (body: RegisterRequest) => {
      const res = await registerApi({ body });
      return res;
    },
    onSuccess: () => queryClient.invalidateQueries({ queryKey: [USERS_QUERY_KEY] }),
  });

  const updateUser = useMutation({
    mutationFn: async ({ id, body }: { id: number; body: UpdateUserRequest }) => {
      const res = await updateUserApi({ path: { id }, body });
      return res;
    },
    onSuccess: () => queryClient.invalidateQueries({ queryKey: [USERS_QUERY_KEY] }),
  });

  const deleteUser = useMutation({
    mutationFn: async (id: number) => {
      const res = await deleteUserApi({ path: { id } });
      return res;
    },
    onSuccess: () => queryClient.invalidateQueries({ queryKey: [USERS_QUERY_KEY] }),
  });

  return { users, createUser, updateUser, deleteUser };
};

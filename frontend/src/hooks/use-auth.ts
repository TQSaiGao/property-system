import {
  login as loginApi,
  refreshToken as refreshTokenApi,
  logout as logoutApi,
  type LoginRequest,
  type AuthResponse,
} from "@/client";
import { AUTH_REFRESH_QUERY_KEY, AUTH_STORAGE_KEY } from "@/consts";
import { useMutation, useQuery } from "@tanstack/vue-query";
import { StorageSerializers, useStorage } from "@vueuse/core";
import { computed } from "vue";

export const useAuth = () => {
  const authStorage = useStorage<AuthResponse | null>(AUTH_STORAGE_KEY, null, localStorage, {
    mergeDefaults: true,
    serializer: StorageSerializers.object,
  });

  const login = useMutation({
    mutationFn: async (body: LoginRequest) => {
      const response = await loginApi({
        body,
      });

      if (response.data) {
        authStorage.value = response.data;
      }

      return response;
    },
  });

  const logout = useMutation({
    mutationFn: async () => {
      const response = await logoutApi();

      if (response.data) {
        authStorage.value = null;
      }

      return response;
    },
  });

  const refresh = useQuery({
    queryKey: [AUTH_REFRESH_QUERY_KEY],
    enabled: computed(() => Boolean(authStorage.value?.refreshToken)),
    queryFn: async () => {
      if (!authStorage.value?.refreshToken) {
        return null;
      }

      const response = await refreshTokenApi({
        body: {
          refreshToken: authStorage.value.refreshToken,
        },
      });

      if (response.data) {
        authStorage.value = {
          ...authStorage.value,
          ...response.data,
        };
      }

      if (response.error) {
        authStorage.value = null;
      }

      return response;
    },
    staleTime: 5 * 60 * 1000,
    retry: false,
    refetchOnWindowFocus: false,
  });

  const isAuthenticated = computed(() => authStorage.value !== null);

  return {
    isAuthenticated,
    authStorage,
    login,
    logout,
    refresh,
  };
};

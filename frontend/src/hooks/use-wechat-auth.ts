import { wechatCallback } from "@/client";
import { AUTH_STORAGE_KEY } from "@/consts";
import type { AuthResponse } from "@/client";
import { useMutation } from "@tanstack/vue-query";
import { StorageSerializers, useStorage } from "@vueuse/core";

export const useWechatAuth = () => {
  const authStorage = useStorage<AuthResponse | null>(AUTH_STORAGE_KEY, null, localStorage, {
    mergeDefaults: true,
    serializer: StorageSerializers.object,
  });

  const exchangeCode = useMutation({
    mutationFn: async (code: string) => {
      const response = await wechatCallback({ query: { code } });
      if (response.data) {
        authStorage.value = response.data;
      }
      return response;
    },
  });

  return { exchangeCode };
};

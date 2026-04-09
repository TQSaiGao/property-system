import { getConfig, setConfig } from "@/client";
import { APP_CONFIG_QUERY_KEY } from "@/consts";
import { useMutation, useQuery, useQueryClient } from "@tanstack/vue-query";
import { computed } from "vue";

export const useAppConfig = () => {
  const queryClient = useQueryClient();

  const query = useQuery({
    queryKey: [APP_CONFIG_QUERY_KEY],
    queryFn: async () => {
      return await getConfig();
    },
    staleTime: 5 * 60 * 1000, // 5 minutes
  });

  const config = computed(() => query.data.value?.data);

  const updateConfig = useMutation({
    mutationFn: (params: { key: string; value: boolean }) =>
      setConfig({
        path: { key: params.key },
        body: { value: String(params.value) },
      }),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: [APP_CONFIG_QUERY_KEY] }),
  });

  return {
    config,
    query,
    updateConfig,
  };
};

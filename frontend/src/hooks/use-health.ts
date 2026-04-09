import { health as healthApi } from "@/client";
import { HEALTH_QUERY_KEY } from "@/consts";
import { formatError } from "@/utils/fmt";
import { useQuery } from "@tanstack/vue-query";
import { computed } from "vue";

export const useHealth = () => {
  const health = useQuery({
    queryKey: [HEALTH_QUERY_KEY],
    queryFn: async () => {
      const response = await healthApi();

      if (response.error) {
        throw new Error(formatError(response.error));
      }

      return response.data;
    },
    refetchInterval: 60_000,
  });

  const isHealthy = computed(() => health.data.value !== null);

  return {
    isHealthy,
    health,
  };
};

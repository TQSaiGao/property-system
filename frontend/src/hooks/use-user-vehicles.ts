import { getMyVehicles } from "@/client";
import { useQuery } from "@tanstack/vue-query";

export const USER_VEHICLES_QUERY_KEY = "user-vehicles";

export const useUserVehicles = () => {
  const vehicles = useQuery({
    queryKey: [USER_VEHICLES_QUERY_KEY],
    queryFn: async () => {
      const res = await getMyVehicles();
      return res.data ?? [];
    },
  });

  return { vehicles };
};

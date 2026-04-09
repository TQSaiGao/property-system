import {
  createVehicle,
  deleteVehicle,
  getAllVehicles,
  updateVehicle,
  type CreateVehicleRequest,
  type UpdateVehicleRequest,
} from "@/client";
import { useMutation, useQuery, useQueryClient } from "@tanstack/vue-query";
import type { Ref } from "vue";

export const VEHICLES_QUERY_KEY = "vehicles";

export const useVehicles = (keyword?: Ref<string>) => {
  const queryClient = useQueryClient();

  const vehicles = useQuery({
    queryKey: [VEHICLES_QUERY_KEY, keyword],
    queryFn: async () => {
      const kw = keyword?.value?.trim();
      const res = await getAllVehicles(kw ? { query: { keyword: kw } } : undefined);
      return res.data ?? [];
    },
  });

  const createVehicleMutation = useMutation({
    mutationFn: async (body: CreateVehicleRequest) => {
      return await createVehicle({ body });
    },
    onSuccess: () => queryClient.invalidateQueries({ queryKey: [VEHICLES_QUERY_KEY] }),
  });

  const updateVehicleMutation = useMutation({
    mutationFn: async ({ id, body }: { id: number; body: UpdateVehicleRequest }) => {
      return await updateVehicle({ path: { id }, body });
    },
    onSuccess: () => queryClient.invalidateQueries({ queryKey: [VEHICLES_QUERY_KEY] }),
  });

  const deleteVehicleMutation = useMutation({
    mutationFn: async (id: number) => {
      return await deleteVehicle({ path: { id } });
    },
    onSuccess: () => queryClient.invalidateQueries({ queryKey: [VEHICLES_QUERY_KEY] }),
  });

  return {
    vehicles,
    createVehicle: createVehicleMutation,
    updateVehicle: updateVehicleMutation,
    deleteVehicle: deleteVehicleMutation,
  };
};

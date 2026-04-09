import {
  createBuilding,
  deleteBuilding,
  getAllBuildings,
  updateBuilding,
  type CreateBuildingRequest,
  type UpdateBuildingRequest,
} from "@/client";
import { useMutation, useQuery, useQueryClient } from "@tanstack/vue-query";
import type { Ref } from "vue";

export const BUILDINGS_QUERY_KEY = "buildings";

export const useBuildings = (keyword?: Ref<string>) => {
  const queryClient = useQueryClient();

  const buildings = useQuery({
    queryKey: [BUILDINGS_QUERY_KEY, keyword],
    queryFn: async () => {
      const kw = keyword?.value?.trim();
      const res = await getAllBuildings(kw ? { query: { keyword: kw } } : undefined);

      return res.data ?? [];
    },
  });

  const createBuildingMutation = useMutation({
    mutationFn: async (body: CreateBuildingRequest) => {
      return await createBuilding({ body });
    },
    onSuccess: () => queryClient.invalidateQueries({ queryKey: [BUILDINGS_QUERY_KEY] }),
  });

  const updateBuildingMutation = useMutation({
    mutationFn: async ({ id, body }: { id: number; body: UpdateBuildingRequest }) => {
      return await updateBuilding({ path: { id }, body });
    },
    onSuccess: () => queryClient.invalidateQueries({ queryKey: [BUILDINGS_QUERY_KEY] }),
  });

  const deleteBuildingMutation = useMutation({
    mutationFn: async (id: number) => {
      return await deleteBuilding({ path: { id } });
    },
    onSuccess: () => queryClient.invalidateQueries({ queryKey: [BUILDINGS_QUERY_KEY] }),
  });

  return {
    buildings,
    createBuilding: createBuildingMutation,
    updateBuilding: updateBuildingMutation,
    deleteBuilding: deleteBuildingMutation,
  };
};

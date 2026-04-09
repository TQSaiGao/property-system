import {
  generateHouses,
  getHousesByBuilding,
  updateHouse,
  type GenerateHousesRequest,
  type HouseResponse,
  type UpdateHouseRequest,
} from "@/client";
import { useMutation, useQuery, useQueryClient } from "@tanstack/vue-query";
import { computed, type Ref } from "vue";

export const HOUSES_QUERY_KEY = "houses";

export const useHouses = (buildingId?: Ref<number | undefined>, vacantOnly?: Ref<boolean>) => {
  const queryClient = useQueryClient();
  const normalizedBuildingId = computed(() => buildingId?.value);

  const houses = useQuery({
    queryKey: [HOUSES_QUERY_KEY, normalizedBuildingId, vacantOnly],
    queryFn: async () => {
      const id = normalizedBuildingId.value;
      if (!id) return [];
      const res = await getHousesByBuilding({
        path: { buildingId: id },
        query: vacantOnly?.value ? { vacantOnly: true } : undefined,
      });
      return (res.data ?? []) as HouseResponse[];
    },
    enabled: () => !!normalizedBuildingId.value,
  });

  const updateHouseMutation = useMutation({
    mutationFn: async ({ id, body }: { id: number; body: UpdateHouseRequest }) => {
      return await updateHouse({ path: { id }, body });
    },
    onSuccess: () => queryClient.invalidateQueries({ queryKey: [HOUSES_QUERY_KEY] }),
  });

  const generateHousesMutation = useMutation({
    mutationFn: async ({
      buildingId: bId,
      body,
    }: {
      buildingId: number;
      body: GenerateHousesRequest;
    }) => {
      return await generateHouses({ path: { buildingId: bId }, body });
    },
    onSuccess: () => queryClient.invalidateQueries({ queryKey: [HOUSES_QUERY_KEY] }),
  });

  return {
    houses,
    updateHouse: updateHouseMutation,
    generateHouses: generateHousesMutation,
  };
};

import {
  createAnnouncement,
  deleteAnnouncement,
  getAllAnnouncements,
  updateAnnouncement,
  type CreateAnnouncementRequest,
  type UpdateAnnouncementRequest,
} from "@/client";
import { useMutation, useQuery, useQueryClient } from "@tanstack/vue-query";
import type { Ref } from "vue";

export const ANNOUNCEMENTS_QUERY_KEY = "announcements";

export const useAnnouncements = (keyword?: Ref<string>) => {
  const queryClient = useQueryClient();

  const announcements = useQuery({
    queryKey: [ANNOUNCEMENTS_QUERY_KEY, keyword],
    queryFn: async () => {
      const kw = keyword?.value?.trim();
      const res = await getAllAnnouncements(kw ? { query: { keyword: kw } } : undefined);

      return res.data ?? [];
    },
  });

  const createAnnouncementMutation = useMutation({
    mutationFn: async (body: CreateAnnouncementRequest) => {
      return await createAnnouncement({ body });
    },
    onSuccess: () => queryClient.invalidateQueries({ queryKey: [ANNOUNCEMENTS_QUERY_KEY] }),
  });

  const updateAnnouncementMutation = useMutation({
    mutationFn: async ({ id, body }: { id: number; body: UpdateAnnouncementRequest }) => {
      return await updateAnnouncement({ path: { id }, body });
    },
    onSuccess: () => queryClient.invalidateQueries({ queryKey: [ANNOUNCEMENTS_QUERY_KEY] }),
  });

  const deleteAnnouncementMutation = useMutation({
    mutationFn: async (id: number) => {
      return await deleteAnnouncement({ path: { id } });
    },
    onSuccess: () => queryClient.invalidateQueries({ queryKey: [ANNOUNCEMENTS_QUERY_KEY] }),
  });

  return {
    announcements,
    createAnnouncement: createAnnouncementMutation,
    updateAnnouncement: updateAnnouncementMutation,
    deleteAnnouncement: deleteAnnouncementMutation,
  };
};

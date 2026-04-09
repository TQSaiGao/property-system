import {
  closeSurvey,
  createSurvey,
  deleteSurvey,
  getAllSurveys,
  getMySurveys,
  updateSurvey,
  vote,
  type CreateSurveyRequest,
  type UpdateSurveyRequest,
} from "@/client";
import { useMutation, useQuery, useQueryClient } from "@tanstack/vue-query";

export const SURVEYS_QUERY_KEY = "surveys";
export const MY_SURVEYS_QUERY_KEY = "my-surveys";

export const useSurveys = () => {
  const queryClient = useQueryClient();

  const surveys = useQuery({
    queryKey: [SURVEYS_QUERY_KEY],
    queryFn: async () => {
      const res = await getAllSurveys();
      return res.data ?? [];
    },
  });

  const createSurveyMutation = useMutation({
    mutationFn: async (body: CreateSurveyRequest) => {
      return await createSurvey({ body });
    },
    onSuccess: () => queryClient.invalidateQueries({ queryKey: [SURVEYS_QUERY_KEY] }),
  });

  const updateSurveyMutation = useMutation({
    mutationFn: async ({ id, body }: { id: number; body: UpdateSurveyRequest }) => {
      return await updateSurvey({ path: { id }, body });
    },
    onSuccess: () => queryClient.invalidateQueries({ queryKey: [SURVEYS_QUERY_KEY] }),
  });

  const closeSurveyMutation = useMutation({
    mutationFn: async (id: number) => {
      return await closeSurvey({ path: { id } });
    },
    onSuccess: () => queryClient.invalidateQueries({ queryKey: [SURVEYS_QUERY_KEY] }),
  });

  const deleteSurveyMutation = useMutation({
    mutationFn: async (id: number) => {
      return await deleteSurvey({ path: { id } });
    },
    onSuccess: () => queryClient.invalidateQueries({ queryKey: [SURVEYS_QUERY_KEY] }),
  });

  return {
    surveys,
    createSurvey: createSurveyMutation,
    updateSurvey: updateSurveyMutation,
    closeSurvey: closeSurveyMutation,
    deleteSurvey: deleteSurveyMutation,
  };
};

export const useUserSurveys = () => {
  const queryClient = useQueryClient();

  const surveys = useQuery({
    queryKey: [MY_SURVEYS_QUERY_KEY],
    queryFn: async () => {
      const res = await getMySurveys();
      return res.data ?? [];
    },
  });

  const castVoteMutation = useMutation({
    mutationFn: async ({ surveyId, optionId }: { surveyId: number; optionId: number }) => {
      return await vote({ path: { id: surveyId }, body: { optionId } });
    },
    onSuccess: () => queryClient.invalidateQueries({ queryKey: [MY_SURVEYS_QUERY_KEY] }),
  });

  return {
    surveys,
    castVote: castVoteMutation,
  };
};

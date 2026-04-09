<script setup lang="ts">
import type {
  SurveyOptionResponse as ClientSurveyOptionResponse,
  SurveyResponse as ClientSurveyResponse,
} from "@/client";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Skeleton } from "@/components/ui/skeleton";
import { BarChart2, Pencil, Trash2, XCircle } from "lucide-vue-next";

export type SurveyOption = ClientSurveyOptionResponse;
export type SurveyResponse = ClientSurveyResponse;

defineProps<{
  surveys: SurveyResponse[];
  loading: boolean;
}>();

const emit = defineEmits<{
  edit: [survey: SurveyResponse];
  delete: [survey: SurveyResponse];
  close: [survey: SurveyResponse];
  results: [survey: SurveyResponse];
}>();

function formatDate(date?: string) {
  if (!date) return "—";
  return new Date(date).toLocaleDateString();
}
</script>

<template>
  <div class="overflow-hidden">
    <div class="overflow-x-auto">
      <table class="w-full text-sm">
        <thead class="bg-muted/50 border-b">
          <tr>
            <th
              class="px-4 py-3 text-left text-xs font-semibold text-muted-foreground uppercase tracking-wide w-16"
            >
              {{ $t("admin.survey.columns.id") }}
            </th>
            <th
              class="px-4 py-3 text-left text-xs font-semibold text-muted-foreground uppercase tracking-wide"
            >
              {{ $t("admin.survey.columns.title") }}
            </th>
            <th
              class="px-4 py-3 text-left text-xs font-semibold text-muted-foreground uppercase tracking-wide w-24"
            >
              {{ $t("admin.survey.columns.type") }}
            </th>
            <th
              class="px-4 py-3 text-left text-xs font-semibold text-muted-foreground uppercase tracking-wide w-24"
            >
              {{ $t("admin.survey.columns.status") }}
            </th>
            <th
              class="px-4 py-3 text-left text-xs font-semibold text-muted-foreground uppercase tracking-wide w-32"
            >
              {{ $t("admin.survey.columns.end-at") }}
            </th>
            <th
              class="px-4 py-3 text-left text-xs font-semibold text-muted-foreground uppercase tracking-wide w-24"
            >
              {{ $t("admin.survey.columns.responses") }}
            </th>
            <th
              class="px-4 py-3 text-right text-xs font-semibold text-muted-foreground uppercase tracking-wide w-36"
            >
              {{ $t("admin.survey.columns.actions") }}
            </th>
          </tr>
        </thead>
        <tbody class="divide-y">
          <template v-if="loading">
            <tr v-for="i in 6" :key="i">
              <td v-for="j in 7" :key="j" class="px-4 py-3">
                <Skeleton class="h-4 w-full" />
              </td>
            </tr>
          </template>

          <tr v-else-if="surveys.length === 0">
            <td colspan="7" class="px-4 py-12 text-center text-muted-foreground">
              {{ $t("admin.survey.no-data") }}
            </td>
          </tr>

          <tr
            v-else
            v-for="survey in surveys"
            :key="survey.id"
            class="hover:bg-muted/30 transition-colors"
          >
            <td class="px-4 py-3">
              <span
                class="text-muted-foreground font-mono text-xs bg-muted/60 px-1.5 py-0.5 rounded"
                >{{ survey.id }}</span
              >
            </td>
            <td class="px-4 py-3 font-medium max-w-xs truncate">{{ survey.title }}</td>
            <td class="px-4 py-3">
              <Badge variant="outline" class="text-xs">
                {{
                  survey.type === "VOTE"
                    ? $t("admin.survey.type.vote")
                    : $t("admin.survey.type.survey")
                }}
              </Badge>
            </td>
            <td class="px-4 py-3">
              <Badge
                :variant="survey.status === 'ACTIVE' ? 'default' : 'secondary'"
                class="text-xs"
              >
                {{
                  survey.status === "ACTIVE"
                    ? $t("admin.survey.status.active")
                    : $t("admin.survey.status.closed")
                }}
              </Badge>
            </td>
            <td class="px-4 py-3 text-muted-foreground text-xs">{{ formatDate(survey.endAt) }}</td>
            <td class="px-4 py-3 text-muted-foreground">{{ survey.responseCount ?? 0 }}</td>
            <td class="px-4 py-3">
              <div class="flex items-center justify-end gap-1">
                <Button
                  variant="ghost"
                  size="icon"
                  class="size-8"
                  title="查看结果"
                  @click="emit('results', survey)"
                >
                  <BarChart2 class="size-3.5" />
                </Button>
                <Button
                  v-if="survey.status === 'ACTIVE'"
                  variant="ghost"
                  size="icon"
                  class="size-8 text-muted-foreground"
                  title="关闭投票"
                  @click="emit('close', survey)"
                >
                  <XCircle class="size-3.5" />
                </Button>
                <Button
                  variant="ghost"
                  size="icon"
                  class="size-8 hover:bg-primary/10 hover:text-primary"
                  @click="emit('edit', survey)"
                >
                  <Pencil class="size-3.5" />
                </Button>
                <Button
                  variant="ghost"
                  size="icon"
                  class="size-8 text-destructive hover:text-destructive hover:bg-destructive/10"
                  @click="emit('delete', survey)"
                >
                  <Trash2 class="size-3.5" />
                </Button>
              </div>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

<script setup lang="ts">
import type { UserSurveyResponse } from "@/client";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardFooter, CardHeader, CardTitle } from "@/components/ui/card";
import {
  Dialog,
  DialogContent,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/components/ui/dialog";
import { Skeleton } from "@/components/ui/skeleton";
import { useUserSurveys } from "@/hooks/use-surveys";
import { formatError } from "@/utils/fmt";
import { CalendarDays, Vote } from "lucide-vue-next";
import { computed, ref } from "vue";
import { useI18n } from "vue-i18n";
import { toast } from "vue-sonner";

const { t, locale } = useI18n();

const { surveys, castVote } = useUserSurveys();

const activeTab = ref<"ACTIVE" | "CLOSED">("ACTIVE");

const filteredSurveys = computed(() =>
  (surveys.data.value ?? []).filter((s) => s.status === activeTab.value),
);

function fmtDate(s?: string) {
  if (!s) return "—";
  return new Date(s).toLocaleDateString(locale.value);
}

// Vote dialog
const voteTarget = ref<UserSurveyResponse | null>(null);
const selectedOptionId = ref<number | null>(null);

function openVote(survey: UserSurveyResponse) {
  voteTarget.value = survey;
  selectedOptionId.value = survey.myOptionId ?? null;
}

async function submitVote() {
  if (!voteTarget.value || !selectedOptionId.value) return;
  try {
    await castVote.mutateAsync({ surveyId: voteTarget.value.id, optionId: selectedOptionId.value });
    toast.success(t("user-surveys.vote-success"));
    voteTarget.value = null;
  } catch (error) {
    toast.error(formatError(error));
  }
}

function votePercent(voteCount: number, total: number): number {
  if (!total || !voteCount) return 0;
  return Math.round((voteCount / total) * 100);
}
</script>

<template>
  <div class="flex flex-col gap-6 p-6 max-w-7xl mx-auto w-full">
    <div
      class="rounded-xl border border-purple-200/60 bg-gradient-to-br from-purple-50/60 via-background to-background p-6 dark:border-purple-500/20 dark:from-purple-500/10"
    >
      <div class="flex items-center gap-3">
        <div
          class="flex size-10 items-center justify-center rounded-xl bg-purple-50 dark:bg-purple-500/20"
        >
          <Vote class="size-5 text-purple-600 dark:text-purple-400" />
        </div>
        <div>
          <h1 class="text-2xl font-bold tracking-tight">{{ $t("user-surveys.title") }}</h1>
          <p class="text-muted-foreground text-sm mt-0.5">{{ $t("user-surveys.description") }}</p>
        </div>
      </div>
    </div>

    <div class="flex gap-1 bg-muted/60 p-1 rounded-lg w-fit">
      <button
        class="px-4 py-1.5 text-sm font-medium rounded-md transition-all"
        :class="
          activeTab === 'ACTIVE'
            ? 'bg-background shadow-sm text-foreground'
            : 'text-muted-foreground hover:text-foreground'
        "
        @click="activeTab = 'ACTIVE'"
      >
        {{ $t("user-surveys.tab-active") }}
      </button>
      <button
        class="px-4 py-1.5 text-sm font-medium rounded-md transition-all"
        :class="
          activeTab === 'CLOSED'
            ? 'bg-background shadow-sm text-foreground'
            : 'text-muted-foreground hover:text-foreground'
        "
        @click="activeTab = 'CLOSED'"
      >
        {{ $t("user-surveys.tab-closed") }}
      </button>
    </div>

    <template v-if="surveys.isLoading.value">
      <div class="grid gap-4 sm:grid-cols-2">
        <Skeleton v-for="i in 4" :key="i" class="h-40 w-full rounded-lg" />
      </div>
    </template>

    <div
      v-else-if="filteredSurveys.length === 0"
      class="flex flex-col items-center justify-center py-16 gap-3 text-center"
    >
      <Vote class="size-12 text-muted-foreground/40" />
      <p class="text-muted-foreground">{{ $t("user-surveys.no-data") }}</p>
    </div>

    <div v-else class="grid gap-4 sm:grid-cols-2">
      <Card
        v-for="survey in filteredSurveys"
        :key="survey.id"
        class="flex flex-col overflow-hidden"
      >
        <div
          v-if="survey.status === 'ACTIVE'"
          class="h-0.5 bg-gradient-to-r from-primary/80 to-primary/20"
        />
        <CardHeader class="pb-2">
          <div class="flex items-start justify-between gap-2">
            <CardTitle class="text-base leading-snug">{{ survey.title }}</CardTitle>
            <Badge variant="outline" class="text-xs shrink-0">
              {{
                survey.type === "VOTE"
                  ? $t("user-surveys.type-vote")
                  : $t("user-surveys.type-survey")
              }}
            </Badge>
          </div>
          <p v-if="survey.description" class="text-sm text-muted-foreground">
            {{ survey.description }}
          </p>
        </CardHeader>

        <CardContent class="flex-1 pb-2">
          <div v-if="survey.myOptionId" class="space-y-2">
            <div v-for="option in survey.options" :key="option.id" class="space-y-1">
              <div class="flex justify-between text-xs">
                <span
                  :class="
                    option.id === survey.myOptionId
                      ? 'font-medium text-primary'
                      : 'text-muted-foreground'
                  "
                >
                  {{ option.content }}
                  <span v-if="option.id === survey.myOptionId"> ✓</span>
                </span>
                <span class="text-muted-foreground"
                  >{{ votePercent(option.voteCount, survey.totalVotes) }}%</span
                >
              </div>
              <div class="h-1.5 rounded-full bg-muted overflow-hidden">
                <div
                  class="h-full rounded-full transition-all"
                  :class="
                    option.id === survey.myOptionId
                      ? 'bg-gradient-to-r from-primary to-primary/70'
                      : 'bg-muted-foreground/30'
                  "
                  :style="{ width: `${votePercent(option.voteCount, survey.totalVotes)}%` }"
                />
              </div>
            </div>
          </div>

          <div v-else class="space-y-1.5">
            <p
              v-for="option in survey.options"
              :key="option.id"
              class="text-sm text-muted-foreground pl-2 border-l-2 border-muted"
            >
              {{ option.content }}
            </p>
          </div>
        </CardContent>

        <CardFooter class="pt-2 flex items-center justify-between">
          <div class="flex items-center gap-1 text-xs text-muted-foreground">
            <CalendarDays class="size-3.5" />
            {{ $t("user-surveys.ends-at", { date: fmtDate(survey.endAt) }) }}
          </div>

          <div v-if="survey.status === 'CLOSED'">
            <Badge variant="secondary" class="text-xs">{{ $t("user-surveys.closed-label") }}</Badge>
          </div>
          <div v-else-if="survey.myOptionId">
            <Badge variant="default" class="text-xs">{{ $t("user-surveys.voted") }}</Badge>
          </div>
          <Button v-else size="sm" @click="openVote(survey)">
            {{ $t("user-surveys.vote") }}
          </Button>
        </CardFooter>
      </Card>
    </div>
  </div>

  <Dialog
    :open="!!voteTarget"
    @update:open="
      (v) => {
        if (!v) voteTarget = null;
      }
    "
  >
    <DialogContent class="max-w-sm">
      <DialogHeader>
        <DialogTitle>{{ $t("user-surveys.vote-dialog-title") }}</DialogTitle>
        <p v-if="voteTarget" class="text-sm text-muted-foreground">{{ voteTarget.title }}</p>
      </DialogHeader>

      <div class="space-y-2">
        <label
          v-for="option in voteTarget?.options"
          :key="option.id"
          class="flex items-center gap-3 rounded-lg border p-3 cursor-pointer transition-colors hover:bg-muted/50"
          :class="selectedOptionId === option.id ? 'border-primary bg-primary/5' : ''"
        >
          <input
            type="radio"
            :value="option.id"
            v-model="selectedOptionId"
            class="accent-primary"
          />
          <span class="text-sm">{{ option.content }}</span>
        </label>
      </div>

      <DialogFooter>
        <Button variant="outline" @click="voteTarget = null">
          {{ $t("user-surveys.vote-cancel") }}
        </Button>
        <Button :disabled="!selectedOptionId || castVote.isPending.value" @click="submitVote">
          {{ $t("user-surveys.vote-submit") }}
        </Button>
      </DialogFooter>
    </DialogContent>
  </Dialog>
</template>

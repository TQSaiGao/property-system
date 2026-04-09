<script setup lang="ts">
import { Button } from "@/components/ui/button";
import { FormControl, FormField, FormItem, FormLabel, FormMessage } from "@/components/ui/form";
import { Input } from "@/components/ui/input";
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/components/ui/select";
import {
  Sheet,
  SheetContent,
  SheetDescription,
  SheetHeader,
  SheetTitle,
} from "@/components/ui/sheet";
import { zCreateSurveyRequest } from "@/client/zod.gen";
import { toTypedSchema } from "@vee-validate/zod";
import { Plus, Trash2 } from "lucide-vue-next";
import { useForm } from "vee-validate";
import { computed, ref, watch } from "vue";
import { useI18n } from "vue-i18n";
import z from "zod";

interface SurveyResponse {
  id: number;
  title: string;
  description?: string;
  type: string;
  status: string;
  endAt?: string;
  options?: Array<{ id: number; content: string; sortOrder: number }>;
}

const props = defineProps<{
  open: boolean;
  survey: SurveyResponse | null;
  loading: boolean;
}>();

const emit = defineEmits<{
  "update:open": [value: boolean];
  submit: [data: Record<string, unknown>];
}>();

const { t } = useI18n();

const isEdit = computed(() => !!props.survey);

const options = ref<string[]>(["", ""]);

function addOption() {
  options.value.push("");
}

function removeOption(index: number) {
  if (options.value.length > 2) {
    options.value.splice(index, 1);
  }
}

const schema = zCreateSurveyRequest.omit({ options: true }).extend({
  title: z.string().min(1, t("admin.survey.form.title-required")).max(200),
  type: z.enum(["VOTE", "SURVEY"]),
});

const form = useForm({
  validationSchema: computed(() => toTypedSchema(schema)),
  initialValues: { type: "VOTE" },
});

watch(
  () => props.survey,
  (survey) => {
    if (survey) {
      form.setValues({
        title: survey.title,
        description: survey.description ?? "",
        type: survey.type as "VOTE" | "SURVEY",
        endAt: survey.endAt ? survey.endAt.slice(0, 16) : "",
      });
      options.value =
        survey.options && survey.options.length >= 2
          ? survey.options.map((o) => o.content)
          : ["", ""];
    } else {
      form.resetForm({ values: { type: "VOTE" } });
      options.value = ["", ""];
    }
  },
  { immediate: true },
);

const onSubmit = form.handleSubmit((values) => {
  emit("submit", { ...values, options: options.value.filter((o) => o.trim()) });
});
</script>

<template>
  <Sheet :open="props.open" @update:open="emit('update:open', $event)">
    <SheetContent class="sm:max-w-md overflow-y-auto flex flex-col gap-0">
      <SheetHeader class="pb-4">
        <SheetTitle>
          {{ isEdit ? $t("admin.survey.form.edit-title") : $t("admin.survey.form.create-title") }}
        </SheetTitle>
        <SheetDescription>
          {{
            isEdit
              ? $t("admin.survey.form.edit-description")
              : $t("admin.survey.form.create-description")
          }}
        </SheetDescription>
      </SheetHeader>

      <form @submit.prevent="onSubmit" class="flex flex-col gap-4 px-4 pb-6">
        <FormField v-slot="{ componentField }" name="title">
          <FormItem>
            <FormLabel>{{ $t("admin.survey.form.title") }}</FormLabel>
            <FormControl>
              <Input v-bind="componentField" />
            </FormControl>
            <FormMessage />
          </FormItem>
        </FormField>

        <FormField v-slot="{ componentField }" name="description">
          <FormItem>
            <FormLabel>{{ $t("admin.survey.form.description") }}</FormLabel>
            <FormControl>
              <Input v-bind="componentField" />
            </FormControl>
            <FormMessage />
          </FormItem>
        </FormField>

        <FormField v-slot="{ componentField }" name="type">
          <FormItem>
            <FormLabel>{{ $t("admin.survey.form.type") }}</FormLabel>
            <Select v-bind="componentField">
              <FormControl>
                <SelectTrigger class="w-full">
                  <SelectValue />
                </SelectTrigger>
              </FormControl>
              <SelectContent>
                <SelectItem value="VOTE">{{ $t("admin.survey.type.vote") }}</SelectItem>
                <SelectItem value="SURVEY">{{ $t("admin.survey.type.survey") }}</SelectItem>
              </SelectContent>
            </Select>
            <FormMessage />
          </FormItem>
        </FormField>

        <FormField v-slot="{ componentField }" name="endAt">
          <FormItem>
            <FormLabel>{{ $t("admin.survey.form.end-at") }}</FormLabel>
            <FormControl>
              <Input type="datetime-local" v-bind="componentField" />
            </FormControl>
            <FormMessage />
          </FormItem>
        </FormField>

        <div class="space-y-2">
          <p class="text-sm font-medium">{{ $t("admin.survey.form.options") }}</p>
          <div v-for="(_, index) in options" :key="index" class="flex items-center gap-2">
            <Input
              v-model="options[index]"
              :placeholder="`${$t('admin.survey.form.option-placeholder')} ${index + 1}`"
              class="flex-1"
            />
            <Button
              type="button"
              variant="ghost"
              size="icon"
              class="size-8 text-muted-foreground hover:text-destructive shrink-0"
              :disabled="options.length <= 2"
              @click="removeOption(index)"
            >
              <Trash2 class="size-3.5" />
            </Button>
          </div>
          <Button type="button" variant="outline" size="sm" class="w-full" @click="addOption">
            <Plus class="size-3.5 mr-1" />
            {{ $t("admin.survey.form.add-option") }}
          </Button>
        </div>

        <div class="flex gap-2 pt-2">
          <Button
            type="button"
            variant="outline"
            class="flex-1"
            @click="emit('update:open', false)"
          >
            {{ $t("admin.survey.form.cancel") }}
          </Button>
          <Button type="submit" class="flex-1" :disabled="loading">
            {{ $t("admin.survey.form.save") }}
          </Button>
        </div>
      </form>
    </SheetContent>
  </Sheet>
</template>

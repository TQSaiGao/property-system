<script setup lang="ts">
import { Button } from "@/components/ui/button";
import { FormControl, FormField, FormItem, FormLabel, FormMessage } from "@/components/ui/form";
import { Input } from "@/components/ui/input";
import RichTextEditor from "@/components/ui/rich-text-editor/RichTextEditor.vue";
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
import { zCreateAnnouncementRequest } from "@/client/zod.gen";
import { toTypedSchema } from "@vee-validate/zod";
import { useForm } from "vee-validate";
import { computed, watch } from "vue";
import { useI18n } from "vue-i18n";
import z from "zod";

interface AnnouncementResponse {
  id: number;
  title: string;
  content: string;
  type: string;
  publishedAt?: string;
  expiresAt?: string;
  authorId?: number;
}

const props = defineProps<{
  open: boolean;
  announcement: AnnouncementResponse | null;
  loading: boolean;
}>();

const emit = defineEmits<{
  "update:open": [value: boolean];
  submit: [data: Record<string, unknown>];
}>();

const { t } = useI18n();
const isEdit = computed(() => !!props.announcement);

const TYPES = ["NOTICE", "URGENT", "EVENT"];

const schema = zCreateAnnouncementRequest.omit({ authorId: true }).extend({
  title: z.string().min(1, t("admin.announcement.form.title-required")).max(200),
  content: z.string().min(1, t("admin.announcement.form.content-required")),
  type: z.enum(["NOTICE", "URGENT", "EVENT"]),
});

const form = useForm({
  validationSchema: computed(() => toTypedSchema(schema)),
  initialValues: { type: "NOTICE" },
});

watch(
  () => props.announcement,
  (announcement) => {
    if (announcement) {
      form.setValues({
        title: announcement.title,
        content: announcement.content,
        type: announcement.type as any,
        publishedAt: announcement.publishedAt?.slice(0, 16) ?? "",
        expiresAt: announcement.expiresAt?.slice(0, 16) ?? "",
      });
    } else {
      form.resetForm({ values: { type: "NOTICE" } });
    }
  },
  { immediate: true },
);

const onSubmit = form.handleSubmit((values) => {
  emit("submit", values);
});
</script>

<template>
  <Sheet :open="props.open" @update:open="emit('update:open', $event)">
    <SheetContent class="sm:max-w-md overflow-y-auto flex flex-col gap-0">
      <SheetHeader class="pb-4">
        <SheetTitle>
          {{
            isEdit
              ? $t("admin.announcement.form.edit-title")
              : $t("admin.announcement.form.create-title")
          }}
        </SheetTitle>
        <SheetDescription>
          {{
            isEdit
              ? $t("admin.announcement.form.edit-description")
              : $t("admin.announcement.form.create-description")
          }}
        </SheetDescription>
      </SheetHeader>

      <form @submit.prevent="onSubmit" class="flex flex-col gap-4 px-4 pb-6">
        <FormField v-slot="{ componentField }" name="title">
          <FormItem>
            <FormLabel>{{ $t("admin.announcement.form.title") }}</FormLabel>
            <FormControl>
              <Input v-bind="componentField" />
            </FormControl>
            <FormMessage />
          </FormItem>
        </FormField>

        <FormField v-slot="{ componentField }" name="type">
          <FormItem>
            <FormLabel>{{ $t("admin.announcement.form.type") }}</FormLabel>
            <Select v-bind="componentField">
              <FormControl>
                <SelectTrigger class="w-full">
                  <SelectValue />
                </SelectTrigger>
              </FormControl>
              <SelectContent>
                <SelectItem v-for="type in TYPES" :key="type" :value="type">
                  {{ $t(`admin.announcement.type.${type.toLowerCase()}`) }}
                </SelectItem>
              </SelectContent>
            </Select>
            <FormMessage />
          </FormItem>
        </FormField>

        <FormField v-slot="{ componentField }" name="content">
          <FormItem>
            <FormLabel>{{ $t("admin.announcement.form.content") }}</FormLabel>
            <FormControl>
              <RichTextEditor
                :model-value="componentField.modelValue ?? ''"
                @update:model-value="componentField['onUpdate:modelValue']"
              />
            </FormControl>
            <FormMessage />
          </FormItem>
        </FormField>

        <div class="grid grid-cols-2 gap-3">
          <FormField v-slot="{ componentField }" name="publishedAt">
            <FormItem>
              <FormLabel>{{ $t("admin.announcement.form.published-at") }}</FormLabel>
              <FormControl>
                <Input type="datetime-local" v-bind="componentField" />
              </FormControl>
              <FormMessage />
            </FormItem>
          </FormField>

          <FormField v-slot="{ componentField }" name="expiresAt">
            <FormItem>
              <FormLabel>{{ $t("admin.announcement.form.expires-at") }}</FormLabel>
              <FormControl>
                <Input type="datetime-local" v-bind="componentField" />
              </FormControl>
              <FormMessage />
            </FormItem>
          </FormField>
        </div>

        <div class="flex gap-2 pt-2">
          <Button
            type="button"
            variant="outline"
            class="flex-1"
            @click="emit('update:open', false)"
          >
            {{ $t("admin.announcement.form.cancel") }}
          </Button>
          <Button type="submit" class="flex-1" :disabled="loading">
            {{ $t("admin.announcement.form.save") }}
          </Button>
        </div>
      </form>
    </SheetContent>
  </Sheet>
</template>

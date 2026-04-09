<script setup lang="ts">
import { Button } from "@/components/ui/button";
import { FormControl, FormField, FormItem, FormLabel, FormMessage } from "@/components/ui/form";
import { Input } from "@/components/ui/input";
import {
  Sheet,
  SheetContent,
  SheetDescription,
  SheetHeader,
  SheetTitle,
} from "@/components/ui/sheet";
import { zCreateBuildingRequest } from "@/client/zod.gen";
import { toTypedSchema } from "@vee-validate/zod";
import { useForm } from "vee-validate";
import { computed, watch } from "vue";
import { useI18n } from "vue-i18n";
import z from "zod";

interface BuildingResponse {
  id: number;
  communityName: string;
  buildingNo: string;
  totalFloors: number;
  totalHouses: number;
  description?: string;
  createdAt: string;
  updatedAt: string;
}

const props = defineProps<{
  open: boolean;
  building: BuildingResponse | null;
  loading: boolean;
}>();

const emit = defineEmits<{
  "update:open": [value: boolean];
  submit: [data: Record<string, unknown>];
}>();

const { t } = useI18n();

const isEdit = computed(() => !!props.building);

const schema = zCreateBuildingRequest.extend({
  communityName: z.string().min(1, t("admin.building.form.community-name-required")).max(100),
  buildingNo: z.string().min(1, t("admin.building.form.building-no-required")).max(20),
});

const form = useForm({
  validationSchema: computed(() => toTypedSchema(schema)),
});

watch(
  () => props.building,
  (building) => {
    if (building) {
      form.setValues({
        communityName: building.communityName,
        buildingNo: building.buildingNo,
        description: building.description ?? "",
      });
    } else {
      form.resetForm();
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
            isEdit ? $t("admin.building.form.edit-title") : $t("admin.building.form.create-title")
          }}
        </SheetTitle>
        <SheetDescription>
          {{
            isEdit
              ? $t("admin.building.form.edit-description")
              : $t("admin.building.form.create-description")
          }}
        </SheetDescription>
      </SheetHeader>

      <form @submit.prevent="onSubmit" class="flex flex-col gap-4 px-4 pb-6">
        <FormField v-slot="{ componentField }" name="communityName">
          <FormItem>
            <FormLabel>{{ $t("admin.building.form.community-name") }}</FormLabel>
            <FormControl>
              <Input v-bind="componentField" />
            </FormControl>
            <FormMessage />
          </FormItem>
        </FormField>

        <FormField v-slot="{ componentField }" name="buildingNo">
          <FormItem>
            <FormLabel>{{ $t("admin.building.form.building-no") }}</FormLabel>
            <FormControl>
              <Input v-bind="componentField" />
            </FormControl>
            <FormMessage />
          </FormItem>
        </FormField>

        <FormField v-slot="{ componentField }" name="description">
          <FormItem>
            <FormLabel>{{ $t("admin.building.form.description") }}</FormLabel>
            <FormControl>
              <Input v-bind="componentField" />
            </FormControl>
            <FormMessage />
          </FormItem>
        </FormField>

        <div class="flex gap-2 pt-2">
          <Button
            type="button"
            variant="outline"
            class="flex-1"
            @click="emit('update:open', false)"
          >
            {{ $t("admin.building.form.cancel") }}
          </Button>
          <Button type="submit" class="flex-1" :disabled="loading">
            {{ $t("admin.building.form.save") }}
          </Button>
        </div>
      </form>
    </SheetContent>
  </Sheet>
</template>

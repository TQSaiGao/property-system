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
import { useBuildings } from "@/hooks/use-buildings";
import { useHouses } from "@/hooks/use-houses";
import { zCreateOwnerRequest } from "@/client/zod.gen";
import { toTypedSchema } from "@vee-validate/zod";
import { useForm } from "vee-validate";
import { computed, ref, watch } from "vue";
import { useI18n } from "vue-i18n";
import z from "zod";

interface OwnerResponse {
  id: number;
  name: string;
  phone?: string;
  email?: string;
  buildingId?: number;
  houseId?: number;
  idCard?: string;
}

const props = defineProps<{
  open: boolean;
  owner: OwnerResponse | null;
  loading: boolean;
}>();

const emit = defineEmits<{
  "update:open": [value: boolean];
  submit: [data: Record<string, unknown>];
}>();

const { t } = useI18n();
const { buildings } = useBuildings();
const isEdit = computed(() => !!props.owner);

const selectedBuildingId = ref<number | undefined>(undefined);
const { houses } = useHouses(selectedBuildingId);

const schema = zCreateOwnerRequest.extend({
  name: z.string().min(1, t("admin.owner.form.name-required")).max(100),
  buildingId: z.coerce.number().optional(),
  houseId: z.coerce.number().optional(),
  email: z.string().email(t("admin.owner.form.email-invalid")).or(z.literal("")).optional(),
});

const form = useForm({
  validationSchema: computed(() => toTypedSchema(schema)),
});

watch(
  () => props.owner,
  (owner) => {
    if (owner) {
      selectedBuildingId.value = owner.buildingId;
      form.setValues({
        name: owner.name,
        phone: owner.phone ?? "",
        email: owner.email ?? "",
        buildingId: owner.buildingId ?? undefined,
        houseId: owner.houseId ?? undefined,
        idCard: owner.idCard ?? "",
      });
    } else {
      selectedBuildingId.value = undefined;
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
          {{ isEdit ? $t("admin.owner.form.edit-title") : $t("admin.owner.form.create-title") }}
        </SheetTitle>
        <SheetDescription>
          {{
            isEdit
              ? $t("admin.owner.form.edit-description")
              : $t("admin.owner.form.create-description")
          }}
        </SheetDescription>
      </SheetHeader>

      <form @submit.prevent="onSubmit" class="flex flex-col gap-4 px-4 pb-6">
        <FormField v-slot="{ componentField }" name="name">
          <FormItem>
            <FormLabel>{{ $t("admin.owner.form.name") }}</FormLabel>
            <FormControl>
              <Input v-bind="componentField" />
            </FormControl>
            <FormMessage />
          </FormItem>
        </FormField>

        <div class="grid grid-cols-2 gap-3">
          <FormField v-slot="{ componentField }" name="phone">
            <FormItem>
              <FormLabel>{{ $t("admin.owner.form.phone") }}</FormLabel>
              <FormControl>
                <Input v-bind="componentField" />
              </FormControl>
              <FormMessage />
            </FormItem>
          </FormField>

          <FormField v-slot="{ componentField }" name="email">
            <FormItem>
              <FormLabel>{{ $t("admin.owner.form.email") }}</FormLabel>
              <FormControl>
                <Input type="email" v-bind="componentField" />
              </FormControl>
              <FormMessage />
            </FormItem>
          </FormField>
        </div>

        <FormField v-slot="{ componentField }" name="buildingId">
          <FormItem>
            <FormLabel>{{ $t("admin.owner.form.building") }}</FormLabel>
            <Select
              :model-value="
                componentField.modelValue ? String(componentField.modelValue) : undefined
              "
              @update:model-value="
                (v) => {
                  const num = v ? Number(v) : undefined;
                  componentField['onUpdate:modelValue']?.(num);
                  selectedBuildingId = num;
                }
              "
            >
              <FormControl>
                <SelectTrigger class="w-full">
                  <SelectValue :placeholder="$t('admin.owner.form.building-placeholder')" />
                </SelectTrigger>
              </FormControl>
              <SelectContent>
                <SelectItem v-for="b in buildings.data.value" :key="b.id" :value="String(b.id)">
                  {{ b.communityName }} {{ b.buildingNo }}
                </SelectItem>
              </SelectContent>
            </Select>
            <FormMessage />
          </FormItem>
        </FormField>

        <FormField v-slot="{ componentField }" name="houseId">
          <FormItem v-if="selectedBuildingId">
            <FormLabel>{{ $t("admin.owner.form.house") }}</FormLabel>
            <Select
              :model-value="
                componentField.modelValue ? String(componentField.modelValue) : undefined
              "
              @update:model-value="
                (v) => componentField['onUpdate:modelValue']?.(v ? Number(v) : undefined)
              "
            >
              <FormControl>
                <SelectTrigger class="w-full">
                  <SelectValue :placeholder="$t('admin.owner.form.house-placeholder')" />
                </SelectTrigger>
              </FormControl>
              <SelectContent>
                <SelectItem v-for="h in houses.data.value" :key="h.id" :value="String(h.id)">
                  {{ h.floorNo }}F-{{ h.houseNo }}
                  <span class="text-muted-foreground ml-1 text-xs">({{ h.status }})</span>
                </SelectItem>
              </SelectContent>
            </Select>
            <FormMessage />
          </FormItem>
        </FormField>

        <FormField v-slot="{ componentField }" name="idCard">
          <FormItem>
            <FormLabel>{{ $t("admin.owner.form.id-card") }}</FormLabel>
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
            {{ $t("admin.owner.form.cancel") }}
          </Button>
          <Button type="submit" class="flex-1" :disabled="loading">
            {{ $t("admin.owner.form.save") }}
          </Button>
        </div>
      </form>
    </SheetContent>
  </Sheet>
</template>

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
import { useOwners } from "@/hooks/use-owners";
import { zCreateVehicleRequest } from "@/client/zod.gen";
import { toTypedSchema } from "@vee-validate/zod";
import { useForm } from "vee-validate";
import { computed, watch } from "vue";
import { useI18n } from "vue-i18n";
import z from "zod";

interface VehicleResponse {
  id: number;
  ownerId?: number;
  ownerName?: string;
  plateNo: string;
  brand?: string;
  color?: string;
  parkingNo?: string;
  createdAt: string;
  updatedAt: string;
}

const props = defineProps<{
  open: boolean;
  vehicle: VehicleResponse | null;
  loading: boolean;
}>();

const emit = defineEmits<{
  "update:open": [value: boolean];
  submit: [data: Record<string, unknown>];
}>();

const { t } = useI18n();
const { owners } = useOwners();
const isEdit = computed(() => !!props.vehicle);

const schema = zCreateVehicleRequest.extend({
  ownerId: z.coerce.number({ required_error: t("admin.vehicle.form.owner-required") }).min(1),
  plateNo: z
    .string()
    .min(1, t("admin.vehicle.form.plate-no-required"))
    .max(20, t("admin.vehicle.form.plate-no-max", { max: 20 })),
});

const form = useForm({
  validationSchema: computed(() => toTypedSchema(schema)),
});

watch(
  () => props.vehicle,
  (vehicle) => {
    if (vehicle) {
      form.setValues({
        ownerId: vehicle.ownerId ?? undefined,
        plateNo: vehicle.plateNo,
        brand: vehicle.brand ?? "",
        color: vehicle.color ?? "",
        parkingNo: vehicle.parkingNo ?? "",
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
          {{ isEdit ? $t("admin.vehicle.form.edit-title") : $t("admin.vehicle.form.create-title") }}
        </SheetTitle>
        <SheetDescription>
          {{
            isEdit
              ? $t("admin.vehicle.form.edit-description")
              : $t("admin.vehicle.form.create-description")
          }}
        </SheetDescription>
      </SheetHeader>

      <form @submit.prevent="onSubmit" class="flex flex-col gap-4 px-4 pb-6">
        <FormField v-slot="{ componentField }" name="ownerId">
          <FormItem>
            <FormLabel>{{ $t("admin.vehicle.form.owner") }}</FormLabel>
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
                  <SelectValue :placeholder="$t('admin.vehicle.form.owner-placeholder')" />
                </SelectTrigger>
              </FormControl>
              <SelectContent>
                <SelectItem v-for="o in owners.data.value" :key="o.id" :value="String(o.id)">
                  {{ o.name }}
                </SelectItem>
              </SelectContent>
            </Select>
            <FormMessage />
          </FormItem>
        </FormField>

        <FormField v-slot="{ componentField }" name="plateNo">
          <FormItem>
            <FormLabel>{{ $t("admin.vehicle.form.plate-no") }}</FormLabel>
            <FormControl>
              <Input v-bind="componentField" class="font-mono uppercase" />
            </FormControl>
            <FormMessage />
          </FormItem>
        </FormField>

        <div class="grid grid-cols-2 gap-3">
          <FormField v-slot="{ componentField }" name="brand">
            <FormItem>
              <FormLabel>{{ $t("admin.vehicle.form.brand") }}</FormLabel>
              <FormControl>
                <Input v-bind="componentField" />
              </FormControl>
              <FormMessage />
            </FormItem>
          </FormField>

          <FormField v-slot="{ componentField }" name="color">
            <FormItem>
              <FormLabel>{{ $t("admin.vehicle.form.color") }}</FormLabel>
              <FormControl>
                <Input v-bind="componentField" />
              </FormControl>
              <FormMessage />
            </FormItem>
          </FormField>
        </div>

        <FormField v-slot="{ componentField }" name="parkingNo">
          <FormItem>
            <FormLabel>{{ $t("admin.vehicle.form.parking-no") }}</FormLabel>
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
            {{ $t("admin.vehicle.form.cancel") }}
          </Button>
          <Button type="submit" class="flex-1" :disabled="loading">
            {{ $t("admin.vehicle.form.save") }}
          </Button>
        </div>
      </form>
    </SheetContent>
  </Sheet>
</template>

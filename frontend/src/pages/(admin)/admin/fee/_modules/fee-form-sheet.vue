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
import { zCreateFeeRequest } from "@/client/zod.gen";
import { toTypedSchema } from "@vee-validate/zod";
import { useForm } from "vee-validate";
import { computed, watch } from "vue";
import { useI18n } from "vue-i18n";
import z from "zod";

interface FeeResponse {
  id: number;
  ownerId?: number;
  feeType: string;
  amount: number;
  status: string;
  dueDate?: string;
  description?: string;
}

const props = defineProps<{
  open: boolean;
  fee: FeeResponse | null;
  loading: boolean;
}>();

const emit = defineEmits<{
  "update:open": [value: boolean];
  submit: [data: Record<string, unknown>];
}>();

const { t } = useI18n();
const { owners } = useOwners();
const isEdit = computed(() => !!props.fee);

const FEE_TYPES = ["物业费", "停车费", "水费", "电费", "其他"];
const FEE_STATUSES = ["UNPAID", "PAID", "OVERDUE", "CANCELLED"];

const schema = zCreateFeeRequest.extend({
  ownerId: z.coerce.number().optional(),
  feeType: z.string().min(1, t("admin.fee.form.fee-type-required")),
  amount: z.coerce.number().positive(t("admin.fee.form.amount-positive")),
  status: z.enum(["UNPAID", "PAID", "OVERDUE", "CANCELLED"]),
});

const form = useForm({
  validationSchema: computed(() => toTypedSchema(schema)),
  initialValues: { status: "UNPAID" },
});

watch(
  () => props.fee,
  (fee) => {
    if (fee) {
      form.setValues({
        ownerId: fee.ownerId ?? undefined,
        feeType: fee.feeType,
        amount: fee.amount,
        status: fee.status as any,
        dueDate: fee.dueDate ?? "",
        description: fee.description ?? "",
      });
    } else {
      form.resetForm({ values: { status: "UNPAID" } });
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
          {{ isEdit ? $t("admin.fee.form.edit-title") : $t("admin.fee.form.create-title") }}
        </SheetTitle>
        <SheetDescription>
          {{
            isEdit ? $t("admin.fee.form.edit-description") : $t("admin.fee.form.create-description")
          }}
        </SheetDescription>
      </SheetHeader>

      <form @submit.prevent="onSubmit" class="flex flex-col gap-4 px-4 pb-6">
        <FormField v-slot="{ componentField }" name="ownerId">
          <FormItem>
            <FormLabel>{{ $t("admin.fee.form.owner") }}</FormLabel>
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
                  <SelectValue :placeholder="$t('admin.fee.form.owner-placeholder')" />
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

        <FormField v-slot="{ componentField }" name="feeType">
          <FormItem>
            <FormLabel>{{ $t("admin.fee.form.fee-type") }}</FormLabel>
            <Select v-bind="componentField">
              <FormControl>
                <SelectTrigger class="w-full">
                  <SelectValue :placeholder="$t('admin.fee.form.fee-type-placeholder')" />
                </SelectTrigger>
              </FormControl>
              <SelectContent>
                <SelectItem v-for="type in FEE_TYPES" :key="type" :value="type">
                  {{ type }}
                </SelectItem>
              </SelectContent>
            </Select>
            <FormMessage />
          </FormItem>
        </FormField>

        <div class="grid grid-cols-2 gap-3">
          <FormField v-slot="{ componentField }" name="amount">
            <FormItem>
              <FormLabel>{{ $t("admin.fee.form.amount") }}</FormLabel>
              <FormControl>
                <Input type="number" step="0.01" min="0" v-bind="componentField" />
              </FormControl>
              <FormMessage />
            </FormItem>
          </FormField>

          <FormField v-slot="{ componentField }" name="status">
            <FormItem>
              <FormLabel>{{ $t("admin.fee.form.status") }}</FormLabel>
              <Select v-bind="componentField">
                <FormControl>
                  <SelectTrigger class="w-full">
                    <SelectValue />
                  </SelectTrigger>
                </FormControl>
                <SelectContent>
                  <SelectItem v-for="s in FEE_STATUSES" :key="s" :value="s">
                    {{ $t(`admin.fee.status.${s.toLowerCase()}`) }}
                  </SelectItem>
                </SelectContent>
              </Select>
              <FormMessage />
            </FormItem>
          </FormField>
        </div>

        <FormField v-slot="{ componentField }" name="dueDate">
          <FormItem>
            <FormLabel>{{ $t("admin.fee.form.due-date") }}</FormLabel>
            <FormControl>
              <Input type="date" v-bind="componentField" />
            </FormControl>
            <FormMessage />
          </FormItem>
        </FormField>

        <FormField v-slot="{ componentField }" name="description">
          <FormItem>
            <FormLabel>{{ $t("admin.fee.form.description") }}</FormLabel>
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
            {{ $t("admin.fee.form.cancel") }}
          </Button>
          <Button type="submit" class="flex-1" :disabled="loading">
            {{ $t("admin.fee.form.save") }}
          </Button>
        </div>
      </form>
    </SheetContent>
  </Sheet>
</template>

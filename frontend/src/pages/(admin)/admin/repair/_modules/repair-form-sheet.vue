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
import { useUsers } from "@/hooks/use-users";
import { zCreateRepairRequest } from "@/client/zod.gen";
import { toTypedSchema } from "@vee-validate/zod";
import { useForm } from "vee-validate";
import { computed, watch } from "vue";
import { useI18n } from "vue-i18n";
import z from "zod";

interface RepairResponse {
  id: number;
  userId?: number;
  title: string;
  description?: string;
  status: string;
  priority: string;
  handlerId?: number;
}

const props = defineProps<{
  open: boolean;
  repair: RepairResponse | null;
  loading: boolean;
}>();

const emit = defineEmits<{
  "update:open": [value: boolean];
  submit: [data: Record<string, unknown>];
}>();

const { t } = useI18n();
const { users } = useUsers();
const isEdit = computed(() => !!props.repair);

const STATUSES = ["PENDING", "IN_PROGRESS", "RESOLVED", "CLOSED"];
const PRIORITIES = ["LOW", "NORMAL", "HIGH", "URGENT"];

const schema = zCreateRepairRequest.extend({
  title: z.string().min(1, t("admin.repair.form.title-required")).max(200),
  status: z.enum(["PENDING", "IN_PROGRESS", "RESOLVED", "CLOSED"]),
  priority: z.enum(["LOW", "NORMAL", "HIGH", "URGENT"]),
  handlerId: z.coerce.number().optional(),
});

const form = useForm({
  validationSchema: computed(() => toTypedSchema(schema)),
  initialValues: { status: "PENDING", priority: "NORMAL" },
});

watch(
  () => props.repair,
  (repair) => {
    if (repair) {
      form.setValues({
        title: repair.title,
        description: repair.description ?? "",
        status: repair.status as any,
        priority: repair.priority as any,
        handlerId: repair.handlerId ?? undefined,
      });
    } else {
      form.resetForm({ values: { status: "PENDING", priority: "NORMAL" } });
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
          {{ isEdit ? $t("admin.repair.form.edit-title") : $t("admin.repair.form.create-title") }}
        </SheetTitle>
        <SheetDescription>
          {{
            isEdit
              ? $t("admin.repair.form.edit-description")
              : $t("admin.repair.form.create-description")
          }}
        </SheetDescription>
      </SheetHeader>

      <form @submit.prevent="onSubmit" class="flex flex-col gap-4 px-4 pb-6">
        <!-- owner info is auto-set from user_id when submitted via dashboard -->

        <FormField v-slot="{ componentField }" name="title">
          <FormItem>
            <FormLabel>{{ $t("admin.repair.form.title") }}</FormLabel>
            <FormControl>
              <Input v-bind="componentField" />
            </FormControl>
            <FormMessage />
          </FormItem>
        </FormField>

        <FormField v-slot="{ componentField }" name="description">
          <FormItem>
            <FormLabel>{{ $t("admin.repair.form.description") }}</FormLabel>
            <FormControl>
              <Input v-bind="componentField" />
            </FormControl>
            <FormMessage />
          </FormItem>
        </FormField>

        <div class="grid grid-cols-2 gap-3">
          <FormField v-slot="{ componentField }" name="priority">
            <FormItem>
              <FormLabel>{{ $t("admin.repair.form.priority") }}</FormLabel>
              <Select v-bind="componentField">
                <FormControl>
                  <SelectTrigger class="w-full">
                    <SelectValue />
                  </SelectTrigger>
                </FormControl>
                <SelectContent>
                  <SelectItem v-for="p in PRIORITIES" :key="p" :value="p">
                    {{ $t(`admin.repair.priority.${p.toLowerCase()}`) }}
                  </SelectItem>
                </SelectContent>
              </Select>
              <FormMessage />
            </FormItem>
          </FormField>

          <FormField v-slot="{ componentField }" name="status">
            <FormItem>
              <FormLabel>{{ $t("admin.repair.form.status") }}</FormLabel>
              <Select v-bind="componentField">
                <FormControl>
                  <SelectTrigger class="w-full">
                    <SelectValue />
                  </SelectTrigger>
                </FormControl>
                <SelectContent>
                  <SelectItem v-for="s in STATUSES" :key="s" :value="s">
                    {{ $t(`admin.repair.status.${s.toLowerCase().replace("_", "-")}`) }}
                  </SelectItem>
                </SelectContent>
              </Select>
              <FormMessage />
            </FormItem>
          </FormField>
        </div>

        <FormField v-slot="{ componentField }" name="handlerId">
          <FormItem>
            <FormLabel>{{ $t("admin.repair.form.handler") }}</FormLabel>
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
                  <SelectValue :placeholder="$t('admin.repair.form.handler-placeholder')" />
                </SelectTrigger>
              </FormControl>
              <SelectContent>
                <SelectItem v-for="u in users.data.value" :key="u.id" :value="String(u.id)">
                  {{ u.username }}
                </SelectItem>
              </SelectContent>
            </Select>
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
            {{ $t("admin.repair.form.cancel") }}
          </Button>
          <Button type="submit" class="flex-1" :disabled="loading">
            {{ $t("admin.repair.form.save") }}
          </Button>
        </div>
      </form>
    </SheetContent>
  </Sheet>
</template>

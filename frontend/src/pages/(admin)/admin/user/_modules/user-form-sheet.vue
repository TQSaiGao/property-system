<script setup lang="ts">
import type { RegisterRequest, UpdateUserRequest, UserResponse } from "@/client";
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
import { zRegisterRequest, zUpdateUserRequest } from "@/client/zod.gen";
import { toTypedSchema } from "@vee-validate/zod";
import { useForm } from "vee-validate";
import { computed, watch } from "vue";
import { useI18n } from "vue-i18n";
import z from "zod";

const props = defineProps<{
  open: boolean;
  user: UserResponse | null;
  loading: boolean;
}>();

const emit = defineEmits<{
  "update:open": [value: boolean];
  submit: [data: RegisterRequest | UpdateUserRequest];
}>();

const { t } = useI18n();

const isEdit = computed(() => !!props.user);

const editSchema = zUpdateUserRequest.extend({
  email: z.string().email(t("admin.user.form.email-invalid")).or(z.literal("")).optional(),
  firstName: z.string().max(50).optional(),
  lastName: z.string().max(50).optional(),
  role: z.enum(["USER", "ADMIN"]).optional(),
});

const createSchema = zRegisterRequest.extend({
  username: z
    .string()
    .min(3, t("admin.user.form.username-min", { min: 3 }))
    .max(50, t("admin.user.form.username-max", { max: 50 })),
  email: z.string().email(t("admin.user.form.email-invalid")),
  password: z
    .string()
    .min(6, t("admin.user.form.password-min", { min: 6 }))
    .max(100),
});

const form = useForm({
  validationSchema: computed(() => toTypedSchema(isEdit.value ? editSchema : createSchema)),
});

watch(
  () => props.user,
  (user) => {
    if (user) {
      form.setValues({
        email: user.email ?? "",
        firstName: user.firstName ?? "",
        lastName: user.lastName ?? "",
        role: (user.role === "ADMIN" ? "ADMIN" : "USER") as "USER" | "ADMIN",
        enabled: user.enabled,
      });
    } else {
      form.resetForm();
    }
  },
  { immediate: true },
);

const onSubmit = form.handleSubmit((values) => {
  emit("submit", values as RegisterRequest | UpdateUserRequest);
});
</script>

<template>
  <Sheet :open="props.open" @update:open="emit('update:open', $event)">
    <SheetContent class="sm:max-w-md overflow-y-auto flex flex-col gap-0">
      <SheetHeader class="pb-4">
        <SheetTitle>
          {{ isEdit ? $t("admin.user.form.edit-title") : $t("admin.user.form.create-title") }}
        </SheetTitle>
        <SheetDescription>
          {{
            isEdit
              ? $t("admin.user.form.edit-description")
              : $t("admin.user.form.create-description")
          }}
        </SheetDescription>
      </SheetHeader>

      <form @submit.prevent="onSubmit" class="flex flex-col gap-4 px-4 pb-6">
        <!-- Create-only fields -->
        <template v-if="!isEdit">
          <FormField v-slot="{ componentField }" name="username">
            <FormItem>
              <FormLabel>{{ $t("admin.user.form.username") }}</FormLabel>
              <FormControl>
                <Input v-bind="componentField" autocomplete="off" />
              </FormControl>
              <FormMessage />
            </FormItem>
          </FormField>

          <FormField v-slot="{ componentField }" name="password">
            <FormItem>
              <FormLabel>{{ $t("admin.user.form.password") }}</FormLabel>
              <FormControl>
                <Input type="password" v-bind="componentField" autocomplete="new-password" />
              </FormControl>
              <FormMessage />
            </FormItem>
          </FormField>
        </template>

        <!-- Common fields -->
        <FormField v-slot="{ componentField }" name="email">
          <FormItem>
            <FormLabel>{{ $t("admin.user.form.email") }}</FormLabel>
            <FormControl>
              <Input type="email" v-bind="componentField" />
            </FormControl>
            <FormMessage />
          </FormItem>
        </FormField>

        <div class="grid grid-cols-2 gap-3">
          <FormField v-slot="{ componentField }" name="firstName">
            <FormItem>
              <FormLabel>{{ $t("admin.user.form.first-name") }}</FormLabel>
              <FormControl>
                <Input v-bind="componentField" />
              </FormControl>
              <FormMessage />
            </FormItem>
          </FormField>

          <FormField v-slot="{ componentField }" name="lastName">
            <FormItem>
              <FormLabel>{{ $t("admin.user.form.last-name") }}</FormLabel>
              <FormControl>
                <Input v-bind="componentField" />
              </FormControl>
              <FormMessage />
            </FormItem>
          </FormField>
        </div>

        <!-- Edit-only fields -->
        <template v-if="isEdit">
          <FormField v-slot="{ componentField }" name="role">
            <FormItem>
              <FormLabel>{{ $t("admin.user.form.role") }}</FormLabel>
              <Select v-bind="componentField">
                <FormControl>
                  <SelectTrigger class="w-full">
                    <SelectValue :placeholder="$t('admin.user.form.role-placeholder')" />
                  </SelectTrigger>
                </FormControl>
                <SelectContent>
                  <SelectItem value="USER">{{ $t("admin.user.form.role-user") }}</SelectItem>
                  <SelectItem value="ADMIN">{{ $t("admin.user.form.role-admin") }}</SelectItem>
                </SelectContent>
              </Select>
              <FormMessage />
            </FormItem>
          </FormField>

          <FormField v-slot="{ componentField }" name="enabled">
            <FormItem>
              <FormLabel>{{ $t("admin.user.form.status") }}</FormLabel>
              <Select
                :model-value="String(componentField.modelValue)"
                @update:model-value="(v) => componentField['onUpdate:modelValue']?.(v === 'true')"
              >
                <FormControl>
                  <SelectTrigger class="w-full">
                    <SelectValue :placeholder="$t('admin.user.form.status-placeholder')" />
                  </SelectTrigger>
                </FormControl>
                <SelectContent>
                  <SelectItem value="true">{{ $t("admin.user.form.enabled") }}</SelectItem>
                  <SelectItem value="false">{{ $t("admin.user.form.disabled") }}</SelectItem>
                </SelectContent>
              </Select>
              <FormMessage />
            </FormItem>
          </FormField>
        </template>

        <div class="flex gap-2 pt-2">
          <Button
            type="button"
            variant="outline"
            class="flex-1"
            @click="emit('update:open', false)"
          >
            {{ $t("admin.user.form.cancel") }}
          </Button>
          <Button type="submit" class="flex-1" :disabled="loading">
            {{ $t("admin.user.form.save") }}
          </Button>
        </div>
      </form>
    </SheetContent>
  </Sheet>
</template>

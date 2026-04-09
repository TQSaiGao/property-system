<script setup lang="ts">
import { resetPassword } from "@/client";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import { Field, FieldGroup } from "@/components/ui/field";
import { FormControl, FormField, FormItem, FormLabel, FormMessage } from "@/components/ui/form";
import { Input } from "@/components/ui/input";
import { FORGOT_PASSWORD_STORAGE_KEY, RESET_TOKEN_STORAGE_KEY } from "@/consts";
import { formatError } from "@/utils/fmt";
import { zResetPasswordRequest } from "@/client/zod.gen";
import { useMutation } from "@tanstack/vue-query";
import { toTypedSchema } from "@vee-validate/zod";
import { useSessionStorage } from "@vueuse/core";
import { useForm } from "vee-validate";
import { onMounted } from "vue";
import { useI18n } from "vue-i18n";
import { useRouter } from "vue-router";
import { toast } from "vue-sonner";
import z from "zod";

const { t } = useI18n();
const router = useRouter();
const resetToken = useSessionStorage<string>(RESET_TOKEN_STORAGE_KEY, "");
const pendingPhone = useSessionStorage<string>(FORGOT_PASSWORD_STORAGE_KEY, "");

onMounted(() => {
  if (!resetToken.value) {
    router.replace("/auth/forgot");
  }
});

const formSchema = z
  .object({
    password: zResetPasswordRequest.shape.newPassword,
    confirmPassword: z.string(),
  })
  .refine((v) => v.password === v.confirmPassword, {
    message: t("auth.forgot-password-passwd.password-mismatch"),
    path: ["confirmPassword"],
  });

const form = useForm({ validationSchema: toTypedSchema(formSchema) });
const resetPasswordMutation = useMutation({
  mutationFn: (payload: { resetToken: string; newPassword: string }) =>
    resetPassword({ body: payload }),
});

const onSubmit = form.handleSubmit(async (values) => {
  const result = await resetPasswordMutation.mutateAsync({
    resetToken: resetToken.value,
    newPassword: values.password,
  });

  if (result.error) {
    toast.error(formatError(result.error));
    return;
  }

  resetToken.value = "";
  pendingPhone.value = "";
  toast.success(t("auth.forgot-password-passwd.reset-success"));
  await router.push("/auth/login");
});
</script>

<template>
  <Card>
    <CardHeader class="text-center">
      <CardTitle class="text-xl">{{ $t("auth.forgot-password-passwd.title") }}</CardTitle>
      <CardDescription>{{ $t("auth.forgot-password-passwd.description") }}</CardDescription>
    </CardHeader>

    <CardContent>
      <form @submit="onSubmit">
        <FieldGroup>
          <FormField v-slot="{ componentField }" name="password">
            <FormItem>
              <FormLabel>{{ $t("auth.forgot-password-passwd.passwd") }}</FormLabel>
              <FormControl>
                <Input type="password" v-bind="componentField" />
              </FormControl>
              <FormMessage />
            </FormItem>
          </FormField>

          <FormField v-slot="{ componentField }" name="confirmPassword">
            <FormItem>
              <FormLabel>{{ $t("auth.forgot-password-passwd.confirm-passwd") }}</FormLabel>
              <FormControl>
                <Input type="password" v-bind="componentField" />
              </FormControl>
              <FormMessage />
            </FormItem>
          </FormField>

          <Field>
            <Button type="submit" :disabled="form.isSubmitting.value">
              {{ $t("auth.forgot-password-passwd.next") }}
            </Button>
          </Field>
        </FieldGroup>
      </form>
    </CardContent>
  </Card>
</template>

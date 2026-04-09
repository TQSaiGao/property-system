<script setup lang="ts">
import { forgotPasswordSendOtp } from "@/client";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import { Field, FieldDescription, FieldGroup } from "@/components/ui/field";
import { FormControl, FormField, FormItem, FormLabel, FormMessage } from "@/components/ui/form";
import { Input } from "@/components/ui/input";
import { FORGOT_PASSWORD_STORAGE_KEY } from "@/consts";
import { zForgotPasswordSendOtpRequest } from "@/client/zod.gen";
import { formatError } from "@/utils/fmt";
import { useMutation } from "@tanstack/vue-query";
import { toTypedSchema } from "@vee-validate/zod";
import { useSessionStorage } from "@vueuse/core";
import { useForm } from "vee-validate";
import { useI18n } from "vue-i18n";
import { RouterLink, useRouter } from "vue-router";
import { toast } from "vue-sonner";

const { t } = useI18n();
const router = useRouter();
const pendingPhone = useSessionStorage<string>(FORGOT_PASSWORD_STORAGE_KEY, "");

const formSchema = zForgotPasswordSendOtpRequest;

const form = useForm({ validationSchema: toTypedSchema(formSchema) });
const sendOtpMutation = useMutation({
  mutationFn: (phone: string) => forgotPasswordSendOtp({ body: { phone } }),
});

const onSubmit = form.handleSubmit(async (values) => {
  const result = await sendOtpMutation.mutateAsync(values.phone);

  if (result.error) {
    toast.error(formatError(result.error));
    return;
  }

  pendingPhone.value = values.phone;
  toast.success(t("auth.forgot-password.otp-sent"));
  await router.push("/auth/forgot/otp");
});
</script>

<template>
  <Card>
    <CardHeader class="text-center">
      <CardTitle class="text-xl">{{ $t("auth.forgot-password.title") }}</CardTitle>
      <CardDescription>{{ $t("auth.forgot-password.description") }}</CardDescription>
    </CardHeader>

    <CardContent>
      <form @submit="onSubmit">
        <FieldGroup>
          <FormField v-slot="{ componentField }" name="phone">
            <FormItem>
              <FormLabel>{{ $t("auth.forgot-password.phone") }}</FormLabel>
              <FormControl>
                <Input type="tel" placeholder="13800138000" v-bind="componentField" />
              </FormControl>
              <FormMessage />
            </FormItem>
          </FormField>

          <Field>
            <Button type="submit" :disabled="form.isSubmitting.value">
              {{ $t("auth.forgot-password.next") }}
            </Button>

            <FieldDescription class="text-center">
              {{ $t("auth.forgot-password.have-account") }}
              <RouterLink to="/auth/login">{{ $t("auth.forgot-password.login") }}</RouterLink>
            </FieldDescription>
          </Field>
        </FieldGroup>
      </form>
    </CardContent>
  </Card>
</template>

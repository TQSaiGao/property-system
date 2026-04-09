<script setup lang="ts">
import { forgotPasswordVerifyOtp } from "@/client";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import { Field, FieldGroup } from "@/components/ui/field";
import { FormControl, FormField, FormItem, FormMessage } from "@/components/ui/form";
import {
  InputOTP,
  InputOTPGroup,
  InputOTPSeparator,
  InputOTPSlot,
} from "@/components/ui/input-otp";
import { FORGOT_PASSWORD_STORAGE_KEY, RESET_TOKEN_STORAGE_KEY } from "@/consts";
import { formatError } from "@/utils/fmt";
import { zForgotPasswordVerifyOtpRequest } from "@/client/zod.gen";
import { useMutation } from "@tanstack/vue-query";
import { toTypedSchema } from "@vee-validate/zod";
import { useSessionStorage } from "@vueuse/core";
import { useForm } from "vee-validate";
import { onMounted } from "vue";
import { useRouter } from "vue-router";
import { toast } from "vue-sonner";

const router = useRouter();
const pendingPhone = useSessionStorage<string>(FORGOT_PASSWORD_STORAGE_KEY, "");
const resetToken = useSessionStorage<string>(RESET_TOKEN_STORAGE_KEY, "");

onMounted(() => {
  if (!pendingPhone.value) {
    router.replace("/auth/forgot");
  }
});

const formSchema = zForgotPasswordVerifyOtpRequest.pick({ otp: true });

const form = useForm({ validationSchema: toTypedSchema(formSchema) });
const verifyOtpMutation = useMutation({
  mutationFn: (payload: { phone: string; otp: string }) =>
    forgotPasswordVerifyOtp({ body: payload }),
});

const onSubmit = form.handleSubmit(async (values) => {
  const result = await verifyOtpMutation.mutateAsync({
    phone: pendingPhone.value,
    otp: values.otp,
  });

  if (result.error) {
    toast.error(formatError(result.error));
    return;
  }

  resetToken.value = result.data!.resetToken;
  await router.push("/auth/forgot/passwd");
});
</script>

<template>
  <Card>
    <CardHeader class="text-center">
      <CardTitle class="text-xl">{{ $t("auth.forgot-password-otp.title") }}</CardTitle>
      <CardDescription>{{ $t("auth.forgot-password-otp.description") }}</CardDescription>
    </CardHeader>

    <CardContent>
      <form @submit="onSubmit">
        <FieldGroup>
          <FormField v-slot="{ componentField }" name="otp">
            <FormItem>
              <FormControl>
                <InputOTP class="flex justify-center" :maxlength="6" v-bind="componentField">
                  <InputOTPGroup>
                    <InputOTPSlot :index="0" />
                    <InputOTPSlot :index="1" />
                    <InputOTPSlot :index="2" />
                  </InputOTPGroup>
                  <InputOTPSeparator />
                  <InputOTPGroup>
                    <InputOTPSlot :index="3" />
                    <InputOTPSlot :index="4" />
                    <InputOTPSlot :index="5" />
                  </InputOTPGroup>
                </InputOTP>
              </FormControl>
              <FormMessage />
            </FormItem>
          </FormField>

          <Field>
            <Button type="submit" :disabled="form.isSubmitting.value">
              {{ $t("auth.forgot-password-otp.next") }}
            </Button>
          </Field>
        </FieldGroup>
      </form>
    </CardContent>
  </Card>
</template>

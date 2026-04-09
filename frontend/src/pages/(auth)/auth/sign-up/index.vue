<script setup lang="ts">
import { phoneSendOtp } from "@/client";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import { Field, FieldDescription, FieldGroup } from "@/components/ui/field";
import { FormControl, FormField, FormItem, FormLabel, FormMessage } from "@/components/ui/form";
import { Input } from "@/components/ui/input";
import { PHONE_REGISTER_STORAGE_KEY } from "@/consts";
import { zPhoneSendOtpRequest } from "@/client/zod.gen";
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
const pendingPhone = useSessionStorage<string>(PHONE_REGISTER_STORAGE_KEY, "");

const formSchema = zPhoneSendOtpRequest;

const form = useForm({ validationSchema: toTypedSchema(formSchema) });
const sendOtpMutation = useMutation({
  mutationFn: (phone: string) => phoneSendOtp({ body: { phone } }),
});

const onSubmit = form.handleSubmit(async (values) => {
  const result = await sendOtpMutation.mutateAsync(values.phone);

  if (result.error) {
    toast.error(formatError(result.error));
    return;
  }

  pendingPhone.value = values.phone;
  toast.success(t("auth.sign-up.otp-sent"));
  await router.push("/auth/sign-up/otp");
});
</script>

<template>
  <Card>
    <CardHeader class="text-center">
      <CardTitle class="text-xl">{{ $t("auth.sign-up.title") }}</CardTitle>
      <CardDescription>{{ $t("auth.sign-up.description") }}</CardDescription>
    </CardHeader>

    <CardContent>
      <form @submit="onSubmit">
        <FieldGroup>
          <FormField v-slot="{ componentField }" name="phone">
            <FormItem>
              <FormLabel>{{ $t("auth.sign-up.phone") }}</FormLabel>
              <FormControl>
                <Input
                  type="tel"
                  placeholder="13800138000"
                  autocomplete="tel"
                  v-bind="componentField"
                />
              </FormControl>
              <FormMessage />
            </FormItem>
          </FormField>

          <Field>
            <Button type="submit" class="w-full" :disabled="form.isSubmitting.value">
              <span v-if="form.isSubmitting.value">{{ $t("auth.sign-up.sending") }}</span>
              <span v-else>{{ $t("auth.sign-up.next") }}</span>
            </Button>

            <FieldDescription class="text-center">
              {{ $t("auth.sign-up.have-account") }}
              <RouterLink to="/auth/login" class="underline underline-offset-4">
                {{ $t("auth.sign-up.login") }}
              </RouterLink>
            </FieldDescription>
          </Field>
        </FieldGroup>
      </form>
    </CardContent>
  </Card>
</template>

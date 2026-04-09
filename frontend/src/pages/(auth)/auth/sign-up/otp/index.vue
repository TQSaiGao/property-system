<script setup lang="ts">
import { phoneRegister, phoneSendOtp } from "@/client";
import type { AuthResponse } from "@/client";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import { Field, FieldGroup } from "@/components/ui/field";
import { FormControl, FormField, FormItem, FormLabel, FormMessage } from "@/components/ui/form";
import { Input } from "@/components/ui/input";
import {
  InputOTP,
  InputOTPGroup,
  InputOTPSeparator,
  InputOTPSlot,
} from "@/components/ui/input-otp";
import { AUTH_STORAGE_KEY, PHONE_REGISTER_STORAGE_KEY } from "@/consts";
import { formatError } from "@/utils/fmt";
import { zPhoneRegisterRequest } from "@/client/zod.gen";
import { useMutation } from "@tanstack/vue-query";
import { toTypedSchema } from "@vee-validate/zod";
import { useSessionStorage, useStorage } from "@vueuse/core";
import { useForm } from "vee-validate";
import { onMounted, onUnmounted, ref } from "vue";
import { useI18n } from "vue-i18n";
import { RouterLink, useRouter } from "vue-router";
import { toast } from "vue-sonner";
import z from "zod";

const { t } = useI18n();
const router = useRouter();
const pendingPhone = useSessionStorage<string>(PHONE_REGISTER_STORAGE_KEY, "");
const authStorage = useStorage<AuthResponse>(AUTH_STORAGE_KEY, null, localStorage);

onMounted(() => {
  if (!pendingPhone.value) {
    router.replace("/auth/sign-up");
  } else {
    startCountdown();
  }
});

// ── Resend countdown ──────────────────────────────────────────────
const RESEND_SECONDS = 60;
const countdown = ref(RESEND_SECONDS);
const resending = ref(false);
let timer: ReturnType<typeof setInterval> | null = null;

function startCountdown() {
  countdown.value = RESEND_SECONDS;
  timer = setInterval(() => {
    if (countdown.value <= 1) {
      countdown.value = 0;
      clearInterval(timer!);
      timer = null;
    } else {
      countdown.value--;
    }
  }, 1000);
}

onUnmounted(() => {
  if (timer) clearInterval(timer);
});

async function resend() {
  resending.value = true;
  try {
    const result = await resendOtpMutation.mutateAsync(pendingPhone.value);
    if (result.error) {
      toast.error(formatError(result.error));
      return;
    }
    toast.success(t("auth.sign-up.otp-sent"));
    startCountdown();
  } finally {
    resending.value = false;
  }
}

// ── Form ─────────────────────────────────────────────────────────
const formSchema = zPhoneRegisterRequest
  .omit({ phone: true })
  .extend({
    firstName: z.string().max(50).optional(),
    lastName: z.string().max(50).optional(),
    confirmPassword: z.string(),
  })
  .refine((d) => d.password === d.confirmPassword, {
    message: t("auth.sign-up-otp.passwords-not-match"),
    path: ["confirmPassword"],
  });

const form = useForm({ validationSchema: toTypedSchema(formSchema) });
const resendOtpMutation = useMutation({
  mutationFn: (phone: string) => phoneSendOtp({ body: { phone } }),
});
const registerMutation = useMutation({
  mutationFn: (payload: {
    phone: string;
    otp: string;
    username: string;
    password: string;
    firstName?: string;
    lastName?: string;
  }) => phoneRegister({ body: payload }),
});

const onSubmit = form.handleSubmit(async (values) => {
  const result = await registerMutation.mutateAsync({
    phone: pendingPhone.value,
    otp: values.otp,
    username: values.username,
    password: values.password,
    firstName: values.firstName || undefined,
    lastName: values.lastName || undefined,
  });

  if (result.error) {
    toast.error(formatError(result.error));
    return;
  }

  authStorage.value = result.data!;
  pendingPhone.value = "";
  toast.success(t("auth.sign-up-otp.register-success"));
  await router.push("/dashboard");
});
</script>

<template>
  <Card>
    <CardHeader class="text-center">
      <CardTitle class="text-xl">{{ $t("auth.sign-up-otp.title") }}</CardTitle>
      <CardDescription>
        {{ $t("auth.sign-up-otp.description") }}
        <span v-if="pendingPhone" class="block font-medium text-foreground mt-1">
          {{ pendingPhone }}
        </span>
      </CardDescription>
    </CardHeader>

    <CardContent>
      <form @submit="onSubmit">
        <FieldGroup>
          <!-- OTP -->
          <FormField v-slot="{ componentField }" name="otp">
            <FormItem>
              <FormLabel>{{ $t("auth.sign-up-otp.otp-label") }}</FormLabel>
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

          <!-- Name -->
          <div class="grid grid-cols-2 gap-3">
            <FormField v-slot="{ componentField }" name="firstName">
              <FormItem>
                <FormLabel>{{ $t("auth.sign-up-otp.first-name") }}</FormLabel>
                <FormControl>
                  <Input v-bind="componentField" autocomplete="given-name" />
                </FormControl>
                <FormMessage />
              </FormItem>
            </FormField>
            <FormField v-slot="{ componentField }" name="lastName">
              <FormItem>
                <FormLabel>{{ $t("auth.sign-up-otp.last-name") }}</FormLabel>
                <FormControl>
                  <Input v-bind="componentField" autocomplete="family-name" />
                </FormControl>
                <FormMessage />
              </FormItem>
            </FormField>
          </div>

          <!-- Username -->
          <FormField v-slot="{ componentField }" name="username">
            <FormItem>
              <FormLabel>{{ $t("auth.sign-up-otp.username") }}</FormLabel>
              <FormControl>
                <Input v-bind="componentField" autocomplete="username" />
              </FormControl>
              <FormMessage />
            </FormItem>
          </FormField>

          <!-- Password -->
          <FormField v-slot="{ componentField }" name="password">
            <FormItem>
              <FormLabel>{{ $t("auth.sign-up-otp.password") }}</FormLabel>
              <FormControl>
                <Input type="password" v-bind="componentField" autocomplete="new-password" />
              </FormControl>
              <FormMessage />
            </FormItem>
          </FormField>

          <!-- Confirm password -->
          <FormField v-slot="{ componentField }" name="confirmPassword">
            <FormItem>
              <FormLabel>{{ $t("auth.sign-up-otp.confirm-password") }}</FormLabel>
              <FormControl>
                <Input type="password" v-bind="componentField" autocomplete="new-password" />
              </FormControl>
              <FormMessage />
            </FormItem>
          </FormField>

          <Field>
            <Button type="submit" class="w-full" :disabled="form.isSubmitting.value">
              {{ $t("auth.sign-up-otp.verify") }}
            </Button>

            <!-- Resend -->
            <div class="text-center text-sm text-muted-foreground">
              <span v-if="countdown > 0">
                {{ $t("auth.sign-up-otp.resend-after", { seconds: countdown }) }}
              </span>
              <button
                v-else
                type="button"
                class="underline underline-offset-4 text-foreground disabled:opacity-50"
                :disabled="resending"
                @click="resend"
              >
                {{ resending ? $t("auth.sign-up-otp.resending") : $t("auth.sign-up-otp.resend") }}
              </button>
            </div>

            <!-- Back -->
            <div class="text-center text-sm text-muted-foreground">
              <RouterLink to="/auth/sign-up" class="underline underline-offset-4">
                {{ $t("auth.sign-up-otp.back") }}
              </RouterLink>
            </div>
          </Field>
        </FieldGroup>
      </form>
    </CardContent>
  </Card>
</template>

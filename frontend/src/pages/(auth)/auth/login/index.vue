<script setup lang="ts">
import WechatIcon from "@/assets/icons/3rd/wechat.svg";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import { Field, FieldDescription, FieldGroup, FieldSeparator } from "@/components/ui/field";
import { FormControl, FormField, FormItem, FormLabel, FormMessage } from "@/components/ui/form";
import { Input } from "@/components/ui/input";
import { zLoginRequest } from "@/client/zod.gen";
import { useAppConfig } from "@/hooks/use-app-config";
import { useAuth } from "@/hooks/use-auth";
import { formatError } from "@/utils/fmt";
import { toTypedSchema } from "@vee-validate/zod";
import { useForm } from "vee-validate";
import { useI18n } from "vue-i18n";
import { RouterLink, useRouter } from "vue-router";
import { toast } from "vue-sonner";

const { config } = useAppConfig();

const { t } = useI18n();

const formSchema = zLoginRequest;

const form = useForm({
  validationSchema: toTypedSchema(formSchema),
});

const router = useRouter();

const { login } = useAuth();

const WECHAT_APPID = import.meta.env.VITE_WECHAT_APPID ?? "";
const WECHAT_REDIRECT_URI = encodeURIComponent(`${window.location.origin}/auth/wechat-callback`);

function loginWithWechat() {
  const url =
    `https://open.weixin.qq.com/connect/oauth2/authorize` +
    `?appid=${WECHAT_APPID}` +
    `&redirect_uri=${WECHAT_REDIRECT_URI}` +
    `&response_type=code` +
    `&scope=snsapi_userinfo` +
    `&state=login` +
    `#wechat_redirect`;
  window.location.href = url;
}

const onSubmit = form.handleSubmit(async (values) => {
  try {
    const result = await login.mutateAsync(values);

    console.log(result);

    if (result.error) {
      toast.error(formatError(result.error));
      return;
    }

    toast.success(t("auth.login.login-success"));

    await router.push("/dashboard");
  } catch (error) {
    console.error(error);
  }
});
</script>

<template>
  <Card>
    <CardHeader class="text-center">
      <CardTitle class="text-xl">{{ $t("auth.login.title") }}</CardTitle>

      <CardDescription>
        {{ $t("auth.login.description") }}
      </CardDescription>
    </CardHeader>

    <CardContent>
      <form @submit="onSubmit">
        <FieldGroup>
          <Field v-if="config?.allowWechatLogin">
            <Button variant="outline" type="button" @click="loginWithWechat">
              <WechatIcon class="size-4 shrink-0" />
              <span>{{ $t("auth.login.login-with-wechat") }}</span>
            </Button>
          </Field>

          <FieldSeparator
            v-if="config?.allowWechatLogin"
            class="*:data-[slot=field-separator-content]:bg-card"
          >
            {{ $t("auth.login.or-continue-with") }}
          </FieldSeparator>

          <FormField v-slot="{ componentField }" name="username">
            <FormItem>
              <FormLabel>{{ $t("auth.login.username") }}</FormLabel>
              <FormControl>
                <Input type="text" v-bind="componentField" />
              </FormControl>
              <FormMessage />
            </FormItem>
          </FormField>

          <FormField v-slot="{ componentField }" name="password">
            <FormItem>
              <div class="flex items-center">
                <FormLabel>{{ $t("auth.login.password") }}</FormLabel>
                <RouterLink
                  v-if="config?.allowAccountRecovery"
                  to="/auth/forgot"
                  class="ml-auto text-sm underline-offset-4 hover:underline"
                >
                  {{ $t("auth.login.forgot-password") }}
                </RouterLink>
              </div>
              <FormControl>
                <Input type="password" v-bind="componentField" />
              </FormControl>
              <FormMessage />
            </FormItem>
          </FormField>

          <Field>
            <Button type="submit" :disabled="login.isPending.value">
              {{ $t("auth.login.login") }}
            </Button>

            <FieldDescription
              v-if="config?.allowPhoneRegister || config?.allowUsernameRegister"
              class="text-center"
            >
              {{ $t("auth.login.dont-have-account") }}

              <RouterLink to="/auth/sign-up">
                {{ $t("auth.login.sign-up") }}
              </RouterLink>
            </FieldDescription>
          </Field>
        </FieldGroup>
      </form>
    </CardContent>
  </Card>
</template>

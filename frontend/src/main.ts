import messages from "@intlify/unplugin-vue-i18n/messages";
import { QueryClient, VueQueryPlugin } from "@tanstack/vue-query";
import { createApp } from "vue";

import "./style.css";
import { createI18n } from "vue-i18n";

import App from "./App.vue";
import { client } from "./client/client.gen";
import { AUTH_STORAGE_KEY } from "./consts";
import { router } from "./router";

client.interceptors.request.use((request) => {
  const raw = localStorage.getItem(AUTH_STORAGE_KEY);
  if (raw) {
    try {
      const auth = JSON.parse(raw);
      if (auth?.token) {
        request.headers.set("Authorization", `Bearer ${auth.token}`);
      }
    } catch {
      // ignore malformed storage
    }
  }
  return request;
});

const i18n = createI18n({
  locale: "zh-cn",
  messages,
});

const queryClient = new QueryClient({
  defaultOptions: {
    queries: {
      staleTime: 30_000,
      gcTime: 5 * 60_000,
      retry: 1,
      refetchOnWindowFocus: false,
      refetchOnReconnect: "always",
    },
  },
});

createApp(App).use(i18n).use(router).use(VueQueryPlugin, { queryClient }).mount("#app");

import path from "node:path";

import VueI18nPlugin from "@intlify/unplugin-vue-i18n/vite";
import tailwindcss from "@tailwindcss/vite";
import vue from "@vitejs/plugin-vue";
import { defineConfig } from "vite";
import vueDevTools from "vite-plugin-vue-devtools";
import svgLoader from "vite-svg-loader";
import VueRouter from "vue-router/vite";

const isDev = process.env.NODE_ENV === "development";

export default defineConfig({
  clearScreen: false,
  server: isDev
    ? {
        proxy: {
          "/api": {
            target: "http://localhost:8080",
            changeOrigin: true,
          },
        },
      }
    : undefined,
  plugins: [
    VueRouter({
      routesFolder: "src/pages",
      dts: "src/typed-router.d.ts",
      exclude: ["**/_modules/**"],
    }),
    vue(),
    tailwindcss(),
    VueI18nPlugin({
      runtimeOnly: true,
      compositionOnly: true,
      include: ["messages/**"],
    }),
    vueDevTools(),
    svgLoader(),
  ],
  resolve: {
    alias: {
      "@": path.resolve(__dirname, "./src"),
    },
  },
});

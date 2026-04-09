import { defineConfig } from "@hey-api/openapi-ts";

export default defineConfig({
  input: "http://localhost:8080/api/v3/api-docs",
  output: {
    path: "src/client",
    fileName: (name) => name.replace(/([a-z])([A-Z])/g, "$1-$2").toLowerCase(),
  },
  plugins: [
    "@hey-api/client-ofetch",
    "zod",
    {
      name: "@hey-api/sdk",
      validator: true,
    },
    {
      name: "zod",
      responses: true,
      requests: true,
      dates: {
        local: true,
      },
    },
  ],
});

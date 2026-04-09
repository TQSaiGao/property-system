#!/usr/bin/env node
/**
 * Patch auto-generated zod.gen.ts after `openapi-ts` runs.
 *
 * Problem: @hey-api/openapi-ts zod plugin generates `z.string()` for
 * OpenAPI fields with `format: binary` (multipart file uploads).
 * At runtime this causes a Zod validation error because the actual
 * value is a File/Blob object, not a string.
 *
 * Fix: replace `file: z.string()` with `file: z.instanceof(Blob)`
 * inside upload request body schemas.
 */

import { readFileSync, writeFileSync } from "fs";
import { resolve, dirname } from "path";
import { fileURLToPath } from "url";

const __dirname = dirname(fileURLToPath(import.meta.url));
const zodGenPath = resolve(__dirname, "../src/client/zod.gen.ts");

let content = readFileSync(zodGenPath, "utf-8");
const original = content;

// Replace `file: z.string()` inside upload data schemas.
// The pattern is narrowed to the body object so we don't accidentally
// change unrelated string fields named "file".
content = content.replace(
  /(zUploadImage(?:Admin|User)Data\s*=\s*z\.object\(\{\s*body:\s*z\.object\(\{[^}]*?)file:\s*z\.string\(\)/gs,
  "$1file: z.instanceof(Blob)",
);

if (content === original) {
  console.log("[patch-generated] No changes needed in zod.gen.ts");
} else {
  writeFileSync(zodGenPath, content, "utf-8");
  console.log(
    "[patch-generated] Patched zod.gen.ts: z.string() → z.instanceof(Blob) for binary upload fields",
  );
}

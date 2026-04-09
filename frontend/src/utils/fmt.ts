export function formatError(err: unknown): string {
  if (err instanceof Error) {
    return err.message;
  }

  if (typeof err === "object" && err !== null && "message" in err) {
    const message = err.message;
    return typeof message === "string" ? message : String(message);
  }

  return String(err);
}

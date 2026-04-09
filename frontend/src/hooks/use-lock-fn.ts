/* oxlint-disable @typescript-oxlint/no-explicit-any */
import { ref } from "vue";

export type LockFn<P extends any[] = any[], T = any> = (...args: P) => Promise<T>;

/**
 * Hook similar to ahooks useLockFn - prevents concurrent execution of async functions
 * When the function is executing, subsequent calls will be ignored until the function completes
 */
export function useLockFn<P extends any[] = any[], T = any>(fn: LockFn<P, T>): LockFn<P, T> {
  const lockRef = ref(false);
  const fnRef = ref(fn);

  // Update ref on each render to ensure we have the latest fn
  fnRef.value = fn;

  return async (...args: P): Promise<T> => {
    if (lockRef.value) {
      // return Promise.reject(new Error("Function is locked"));
      console.warn(`Function is locked: ${fnRef.value.name}`);
      return undefined as T;
    }

    lockRef.value = true;

    try {
      const result = await fnRef.value(...args);
      return result;
    } finally {
      lockRef.value = false;
    }
  };
}

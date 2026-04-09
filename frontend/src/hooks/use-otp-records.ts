import { listOtpRecords } from "@/client";
import { useQuery } from "@tanstack/vue-query";
import type { Ref } from "vue";

export const OTP_RECORDS_QUERY_KEY = "otp-records";

export const useOtpRecords = (limit?: Ref<number>) => {
  const records = useQuery({
    queryKey: [OTP_RECORDS_QUERY_KEY, limit],
    queryFn: async () => {
      const res = await listOtpRecords(
        limit?.value ? { query: { limit: limit.value } } : undefined,
      );
      return res.data ?? [];
    },
  });

  return { records };
};

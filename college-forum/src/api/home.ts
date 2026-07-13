import http from "@/utils/http";
import type {ResData} from "@/types/http";

export interface HomeMetrics {
  todayPostCount: number;
  campusHotCount: number;
  secondHandNewCount: number;
}

export const homeMetricsApi = () => {
  return http.get<ResData<HomeMetrics>>("/app/home/metrics");
};

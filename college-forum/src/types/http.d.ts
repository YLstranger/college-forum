export interface ResData<T = unknown> {
  code: number;
  msg: string;
  result: T;
  traceId?: string;
}

export interface PageResult<T> {
  pageNum: number;
  pageSize: number;
  total: number;
  pages: number;
  items: T[];
}

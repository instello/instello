'use client'
import type { ProgramResponse } from './programResponse';

export interface PageResponseProgramResponse {
  content?: ProgramResponse[];
  page?: number;
  size?: number;
  totalElements?: number;
  totalPages?: number;
}

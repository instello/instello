'use client'
import type { ProgramClassResponse } from './programClassResponse';

export interface PageResponseProgramClassResponse {
  content?: ProgramClassResponse[];
  page?: number;
  size?: number;
  totalElements?: number;
  totalPages?: number;
}

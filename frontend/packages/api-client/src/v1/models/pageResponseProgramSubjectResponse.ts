'use client'
import type { ProgramSubjectResponse } from './programSubjectResponse';

export interface PageResponseProgramSubjectResponse {
  content?: ProgramSubjectResponse[];
  page?: number;
  size?: number;
  totalElements?: number;
  totalPages?: number;
}

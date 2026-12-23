'use client'
import type { StudentResponse } from './studentResponse';

export interface PageResponseStudentResponse {
  content?: StudentResponse[];
  page?: number;
  size?: number;
  totalElements?: number;
  totalPages?: number;
}

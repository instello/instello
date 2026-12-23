'use client'
import type { SubjectTypeResponse } from './subjectTypeResponse';

export interface PageResponseSubjectTypeResponse {
  content?: SubjectTypeResponse[];
  page?: number;
  size?: number;
  totalElements?: number;
  totalPages?: number;
}

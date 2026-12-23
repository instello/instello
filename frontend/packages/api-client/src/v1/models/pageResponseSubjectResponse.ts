'use client'
import type { SubjectResponse } from './subjectResponse';

export interface PageResponseSubjectResponse {
  content?: SubjectResponse[];
  page?: number;
  size?: number;
  totalElements?: number;
  totalPages?: number;
}

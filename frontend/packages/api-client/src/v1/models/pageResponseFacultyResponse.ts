'use client'
import type { FacultyResponse } from './facultyResponse';

export interface PageResponseFacultyResponse {
  content?: FacultyResponse[];
  page?: number;
  size?: number;
  totalElements?: number;
  totalPages?: number;
}

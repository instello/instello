'use client'

export interface ProgramSubjectResponse {
  archive?: boolean;
  createdAt?: string;
  /** @nullable */
  description?: string | null;
  id?: string;
  subjectCode?: string;
  subjectName?: string;
  subjectTypeName?: string;
  /** @nullable */
  updatedAt?: string | null;
}

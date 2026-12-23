'use client'

export interface SubjectTypeResponse {
  archive?: boolean;
  builtIn?: boolean;
  createdAt?: string;
  id?: string;
  name?: string;
  programSubjectCount?: number;
  /** @nullable */
  updatedAt?: string | null;
}

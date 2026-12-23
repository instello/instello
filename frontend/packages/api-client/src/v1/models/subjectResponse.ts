'use client'

export interface SubjectResponse {
  alias?: string;
  archive?: boolean;
  code?: string;
  colorHash?: string;
  createdAt?: string;
  /** @nullable */
  description?: string | null;
  id?: string;
  name?: string;
  /** @nullable */
  updatedAt?: string | null;
}

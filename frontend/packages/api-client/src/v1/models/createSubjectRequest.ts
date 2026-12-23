'use client'

export interface CreateSubjectRequest {
  /** @pattern [A-Za-z0-9](?:[A-Za-z0-9-]*[A-Za-z0-9])? */
  alias: string;
  code: string;
  colorHash: string;
  /** @nullable */
  description?: string | null;
  name: string;
}

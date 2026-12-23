'use client'

export interface ProgramResponse {
  alias?: string;
  /** Whether the program is archived */
  archived?: boolean;
  createdAt?: string;
  id?: string;
  name?: string;
  /** @nullable */
  updatedAt?: string | null;
}

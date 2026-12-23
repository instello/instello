'use client'

export interface UpdateSubjectRequest {
  /**
     * @nullable
     * @pattern (?s).*\S.*
     */
  code?: string | null;
  /**
     * @nullable
     * @pattern (?s).*\S.*
     */
  colorHash?: string | null;
  /** @nullable */
  description?: string | null;
  /**
     * @nullable
     * @pattern (?s).*\S.*
     */
  name?: string | null;
}

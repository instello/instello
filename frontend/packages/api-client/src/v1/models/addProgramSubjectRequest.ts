'use client'

export interface AddProgramSubjectRequest {
  /** @nullable */
  description?: string | null;
  /** @minLength 1 */
  subjectIdOrAlias: string;
  /** @minLength 1 */
  subjectTypeIdOrName: string;
}

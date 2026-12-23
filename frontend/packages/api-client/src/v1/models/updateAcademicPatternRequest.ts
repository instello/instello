'use client'

export interface UpdateAcademicPatternRequest {
  /**
     * @minLength 0
     * @maxLength 2000
     * @nullable
     */
  description?: string | null;
  /**
     * @minLength 0
     * @maxLength 200
     * @nullable
     */
  name?: string | null;
}

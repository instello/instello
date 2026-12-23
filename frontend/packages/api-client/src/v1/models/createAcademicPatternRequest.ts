'use client'
import type { CreateAcademicPatternRequestSystemType } from './createAcademicPatternRequestSystemType';

export interface CreateAcademicPatternRequest {
  /**
     * @minLength 0
     * @maxLength 2000
     * @nullable
     */
  description?: string | null;
  /**
     * @minimum 1
     * @maximum 20
     */
  durationInYears?: number;
  /**
     * @minLength 0
     * @maxLength 200
     */
  name: string;
  systemType: CreateAcademicPatternRequestSystemType;
}

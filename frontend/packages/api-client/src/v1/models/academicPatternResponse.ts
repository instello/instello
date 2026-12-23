'use client'
import type { AcademicPatternResponseSystemType } from './academicPatternResponseSystemType';
import type { AcademicStageResponse } from './academicStageResponse';

export interface AcademicPatternResponse {
  canBeEdited?: boolean;
  createdAt?: string;
  /** @nullable */
  description?: string | null;
  durationInYears?: number;
  id?: string;
  locked?: boolean;
  name?: string;
  organizationId?: string;
  stages?: AcademicStageResponse[];
  systemType?: AcademicPatternResponseSystemType;
  updatedAt?: string;
}

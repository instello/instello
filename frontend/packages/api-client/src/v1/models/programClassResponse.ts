'use client'
import type { AcademicStageResponse } from './academicStageResponse';

export interface ProgramClassResponse {
  /** Academic stage assigned to this class */
  academicStage?: AcademicStageResponse;
  alias?: string;
  createdAt?: string;
  id?: string;
  institutionId?: string;
  name?: string;
  programId?: string;
  updatedAt?: string;
}

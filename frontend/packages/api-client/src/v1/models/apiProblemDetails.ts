'use client'
import type { ApiProblemDetailsCode } from './apiProblemDetailsCode';
import type { ApiProblemError } from './apiProblemError';

export interface ApiProblemDetails {
  code?: ApiProblemDetailsCode;
  /** @nullable */
  errors?: ApiProblemError[] | null;
  instance?: string;
  message?: string;
  status?: number;
}

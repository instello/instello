'use client'
import type { AddressResponse } from './addressResponse';

export interface InstitutionResponse {
  address?: AddressResponse | null;
  code?: string;
  createdAt?: string;
  id?: string;
  /** @nullable */
  logo?: string | null;
  name?: string;
  slug?: string;
}

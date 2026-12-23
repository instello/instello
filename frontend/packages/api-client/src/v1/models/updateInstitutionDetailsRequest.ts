'use client'
import type { UpdateAddressRequest } from './updateAddressRequest';

export interface UpdateInstitutionDetailsRequest {
  address?: UpdateAddressRequest | null;
  /**
     * @minLength 0
     * @maxLength 255
     * @nullable
     * @pattern (?Us).*\S.*
     */
  name?: string | null;
}

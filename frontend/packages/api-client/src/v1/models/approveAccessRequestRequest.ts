'use client'
import type { AddressRequest } from './addressRequest';

export interface ApproveAccessRequestRequest {
  address?: AddressRequest | null;
  /**
     * @minLength 0
     * @maxLength 255
     * @nullable
     */
  email?: string | null;
  /**
     * @minLength 1
     * @maxLength 200
     * @nullable
     */
  organizationName?: string | null;
  /**
     * @nullable
     * @pattern ^\+?[0-9 ()-]{7,20}$
     */
  phone?: string | null;
}

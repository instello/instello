'use client'
import type { UpdateAddressRequest } from './updateAddressRequest';

export interface UpdateStudentRequest {
  /** Postal address fields to update. Omitted fields keep their current values. */
  address?: UpdateAddressRequest | null;
  /**
     * @minLength 0
     * @maxLength 60
     * @nullable
     * @pattern (?Us).*\S.*
     */
  fatherName?: string | null;
  /**
     * @minLength 0
     * @maxLength 60
     * @nullable
     * @pattern (?Us).*\S.*
     */
  firstName?: string | null;
  /**
     * @minLength 0
     * @maxLength 60
     * @nullable
     * @pattern (?Us).*\S.*
     */
  lastName?: string | null;
  /**
     * @minLength 0
     * @maxLength 60
     * @nullable
     * @pattern (?Us).*\S.*
     */
  motherName?: string | null;
}

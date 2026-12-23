'use client'
import type { AddressRequest } from './addressRequest';

export interface UpdateFacultyRequest {
  address?: AddressRequest | null;
  /** @nullable */
  dateOfBirth?: string | null;
  /**
     * @nullable
     * @pattern (?s).*\S.*
     */
  designation?: string | null;
  /**
     * @minLength 0
     * @maxLength 30
     * @nullable
     * @pattern (?s).*\S.*
     */
  firstName?: string | null;
  /** @nullable */
  joinedDate?: string | null;
  /**
     * @minLength 0
     * @maxLength 30
     * @nullable
     */
  lastName?: string | null;
  /** @nullable */
  qualification?: string | null;
  /**
     * @minLength 0
     * @maxLength 15
     * @nullable
     * @pattern ^(?:(?:\+91|91|0)[ -]?)?[6-9]\d{9}$
     */
  secondaryPhoneNumber?: string | null;
  /** @nullable */
  specialization?: string | null;
}

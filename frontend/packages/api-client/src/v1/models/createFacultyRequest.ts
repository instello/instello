'use client'
import type { AddressRequest } from './addressRequest';

export interface CreateFacultyRequest {
  /**
     * @minLength 0
     * @maxLength 15
     * @pattern ^(?:(?:\+91|91|0)[ -]?)?[6-9]\d{9}$
     */
  SecondaryPhoneNumber: string;
  address: AddressRequest;
  dateOfBirth: string;
  /** @minLength 1 */
  designation: string;
  /** @minLength 1 */
  email: string;
  /**
     * @minLength 0
     * @maxLength 30
     */
  firstName: string;
  joinedDate: string;
  /**
     * @minLength 0
     * @maxLength 30
     */
  lastName: string;
  /**
     * @minLength 0
     * @maxLength 15
     * @pattern ^(?:(?:\+91|91|0)[ -]?)?[6-9]\d{9}$
     */
  primaryPhoneNumber: string;
  /** @nullable */
  profilePhoto?: string | null;
  /** @minLength 1 */
  qualification: string;
  /** @minLength 1 */
  specialization: string;
  /**
     * @minLength 0
     * @maxLength 15
     */
  staffId: string;
}

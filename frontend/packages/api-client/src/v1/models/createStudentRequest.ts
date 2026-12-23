'use client'
import type { AddressRequest } from './addressRequest';

export interface CreateStudentRequest {
  /** Student’s complete postal address */
  address: AddressRequest;
  /**
     * Student’s email address
     * @minLength 0
     * @maxLength 255
     */
  email: string;
  /**
     * @minLength 0
     * @maxLength 60
     */
  fatherName: string;
  /**
     * @minLength 10
     * @maxLength 15
     * @nullable
     * @pattern ^(?:(?:\+91|91|0)[ -]?)?[6-9]\d{9}$
     */
  fatherPrimaryPhoneNumber?: string | null;
  /**
     * @minLength 10
     * @maxLength 15
     * @nullable
     * @pattern ^(?:(?:\+91|91|0)[ -]?)?[6-9]\d{9}$
     */
  fatherSecondaryPhoneNumber?: string | null;
  /**
     * Student’s given name
     * @minLength 0
     * @maxLength 60
     */
  firstName: string;
  /**
     * Student’s family name
     * @minLength 0
     * @maxLength 60
     */
  lastName: string;
  /**
     * @minLength 0
     * @maxLength 60
     */
  motherName: string;
  /**
     * @minLength 10
     * @maxLength 15
     * @nullable
     * @pattern ^(?:(?:\+91|91|0)[ -]?)?[6-9]\d{9}$
     */
  motherPrimaryPhoneNumber?: string | null;
  /**
     * @minLength 10
     * @maxLength 15
     * @nullable
     * @pattern ^(?:(?:\+91|91|0)[ -]?)?[6-9]\d{9}$
     */
  motherSecondaryPhoneNumber?: string | null;
  /**
     * @minLength 10
     * @maxLength 15
     * @pattern ^(?:(?:\+91|91|0)[ -]?)?[6-9]\d{9}$
     */
  primaryPhoneNumber: string;
  /**
     * @minLength 10
     * @maxLength 15
     * @nullable
     * @pattern ^(?:(?:\+91|91|0)[ -]?)?[6-9]\d{9}$
     */
  secondaryPhoneNumber?: string | null;
  /**
     * USN unique within the institution. Use letters, digits, and hyphens, starting and ending with a letter or digit.
     * @minLength 0
     * @maxLength 30
     * @pattern [A-Za-z0-9](?:[A-Za-z0-9-]*[A-Za-z0-9])?
     */
  usn: string;
}

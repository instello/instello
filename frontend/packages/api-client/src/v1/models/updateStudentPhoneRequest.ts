'use client'

export interface UpdateStudentPhoneRequest {
  /**
     * New phone number. Send null to clear an optional number.
     * @minLength 10
     * @maxLength 15
     * @nullable
     * @pattern ^(?:(?:\+91|91|0)[ -]?)?[6-9]\d{9}$
     */
  phoneNumber: string | null;
}

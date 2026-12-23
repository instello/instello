'use client'

export interface UpdateAddressRequest {
  /**
     * @minLength 0
     * @maxLength 100
     * @nullable
     * @pattern (?Us).*\S.*
     */
  city?: string | null;
  /**
     * @minLength 0
     * @maxLength 255
     * @nullable
     * @pattern (?Us).*\S.*
     */
  lineOne?: string | null;
  /**
     * @minLength 0
     * @maxLength 255
     * @nullable
     * @pattern (?Us).*\S.*
     */
  lineTwo?: string | null;
  /**
     * @nullable
     * @pattern [0-9]{6}
     */
  postalCode?: string | null;
  /**
     * @minLength 0
     * @maxLength 100
     * @nullable
     * @pattern (?Us).*\S.*
     */
  state?: string | null;
}

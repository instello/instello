'use client'
import type { AddressRequest } from './addressRequest';

export interface CreateInstitutionRequest {
  /**
     * The Academic Pattern `id` adopted by institution
     * @minLength 1
     */
  academicPatternId: string;
  /** The institution's complete address */
  address: AddressRequest;
  /**
     * The institution's unique code
     * @minLength 0
     * @maxLength 255
     * @pattern [A-Za-z0-9](?:[A-Za-z0-9-]*[A-Za-z0-9])?
     */
  code: string;
  /**
     * The institution's display name
     * @minLength 1
     */
  name: string;
  /**
     * The institution's url friendly short name
     * @minLength 0
     * @maxLength 63
     * @pattern [A-Za-z0-9](?:[A-Za-z0-9-]*[A-Za-z0-9])?
     */
  slug: string;
}

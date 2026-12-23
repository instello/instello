'use client'

export interface AddressResponse {
  city?: string;
  country?: string;
  lineOne?: string;
  /** @nullable */
  lineTwo?: string | null;
  postalCode?: string;
  state?: string;
}

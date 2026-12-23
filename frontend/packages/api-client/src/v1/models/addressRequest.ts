'use client'

export interface AddressRequest {
  /** City name */
  city?: string;
  /** Address line number one */
  lineOne: string;
  /**
     * (optional) Address line number two if any
     * @nullable
     */
  lineTwo?: string | null;
  /** Six digits postal/zip code */
  postalCode?: string;
  /** State name */
  state?: string;
}

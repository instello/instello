'use client'

export interface UpdateProgramNameRequest {
  /**
     * New program display name
     * @minLength 0
     * @maxLength 60
     */
  name: string;
}

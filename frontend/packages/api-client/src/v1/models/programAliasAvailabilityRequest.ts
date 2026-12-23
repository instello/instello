'use client'

export interface ProgramAliasAvailabilityRequest {
  /**
     * Program alias to check
     * @minLength 0
     * @maxLength 255
     * @pattern [A-Za-z0-9](?:[A-Za-z0-9-]*[A-Za-z0-9])?
     */
  alias: string;
}

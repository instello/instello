'use client'

export interface ProgramClassAliasAvailabilityRequest {
  /**
     * Class alias to check within the program
     * @minLength 0
     * @maxLength 30
     * @pattern [A-Za-z0-9](?:[A-Za-z0-9-]*[A-Za-z0-9])?
     */
  alias: string;
}

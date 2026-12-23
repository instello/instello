'use client'

export interface CreateProgramRequest {
  /**
     * Program alias. Use letters, digits, and hyphens, starting and ending with a letter or digit.
     * @minLength 0
     * @maxLength 255
     * @pattern [A-Za-z0-9](?:[A-Za-z0-9-]*[A-Za-z0-9])?
     */
  alias: string;
  /**
     * Program display name
     * @minLength 0
     * @maxLength 60
     */
  name: string;
}

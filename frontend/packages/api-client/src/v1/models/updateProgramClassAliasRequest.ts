'use client'

export interface UpdateProgramClassAliasRequest {
  /**
     * New class alias, unique within the program. Use letters, digits, and hyphens, starting and ending with a letter or digit.
     * @minLength 0
     * @maxLength 30
     * @pattern [A-Za-z0-9](?:[A-Za-z0-9-]*[A-Za-z0-9])?
     */
  alias: string;
}

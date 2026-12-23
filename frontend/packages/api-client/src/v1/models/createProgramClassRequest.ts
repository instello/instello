'use client'

export interface CreateProgramClassRequest {
  /**
     * Academic stage ID or alias in the institution’s academic pattern
     * @minLength 1
     */
  academicStage: string;
  /**
     * Class alias, unique within the program. Use letters, digits, and hyphens, starting and ending with a letter or digit.
     * @minLength 0
     * @maxLength 30
     * @pattern [A-Za-z0-9](?:[A-Za-z0-9-]*[A-Za-z0-9])?
     */
  alias: string;
  /**
     * The program class's unique name inside program
     * @minLength 0
     * @maxLength 30
     */
  name: string;
}

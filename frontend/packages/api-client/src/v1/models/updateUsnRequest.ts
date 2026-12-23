'use client'

export interface UpdateUsnRequest {
  /**
     * USN unique within the institution. Use letters, digits, and hyphens, starting and ending with a letter or digit.
     * @minLength 0
     * @maxLength 30
     * @pattern [A-Za-z0-9](?:[A-Za-z0-9-]*[A-Za-z0-9])?
     */
  usn: string;
}

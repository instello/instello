'use client'

export interface UpdateProgramClassNameRequest {
  /**
     * New class name within the program
     * @minLength 0
     * @maxLength 30
     */
  name: string;
}

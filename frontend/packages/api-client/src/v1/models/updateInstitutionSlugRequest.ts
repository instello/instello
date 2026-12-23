'use client'

export interface UpdateInstitutionSlugRequest {
  /**
     * New institution short url friendly slug
     * @minLength 0
     * @maxLength 63
     * @pattern [A-Za-z0-9](?:[A-Za-z0-9-]*[A-Za-z0-9])?
     */
  slug: string;
}

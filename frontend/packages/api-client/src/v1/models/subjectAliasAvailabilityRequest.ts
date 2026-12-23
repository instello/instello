'use client'

export interface SubjectAliasAvailabilityRequest {
  /** @pattern [A-Za-z0-9](?:[A-Za-z0-9-]*[A-Za-z0-9])? */
  alias: string;
}

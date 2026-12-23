'use client'
import type { CurrentUserResponseAuthoritiesItem } from './currentUserResponseAuthoritiesItem';
import type { Profile } from './profile';

export interface CurrentUserResponse {
  authorities?: CurrentUserResponseAuthoritiesItem[];
  email?: string;
  /** @nullable */
  emailVerifiedAt?: string | null;
  id?: string;
  profile?: Profile | null;
}

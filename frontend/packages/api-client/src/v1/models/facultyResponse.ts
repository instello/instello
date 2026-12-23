'use client'
import type { AddressResponse } from './addressResponse';

export interface FacultyResponse {
  active?: boolean;
  address?: AddressResponse | null;
  createdAt?: string;
  dateOfBirth?: string;
  designation?: string;
  email?: string;
  firstName?: string;
  id?: string;
  /** @nullable */
  inactivatedAt?: string | null;
  /** @nullable */
  joinedDate?: string | null;
  /** @nullable */
  lastName?: string | null;
  primaryPhoneNumber?: string;
  /** @nullable */
  profilePhoto?: string | null;
  /** @nullable */
  qualification?: string | null;
  /** @nullable */
  secondaryPhoneNumber?: string | null;
  /** @nullable */
  specialization?: string | null;
  staffId?: string;
}

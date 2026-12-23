'use client'
import type { AddressResponse } from './addressResponse';

export interface StudentResponse {
  active?: boolean;
  address?: AddressResponse;
  classAlias?: string;
  className?: string;
  createdAt?: string;
  email?: string;
  fatherName?: string;
  /** @nullable */
  fatherPrimaryPhoneNumber?: string | null;
  /** @nullable */
  fatherSecondaryPhoneNumber?: string | null;
  firstName?: string;
  id?: string;
  institutionId?: string;
  institutionName?: string;
  lastName?: string;
  motherName?: string;
  /** @nullable */
  motherPrimaryPhoneNumber?: string | null;
  /** @nullable */
  motherSecondaryPhoneNumber?: string | null;
  primaryPhoneNumber?: string;
  /** @nullable */
  profilePhoto?: string | null;
  programAlias?: string;
  programClassId?: string;
  programId?: string;
  programName?: string;
  /** @nullable */
  secondaryPhoneNumber?: string | null;
  /** @nullable */
  updatedAt?: string | null;
  usn?: string;
}

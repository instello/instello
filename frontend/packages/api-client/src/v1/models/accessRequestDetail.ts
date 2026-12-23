'use client'
import type { AccessRequestDetailStatus } from './accessRequestDetailStatus';
import type { AddressResponse } from './addressResponse';
import type { InvitationInfo } from './invitationInfo';
import type { OrganizationInfo } from './organizationInfo';

export interface AccessRequestDetail {
  address?: AddressResponse | null;
  /** @nullable */
  adminNotes?: string | null;
  createdAt?: string;
  email?: string;
  firstName?: string;
  id?: string;
  invitation?: InvitationInfo | null;
  lastName?: string;
  /** @nullable */
  message?: string | null;
  organization?: OrganizationInfo | null;
  organizationName?: string;
  phone?: string;
  /** @nullable */
  rejectionReason?: string | null;
  /** @nullable */
  reviewedAt?: string | null;
  /** @nullable */
  reviewedBy?: string | null;
  status?: AccessRequestDetailStatus;
  updatedAt?: string;
}

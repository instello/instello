'use client'

/**
 * @nullable
 */
export type UpdateAccessRequestRequestStatus = typeof UpdateAccessRequestRequestStatus[keyof typeof UpdateAccessRequestRequestStatus] | null;


export const UpdateAccessRequestRequestStatus = {
  PENDING: 'PENDING',
  CONTACTED: 'CONTACTED',
  APPROVED: 'APPROVED',
  REJECTED: 'REJECTED',
} as const;

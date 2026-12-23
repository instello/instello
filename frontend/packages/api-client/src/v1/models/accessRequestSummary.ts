'use client'
import type { AccessRequestSummaryStatus } from './accessRequestSummaryStatus';

export interface AccessRequestSummary {
  /** @nullable */
  city?: string | null;
  createdAt?: string;
  email?: string;
  firstName?: string;
  id?: string;
  lastName?: string;
  organizationName?: string;
  phone?: string;
  /** @nullable */
  state?: string | null;
  status?: AccessRequestSummaryStatus;
}

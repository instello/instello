'use client'
import type { Pageable } from './pageable';

export type ListArchivedSubjectsParams = {
/**
 * @nullable
 */
search?: string | null;
pageable: Pageable;
};

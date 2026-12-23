'use client'
import type { Pageable } from './pageable';

export type ListSubjectsParams = {
/**
 * @nullable
 */
search?: string | null;
pageable: Pageable;
};

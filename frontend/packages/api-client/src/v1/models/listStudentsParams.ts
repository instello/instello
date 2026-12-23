'use client'

export type ListStudentsParams = {
/**
 * Case-insensitive search by USN, name, or email
 * @nullable
 */
search?: string | null;
/**
 * Set to true for active students or false for inactive students. Defaults to true.
 * @nullable
 */
active?: boolean | null;
/**
 * Zero-based page index (0..N)
 * @minimum 0
 */
page?: number;
/**
 * The size of the page to be returned
 * @minimum 1
 */
size?: number;
/**
 * Sorting criteria in the format: property,(asc|desc). Default sort order is ascending. Multiple sort criteria are supported.
 */
sort?: string[];
};

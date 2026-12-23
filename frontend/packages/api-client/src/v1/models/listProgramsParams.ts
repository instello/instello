'use client'

export type ListProgramsParams = {
/**
 * Case-insensitive search by name or alias
 * @nullable
 */
search?: string | null;
/**
 * Set to true for archived programs or false for active programs. Defaults to false.
 * @nullable
 */
archived?: boolean | null;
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

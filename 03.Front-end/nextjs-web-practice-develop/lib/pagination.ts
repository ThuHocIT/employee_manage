/**
 * Helper function to generate pagination page items
 * Supports proper ellipsis handling for edge cases
 * 
 * @param currentPage - Current page number (1-indexed)
 * @param totalPages - Total number of pages
 * @returns Array of page items (numbers and 'ellipsis' strings)
 */
export function generatePaginationPages(currentPage: number, totalPages: number): (number | string)[] {
  if (totalPages <= 1) {
    return [1];
  }

  // For 2-3 pages, show all without ellipsis
  if (totalPages <= 3) {
    return Array.from({ length: totalPages }, (_, i) => i + 1);
  }

  const pages: (number | string)[] = [];
  const window = 1; // Number of pages to show around current page

  // Always show first page
  pages.push(1);

  // Calculate range around current page
  const start = Math.max(2, currentPage - window);
  const end = Math.min(totalPages - 1, currentPage + window);

  // Add left ellipsis if there's a gap from page 1
  if (start > 2) {
    pages.push('ellipsis');
  }

  // Add pages in range
  for (let i = start; i <= end; i++) {
    pages.push(i);
  }

  // Add right ellipsis if there's a gap to last page
  if (end < totalPages - 1) {
    pages.push('ellipsis');
  }

  // Always show last page
  pages.push(totalPages);

  return pages;
}

/**
 * Type for pagination page item
 */
export type PaginationPageItem = number | 'ellipsis';

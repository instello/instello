import type { PageResponseAccessRequestSummary } from "@instello/api-client"
import { Button } from "@instello/ui/components/button"
import { Label } from "@instello/ui/components/label"
import { NativeSelect, NativeSelectOption } from "@instello/ui/components/native-select"
import {
  Pagination,
  PaginationContent,
  PaginationEllipsis,
  PaginationItem,
} from "@instello/ui/components/pagination"
import { IconChevronLeft, IconChevronRight } from "@tabler/icons-react"
import { Fragment } from "react"

type Props = {
  data: PageResponseAccessRequestSummary
  onPage: (index: number) => void
  onSize: (size: number) => void
}

export function RequestPagination({ data, onPage, onSize }: Props) {
  const { page = 0, size = 20, totalElements = 0, totalPages = 0, content = [] } = data
  const start = page * size
  const last = totalPages - 1
  const pages =
    totalPages <= 7
      ? Array.from({ length: totalPages }, (_, i) => i)
      : [
          0,
          ...Array.from({ length: 3 }, (_, i) => Math.min(Math.max(1, page - 1), last - 3) + i),
          last,
        ]
  return (
    <div className="flex w-full flex-wrap items-center justify-between gap-4">
      <div className="flex flex-wrap items-center gap-3">
        <Label htmlFor="page-size">Rows per page</Label>
        <NativeSelect
          id="page-size"
          size="sm"
          value={size}
          onChange={(e) => onSize(Number(e.target.value))}
        >
          {[5, 10, 20, 50, 100].map((n) => (
            <NativeSelectOption key={n} value={n}>
              {n}
            </NativeSelectOption>
          ))}
        </NativeSelect>
        <span aria-live="polite" className="text-sm text-muted-foreground">
          {content.length
            ? `${start + 1}–${start + content.length} of ${totalElements}`
            : "0 requests"}
        </span>
      </div>
      <Pagination aria-label="Access request pages" className="mx-0 w-auto">
        <PaginationContent>
          <PaginationItem>
            <Button
              size="icon-sm"
              variant="outline"
              aria-label="Previous page"
              disabled={page === 0}
              onClick={() => onPage(page - 1)}
            >
              <IconChevronLeft />
            </Button>
          </PaginationItem>
          {pages.map((index, i) => (
            <Fragment key={index}>
              {index - (pages[i - 1] ?? index) > 1 && (
                <PaginationItem className="hidden sm:block">
                  <PaginationEllipsis />
                </PaginationItem>
              )}
              <PaginationItem className="hidden sm:block">
                <Button
                  variant={index === page ? "outline" : "ghost"}
                  size="icon-sm"
                  aria-label={`Page ${index + 1}`}
                  aria-current={index === page ? "page" : undefined}
                  onClick={() => onPage(index)}
                >
                  {index + 1}
                </Button>
              </PaginationItem>
            </Fragment>
          ))}
          <PaginationItem className="px-2 text-sm sm:hidden">
            Page {page + 1} of {Math.max(1, totalPages)}
          </PaginationItem>
          <PaginationItem>
            <Button
              size="icon-sm"
              variant="outline"
              aria-label="Next page"
              disabled={page >= last}
              onClick={() => onPage(page + 1)}
            >
              <IconChevronRight />
            </Button>
          </PaginationItem>
        </PaginationContent>
      </Pagination>
    </div>
  )
}

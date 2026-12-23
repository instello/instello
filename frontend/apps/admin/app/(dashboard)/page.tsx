"use client"

import { ListStatus } from "@instello/api-client"
import { useList } from "@instello/api-client/query"
import { Badge } from "@instello/ui/components/badge"
import { Button } from "@instello/ui/components/button"
import { Card, CardContent } from "@instello/ui/components/card"
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuRadioGroup,
  DropdownMenuRadioItem,
  DropdownMenuTrigger,
} from "@instello/ui/components/dropdown-menu"
import {
  Empty,
  EmptyDescription,
  EmptyHeader,
  EmptyMedia,
  EmptyTitle,
} from "@instello/ui/components/empty"
import { Input } from "@instello/ui/components/input"
import { Spinner } from "@instello/ui/components/spinner"
import { IconFilter, IconInbox, IconSearch } from "@tabler/icons-react"
import { useState } from "react"

const STATUS_OPTIONS = [
  { value: ListStatus.PENDING, label: "Pending" },
  { value: ListStatus.CONTACTED, label: "Contacted" },
  { value: ListStatus.APPROVED, label: "Approved" },
  { value: ListStatus.REJECTED, label: "Rejected" },
] as const

export default function AccessRequestsPage() {
  const [search, setSearch] = useState("")
  const [status, setStatus] = useState<ListStatus>()
  const [page, setPage] = useState(0)
  const { data, isPending, isError, refetch } = useList({
    search: search.trim() || undefined,
    status,
    page,
    size: 20,
  })
  return (
    <div className="flex flex-1 flex-col gap-6 p-6">
      <div className="flex flex-col gap-4 lg:flex-row lg:items-start lg:justify-between">
        <div className="space-y-1">
          <h1 className="font-heading text-2xl font-medium tracking-tight">Access Requests</h1>
          <p className="text-sm text-muted-foreground">
            Review requests for organization owner access.
          </p>
        </div>
        <div className="flex items-center gap-2">
          <div className="relative w-full sm:w-64">
            <IconSearch className="pointer-events-none absolute top-1/2 left-2.5 size-4 -translate-y-1/2 text-muted-foreground" />
            <Input
              value={search}
              aria-label="Search access requests"
              placeholder="Search requests"
              className="pl-8"
              onChange={(event) => {
                setPage(0)
                setSearch(event.target.value)
              }}
            />
          </div>
          <DropdownMenu>
            <DropdownMenuTrigger render={<Button variant="outline" />}>
              <IconFilter />
              {STATUS_OPTIONS.find((option) => option.value === status)?.label ?? "All statuses"}
            </DropdownMenuTrigger>
            <DropdownMenuContent align="end" className="w-44">
              <DropdownMenuRadioGroup
                value={status ?? "all"}
                onValueChange={(value) => {
                  setPage(0)
                  setStatus(STATUS_OPTIONS.find((option) => option.value === value)?.value)
                }}
              >
                <DropdownMenuRadioItem value="all">All statuses</DropdownMenuRadioItem>
                {STATUS_OPTIONS.map((option) => (
                  <DropdownMenuRadioItem key={option.value} value={option.value}>
                    {option.label}
                  </DropdownMenuRadioItem>
                ))}
              </DropdownMenuRadioGroup>
            </DropdownMenuContent>
          </DropdownMenu>
        </div>
      </div>
      <Card className="min-h-80 flex-1">
        <CardContent className="flex flex-1 items-center justify-center">
          {isPending ? (
            <Spinner />
          ) : isError ? (
            <Empty>
              <EmptyHeader>
                <EmptyTitle>Couldn’t load access requests</EmptyTitle>
              </EmptyHeader>
              <Button variant="outline" onClick={() => void refetch()}>
                Retry
              </Button>
            </Empty>
          ) : data?.content?.length ? (
            <ul className="w-full self-start divide-y">
              {data.content.map((request) => (
                <li
                  key={request.id}
                  className="flex flex-wrap items-center justify-between gap-4 py-4"
                >
                  <div>
                    <h2 className="font-medium">{request.organizationName}</h2>
                    <p>
                      {request.firstName} {request.lastName}
                    </p>
                    <p className="text-sm text-muted-foreground">
                      {[request.email, request.phone, request.city, request.state]
                        .filter(Boolean)
                        .join(" · ")}
                    </p>
                  </div>
                  <Badge variant="secondary">{request.status}</Badge>
                </li>
              ))}
            </ul>
          ) : (
            <Empty>
              <EmptyHeader>
                <EmptyMedia variant="icon">
                  <IconInbox />
                </EmptyMedia>
                <EmptyTitle>No access requests</EmptyTitle>
                <EmptyDescription>
                  {search || status
                    ? "Try another search or status."
                    : "New owner requests will appear here."}
                </EmptyDescription>
              </EmptyHeader>
            </Empty>
          )}
        </CardContent>
      </Card>
      {(page > 0 || (data?.totalPages ?? 0) > 1) && (
        <div className="flex items-center justify-end gap-3">
          <Button variant="outline" disabled={!page} onClick={() => setPage(page - 1)}>
            Previous
          </Button>
          Page {page + 1}
          <Button
            variant="outline"
            disabled={page + 1 >= (data?.totalPages ?? 0)}
            onClick={() => setPage(page + 1)}
          >
            Next
          </Button>
        </div>
      )}
    </div>
  )
}

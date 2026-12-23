"use client"

import { ListStatus } from "@instello/api-client"
import { useList } from "@instello/api-client/query"
import { Badge } from "@instello/ui/components/badge"
import { Button } from "@instello/ui/components/button"
import { Card, CardContent, CardFooter } from "@instello/ui/components/card"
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
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "@instello/ui/components/table"
import { IconFilter, IconInbox, IconSearch } from "@tabler/icons-react"
import { useEffect, useState } from "react"
import { RequestPagination } from "./request-pagination"
import { RequestSheet } from "./request-sheet"

const STATUS_OPTIONS = [
  { value: ListStatus.PENDING, label: "Pending" },
  { value: ListStatus.CONTACTED, label: "Contacted" },
  { value: ListStatus.APPROVED, label: "Approved" },
  { value: ListStatus.REJECTED, label: "Rejected" },
] as const

export default function AccessRequestsPage() {
  const [selected, setSelected] = useState<string>()
  const [search, setSearch] = useState("")
  const [status, setStatus] = useState<ListStatus>()
  const [page, setPage] = useState(0)
  const [size, setSize] = useState(20)
  const { data, isPending, isError, refetch } = useList({
    search: search.trim() || undefined,
    status,
    page,
    size,
  })
  // A review can remove the last row of a filtered page.
  useEffect(() => {
    if (data?.totalPages !== undefined && page >= data.totalPages && page > 0)
      setPage(Math.max(0, data.totalPages - 1))
  }, [data?.totalPages, page])
  return (
    <div className="flex min-w-0 flex-1 flex-col gap-6 p-4 sm:p-6">
      <div className="flex flex-col gap-4 lg:flex-row lg:items-start lg:justify-between">
        <div className="flex flex-col gap-1">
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
      {selected && (
        <RequestSheet key={selected} id={selected} onClose={() => setSelected(undefined)} />
      )}
      <Card className="min-w-0 gap-0 py-0">
        <CardContent className="p-0">
          <Table aria-label="Organization access requests">
            <TableHeader>
              <TableRow>
                <TableHead className="pl-5">Organization</TableHead>
                <TableHead className="hidden md:table-cell">Owner</TableHead>
                <TableHead className="hidden xl:table-cell">Phone</TableHead>
                <TableHead className="hidden lg:table-cell">Submitted</TableHead>
                <TableHead>Status</TableHead>
                <TableHead className="pr-5 text-right">Action</TableHead>
              </TableRow>
            </TableHeader>
            <TableBody>
              {!isPending && !isError && data?.content?.length ? (
                data.content.map((request) => (
                  <TableRow key={request.id}>
                    <TableCell className="max-w-64 whitespace-normal break-words py-4 pl-5">
                      <p className="font-medium">{request.organizationName}</p>
                      <p className="text-muted-foreground">
                        {[request.city, request.state].filter(Boolean).join(", ")}
                      </p>
                    </TableCell>
                    <TableCell className="hidden max-w-64 whitespace-normal break-words md:table-cell">
                      <p>
                        {request.firstName} {request.lastName}
                      </p>
                      <p className="text-muted-foreground">{request.email}</p>
                    </TableCell>
                    <TableCell className="hidden xl:table-cell">{request.phone}</TableCell>
                    <TableCell className="hidden lg:table-cell">
                      {request.createdAt && (
                        <time dateTime={request.createdAt}>
                          {new Date(request.createdAt).toLocaleDateString(undefined, {
                            dateStyle: "medium",
                          })}
                        </time>
                      )}
                    </TableCell>
                    <TableCell>
                      <Badge variant={request.status === "APPROVED" ? "default" : "secondary"}>
                        {STATUS_OPTIONS.find((option) => option.value === request.status)?.label ??
                          request.status}
                      </Badge>
                    </TableCell>
                    <TableCell className="pr-5 text-right">
                      <Button
                        variant="outline"
                        size="sm"
                        disabled={!request.id}
                        onClick={() => setSelected(request.id)}
                        aria-label={`View request for ${request.organizationName}`}
                      >
                        View request
                      </Button>
                    </TableCell>
                  </TableRow>
                ))
              ) : (
                <TableRow>
                  <TableCell colSpan={6} className="h-48 whitespace-normal text-center">
                    {isPending ? (
                      <Spinner className="mx-auto" />
                    ) : isError ? (
                      <Empty>
                        <EmptyHeader>
                          <EmptyTitle>Couldn’t load access requests</EmptyTitle>
                        </EmptyHeader>
                        <Button variant="outline" onClick={() => void refetch()}>
                          Retry
                        </Button>
                      </Empty>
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
                  </TableCell>
                </TableRow>
              )}
            </TableBody>
          </Table>
        </CardContent>
        {data && !isError && (
          <CardFooter className="border-t py-4">
            <RequestPagination
              data={data}
              onPage={setPage}
              onSize={(n) => {
                setPage(0)
                setSize(n)
              }}
            />
          </CardFooter>
        )}
      </Card>
    </div>
  )
}

"use client"

import { type AccessRequestDetail, ApiError } from "@instello/api-client"
import {
  getGetQueryKey,
  getListQueryKey,
  useApprove,
  useGet,
  useReject,
  useResendInvitation,
  useUpdate,
} from "@instello/api-client/query"
import { Alert, AlertDescription, AlertTitle } from "@instello/ui/components/alert"
import { Badge } from "@instello/ui/components/badge"
import { Button } from "@instello/ui/components/button"
import {
  Field,
  FieldDescription,
  FieldError,
  FieldGroup,
  FieldLabel,
} from "@instello/ui/components/field"
import { Separator } from "@instello/ui/components/separator"
import {
  Sheet,
  SheetContent,
  SheetDescription,
  SheetHeader,
  SheetTitle,
} from "@instello/ui/components/sheet"
import { Spinner } from "@instello/ui/components/spinner"
import { Textarea } from "@instello/ui/components/textarea"
import { useForm } from "@tanstack/react-form"
import { useQueryClient } from "@tanstack/react-query"
import { useState } from "react"
import { z } from "zod"
import { errorMessage } from "@/lib/auth"

type Props = { id: string; onClose: () => void }
type Decision = "approve" | "reject" | "resend"
const labels = {
  approve: "Confirm approval",
  reject: "Confirm rejection",
  resend: "Confirm resend",
}
const formatDate = (value?: string | null) =>
  value
    ? new Date(value).toLocaleString(undefined, { dateStyle: "medium", timeStyle: "short" })
    : "—"

export function RequestSheet({ id, onClose }: Props) {
  const detail = useGet(id, { query: { refetchOnWindowFocus: false, retry: false } })
  const [busy, setBusy] = useState(false)
  return (
    <Sheet
      open
      onOpenChange={(open) => {
        if (!open && !busy) onClose()
      }}
    >
      <SheetContent
        className="overflow-y-auto data-[side=right]:w-full data-[side=right]:sm:max-w-lg"
        showCloseButton={!busy}
      >
        <SheetHeader>
          <SheetTitle>Access request</SheetTitle>
          <SheetDescription className="break-words">
            {detail.data?.organizationName ?? "Review organization owner access"}
          </SheetDescription>
        </SheetHeader>
        <div className="flex flex-col gap-5 px-4 pb-6 [overflow-wrap:anywhere]">
          {detail.isPending ? (
            <Spinner />
          ) : detail.isError ? (
            <Alert variant="destructive">
              <AlertTitle>Couldn’t load request</AlertTitle>
              <AlertDescription>
                {errorMessage(detail.error)}
                <Button variant="outline" onClick={() => void detail.refetch()}>
                  Retry
                </Button>
              </AlertDescription>
            </Alert>
          ) : (
            <Review id={id} request={detail.data} busy={busy} setBusy={setBusy} />
          )}
        </div>
      </SheetContent>
    </Sheet>
  )
}

function Review({
  id,
  request: r,
  busy,
  setBusy,
}: {
  id: string
  request: AccessRequestDetail
  busy: boolean
  setBusy: (busy: boolean) => void
}) {
  const client = useQueryClient()
  const update = useUpdate()
  const approve = useApprove()
  const reject = useReject()
  const resend = useResendInvitation()
  const [decision, setDecision] = useState<Decision>()
  const [feedback, setFeedback] = useState<{ error?: boolean; text: string }>()
  const open = r.status === "PENDING" || r.status === "CONTACTED"
  const address = r.address
  const invite = r.invitation
  async function save(operation: () => Promise<AccessRequestDetail>, message: string) {
    if (busy) return
    setBusy(true)
    setFeedback(undefined)
    try {
      const result = await operation()
      await client.cancelQueries({ queryKey: getGetQueryKey(id) })
      client.setQueryData(getGetQueryKey(id), result)
      setDecision(undefined)
      setFeedback({ text: message })
      await client.invalidateQueries({ queryKey: getListQueryKey() })
    } catch (error) {
      setFeedback({ error: true, text: errorMessage(error) })
      if (error instanceof ApiError && error.status === 409) {
        await Promise.all([
          client.invalidateQueries({ queryKey: getListQueryKey() }),
          client.invalidateQueries({ queryKey: getGetQueryKey(id) }),
        ])
      }
    } finally {
      setBusy(false)
    }
  }
  const notes = useForm({
    defaultValues: { adminNotes: r.adminNotes ?? "" },
    onSubmit: async ({ value }) => {
      await save(
        () => update.mutateAsync({ id, data: { adminNotes: value.adminNotes.trim() } }),
        "Notes saved.",
      )
    },
  })
  const refusal = useForm({
    defaultValues: { reason: "" },
    onSubmit: async ({ value }) => {
      await save(
        () => reject.mutateAsync({ id, data: { reason: value.reason.trim() } }),
        "Request rejected.",
      )
    },
  })
  function choose(next?: Decision) {
    setFeedback(undefined)
    refusal.reset()
    setDecision(next)
  }
  return (
    <>
      <div className="flex flex-wrap items-center justify-between gap-2">
        <Badge variant="secondary">{r.status}</Badge>
        <FieldDescription>Submitted {formatDate(r.createdAt)}</FieldDescription>
      </div>
      <dl className="grid grid-cols-[auto_1fr] gap-x-5 gap-y-3">
        <dt>Owner</dt>
        <dd>
          {r.firstName} {r.lastName}
        </dd>
        <dt>Email</dt>
        <dd>{r.email}</dd>
        <dt>Phone</dt>
        <dd>{r.phone}</dd>
        <dt>Address</dt>
        <dd>
          {address
            ? [
                address.lineOne,
                address.lineTwo,
                address.city,
                address.state,
                address.postalCode,
                address.country,
              ]
                .filter(Boolean)
                .join(", ")
            : "Not provided"}
        </dd>
        {r.message && (
          <>
            <dt>Message</dt>
            <dd className="whitespace-pre-wrap">{r.message}</dd>
          </>
        )}
        {r.reviewedBy && (
          <>
            <dt>Reviewed by</dt>
            <dd>
              {r.reviewedBy}
              <br />
              {formatDate(r.reviewedAt)}
            </dd>
          </>
        )}
      </dl>
      <Separator />
      {open ? (
        <form
          onSubmit={(e) => {
            e.preventDefault()
            void notes.handleSubmit()
          }}
        >
          <FieldGroup>
            <notes.Field
              name="adminNotes"
              validators={{ onChange: z.string().max(5000, "Use at most 5,000 characters.") }}
            >
              {(field) => (
                <Field data-invalid={!field.state.meta.isValid}>
                  <FieldLabel htmlFor="adminNotes">Admin notes</FieldLabel>
                  <Textarea
                    id="adminNotes"
                    disabled={busy || !!decision}
                    value={field.state.value}
                    onBlur={field.handleBlur}
                    onChange={(e) => field.handleChange(e.target.value)}
                    aria-invalid={!field.state.meta.isValid}
                    aria-describedby="notes-error"
                    placeholder="Record follow-up details"
                  />
                  <FieldError id="notes-error" errors={field.state.meta.errors} />
                </Field>
              )}
            </notes.Field>
            <notes.Subscribe
              selector={(state) => state.values.adminNotes.trim() !== (r.adminNotes ?? "")}
            >
              {(dirty) =>
                dirty ? (
                  <div className="flex gap-2">
                    <Button disabled={busy} type="submit">
                      Save notes
                    </Button>
                    <Button
                      disabled={busy}
                      type="button"
                      variant="outline"
                      onClick={() => notes.reset({ adminNotes: r.adminNotes ?? "" })}
                    >
                      Discard changes
                    </Button>
                  </div>
                ) : !decision ? (
                  <div className="flex flex-wrap gap-2">
                    {r.status === "PENDING" && (
                      <Button
                        disabled={busy}
                        variant="outline"
                        type="button"
                        onClick={() =>
                          void save(
                            () => update.mutateAsync({ id, data: { status: "CONTACTED" } }),
                            "Marked as contacted.",
                          )
                        }
                      >
                        Mark contacted
                      </Button>
                    )}
                    <Button disabled={busy} type="button" onClick={() => choose("approve")}>
                      Approve
                    </Button>
                    <Button
                      disabled={busy}
                      type="button"
                      variant="destructive"
                      onClick={() => choose("reject")}
                    >
                      Reject
                    </Button>
                  </div>
                ) : null
              }
            </notes.Subscribe>
          </FieldGroup>
        </form>
      ) : r.adminNotes ? (
        <Field>
          <FieldLabel>Admin notes</FieldLabel>
          <p className="whitespace-pre-wrap">{r.adminNotes}</p>
        </Field>
      ) : null}
      {r.rejectionReason && (
        <Alert>
          <AlertTitle>Rejection reason</AlertTitle>
          <AlertDescription className="whitespace-pre-wrap">{r.rejectionReason}</AlertDescription>
        </Alert>
      )}
      {r.status === "APPROVED" && (
        <>
          <Field>
            <FieldLabel>Organization</FieldLabel>
            <p>{r.organization?.name}</p>
          </Field>
          <Field>
            <FieldLabel>Owner invitation</FieldLabel>
            <p>{invite?.email ?? r.email}</p>
            {invite && (
              <FieldDescription>
                {invite.status} · Sent {formatDate(invite.createdAt)}
                {invite.status === "PENDING" && ` · Expires ${formatDate(invite.expiresAt)}`}
              </FieldDescription>
            )}
          </Field>
          {invite?.status !== "ACCEPTED" && !decision && (
            <Button disabled={busy} variant="outline" onClick={() => choose("resend")}>
              Resend invitation
            </Button>
          )}
        </>
      )}
      {decision &&
        (decision === "resend"
          ? r.status === "APPROVED" && invite?.status !== "ACCEPTED"
          : open) && (
          <form
            onSubmit={(e) => {
              e.preventDefault()
              if (decision === "reject") void refusal.handleSubmit()
              else if (decision === "approve")
                void save(
                  () => approve.mutateAsync({ id, data: {} }),
                  "Organization created and owner invitation requested.",
                )
              else void save(() => resend.mutateAsync({ id }), "A new invitation was requested.")
            }}
          >
            <FieldGroup>
              {decision === "reject" ? (
                <refusal.Field
                  name="reason"
                  validators={{
                    onChange: z
                      .string()
                      .trim()
                      .min(1, "Enter a rejection reason.")
                      .max(2000, "Use at most 2,000 characters."),
                  }}
                >
                  {(field) => (
                    <Field data-invalid={!field.state.meta.isValid}>
                      <FieldLabel htmlFor="reason">Rejection reason</FieldLabel>
                      <Textarea
                        id="reason"
                        disabled={busy}
                        value={field.state.value}
                        onChange={(e) => field.handleChange(e.target.value)}
                        onBlur={field.handleBlur}
                        aria-invalid={!field.state.meta.isValid}
                        aria-describedby="reason-error"
                      />
                      <FieldError id="reason-error" errors={field.state.meta.errors} />
                    </Field>
                  )}
                </refusal.Field>
              ) : (
                <Alert>
                  <AlertTitle>
                    {decision === "approve"
                      ? "Create organization and invite owner?"
                      : "Replace the previous invitation?"}
                  </AlertTitle>
                  <AlertDescription>
                    {decision === "approve"
                      ? `Approving creates ${r.organizationName} and sends an invitation to ${r.email}.`
                      : `The previous link will stop working. A new invitation will go to ${r.email}.`}
                  </AlertDescription>
                </Alert>
              )}
              <div className="flex flex-wrap gap-2">
                <Button
                  type="submit"
                  disabled={busy}
                  variant={decision === "reject" ? "destructive" : "default"}
                >
                  {labels[decision]}
                </Button>
                <Button type="button" disabled={busy} variant="outline" onClick={() => choose()}>
                  Cancel
                </Button>
              </div>
            </FieldGroup>
          </form>
        )}
      {busy && <Spinner />}
      {feedback && (
        <Alert
          role={feedback.error ? "alert" : "status"}
          variant={feedback.error ? "destructive" : "default"}
        >
          <AlertDescription>{feedback.text}</AlertDescription>
        </Alert>
      )}
    </>
  )
}

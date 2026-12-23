"use client"

import { Button } from "@instello/ui/components/button"
import { Card } from "@instello/ui/components/card"
import { Input } from "@instello/ui/components/input"
import { IconArrowRight, IconBuildingBank, IconCircleCheck, IconUser } from "@tabler/icons-react"
import { type FormEvent, useState } from "react"

const errors: Record<number, string> = {
  400: "Check your contact details and address, then try again.",
  403: "Your session expired. Please submit the form again.",
  409: "A request for this email is already under review.",
  429: "Too many requests. Please wait and try again later.",
}
const unavailable = "We couldn’t confirm your request. Please try again later."

function Field({
  label,
  name,
  wide = false,
  ...props
}: { label: string; name: string; wide?: boolean } & React.ComponentProps<"input">) {
  return (
    <label htmlFor={name} className={wide ? "grid gap-2 sm:col-span-2" : "grid gap-2"}>
      {label}
      <Input
        id={name}
        name={name}
        className="h-11 rounded-xl border-neutral-200 px-3 font-normal shadow-xs placeholder:text-neutral-400"
        required
        maxLength={100}
        pattern=".*\S.*"
        {...props}
      />
    </label>
  )
}

export function AccessRequestForm() {
  const [pending, setPending] = useState(false)
  const [sent, setSent] = useState(false)
  const [error, setError] = useState("")
  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (pending) return
    const data = new FormData(event.currentTarget)
    const read = (key: string) => String(data.get(key) ?? "").trim()
    setPending(true)
    setError("")
    try {
      const csrf = await fetch("/v1/auth/csrf-token", { cache: "no-store" })
      if (!csrf.ok) throw new Error()
      const { token, headerName } = await csrf.json()
      if (!token || !headerName) throw new Error()
      const response = await fetch("/v1/access-requests", {
        method: "POST",
        headers: { "Content-Type": "application/json", [headerName]: token },
        body: JSON.stringify({
          organizationName: read("organizationName"),
          firstName: read("firstName"),
          lastName: read("lastName"),
          email: read("email"),
          phone: read("phone"),
          message: read("message") || undefined,
          address: {
            lineOne: read("lineOne"),
            lineTwo: read("lineTwo") || undefined,
            city: read("city"),
            state: read("state"),
            postalCode: read("postalCode"),
          },
        }),
      })
      if (response.status === 201) {
        setSent(true)
        window.scrollTo(0, 0)
      } else setError(errors[response.status] ?? unavailable)
    } catch {
      setError(unavailable)
    } finally {
      setPending(false)
    }
  }
  if (sent)
    return (
      <Card role="status" className="items-center rounded-3xl bg-white p-10 text-center shadow-lg">
        <IconCircleCheck className="size-12 text-emerald-600" />
        <h2 className="text-3xl font-semibold tracking-tight">Request received</h2>
        <p className="text-base">
          Our team will review your request. If approved, you’ll receive an invitation by email to
          set up owner access.
        </p>
      </Card>
    )
  return (
    <Card className="rounded-3xl bg-white p-5 text-neutral-900 shadow-[0_14px_55px_-25px_#24356030] ring-black/8 sm:p-9">
      <form method="post" onSubmit={submit} className="space-y-7 text-sm font-medium">
        <fieldset disabled={pending} className="grid gap-x-5 gap-y-4 sm:grid-cols-2">
          <legend className="mb-5 flex items-center gap-2.5 text-xl font-semibold tracking-tight">
            <IconUser size={22} />
            Owner details
          </legend>
          <Field
            name="organizationName"
            placeholder="College, university or education group"
            label="Organization name"
            autoComplete="organization"
            maxLength={200}
            wide
          />
          <Field name="firstName" label="First name" autoComplete="given-name" />
          <Field name="lastName" label="Last name" autoComplete="family-name" />
          <Field
            name="email"
            placeholder="you@college.edu"
            type="email"
            label="Work email"
            maxLength={255}
            autoComplete="email"
          />
          <Field
            name="phone"
            placeholder="+91 98765 43210"
            type="tel"
            label="Phone number"
            autoComplete="tel"
            maxLength={21}
            pattern={"(?=.*[0-9])\\+?[0-9 \\(\\)\\-]{7,20}"}
            title="Enter 7 to 20 characters using digits, spaces, parentheses or hyphens, with an optional leading +."
          />
        </fieldset>
        <hr />
        <fieldset disabled={pending} className="grid gap-x-5 gap-y-4 sm:grid-cols-2">
          <legend className="mb-5 flex items-center gap-2.5 text-xl font-semibold tracking-tight">
            <IconBuildingBank size={22} />
            Organization address
          </legend>
          <Field
            name="lineOne"
            placeholder="Building, street and locality"
            label="Street address"
            autoComplete="address-line1"
            maxLength={255}
            wide
          />
          <Field
            name="lineTwo"
            label="Address line 2 (optional)"
            autoComplete="address-line2"
            maxLength={255}
            required={false}
          />
          <Field name="city" label="City" autoComplete="address-level2" />
          <Field name="state" label="State or union territory" autoComplete="address-level1" />
          <Field
            name="postalCode"
            placeholder="6-digit PIN"
            label="PIN code"
            inputMode="numeric"
            autoComplete="postal-code"
            pattern="[0-9]{6}"
            maxLength={6}
            title="Enter a six-digit PIN code."
          />
        </fieldset>
        <label className="grid gap-2">
          Message (optional)
          <textarea
            disabled={pending}
            name="message"
            rows={3}
            placeholder="What would you like to manage with Instello?"
            maxLength={2000}
            className="rounded-xl border border-neutral-200 p-3 font-normal placeholder:text-neutral-400 focus-visible:ring-3 focus-visible:ring-ring/50"
          />
        </label>
        {error && (
          <p role="alert" className="text-destructive">
            {error}
          </p>
        )}
        <Button
          type="submit"
          disabled={pending}
          className="h-12 w-full cursor-pointer rounded-full bg-neutral-900 text-base hover:bg-neutral-700"
        >
          {pending ? (
            "Sending…"
          ) : (
            <>
              Send access request <IconArrowRight />
            </>
          )}
        </Button>
      </form>
    </Card>
  )
}

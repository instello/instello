"use client"

import { Alert, AlertDescription, AlertTitle } from "@instello/ui/components/alert"
import { Button } from "@instello/ui/components/button"
import {
  Card,
  CardContent,
  CardDescription,
  CardFooter,
  CardHeader,
  CardTitle,
} from "@instello/ui/components/card"
import {
  Field,
  FieldError,
  FieldGroup,
  FieldLabel,
  FieldLegend,
  FieldSeparator,
  FieldSet,
} from "@instello/ui/components/field"
import { Input } from "@instello/ui/components/input"
import { Spinner } from "@instello/ui/components/spinner"
import { Textarea } from "@instello/ui/components/textarea"
import { IconArrowRight, IconCircleCheck } from "@tabler/icons-react"
import { useForm } from "@tanstack/react-form"
import { useState } from "react"
import { z } from "zod"

const errors: Record<number, string> = {
  400: "Check your contact details and address, then try again.",
  403: "Your session expired. Please submit the form again.",
  409: "A request for this email is already under review.",
  429: "Too many requests. Please wait and try again later.",
}
const unavailable = "We couldn’t confirm your request. Please try again later."

const required = (label: string, max = 100) =>
  z.string().trim().min(1, `${label} is required.`).max(max)
const schema = z.object({
  organizationName: required("Organization name", 200),
  firstName: required("First name"),
  lastName: required("Last name"),
  email: z.string().trim().max(255).pipe(z.email("Enter a valid work email.")),
  phone: z
    .string()
    .trim()
    .regex(
      /^(?=.*[0-9])\+?[0-9 ()-]{7,20}$/,
      "Enter a valid phone number using 7 to 20 characters.",
    ),
  lineOne: required("Street address", 255),
  lineTwo: z.string().trim().max(255),
  city: required("City"),
  state: required("State or union territory"),
  postalCode: z
    .string()
    .trim()
    .regex(/^[0-9]{6}$/, "Enter a six-digit PIN code."),
  message: z.string().trim().max(2000),
})
type Values = z.infer<typeof schema>
const defaultValues: Values = {
  organizationName: "",
  firstName: "",
  lastName: "",
  email: "",
  phone: "",
  lineOne: "",
  lineTwo: "",
  city: "",
  state: "",
  postalCode: "",
  message: "",
}

export function AccessRequestForm() {
  const [sent, setSent] = useState(false)
  const [error, setError] = useState("")
  const form = useForm({
    defaultValues,
    validators: { onChange: schema },
    onSubmitInvalid: () =>
      requestAnimationFrame(() =>
        document.querySelector<HTMLElement>("#owner-request [aria-invalid=true]")?.focus(),
      ),
    onSubmit: async ({ value }) => {
      const { lineOne, lineTwo, city, state, postalCode, message, ...owner } = schema.parse(value)
      try {
        const csrf = await fetch("/v1/auth/csrf-token", { cache: "no-store" })
        if (!csrf.ok) throw new Error()
        const { token, headerName } = await csrf.json()
        if (!token || !headerName) throw new Error()
        const response = await fetch("/v1/access-requests", {
          method: "POST",
          headers: { "Content-Type": "application/json", [headerName]: token },
          body: JSON.stringify({
            ...owner,
            message: message || undefined,
            address: { lineOne, lineTwo: lineTwo || undefined, city, state, postalCode },
          }),
        })
        if (response.status === 201) {
          setSent(true)
          window.scrollTo(0, 0)
        } else setError(errors[response.status] ?? unavailable)
      } catch {
        setError(unavailable)
      }
    },
  })
  function control(
    name: keyof Values,
    label: string,
    props: Pick<
      React.ComponentProps<"input">,
      "type" | "autoComplete" | "placeholder" | "inputMode"
    > = {},
  ) {
    return (
      <form.Field name={name}>
        {(field) => {
          const { isTouched, isValid, errors } = field.state.meta
          const invalid = isTouched && !isValid
          const inputProps = {
            id: name,
            name,
            value: field.state.value,
            onBlur: field.handleBlur,
            required: name !== "message" && name !== "lineTwo",
            "aria-invalid": invalid,
            "aria-describedby": invalid ? `${name}-error` : undefined,
          }
          return (
            <Field data-invalid={invalid}>
              <FieldLabel htmlFor={name}>{label}</FieldLabel>
              {name === "message" ? (
                <Textarea
                  {...inputProps}
                  placeholder={props.placeholder}
                  onChange={(e) => field.handleChange(e.target.value)}
                />
              ) : (
                <Input
                  {...inputProps}
                  {...props}
                  onChange={(e) => field.handleChange(e.target.value)}
                />
              )}
              {invalid && <FieldError id={`${name}-error`} errors={errors} />}
            </Field>
          )
        }}
      </form.Field>
    )
  }
  if (sent)
    return (
      <Alert role="status">
        <IconCircleCheck />
        <AlertTitle>Request received</AlertTitle>
        <AlertDescription>
          Our team will review your request. If approved, you’ll receive an invitation by email to
          set up owner access.
        </AlertDescription>
      </Alert>
    )
  return (
    <form
      id="owner-request"
      method="post"
      noValidate
      onSubmit={(event) => {
        event.preventDefault()
        if (form.state.isSubmitting) return
        setError("")
        void form.handleSubmit()
      }}
    >
      <form.Subscribe selector={(state) => state.isSubmitting}>
        {(pending) => (
          <Card>
            <CardHeader>
              <CardTitle>Owner details</CardTitle>
              <CardDescription>
                Use the email address where you want to receive your invitation.
              </CardDescription>
            </CardHeader>
            <CardContent>
              <FieldGroup>
                <FieldSet disabled={pending}>
                  {control("organizationName", "Organization name", {
                    placeholder: "College, university or education group",
                    autoComplete: "organization",
                  })}
                  <FieldGroup className="sm:flex-row">
                    {control("firstName", "First name", { autoComplete: "given-name" })}
                    {control("lastName", "Last name", { autoComplete: "family-name" })}
                  </FieldGroup>
                  <FieldGroup className="sm:flex-row">
                    {control("email", "Work email", {
                      type: "email",
                      autoComplete: "email",
                      placeholder: "you@college.edu",
                    })}
                    {control("phone", "Phone number", {
                      type: "tel",
                      autoComplete: "tel",
                      placeholder: "+91 98765 43210",
                    })}
                  </FieldGroup>
                </FieldSet>
                <FieldSeparator />
                <FieldSet disabled={pending}>
                  <FieldLegend>Organization address</FieldLegend>
                  {control("lineOne", "Street address", {
                    autoComplete: "address-line1",
                    placeholder: "Building, street and locality",
                  })}
                  <FieldGroup className="sm:flex-row">
                    {control("lineTwo", "Address line 2 (optional)", {
                      autoComplete: "address-line2",
                    })}
                    {control("city", "City", { autoComplete: "address-level2" })}
                  </FieldGroup>
                  <FieldGroup className="sm:flex-row">
                    {control("state", "State or union territory", {
                      autoComplete: "address-level1",
                    })}
                    {control("postalCode", "PIN code", {
                      autoComplete: "postal-code",
                      inputMode: "numeric",
                      placeholder: "6-digit PIN",
                    })}
                  </FieldGroup>
                  {control("message", "Message (optional)", {
                    placeholder: "What would you like to manage with Instello?",
                  })}
                </FieldSet>
                {error && (
                  <Alert variant="destructive">
                    <AlertDescription>{error}</AlertDescription>
                  </Alert>
                )}
              </FieldGroup>
            </CardContent>
            <CardFooter>
              <Button type="submit" disabled={pending} size="lg" className="w-full">
                {pending ? (
                  <>
                    <Spinner data-icon="inline-start" />
                    Sending…
                  </>
                ) : (
                  <>
                    Send access request <IconArrowRight data-icon="inline-end" />
                  </>
                )}
              </Button>
            </CardFooter>
          </Card>
        )}
      </form.Subscribe>
    </form>
  )
}

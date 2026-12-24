"use client"

import { clearCsrfCache } from "@instello/api-client"
import { useRequestOtp, useVerifyOtp } from "@instello/api-client/query"
import { Button } from "@instello/ui/components/button"
import {
  Card,
  CardContent,
  CardDescription,
  CardHeader,
  CardTitle,
} from "@instello/ui/components/card"
import {
  Field,
  FieldDescription,
  FieldError,
  FieldGroup,
  FieldLabel,
} from "@instello/ui/components/field"
import { Input } from "@instello/ui/components/input"
import { InputOTP, InputOTPGroup, InputOTPSlot } from "@instello/ui/components/input-otp"
import { InstelloLogo } from "@instello/ui/components/instello-logo"
import { useForm } from "@tanstack/react-form"
import { useRouter } from "next/navigation"
import { useEffect, useState } from "react"
import z from "zod"
import { errorMessage } from "@/lib/auth"

const RESEND_COOLDOWN_SECONDS = 60

const loginSchema = z.object({
  email: z
    .string()
    .trim()
    .min(1, "Email is required")
    .pipe(z.email("Enter a valid email address.")),
})

const otpSchema = z.object({
  code: z.string().regex(/^\d{6}$/, "Enter the six-digit code."),
})

export function LoginForm() {
  const router = useRouter()
  const requestOtp = useRequestOtp()
  const verifyOtp = useVerifyOtp()

  const [email, setEmail] = useState<string | null>(null)
  const [error, setError] = useState<string | null>(null)
  const [secondsLeft, setSecondsLeft] = useState(0)

  const loginForm = useForm({
    defaultValues: { email: "" },
    validators: {
      onSubmit: loginSchema,
    },
    onSubmit: async ({ value }) => {
      setError(null)
      try {
        await requestOtp.mutateAsync({ data: { email: value.email.trim() } })
        setEmail(value.email.trim())
        setSecondsLeft(RESEND_COOLDOWN_SECONDS)
      } catch (requestError) {
        setError(errorMessage(requestError))
      }
    },
  })

  useEffect(() => {
    if (secondsLeft <= 0) return
    const timeout = window.setTimeout(() => setSecondsLeft((current) => current - 1), 1000)
    return () => window.clearTimeout(timeout)
  }, [secondsLeft])

  const otpForm = useForm({
    defaultValues: { code: "" },
    validators: { onSubmit: otpSchema },
    onSubmit: async ({ value }) => {
      if (!email || requestOtp.isPending) return
      setError(null)
      try {
        await verifyOtp.mutateAsync({ data: { email, code: value.code } })
        clearCsrfCache()
        router.replace("/")
        router.refresh()
      } catch (verifyError) {
        setError(errorMessage(verifyError))
      }
    },
  })

  async function onResend() {
    if (!email || secondsLeft > 0 || verifyOtp.isPending) return
    setError(null)
    try {
      await requestOtp.mutateAsync({ data: { email } })
      otpForm.reset()
      setSecondsLeft(RESEND_COOLDOWN_SECONDS)
    } catch (requestError) {
      setError(errorMessage(requestError))
    }
  }

  return (
    <main className="flex min-h-svh flex-col items-center justify-center gap-8 p-6">
      <InstelloLogo />

      {email === null ? (
        <form
          className="w-full max-w-sm"
          noValidate
          onSubmit={(e) => {
            e.preventDefault()
            void loginForm.handleSubmit()
          }}
        >
          <Card>
            <CardHeader className="text-center">
              <CardTitle className="text-xl">Sign in</CardTitle>
              <CardDescription>Enter your admin email and we will send you a code.</CardDescription>
            </CardHeader>
            <CardContent>
              <FieldGroup>
                <loginForm.Field name="email">
                  {(field) => {
                    const invalid = field.state.meta.isTouched && !field.state.meta.isValid
                    return (
                      <Field data-invalid={invalid}>
                        <FieldLabel htmlFor={field.name}>Email</FieldLabel>
                        <Input
                          id={field.name}
                          name={field.name}
                          type="email"
                          autoComplete="email"
                          required
                          disabled={requestOtp.isPending}
                          value={field.state.value}
                          aria-invalid={invalid}
                          aria-describedby={invalid ? "email-error" : undefined}
                          onBlur={field.handleBlur}
                          onChange={(event) => {
                            setError(null)
                            field.handleChange(event.target.value)
                          }}
                        />
                        {invalid && (
                          <FieldError id="email-error" errors={field.state.meta.errors} />
                        )}
                      </Field>
                    )
                  }}
                </loginForm.Field>
                {error && <FieldError>{error}</FieldError>}
                <loginForm.Subscribe selector={(state) => state.isSubmitting}>
                  {(pending) => (
                    <Button type="submit" size="lg" disabled={pending}>
                      {pending ? "Sending code..." : "Continue"}
                    </Button>
                  )}
                </loginForm.Subscribe>
              </FieldGroup>
            </CardContent>
          </Card>
        </form>
      ) : (
        <form
          className="w-full max-w-sm"
          noValidate
          onSubmit={(event) => {
            event.preventDefault()
            void otpForm.handleSubmit()
          }}
        >
          <Card>
            <CardHeader className="text-center">
              <CardTitle className="text-xl">Account verification</CardTitle>
              <CardDescription>Enter the code we sent to {email}.</CardDescription>
            </CardHeader>
            <CardContent>
              <FieldGroup>
                <otpForm.Field name="code">
                  {(field) => {
                    const invalid = field.state.meta.isTouched && !field.state.meta.isValid
                    return (
                      <Field className="text-center" data-invalid={invalid}>
                        <InputOTP
                          aria-label="Verification code"
                          containerClassName="justify-center"
                          id={field.name}
                          name={field.name}
                          autoComplete="one-time-code"
                          maxLength={6}
                          pattern="^[0-9]*$"
                          disabled={requestOtp.isPending || verifyOtp.isPending}
                          value={field.state.value}
                          aria-invalid={invalid}
                          aria-describedby={invalid ? "code-error" : undefined}
                          onBlur={field.handleBlur}
                          onChange={(value) => {
                            setError(null)
                            field.handleChange(value)
                          }}
                        >
                          <InputOTPGroup>
                            {[0, 1, 2, 3, 4, 5].map((index) => (
                              <InputOTPSlot
                                className="size-12 text-lg font-bold font-mono"
                                key={index}
                                index={index}
                              />
                            ))}
                          </InputOTPGroup>
                        </InputOTP>
                        {invalid && <FieldError id="code-error" errors={field.state.meta.errors} />}
                        <FieldDescription className="text-center">
                          Didn't receive an email?{" "}
                          {secondsLeft > 0 ? (
                            <span>Resend in {secondsLeft}s</span>
                          ) : (
                            <Button
                              type="button"
                              variant="link"
                              disabled={requestOtp.isPending || verifyOtp.isPending}
                              onClick={onResend}
                            >
                              Resend
                            </Button>
                          )}
                        </FieldDescription>
                      </Field>
                    )
                  }}
                </otpForm.Field>
                {error && <FieldError>{error}</FieldError>}
                <otpForm.Subscribe selector={(state) => state.isSubmitting}>
                  {(pending) => (
                    <Button type="submit" size="lg" disabled={pending || requestOtp.isPending}>
                      {pending ? "Verifying..." : "Verify & Continue"}
                    </Button>
                  )}
                </otpForm.Subscribe>
                <Button
                  type="button"
                  variant="link"
                  disabled={requestOtp.isPending || verifyOtp.isPending}
                  onClick={() => {
                    setEmail(null)
                    otpForm.reset()
                    setError(null)
                    setSecondsLeft(0)
                  }}
                >
                  Use a different email
                </Button>
              </FieldGroup>
            </CardContent>
          </Card>
        </form>
      )}
    </main>
  )
}

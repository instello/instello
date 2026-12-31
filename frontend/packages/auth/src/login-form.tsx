"use client"

import { ApiError, clearCsrfCache } from "@instello/api-client"
import { useRequestOtp, useVerifyOtp } from "@instello/api-client/query"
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
  FieldDescription,
  FieldError,
  FieldGroup,
  FieldLabel,
} from "@instello/ui/components/field"
import { Input } from "@instello/ui/components/input"
import { InputOTP, InputOTPGroup, InputOTPSlot } from "@instello/ui/components/input-otp"
import { InstelloLogo } from "@instello/ui/components/instello-logo"
import { useForm } from "@tanstack/react-form"
import Link from "next/link"
import { useRouter } from "next/navigation"
import { useEffect, useState } from "react"
import z from "zod"

function errorMessage(error: unknown) {
  if (error instanceof ApiError && typeof error.body === "object" && error.body !== null) {
    const message = (error.body as { detail?: string }).detail
    if (message) return message
  }
  return "Something went wrong. Try again."
}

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

type LoginFormProps = {
  redirectTo?: string
  appName?: string
}

export function LoginForm({ redirectTo = "/", appName = "Instello" }: LoginFormProps) {
  const router = useRouter()
  const requestOtp = useRequestOtp()
  const verifyOtp = useVerifyOtp()

  const [email, setEmail] = useState<string | null>(null)
  const [step, setStep] = useState<"email" | "code">("email")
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
        setStep("code")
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
        router.replace(redirectTo)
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
    <main className="flex min-h-svh flex-col items-center justify-center gap-8 bg-muted/30 p-6">
      <div className="flex w-full max-w-sm flex-col items-center gap-6">
        <InstelloLogo />
        <p className="text-sm text-muted-foreground">Secure sign in to {appName}</p>

        {step === "email" ? (
          <form
            className="w-full max-w-sm"
            noValidate
            onSubmit={(e) => {
              e.preventDefault()
              void loginForm.handleSubmit()
            }}
          >
            <Card className="border-border/60">
              <CardHeader className="text-center">
                <CardTitle>Welcome back</CardTitle>
                <CardDescription>Sign in to your workspace to continue</CardDescription>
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
                            placeholder="you@example.com"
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
                        {pending ? "Please wait..." : "Continue with Email"}
                      </Button>
                    )}
                  </loginForm.Subscribe>
                </FieldGroup>
              </CardContent>
              <CardFooter className="justify-center">
                <span className="text-xs text-center text-muted-foreground">
                  By continuing, you agree to our
                  <br />
                  <Link className="text-primary underline" href={"#"}>
                    Terms of Service
                  </Link>{" "}
                  and{" "}
                  <Link href={"#"} className="text-primary underline">
                    Privacy Policy
                  </Link>
                  .
                </span>
              </CardFooter>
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
            <Card className="border-border/60 shadow-lg shadow-foreground/5">
              <CardHeader className="text-center">
                <CardTitle>Check your email</CardTitle>
                <CardDescription>
                  Enter the six-digit code sent to{" "}
                  <strong className="font-medium text-foreground">{email}</strong>.
                </CardDescription>
              </CardHeader>
              <CardContent>
                <FieldGroup>
                  <otpForm.Field name="code">
                    {(field) => {
                      const invalid = field.state.meta.isTouched && !field.state.meta.isValid
                      return (
                        <Field className="text-center" data-invalid={invalid}>
                          <InputOTP
                            id={field.name}
                            name={field.name}
                            aria-label="Six-digit verification code"
                            containerClassName="mx-auto justify-center"
                            autoComplete="one-time-code"
                            autoFocus
                            inputMode="numeric"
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
                                <InputOTPSlot key={index} index={index} />
                              ))}
                            </InputOTPGroup>
                          </InputOTP>
                          {invalid && (
                            <FieldError id="code-error" errors={field.state.meta.errors} />
                          )}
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
                        {pending ? "Verifying..." : "Verify and sign in"}
                      </Button>
                    )}
                  </otpForm.Subscribe>
                  <Button
                    type="button"
                    variant="link"
                    disabled={requestOtp.isPending || verifyOtp.isPending}
                    onClick={() => {
                      setEmail(null)
                      setStep("email")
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
      </div>
    </main>
  )
}

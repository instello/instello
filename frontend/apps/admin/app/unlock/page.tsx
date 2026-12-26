"use client"

import { ApiError } from "@instello/api-client"
import { Button } from "@instello/ui/components/button"
import {
  Card,
  CardContent,
  CardDescription,
  CardFooter,
  CardHeader,
  CardTitle,
} from "@instello/ui/components/card"
import { InstelloLogo } from "@instello/ui/components/instello-logo"
import { useEffect, useState } from "react"
import { lockRequest, notifyTabs } from "@/lib/application-lock"
import { verifyWithDevice } from "@/lib/passkey"
import { SignOutButton } from "../(dashboard)/sign-out-button"

function resumeDashboard() {
  const from = new URLSearchParams(window.location.search).get("from")
  window.location.replace(from === "accreditation" ? "/accreditation" : "/")
}

function handleExpiry(error: unknown) {
  if (error instanceof ApiError && error.status === 401) {
    window.location.replace("/login")
    return true
  }
  return false
}

export default function UnlockPage() {
  const [error, setError] = useState("")
  const [busy, setBusy] = useState(false)
  useEffect(() => {
    const check = async () => {
      try {
        if ((await lockRequest("lock/status")).remainingMillis > 0) resumeDashboard()
      } catch (e) {
        if (!handleExpiry(e)) setError("Could not check your session. Try again.")
      }
    }
    const channel = new BroadcastChannel("instello-session")
    channel.onmessage = check
    window.addEventListener("focus", check)
    void check()
    return () => {
      channel.close()
      window.removeEventListener("focus", check)
    }
  }, [])
  async function unlock() {
    setBusy(true)
    setError("")
    try {
      await verifyWithDevice("unlock")
      notifyTabs()
      resumeDashboard()
    } catch (e) {
      if (handleExpiry(e)) return
      if (e instanceof ApiError && e.status === 409) {
        setError(
          "No passkey is available. Sign out, sign in again and set up device unlock from the account menu.",
        )
      } else if (e instanceof Error && !(e instanceof DOMException) && !(e instanceof ApiError)) {
        setError(e.message)
      } else {
        setError("Device verification did not complete. Try again or sign out.")
      }
    } finally {
      setBusy(false)
    }
  }

  return (
    <main className="grid min-h-svh place-items-center p-6">
      <Card className="w-full max-w-sm">
        <CardHeader>
          <InstelloLogo compact />
          <CardTitle>Application locked</CardTitle>
          <CardDescription>
            Use your passkey with your fingerprint, face or device PIN or password.
          </CardDescription>
        </CardHeader>
        <CardContent className="flex flex-col gap-3">
          <Button disabled={busy} onClick={unlock}>
            {busy ? "Waiting for device…" : "Unlock with device"}
          </Button>
          {error && (
            <p role="alert" className="text-sm text-destructive">
              {error}
            </p>
          )}
        </CardContent>
        <CardFooter>
          <SignOutButton />
        </CardFooter>
      </Card>
    </main>
  )
}

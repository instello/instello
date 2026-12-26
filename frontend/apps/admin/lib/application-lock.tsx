"use client"

import { ApiError, apiFetchData } from "@instello/api-client"
import { Button } from "@instello/ui/components/button"
import { useCallback, useEffect, useRef, useState } from "react"

type Status = { timeoutMinutes: number; remainingMillis: number }

export function lockRequest<T = Status>(path: string, method = "GET", body?: object) {
  return apiFetchData<T>(`/v1/auth/${path}`, {
    method,
    cache: "no-store",
    ...(body && { headers: { "Content-Type": "application/json" }, body: JSON.stringify(body) }),
  })
}

export function notifyTabs() {
  const channel = new BroadcastChannel("instello-session")
  channel.postMessage("refresh")
  channel.close()
}

export function useApplicationLock() {
  const [status, setStatus] = useState<Status | null>(null)
  const [failed, setFailed] = useState(false)
  const timer = useRef<number | undefined>(undefined)
  const sequence = useRef(0)
  const showLock = useCallback(() => {
    sequence.current++
    setStatus(null)
    window.location.replace(
      window.location.pathname === "/accreditation" ? "/unlock?from=accreditation" : "/unlock",
    )
  }, [])

  const refresh = useCallback(
    async function check(path = "lock/status", minutes?: string) {
      const id = ++sequence.current
      const started = Date.now()
      try {
        const next = await lockRequest(
          path,
          minutes ? "PATCH" : path === "lock/status" ? "GET" : "POST",
          minutes ? { timeoutMinutes: Number(minutes) } : undefined,
        )
        if (path === "lock" || minutes) notifyTabs()
        if (id !== sequence.current) return
        if (!next.remainingMillis) return showLock()
        setStatus(next)
        setFailed(false)
        window.clearTimeout(timer.current)
        timer.current = window.setTimeout(
          () => {
            setStatus(null)
            void check()
          },
          Math.max(0, next.remainingMillis - (Date.now() - started)),
        )
      } catch (error) {
        if (id !== sequence.current) return
        setStatus(null)
        if (error instanceof ApiError && error.status === 401) window.location.replace("/login")
        else setFailed(true)
      }
    },
    [showLock],
  )

  useEffect(() => {
    const channel = new BroadcastChannel("instello-session")
    const recheck = () => {
      if (!document.hidden) void refresh()
    }
    channel.onmessage = () => void refresh()
    let lastSignal = 0
    const activity = (event: Event) => {
      if (!event.isTrusted || document.hidden || Date.now() - lastSignal < 10000) return
      lastSignal = Date.now()
      void refresh("lock/activity")
    }
    const events = ["keydown", "pointerdown", "wheel"]
    for (const name of events) window.addEventListener(name, activity)
    document.addEventListener("visibilitychange", recheck)
    window.addEventListener("focus", recheck)
    window.addEventListener("pageshow", recheck)
    window.addEventListener("instello:locked", showLock)
    void refresh()
    return () => {
      sequence.current++
      channel.close()
      window.clearTimeout(timer.current)
      for (const name of events) window.removeEventListener(name, activity)
      document.removeEventListener("visibilitychange", recheck)
      window.removeEventListener("focus", recheck)
      window.removeEventListener("pageshow", recheck)
      window.removeEventListener("instello:locked", showLock)
    }
  }, [refresh, showLock])

  return {
    status,
    retry: failed ? (
      <Button onClick={() => void refresh()}>Retry session check</Button>
    ) : (
      "Checking session…"
    ),
    lock: () => {
      setStatus(null)
      void refresh("lock")
    },
    changeTimeout: (minutes: string) => void refresh("lock/settings", minutes),
  }
}

"use client"

import { useRouter } from "next/navigation"
import type { ReactNode } from "react"
import { useEffect } from "react"
import { useAuth } from "./provider"

type AuthGuardProps<User> = {
  children: ReactNode
  isAuthorized?: (user: User) => boolean
  loading?: ReactNode
  onUnauthorized?: (user: User | null) => void
  redirectTo?: string
  unauthorized?: ReactNode
}

export function AuthGuard<User = unknown>({
  children,
  isAuthorized,
  loading = null,
  onUnauthorized,
  redirectTo,
  unauthorized = null,
}: AuthGuardProps<User>) {
  const { status, user } = useAuth<User>()
  const router = useRouter()
  const allowed = status === "authenticated" && (!isAuthorized || isAuthorized(user as User))

  useEffect(() => {
    if (status === "unauthenticated" && redirectTo) router.replace(redirectTo)
    if (status === "authenticated" && !allowed) onUnauthorized?.(user)
  }, [allowed, onUnauthorized, redirectTo, router, status, user])

  if (status === "loading") return loading
  if (!allowed) return redirectTo && status === "unauthenticated" ? loading : unauthorized
  return children
}

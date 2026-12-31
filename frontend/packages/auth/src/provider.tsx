"use client"

import { createContext, useCallback, useContext, useEffect, useMemo, useState } from "react"

export type AuthStatus = "loading" | "authenticated" | "unauthenticated"

export type AuthContextValue<User> = {
  status: AuthStatus
  user: User | null
  refresh: () => Promise<User | null>
  signOut: () => Promise<void>
}

type AuthProviderProps<User> = {
  children: React.ReactNode
  getCurrentUser: () => Promise<User | null>
  signOut: () => Promise<void>
}

const AuthContext = createContext<AuthContextValue<unknown> | null>(null)

export function AuthProvider<User>({ children, getCurrentUser, signOut }: AuthProviderProps<User>) {
  const [user, setUser] = useState<User | null>(null)
  const [status, setStatus] = useState<AuthStatus>("loading")

  const refresh = useCallback(async () => {
    setStatus("loading")
    try {
      const currentUser = await getCurrentUser()
      setUser(currentUser)
      setStatus(currentUser ? "authenticated" : "unauthenticated")
      return currentUser
    } catch (error) {
      setUser(null)
      setStatus("unauthenticated")
      throw error
    }
  }, [getCurrentUser])

  useEffect(() => { void refresh().catch(() => undefined) }, [refresh])

  const contextValue = useMemo<AuthContextValue<User>>(() => ({
    status,
    user,
    refresh,
    signOut: async () => {
      await signOut()
      setUser(null)
      setStatus("unauthenticated")
    },
  }), [refresh, signOut, status, user])

  return <AuthContext.Provider value={contextValue as AuthContextValue<unknown>}>{children}</AuthContext.Provider>
}

export function useAuth<User = unknown>() {
  const value = useContext(AuthContext)
  if (!value) throw new Error("useAuth must be used within AuthProvider")
  return value as AuthContextValue<User>
}

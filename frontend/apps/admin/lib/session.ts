import "server-only"

import { ApiError, currentUser } from "@instello/api-client"
import { cookies } from "next/headers"
import { redirect } from "next/navigation"
import type { SessionUser } from "@/lib/auth"

export async function getCurrentUser(): Promise<SessionUser | null> {
  const session = (await cookies()).get("JSESSIONID")
  if (!session) return null

  try {
    const response = await currentUser({
      headers: { cookie: `JSESSIONID=${session.value}` },
      cache: "no-store",
    })
    return response.data
  } catch (error) {
    if (error instanceof ApiError && error.status === 423) redirect("/unlock")
    if (error instanceof ApiError && error.status === 401) return null
    throw new Error("Couldn't load your account")
  }
}

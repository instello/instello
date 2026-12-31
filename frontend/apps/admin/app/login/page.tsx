import { LoginForm } from "@instello/auth/login-form"
import { redirect } from "next/navigation"
import { isAdmin } from "@/lib/auth"
import { getCurrentUser } from "@/lib/session"

export default async function LoginPage() {
  const user = await getCurrentUser()
  if (user && isAdmin(user.authorities)) redirect("/")
  return <LoginForm appName="Admin" />
}

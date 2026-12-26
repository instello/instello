"use client"

import { ApiError } from "@instello/api-client"
import { Alert, AlertDescription, AlertTitle } from "@instello/ui/components/alert"
import { Avatar, AvatarFallback } from "@instello/ui/components/avatar"
import { Badge } from "@instello/ui/components/badge"
import { Button } from "@instello/ui/components/button"
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuGroup,
  DropdownMenuItem,
  DropdownMenuRadioGroup,
  DropdownMenuRadioItem,
  DropdownMenuSub,
  DropdownMenuSubContent,
  DropdownMenuSubTrigger,
  DropdownMenuTrigger,
} from "@instello/ui/components/dropdown-menu"
import { InstelloLogo } from "@instello/ui/components/instello-logo"
import {
  Sidebar,
  SidebarContent,
  SidebarFooter,
  SidebarGroup,
  SidebarGroupContent,
  SidebarHeader,
  SidebarInset,
  SidebarMenu,
  SidebarMenuButton,
  SidebarMenuItem,
  SidebarProvider,
  SidebarTrigger,
} from "@instello/ui/components/sidebar"
import {
  IconCertificate,
  IconChevronDown,
  IconClipboardText,
  IconLock,
  IconLogout,
} from "@tabler/icons-react"
import Link from "next/link"
import { usePathname } from "next/navigation"
import { type ReactNode, useEffect, useState } from "react"
import { lockRequest, useApplicationLock } from "@/lib/application-lock"
import type { SessionUser } from "@/lib/auth"
import { displayName, initials } from "@/lib/auth"
import { verifyWithDevice } from "@/lib/passkey"
import { useSignOut } from "./sign-out-button"

export function DashboardShell({ user, children }: { user: SessionUser; children: ReactNode }) {
  const pathname = usePathname()
  const { signOut, isPending } = useSignOut()
  const name = displayName(user)
  const { status, lock, changeTimeout, retry } = useApplicationLock()
  const [setup, setSetup] = useState(false)
  const [busy, setBusy] = useState(false)
  const [message, setMessage] = useState("")
  useEffect(() => {
    void lockRequest<boolean>("webauthn/registered")
      .then((registered) => {
        if (!registered) setSetup(true)
      })
      .catch(() => setSetup(true))
  }, [])
  async function register() {
    setBusy(true)
    try {
      await verifyWithDevice("register")
      setSetup(false)
      setMessage("Passkey registered. You can now unlock Instello with your device.")
    } catch (e) {
      if (e instanceof ApiError && e.status === 403)
        setMessage("Sign out and sign in again. Register within five minutes of signing in.")
      else if (e instanceof Error && !(e instanceof DOMException) && !(e instanceof ApiError))
        setMessage(e.message)
      else setMessage("Passkey setup did not complete. Try again on a device with a screen lock.")
    } finally {
      setBusy(false)
    }
  }

  if (!status) return <main className="grid min-h-svh place-items-center">{retry}</main>

  return (
    <SidebarProvider>
      <Sidebar>
        <SidebarHeader>
          <div className="flex items-center gap-2 px-2 py-1.5">
            <InstelloLogo compact />
            <Badge variant="secondary">Admin</Badge>
          </div>
        </SidebarHeader>
        <SidebarContent>
          <SidebarGroup>
            <SidebarGroupContent>
              <SidebarMenu>
                <SidebarMenuItem>
                  <SidebarMenuButton isActive={pathname === "/"} render={<Link href="/" />}>
                    <IconClipboardText />
                    <span>Access Requests</span>
                  </SidebarMenuButton>
                </SidebarMenuItem>
                <SidebarMenuItem>
                  <SidebarMenuButton
                    isActive={pathname === "/accreditation"}
                    render={<Link href="/accreditation" />}
                  >
                    <IconCertificate />
                    <span>Accreditation</span>
                  </SidebarMenuButton>
                </SidebarMenuItem>
              </SidebarMenu>
            </SidebarGroupContent>
          </SidebarGroup>
        </SidebarContent>
        <SidebarFooter>
          <SidebarMenu>
            <SidebarMenuItem>
              <DropdownMenu>
                <DropdownMenuTrigger
                  render={
                    <SidebarMenuButton size="lg" className="aria-expanded:bg-sidebar-accent" />
                  }
                >
                  <Avatar size="sm">
                    <AvatarFallback>{initials(name)}</AvatarFallback>
                  </Avatar>
                  <span className="min-w-0 flex-1 truncate text-left">{name}</span>
                  <IconChevronDown className="ml-auto" />
                </DropdownMenuTrigger>
                <DropdownMenuContent side="top" align="start" className="min-w-56">
                  <DropdownMenuGroup>
                    <DropdownMenuItem
                      onClick={() => {
                        setSetup(true)
                        setMessage("")
                      }}
                    >
                      Set up device unlock
                    </DropdownMenuItem>
                    <DropdownMenuItem onClick={lock}>
                      <IconLock />
                      Lock now
                    </DropdownMenuItem>
                    <DropdownMenuSub>
                      <DropdownMenuSubTrigger>
                        Lock after {status.timeoutMinutes} min
                      </DropdownMenuSubTrigger>
                      <DropdownMenuSubContent>
                        <DropdownMenuRadioGroup
                          value={String(status.timeoutMinutes)}
                          onValueChange={changeTimeout}
                        >
                          {[1, 5, 10, 15, 30, 60].map((minutes) => (
                            <DropdownMenuRadioItem key={minutes} value={String(minutes)}>
                              {minutes} min
                            </DropdownMenuRadioItem>
                          ))}
                        </DropdownMenuRadioGroup>
                      </DropdownMenuSubContent>
                    </DropdownMenuSub>
                    <DropdownMenuItem disabled={isPending} onClick={() => void signOut()}>
                      <IconLogout />
                      Sign out
                    </DropdownMenuItem>
                  </DropdownMenuGroup>
                </DropdownMenuContent>
              </DropdownMenu>
            </SidebarMenuItem>
          </SidebarMenu>
        </SidebarFooter>
      </Sidebar>
      <SidebarInset>
        <div className="flex items-center p-2 md:hidden">
          <SidebarTrigger />
        </div>
        {(setup || message) && (
          <div className="p-4">
            <Alert>
              <AlertTitle>{setup ? "Set up device unlock" : "Device unlock ready"}</AlertTitle>
              <AlertDescription>
                {message ||
                  "Register a passkey within five minutes of signing in. Without one, you’ll need to sign out when Instello locks."}
                <div className="mt-2 flex gap-2">
                  {setup && (
                    <Button size="sm" disabled={busy} onClick={register}>
                      {busy ? "Waiting for device…" : "Register passkey"}
                    </Button>
                  )}
                  <Button
                    variant="outline"
                    size="sm"
                    disabled={busy}
                    onClick={() => {
                      setSetup(false)
                      setMessage("")
                    }}
                  >
                    Dismiss
                  </Button>
                </div>
              </AlertDescription>
            </Alert>
          </div>
        )}
        {children}
      </SidebarInset>
    </SidebarProvider>
  )
}

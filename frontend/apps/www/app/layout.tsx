import { instelloIcons } from "@instello/ui/components/instello-logo"
import { fontVariables } from "@instello/ui/lib/fonts"
import type { ReactNode } from "react"
import { SiteHeader } from "@/components/site-header"
import "@instello/ui/globals.css"

export const metadata = { icons: instelloIcons }

export default function RootLayout({ children }: Readonly<{ children: ReactNode }>) {
  return (
    <html lang="en" className={`${fontVariables} scroll-pt-6 motion-safe:scroll-smooth`}>
      <body className="bg-card font-sans text-foreground antialiased">
        <SiteHeader />
        {children}
      </body>
    </html>
  )
}

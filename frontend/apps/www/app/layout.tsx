import { Geist } from "next/font/google"
import type { ReactNode } from "react"
import { SiteHeader } from "@/components/site-header"
import "@instello/ui/globals.css"

const geist = Geist({ subsets: ["latin"], variable: "--font-www" })
export default function RootLayout({ children }: Readonly<{ children: ReactNode }>) {
  return (
    <html lang="en" className={`${geist.variable} scroll-pt-6 motion-safe:scroll-smooth`}>
      <body className="bg-white font-(family-name:--font-www) text-neutral-900 antialiased">
        <SiteHeader />
        {children}
      </body>
    </html>
  )
}

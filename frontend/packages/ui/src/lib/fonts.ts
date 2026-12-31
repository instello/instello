import { Space_Grotesk, Space_Mono, Sora } from "next/font/google"

const sans = Sora({ subsets: ["latin"], variable: "--font-sora" })
const heading = Space_Grotesk({ subsets: ["latin"], variable: "--font-space-grotesk" })
const mono = Space_Mono({
  subsets: ["latin"],
  weight: ["400", "700"],
  variable: "--font-space-mono",
})

export const fontVariables = [sans.variable, heading.variable, mono.variable].join(" ")

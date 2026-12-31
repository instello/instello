import { Geist_Mono, Manrope, Plus_Jakarta_Sans } from "next/font/google"

const sans = Manrope({ subsets: ["latin"], variable: "--font-manrope" })
const heading = Plus_Jakarta_Sans({ subsets: ["latin"], variable: "--font-plus-jakarta-sans" })
const mono = Geist_Mono({ subsets: ["latin"], variable: "--font-geist-mono" })

export const fontVariables = [sans.variable, heading.variable, mono.variable].join(" ")

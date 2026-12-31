import { cn } from "@instello/ui/lib/utils"
import Image from "next/image"
import mark from "../assets/instello.png"
import featherIcon from "../assets/instello-favicon.svg"
import wordmark from "../assets/instello-wordmark.svg"

export const instelloIcons = { icon: featherIcon.src, apple: mark.src }

export function InstelloLogo({ compact = false }: { compact?: boolean }) {
  return (
    <span className="inline-flex items-center">
      <Image
        src={wordmark}
        alt="Instello"
        unoptimized
        className={cn("h-auto", compact ? "w-32" : "w-40 md:w-48")}
      />
    </span>
  )
}

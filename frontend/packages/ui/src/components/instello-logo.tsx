import { cn } from "@instello/ui/lib/utils"
import Image from "next/image"
import mark from "../assets/instello.png"

export const instelloIcons = { icon: mark.src, apple: mark.src }

export function InstelloLogo({ compact = false }: { compact?: boolean }) {
  return (
    <span
      className={cn(
        "inline-flex items-center gap-1.5 font-semibold tracking-tight",
        compact ? "text-xl" : "text-2xl md:text-3xl",
      )}
    >
      <Image
        src={mark}
        alt=""
        unoptimized
        className={cn("rounded-full", compact ? "size-8" : "size-10")}
      />
      Instello
    </span>
  )
}

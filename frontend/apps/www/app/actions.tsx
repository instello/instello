import { buttonVariants } from "@instello/ui/components/button"
import { cn } from "@instello/ui/lib/utils"
import { IconArrowDown, IconArrowRight } from "@tabler/icons-react"

const action = "group rounded-full h-11 gap-2 px-4 text-sm md:h-13 md:px-6 md:text-base"
export function DemoLink({
  href,
  compact = false,
  inverse = false,
}: {
  href: string
  compact?: boolean
  inverse?: boolean
}) {
  return (
    <a
      href={href}
      className={cn(
        buttonVariants(),
        action,
        compact && "h-10 md:h-10 md:px-5 md:text-sm",
        inverse
          ? "bg-white text-neutral-950 hover:bg-neutral-200"
          : "bg-neutral-900 text-white hover:bg-neutral-700",
      )}
    >
      Book a demo{" "}
      {!compact && (
        <IconArrowRight className="size-4.5 motion-safe:transition-transform group-hover:translate-x-1" />
      )}
    </a>
  )
}
export function ExploreLink() {
  return (
    <a href="#preview" className={cn(buttonVariants({ variant: "secondary" }), action)}>
      Explore platform{" "}
      <IconArrowDown className="size-4.5 motion-safe:transition-transform group-hover:translate-y-1" />
    </a>
  )
}

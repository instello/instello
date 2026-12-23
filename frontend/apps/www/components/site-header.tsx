import { buttonVariants } from "@instello/ui/components/button"
import { cn } from "@instello/ui/lib/utils"
import Link from "next/link"
export function Brand() {
  return (
    <a
      href="/"
      className="flex items-center gap-1 text-2xl font-semibold tracking-tight md:text-3xl"
    >
      <span className="size-9 bg-[url('/icon.svg')] bg-contain bg-center bg-no-repeat" />
      Instello
    </a>
  )
}
export function SiteHeader() {
  return (
    <header
      id="home"
      className="mx-auto flex h-17 w-[91%] max-w-[1400px] items-center justify-between md:h-20"
    >
      <Brand />
      <nav className="hidden items-center gap-9 text-sm font-medium md:flex [&_a:hover]:text-primary">
        <a href="/#platform">Platform</a>
        <a href="/#solutions">Solutions</a>
        <a href="/#faq">FAQs</a>
        <a href="/#contact">Contact</a>
      </nav>
      <Link
        href="/access-request"
        className={cn(
          buttonVariants(),
          "rounded-full bg-neutral-900 px-5 h-10 hover:bg-neutral-700",
        )}
      >
        Request access
      </Link>
    </header>
  )
}

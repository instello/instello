import { buttonVariants } from "@instello/ui/components/button"
import { InstelloLogo } from "@instello/ui/components/instello-logo"
import Link from "next/link"
export function Brand() {
  return (
    <Link href="/">
      <InstelloLogo />
    </Link>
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
      <Link href="/access-request" className={buttonVariants({ size: "lg" })}>
        Request access
      </Link>
    </header>
  )
}

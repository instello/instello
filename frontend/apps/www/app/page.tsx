import { Card } from "@instello/ui/components/card"
import { IconBackpack, IconBuildingBank, IconChalkboardTeacher } from "@tabler/icons-react"
import Link from "next/link"
import { Brand } from "@/components/site-header"
import { DemoLink } from "./actions"
import { Hero } from "./hero"
import { Overview } from "./overview"
import { Preview } from "./preview"

export const metadata = {
  title: { absolute: "Instello | Academic Management Platform" },
  description:
    "Connect admissions, student records, attendance and academics across your institution with Instello.",
}
const email = process.env.NEXT_PUBLIC_CONTACT_EMAIL || "hello@instello.in"
const demo =
  "mailto:" +
  email +
  "?subject=Instello%20demo%20request&body=Hello%20Instello%2C%0A%0AI'd%20like%20to%20schedule%20a%20demo%20for%20our%20institution.%0A%0AInstitution%3A%20%0APreferred%20time%20and%20time%20zone%3A%20"
const questions = [
  [
    "Who is Instello for?",
    "Instello is designed for colleges, universities and organizations that manage multiple institutions. Administrators and faculty can coordinate everyday academic work across departments.",
  ],
  [
    "Can we manage more than one institution?",
    "Yes. An organization can manage multiple institutions, each with its own workspace, academic structure and members.",
  ],
  [
    "What can we cover in a demo?",
    "Tell us which processes take the most time at your institution. We can walk through your priorities, discuss module availability and plan what you would need to get started.",
  ],
  [
    "How do we get pricing?",
    "Email us with the number of institutions and students you manage and the workflows you need. We’ll discuss pricing for your setup.",
  ],
]
const roles = [
  [
    "Administrators",
    "Coordinate admissions, student records and fees across departments. See which applications need a decision and which payments are due.",
  ],
  [
    "Faculty",
    "Start with your timetable, open a class list and record attendance and marks alongside the subjects you teach.",
  ],
  [
    "Students",
    "Check your next class, follow your attendance and keep track of fee payments throughout the term.",
  ],
] as const
const section = "mx-auto w-[88%] max-w-[1190px] py-14 md:py-22"
const heading = "mt-4 mb-10 text-4xl md:text-5xl font-medium leading-[1.08] tracking-[-.05em]"
const label = "text-xs font-semibold uppercase tracking-widest text-primary"
const bar = "mx-auto flex h-17 w-[91%] max-w-[1400px] items-center justify-between md:h-20"
export default function Page() {
  return (
    <main>
      <Hero demo={demo}>
        <Preview />
      </Hero>
      <section id="platform" className={section}>
        <small className={label}>Platform</small>
        <h2 className={heading}>From admission to graduation</h2>
        <Overview />
      </section>
      <section id="solutions" className={section}>
        <small className={label}>Solutions</small>
        <h2 className={heading}>Built for the people behind every campus</h2>
        <div className="grid gap-5 lg:grid-cols-3">
          {roles.map(([role, body], i) => {
            const Icon =
              [IconBuildingBank, IconChalkboardTeacher, IconBackpack][i] ?? IconBuildingBank
            return (
              <Card
                key={role}
                className="rounded-3xl bg-blue-50 p-8 text-neutral-900 ring-0 even:bg-orange-50 last:bg-emerald-50"
              >
                <Icon className="size-9 text-primary" />
                <h3 className="text-2xl font-medium tracking-tight">{role}</h3>
                <p className="text-base leading-relaxed text-neutral-700">{body}</p>
              </Card>
            )
          })}
        </div>
      </section>
      <section id="faq" className={section}>
        <small className={label}>FAQs</small>
        <h2 className={heading}>Frequently asked questions</h2>
        {questions.map(([q, a]) => (
          <details key={q} className="group border-t py-6">
            <summary className="flex cursor-pointer justify-between gap-4 text-xl font-medium after:content-['+'] group-open:after:content-['−']">
              {q}
            </summary>
            <p className="mt-4 max-w-3xl leading-relaxed text-neutral-600">{a}</p>
          </details>
        ))}
      </section>
      <footer id="contact" className="bg-neutral-900 px-5 py-20 text-center text-white">
        <h2 className={heading}>See Instello in action</h2>
        <div className="flex flex-wrap items-center justify-center gap-6">
          <Link href="/access-request" className="underline underline-offset-4">
            Request owner access
          </Link>
          <DemoLink href={demo} inverse />
          <a href={`mailto:${email}`} className="underline underline-offset-4">
            {email}
          </a>
        </div>
      </footer>
      <div className={bar}>
        <Brand />
        <a href="#home">Back to top ↑</a>
      </div>
    </main>
  )
}

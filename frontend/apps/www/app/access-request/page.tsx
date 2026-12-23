import { AccessRequestForm } from "@/components/access-request-form"

export const metadata = { title: "Request owner access | Instello" }

const steps = [
  ["Share your details", "Use your work email and your organization’s address in India."],
  ["We review your request", "Our team checks your organization and owner details."],
  ["Set up your workspace", "If approved, you’ll receive an email invitation to get started."],
]
export default function AccessRequestPage() {
  return (
    <main className="min-h-screen border-t border-neutral-100 bg-[radial-gradient(ellipse_at_0%_30%,#edf3ff,transparent_55%),radial-gradient(ellipse_at_100%_0%,#fff0e7,transparent_45%)]">
      <div className="mx-auto grid w-[91%] max-w-[1200px] items-start gap-8 py-9 md:py-16 lg:grid-cols-[.83fr_1.17fr] lg:gap-[7%]">
        <section className="lg:sticky lg:mix-blend-multiply lg:top-12 lg:pt-6">
          <h1 className="max-w-[10em] text-[clamp(2.6rem,5vw,4.5rem)] leading-[1.02] font-[530] tracking-[-.06em]">
            Request owner access
          </h1>
          <p className="mt-5 max-w-md text-lg leading-relaxed tracking-tight text-neutral-600">
            Get your organization started on Instello with one workspace for admissions, academics
            and fees.
          </p>
          <ol className="mt-10 hidden space-y-6 lg:block">
            {steps.map(([title, detail], index) => (
              <li key={title} className="flex gap-4">
                <span className="grid size-8 shrink-0 place-items-center rounded-full bg-white text-sm font-medium shadow-sm ring-1 ring-black/5">
                  {index + 1}
                </span>
                <div>
                  <h2 className="font-semibold tracking-tight">{title}</h2>
                  <p className="mt-1 max-w-xs text-sm leading-relaxed text-neutral-600">{detail}</p>
                </div>
              </li>
            ))}
          </ol>
          <p className="mt-3 text-sm text-neutral-600 lg:hidden">
            Use your work email and organization’s address in India. We’ll send an invitation by
            email if approved.
          </p>
          <div
            aria-hidden="true"
            className="mt-8 ml-6 hidden aspect-square w-40 -rotate-6 bg-[url('/campus-art.webp')] bg-size-[200%_auto] bg-left bg-no-repeat lg:block"
          />
        </section>
        <AccessRequestForm />
      </div>
    </main>
  )
}

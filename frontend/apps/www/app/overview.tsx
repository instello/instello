"use client"
import { Button } from "@instello/ui/components/button"
import { Card } from "@instello/ui/components/card"
import { useState } from "react"

const modules = [
  [
    "Admissions",
    "Follow every application",
    "Review submitted forms, check available seats and record admission decisions. Carry accepted candidates’ details into their student records.",
  ],
  [
    "Student records",
    "Keep each student’s history together",
    "Connect contact information, program enrollment and class assignments so departments can work from the same student profile.",
  ],
  [
    "Academics",
    "Plan the term",
    "Organize programs, subjects and classes around your academic calendar. Build timetables and record marks for each class.",
  ],
  [
    "Attendance",
    "Spot gaps in attendance",
    "Record attendance by class and subject. Review each student’s attendance over the term to see who might need support.",
  ],
  [
    "Fees",
    "Track outstanding balances",
    "Connect fee plans with student accounts. Follow charges, payments and refunds to understand what each student owes.",
  ],
] as const
export function Overview() {
  const [index, setIndex] = useState(0)
  return (
    <div className="grid gap-8 md:grid-cols-[1fr_2fr]">
      <div>
        {modules.map(([name], i) => (
          <Button
            variant="ghost"
            className="h-13 w-full cursor-pointer justify-start px-5 text-base aria-pressed:bg-blue-50 aria-pressed:text-primary aria-pressed:after:ml-auto aria-pressed:after:content-['→']"
            type="button"
            key={name}
            aria-pressed={i === index}
            onClick={() => setIndex(i)}
          >
            {name}
          </Button>
        ))}
      </div>
      <Card
        className="justify-center rounded-3xl bg-violet-50 p-10 text-base leading-relaxed ring-0"
        aria-live="polite"
      >
        <h3 className="text-2xl font-medium tracking-tight">{modules[index]?.[1]}</h3>
        <p>{modules[index]?.[2]}</p>
      </Card>
    </div>
  )
}

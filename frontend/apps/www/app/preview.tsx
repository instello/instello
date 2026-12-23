"use client"
import {
  IconBuildingBank,
  IconCalendar,
  IconCalendarCheck,
  IconChevronDown,
  IconFileText,
  IconLayoutDashboard,
  IconTrendingUp,
  IconUsers,
  IconWallet,
} from "@tabler/icons-react"
import { useState } from "react"

const reports = [
  {
    title: "Students",
    icon: IconUsers,
    color: "#1763e9",
    values: ["12,480", "11,542"],
    trend: "8.1%",
    chart: "Student enrollment",
    items: ["Engineering", "Science", "Commerce", "Arts"],
    share: [42, 26, 19, 13],
  },
  {
    title: "Admissions",
    icon: IconFileText,
    color: "#8054dc",
    values: ["3,642", "3,224"],
    trend: "13%",
    chart: "Applications received",
    items: ["Accepted", "In review", "Waitlisted", "Declined"],
    share: [52, 25, 14, 9],
  },
  {
    title: "Attendance",
    icon: IconCalendarCheck,
    color: "#079e83",
    values: ["94.8%", "91.2%"],
    trend: "3.6 pp",
    chart: "Average attendance",
    items: ["Above 90%", "80–90%", "70–79%", "Below 70%"],
    share: [82, 12, 4, 2],
  },
  {
    title: "Fees",
    icon: IconWallet,
    color: "#e88b19",
    values: ["₹8.24 Cr", "₹7.45 Cr"],
    trend: "10.6%",
    chart: "Fees collected",
    items: ["Tuition", "Hostel", "Transport", "Other"],
    share: [62, 18, 12, 8],
  },
] as const
const series = [
  [18, 30, 26, 42, 38, 60, 53, 73, 63, 78, 77, 94],
  [8, 14, 32, 23, 38, 66, 81, 96, 74, 50, 36, 18],
  [65, 78, 72, 88, 69, 80, 86, 73, 83, 91, 75, 84],
  [4, 10, 23, 28, 35, 53, 56, 63, 78, 84, 87, 98],
] as const
export function Preview() {
  const [active, setActive] = useState(-1)
  const [year, setYear] = useState(0)
  const current = reports[active] ?? reports[0]
  const data = series[active] ?? series[0]
  const line = data.map((v, i) => `${i * 50},${120 - v * (year ? 0.86 : 1)}`).join(" ")
  return (
    <div
      className="@container mx-auto max-w-[1070px] rounded-2xl text-[#172238] shadow-[0_18px_50px_#45216b29]"
      id="preview"
    >
      <div className="overflow-hidden rounded-2xl border bg-slate-50 text-[3.5cqw] sm:text-[1.3cqw] md:grid md:grid-cols-[19%_1fr]">
        <aside className="hidden border-r bg-white px-[1cqw] py-[2cqw] md:block">
          <strong className="mb-[2cqw] flex items-center gap-[.6cqw] pl-[.6cqw] text-[1.43cqw] tracking-tight">
            <IconBuildingBank className="size-[2.25cqw] text-primary" />
            Westfield College
          </strong>
          {[{ title: "Overview", icon: IconLayoutDashboard }, ...reports].map(
            ({ title, icon: Icon }, i) => (
              <button
                className="mb-[.4cqw] flex w-full cursor-pointer items-center gap-[1cqw] rounded-lg p-[1cqw] text-left font-medium text-slate-600 hover:bg-blue-50 aria-pressed:bg-blue-50 aria-pressed:text-primary"
                key={title}
                type="button"
                aria-pressed={active === i - 1}
                onClick={() => setActive(i - 1)}
              >
                <Icon className="size-[1.4em]" />
                {title}
              </button>
            ),
          )}
        </aside>
        <div className="min-w-0 p-[4cqw] sm:p-[2cqw]">
          <div className="flex items-center justify-between">
            <h3 className="text-[4.6cqw] font-semibold tracking-tight sm:text-[2.18cqw]">
              {active < 0 ? "Campus overview" : current.title}
            </h3>
            <label className="relative flex items-center rounded-lg border bg-white text-[.9em] [&>svg]:pointer-events-none [&>svg]:absolute [&>svg]:size-[1.2em]">
              <IconCalendar className="left-[.6em]" />
              <select
                className="cursor-pointer appearance-none px-[2.4em] py-[.5em]"
                aria-label="Academic year"
                value={year}
                onChange={(e) => setYear(Number(e.target.value))}
              >
                <option value={0}>2026 – 2027</option>
                <option value={1}>2025 – 2026</option>
              </select>
              <IconChevronDown className="right-[.6em]" />
            </label>
          </div>
          <div className="mt-[3cqw] grid grid-cols-2 gap-[2cqw] sm:mt-[2cqw] sm:grid-cols-4 sm:gap-[1.3cqw]">
            {reports.map(({ title, icon: Icon, color, values, trend }, i) => (
              <button
                className="cursor-pointer rounded-xl border bg-white p-[3cqw] text-left hover:border-blue-400 aria-pressed:border-primary sm:p-[1.3cqw]"
                type="button"
                aria-pressed={active === i}
                onClick={() => setActive(active === i ? -1 : i)}
                key={title}
              >
                <span className="mb-[.7em] flex items-center gap-[.45em] font-medium text-slate-600">
                  <i className="rounded-lg bg-current/10 p-[.45em]" style={{ color }}>
                    <Icon className="size-[1.4em]" />
                  </i>
                  {["Total students", "Admissions", "Attendance", "Fees collected"][i]}
                </span>
                <b className="text-[1.65em] tracking-tight">{values[year]}</b>
                {!year && (
                  <small className="ml-[.5em] inline-flex items-center gap-[.25em] text-[.76em] font-medium text-emerald-700">
                    <IconTrendingUp className="size-[1.2em]" />
                    {trend}
                  </small>
                )}
              </button>
            ))}
          </div>
          <div
            className="mt-[2cqw] grid gap-[1.3cqw] sm:grid-cols-[1.55fr_1fr] [&>div]:rounded-xl [&>div]:border [&>div]:bg-white [&>div]:p-[3cqw] sm:[&>div]:p-[1.4cqw]"
            aria-live="polite"
          >
            <div>
              <b>{current.chart}</b>
              <svg className="my-[1em] w-full" viewBox="0 0 550 125" aria-hidden="true">
                <defs>
                  <linearGradient id="tint" x2="0" y2="1">
                    <stop stopColor={current.color} stopOpacity=".24" />
                    <stop offset="1" stopColor={current.color} stopOpacity="0" />
                  </linearGradient>
                </defs>
                {[20, 50, 80, 110].map((y) => (
                  <path key={y} d={`M0 ${y}h550`} stroke="#dde5f1" strokeDasharray="4 4" />
                ))}
                <polygon points={`0,125 ${line} 550,125`} fill="url(#tint)" />
                <polyline
                  points={line}
                  stroke={current.color}
                  strokeWidth="3"
                  fill="none"
                  strokeLinejoin="round"
                />
              </svg>
              <div className="flex justify-between text-[.8em] text-slate-500">
                {["Jul", "Sep", "Nov", "Jan", "Mar", "Jun"].map((m) => (
                  <span key={m}>{m}</span>
                ))}
              </div>
            </div>
            <div>
              <b>
                {
                  [
                    "Students by program",
                    "Application status",
                    "Attendance distribution",
                    "Fee breakdown",
                  ][Math.max(active, 0)]
                }
              </b>
              {current.items.map((name, i) => (
                <div
                  className="mt-[1em] flex items-center gap-[.6em] text-[.8em] text-slate-600"
                  key={name}
                >
                  <span className="w-[7em]">{name}</span>
                  <i
                    className="h-[.6em] rounded-full"
                    style={{ background: current.color, width: `${current.share[i]}%` }}
                  />
                  {current.share[i]}%
                </div>
              ))}
            </div>
          </div>
        </div>
      </div>
    </div>
  )
}

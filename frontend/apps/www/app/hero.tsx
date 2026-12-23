"use client"

import {
  type MotionValue,
  motion,
  useMotionValue,
  useReducedMotion,
  useScroll,
  useSpring,
  useTransform,
} from "motion/react"
import { type ReactNode, useRef } from "react"
import { DemoLink, ExploreLink } from "./actions"

type Movement = {
  x: MotionValue<number>
  y: MotionValue<number>
  scroll: MotionValue<number>
  still: boolean
}
type ArtProps = Movement & {
  children: ReactNode
  className: string
  depth: number
  period: number
  delay: number
  angle?: number
  turn?: number
}

function Artwork({
  children,
  className,
  x,
  y,
  scroll,
  still,
  depth,
  period,
  delay,
  angle = 0,
  turn = 0,
}: ArtProps) {
  const left = useTransform(x, (v) => v * depth)
  const top = useTransform(y, (v) => v * depth)
  const rotate = useTransform(scroll, [0, 1], [angle, angle + turn])
  return (
    <motion.div
      className={className}
      style={still ? { rotate: angle } : { x: left, y: top, rotate }}
    >
      <motion.div
        animate={still ? { y: 0, rotate: 0 } : { y: [0, -8, 0], rotate: [0, 2.5, 0] }}
        transition={
          still ? { duration: 0 } : { delay, duration: period, ease: "easeInOut", repeat: Infinity }
        }
      >
        {children}
      </motion.div>
    </motion.div>
  )
}
const spring = { stiffness: 105, damping: 20 }
const picture =
  "aspect-square bg-[url('/campus-art.webp')] bg-size-[200%_auto] bg-no-repeat contrast-105"
export function Hero({ demo, children }: { demo: string; children: ReactNode }) {
  const still = !!useReducedMotion()
  const stage = useRef<HTMLDivElement>(null)
  const { scrollYProgress } = useScroll({ target: stage, offset: ["start 87%", "start 32%"] })
  const scale = useTransform(scrollYProgress, [0, 1], [0.935, 1])
  const rotateX = useTransform(scrollYProgress, [0, 1], [9, 0])
  const lift = useTransform(scrollYProgress, [0, 1], [30, 0])
  const mouseX = useMotionValue(0)
  const mouseY = useMotionValue(0)
  const movement = {
    x: useSpring(mouseX, spring),
    y: useSpring(mouseY, spring),
    scroll: scrollYProgress,
    still,
  }
  function reset() {
    mouseX.set(0)
    mouseY.set(0)
  }
  function enter(delay: number) {
    return {
      animate: still ? { y: 0, opacity: 1 } : { y: [12, 0], opacity: [0, 1] },
      transition: { delay, duration: still ? 0 : 0.62, ease: "easeOut" as const },
    }
  }
  return (
    <section>
      <div
        className="relative mx-auto max-w-[1440px] overflow-clip pt-24 pb-28 text-center min-[821px]:pt-[clamp(68px,7vw,110px)] min-[821px]:pb-[clamp(80px,7.5vw,120px)]"
        onPointerMove={(e) => {
          if (still || e.pointerType !== "mouse") return
          const bounds = e.currentTarget.getBoundingClientRect()
          mouseX.set((2 * (e.clientX - bounds.left)) / bounds.width - 1)
          mouseY.set((2 * (e.clientY - bounds.top)) / bounds.height - 1)
        }}
        onPointerLeave={reset}
        onPointerCancel={reset}
      >
        <div
          aria-hidden="true"
          className="pointer-events-none absolute inset-0 fill-none stroke-neutral-900 [stroke-linecap:round] [stroke-linejoin:round] [stroke-width:5]"
        >
          <Artwork
            {...movement}
            depth={12}
            period={5.6}
            delay={0.09}
            angle={-8}
            turn={-12}
            className="absolute left-[7%] top-2 w-[min(22%,100px)] min-[821px]:top-[16%] min-[821px]:w-[17%]"
          >
            <div className={`${picture} bg-left`} />
          </Artwork>
          <Artwork
            {...movement}
            depth={9}
            period={6.9}
            delay={0.21}
            angle={9}
            turn={12}
            className="absolute bottom-2 right-[7%] w-[min(21%,100px)] min-[821px]:bottom-[12%] min-[821px]:w-[15%]"
          >
            <div className={`${picture} bg-right`} />
          </Artwork>
          <Artwork
            {...movement}
            depth={-7}
            period={4.7}
            delay={0.35}
            angle={-13}
            turn={95}
            className="absolute bottom-[7%] left-[16%] w-[8%] min-[821px]:left-[19%] min-[821px]:bottom-[19%] min-[821px]:w-[4.8%]"
          >
            <svg aria-hidden="true" viewBox="0 0 80 70">
              <path d="M6 42Q25 38 71 32M33 6L43 65M9 13L66 58M20 64L55 10" />
            </svg>
          </Artwork>
          <Artwork
            {...movement}
            depth={-6}
            period={6.3}
            delay={1.1}
            className="absolute right-[12%] top-[5%] w-[15%] min-[821px]:right-[17%] min-[821px]:top-[13%] min-[821px]:w-[9%]"
          >
            <svg aria-hidden="true" viewBox="0 0 150 92" className="stroke-blue-600 stroke-7">
              <motion.path
                animate={still ? { pathLength: 1 } : { pathLength: [0, 1] }}
                transition={{ duration: still ? 0 : 0.85 }}
                d="M5 81C37 42 95 12 85 42C75 72 31 77 54 48C77 19 127 6 143 12"
              />
            </svg>
          </Artwork>
          <Artwork
            {...movement}
            depth={-11}
            period={5.2}
            delay={0.48}
            angle={15}
            turn={-75}
            className="absolute right-[9%] top-[34%] hidden w-[3.3%] min-[821px]:block"
          >
            <svg aria-hidden="true" viewBox="0 0 72 74">
              <path d="M9 58Q23 27 7 14Q33 29 45 5Q37 29 66 33Q37 39 47 65Q27 42 9 58Z" />
            </svg>
          </Artwork>
        </div>
        <motion.h1
          {...enter(0)}
          className="mb-6 text-[clamp(36px,10vw,65px)] leading-[1.025] font-[530] tracking-[-.065em] min-[821px]:text-[clamp(53px,6.1vw,88px)]"
        >
          One Platform.
          <br />
          Every Possibility.
        </motion.h1>
        <motion.p
          {...enter(0.08)}
          className="mx-auto w-[90%] max-w-[27em] text-[clamp(17px,1.45vw,21px)] text-balance leading-[1.45] tracking-tight text-neutral-700"
        >
          Instello brings admissions, academics and fees together for colleges and universities.
        </motion.p>
        <motion.div {...enter(0.15)} className="mt-7 flex flex-wrap justify-center gap-3">
          <DemoLink href={demo} />
          <ExploreLink />
        </motion.div>
      </div>
      <div
        ref={stage}
        className="relative mx-auto w-[94%] max-w-[1360px] rounded-3xl bg-[radial-gradient(ellipse_at_95%_10%,#ffd8bc,transparent_62%),radial-gradient(ellipse_at_0%_95%,#addafa,transparent_60%),linear-gradient(#daceff,#daceff)] px-[3%] py-6 md:w-[91%] md:px-[8%] md:py-[clamp(42px,5vw,84px)]"
      >
        <motion.div
          className="origin-top motion-reduce:transform-none!"
          style={still ? {} : { scale, rotateX, y: lift, transformPerspective: 1400 }}
        >
          {children}
        </motion.div>
      </div>
      <p className="my-6 text-center text-sm text-neutral-600">
        Interactive preview with sample data
      </p>
    </section>
  )
}

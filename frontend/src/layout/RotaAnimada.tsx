import { AnimatePresence, motion } from 'motion/react'
import { useEffect, useRef, useState, type ReactNode } from 'react'
import { useLocation, useOutlet } from 'react-router'
import { propsPagina } from '../ui'

function Congelada({ children }: { children: ReactNode }) {
  const [guardado] = useState(children)
  return guardado
}

function Pagina({ children }: { children: ReactNode }) {
  const ref = useRef<HTMLDivElement>(null)

  useEffect(() => {
    window.scrollTo(0, 0)
    ref.current?.querySelector<HTMLElement>('[data-titulo-pagina]')?.focus({ preventScroll: true })
  }, [])

  return (
    <motion.div ref={ref} {...propsPagina}>
      {children}
    </motion.div>
  )
}

export function RotaAnimada() {
  const outlet = useOutlet()
  const { pathname } = useLocation()

  return (
    <AnimatePresence mode="wait">
      <Pagina key={pathname}>
        <Congelada>{outlet}</Congelada>
      </Pagina>
    </AnimatePresence>
  )
}

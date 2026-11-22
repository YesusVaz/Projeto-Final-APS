import type { Transition, Variants } from 'motion/react'

export const tempos = {
  entrada: 0.25,
  saida: 0.12,
  barra: 0.6,
  passo: 0.035,
} as const

export const MAX_ITENS_ANIMADOS = 10

export const suave: Transition = { duration: tempos.entrada, ease: 'easeOut' }
export const rapida: Transition = { duration: tempos.saida, ease: 'easeIn' }

export const entrada: Variants = {
  oculto: { opacity: 0, y: 8 },
  visivel: { opacity: 1, y: 0, transition: suave },
  saida: { opacity: 0, transition: rapida },
}

export const item: Variants = {
  oculto: { opacity: 0, y: 8 },
  visivel: (indice: number) => ({
    opacity: 1,
    y: 0,
    transition: { ...suave, delay: Math.min(indice, MAX_ITENS_ANIMADOS - 1) * tempos.passo },
  }),
}

export function propsItem(indice: number) {
  return { variants: item, custom: indice, initial: 'oculto', animate: 'visivel' } as const
}

export const propsPagina = { variants: entrada, initial: 'oculto', animate: 'visivel', exit: 'saida' } as const

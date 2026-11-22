import { useEffect, useRef, type MouseEvent, type SyntheticEvent } from 'react'

export function useDialogo(aberto: boolean, aoFechar: () => void) {
  const ref = useRef<HTMLDialogElement>(null)

  useEffect(() => {
    const dialogo = ref.current
    if (aberto && dialogo && !dialogo.open) dialogo.showModal()
  }, [aberto])

  useEffect(() => {
    if (!aberto) return
    const antes = document.body.style.overflow
    document.body.style.overflow = 'hidden'
    return () => {
      document.body.style.overflow = antes
    }
  }, [aberto])

  return {
    props: {
      ref,
      onClose: aoFechar,
      onCancel: (e: SyntheticEvent<HTMLDialogElement>) => {
        e.preventDefault()
        aoFechar()
      },
      onClick: (e: MouseEvent<HTMLDialogElement>) => {
        if (e.target === e.currentTarget) aoFechar()
      },
    },
    fecharNativo: () => ref.current?.close(),
  }
}

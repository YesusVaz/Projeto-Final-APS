import { createContext, useContext } from 'react'

export type PedidoToast = {
  texto: string
  acao?: { rotulo: string; aoClicar: () => void }
  duracao?: number
}

export type Avisar = (pedido: PedidoToast) => void

export const ToastContexto = createContext<Avisar>(() => {})

export function useToast(): Avisar {
  return useContext(ToastContexto)
}

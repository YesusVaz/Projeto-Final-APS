import { useEffect, useRef, useState } from 'react'
import { ErroApi } from '../api/http'
import { useLogado, useSessao } from '../sessao/sessaoContexto'

export type Carga<T> =
  | { situacao: 'carregando' }
  | { situacao: 'erro'; mensagem: string }
  | { situacao: 'pronto'; dados: T }

export type Busca<T> = { carga: Carga<T>; recarregar: () => void }

export function useCarregar<T>(buscar: (token: string) => Promise<T>, chave: string | number = '') {
  const { token } = useLogado()
  const { aoErro } = useSessao()
  const [carga, setCarga] = useState<Carga<T>>({ situacao: 'carregando' })
  const [tentativa, setTentativa] = useState(0)
  const buscarRef = useRef(buscar)
  useEffect(() => {
    buscarRef.current = buscar
  })

  useEffect(() => {
    let vivo = true
    buscarRef.current(token).then(
      (dados) => {
        if (vivo) setCarga({ situacao: 'pronto', dados })
      },
      (erro: unknown) => {
        if (!vivo || aoErro(erro)) return
        const mensagem = erro instanceof ErroApi ? erro.message : 'Não foi possível carregar.'
        setCarga({ situacao: 'erro', mensagem })
      },
    )
    return () => {
      vivo = false
    }
  }, [token, chave, tentativa, aoErro])

  return {
    carga,
    recarregar: () => {
      setCarga((atual) => (atual.situacao === 'erro' ? { situacao: 'carregando' } : atual))
      setTentativa((n) => n + 1)
    },
  }
}

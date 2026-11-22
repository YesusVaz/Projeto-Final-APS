import { useRef, useState } from 'react'
import { ErroApi } from '../../api/http'
import { useSessao } from '../../sessao/sessaoContexto'

export function useEnvio() {
  const { aoErro } = useSessao()
  const [enviando, setEnviando] = useState(false)
  const [erro, setErro] = useState('')
  const emCurso = useRef(false)

  async function enviar(acao: () => Promise<void>): Promise<boolean> {
    if (emCurso.current) return false
    emCurso.current = true
    setEnviando(true)
    setErro('')
    try {
      await acao()
      return true
    } catch (falha) {
      if (!aoErro(falha)) {
        setErro(falha instanceof ErroApi ? falha.message : 'Não foi possível concluir. Tente de novo.')
      }
      return false
    } finally {
      emCurso.current = false
      setEnviando(false)
    }
  }

  return { enviando, erro, enviar }
}

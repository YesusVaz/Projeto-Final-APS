import { motion } from 'motion/react'
import { dataHora, numero } from '../../api/formatar'
import type { MovimentoLote } from '../../api/lotes'
import { ROTULO_TIPO_MOVIMENTO } from '../../api/tipos'
import { propsItem } from '../../ui'

// mais recente primeiro
function ordenar(itens: MovimentoLote[]): MovimentoLote[] {
  return [...itens].sort((a, b) => b.dataHora.localeCompare(a.dataHora))
}

// linha do tempo do desenho: fio fino na esquerda e uma bolinha em cada movimento do lote
// (entrada, mortalidade, baixa). o historico e so de acrescimo, nunca se edita
export function LinhaDoTempo({ itens }: { itens: MovimentoLote[] }) {
  return (
    <ol className="relative ml-1 border-l border-[#d9d8d2] pl-7">
      {ordenar(itens).map((m, i) => (
        <motion.li key={m.id ?? m.codigo} {...propsItem(i)} className="relative pb-6 last:pb-0">
          <span aria-hidden="true" className="absolute top-[5px] -left-[34px] size-[11px] rounded-full border-2 border-ink bg-ink" />
          <p className="font-medium">{ROTULO_TIPO_MOVIMENTO[m.tipo]}</p>
          <p className="text-[13.5px] text-ink-3">
            {numero(m.quantidade)} {m.quantidade === 1 ? 'ave' : 'aves'}
            {m.observacao ? `. ${m.observacao}` : ''}
          </p>
          <p className="mt-0.5 font-mono text-xs text-ink-3">{dataHora(m.dataHora)}</p>
        </motion.li>
      ))}
    </ol>
  )
}

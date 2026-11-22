import { Navigate, Route, Routes, useSearchParams } from 'react-router'
import { LayoutApp } from './layout/LayoutApp'
import { RotaProtegida } from './sessao/RotaProtegida'
import { Entrar } from './telas/acesso/Entrar'
import { LayoutAcesso } from './telas/acesso/LayoutAcesso'
import { Configuracao } from './telas/admin/Configuracao'
import { Alertas } from './telas/alertas/Alertas'
import { Estoque } from './telas/estoque/Estoque'
import { Inicio } from './telas/inicio/Inicio'
import { DetalheLote } from './telas/lotes/DetalheLote'
import { Lotes } from './telas/lotes/Lotes'
import { NaoEncontrada } from './telas/NaoEncontrada'

// mortalidade e alimentacao viraram paineis sobre a lista de lotes. o endereco antigo continua valendo
function ParaPainelDeLotes({ painel }: { painel: 'mortalidade' | 'alimentacao' }) {
  const [params] = useSearchParams()
  const lote = params.get('lote')
  return <Navigate to={`/lotes?${painel}=1${lote ? `&lote=${lote}` : ''}`} replace />
}

// escopo minimo (branch entrega-minima): login, lotes, mortalidade, alimentacao, estoque, alertas e limites
export function Rotas() {
  return (
    <Routes>
      <Route element={<LayoutAcesso />}>
        <Route path="/entrar" element={<Entrar />} />
      </Route>

      <Route element={<RotaProtegida />}>
        <Route element={<LayoutApp />}>
          <Route index element={<Inicio />} />

          <Route path="lotes" element={<Lotes />} />
          <Route element={<RotaProtegida perfis={['gestor', 'tecnico']} />}>
            <Route path="lotes/novo" element={<Navigate to="/lotes?novo=1" replace />} />
          </Route>
          <Route path="lotes/:id" element={<DetalheLote />} />

          <Route path="mortalidade" element={<ParaPainelDeLotes painel="mortalidade" />} />
          <Route path="alimentacao" element={<ParaPainelDeLotes painel="alimentacao" />} />

          <Route path="estoque" element={<Estoque />} />
          <Route path="estoque/entrada" element={<Navigate to="/estoque?entrada=1" replace />} />

          <Route path="alertas" element={<Alertas />} />

          <Route path="configuracao" element={<Configuracao />} />

          <Route path="*" element={<NaoEncontrada />} />
        </Route>
      </Route>
    </Routes>
  )
}

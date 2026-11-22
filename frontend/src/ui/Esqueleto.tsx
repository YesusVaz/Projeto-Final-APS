import { cn } from './cn'

export function Esqueleto({ className }: { className?: string }) {
  return <div aria-hidden="true" className={cn('animate-pulse rounded-xl bg-trilho', className)} />
}

export function EsqueletoLista({ linhas = 4, className }: { linhas?: number; className?: string }) {
  return (
    <div role="status" aria-label="Carregando" className={cn('flex flex-col gap-3', className)}>
      {Array.from({ length: linhas }, (_, i) => (
        <Esqueleto key={i} className="h-14" />
      ))}
    </div>
  )
}

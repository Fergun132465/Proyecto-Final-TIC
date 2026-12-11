import { CheckIcon, CopyIcon } from 'lucide-react'
import { useState } from 'react'
import { Button } from '@/components/ui/button'
import { Tooltip, TooltipContent, TooltipTrigger } from '@/components/ui/tooltip'

export function CopyButton({ value, label = 'Copiar' }: { value: string; label?: string }) {
  const [copied, setCopied] = useState(false)
  async function copy() {
    try {
      await navigator.clipboard.writeText(value)
      setCopied(true)
      window.setTimeout(() => setCopied(false), 1500)
    } catch { /* sin permiso de portapapeles: no pasa nada */ }
  }
  return (
    <Tooltip>
      <TooltipTrigger render={<Button type="button" variant="ghost" size="icon-sm" onClick={copy} aria-label={label} />}>
        {copied ? <CheckIcon className="text-emerald-500" /> : <CopyIcon />}
      </TooltipTrigger>
      <TooltipContent>{copied ? 'Copiado' : label}</TooltipContent>
    </Tooltip>
  )
}

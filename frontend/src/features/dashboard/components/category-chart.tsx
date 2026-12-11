import { SparklesIcon } from 'lucide-react'
import { Bar, BarChart, Cell, XAxis, YAxis } from 'recharts'
import { ChartContainer, ChartTooltip, ChartTooltipContent, type ChartConfig } from '@/components/ui/chart'
import { humanize } from '@/shared/lib/format'
import type { Indicators } from '@/features/incidents/types'

const COLORS = ['#2f7d62', '#4a9a7d', '#6bb298', '#8fc7b1', '#b2dac9', '#cfe8dd']

export function CategoryChart({ indicators }: { indicators: Indicators }) {
  const data = indicators.topCategories.slice(0, 6).map((item, index) => ({ name: humanize(item.label), count: item.count, fill: COLORS[index % COLORS.length] }))
  if (!data.length) {
    return (
      <div className="text-muted-foreground flex h-40 flex-col items-center justify-center gap-2 text-center text-sm">
        <span className="bg-accent text-accent-foreground grid size-11 place-items-center rounded-xl"><SparklesIcon className="size-5" /></span>
        Aún no hay solicitudes clasificadas por la IA.
      </div>
    )
  }
  const config = { count: { label: 'Solicitudes' } } satisfies ChartConfig
  return (
    <ChartContainer config={config} className="h-44 w-full">
      <BarChart data={data} layout="vertical" margin={{ left: 0, right: 12 }}>
        <XAxis type="number" hide allowDecimals={false} />
        <YAxis type="category" dataKey="name" width={90} tickLine={false} axisLine={false} className="text-xs capitalize" />
        <ChartTooltip cursor={{ fill: 'oklch(0.6 0.08 164 / 0.08)' }} content={<ChartTooltipContent hideLabel />} />
        <Bar dataKey="count" radius={8} barSize={16}>
          {data.map((item) => <Cell key={item.name} fill={item.fill} />)}
        </Bar>
      </BarChart>
    </ChartContainer>
  )
}

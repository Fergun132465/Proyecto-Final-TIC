import { Cell, Pie, PieChart } from 'recharts'
import { ChartContainer, ChartTooltip, ChartTooltipContent, type ChartConfig } from '@/components/ui/chart'
import { AnimatedNumber } from '@/shared/components/animated-number'
import { STATUS } from '@/features/incidents/constants'
import type { Indicators, Status } from '@/features/incidents/types'

export function StatusDonut({ indicators }: { indicators: Indicators }) {
  const data = indicators.byStatus.filter((item) => item.count > 0).map((item) => ({
    key: item.label, name: STATUS[item.label as Status]?.short ?? item.label, count: item.count, fill: STATUS[item.label as Status]?.bar ?? '#94a3b8',
  }))
  const config = Object.fromEntries(data.map((item) => [item.key, { label: item.name, color: item.fill }])) satisfies ChartConfig

  return (
    <div className="relative mx-auto aspect-square w-40">
      <ChartContainer config={config} className="size-full">
        <PieChart>
          <ChartTooltip content={<ChartTooltipContent nameKey="key" hideLabel />} />
          <Pie data={data} dataKey="count" nameKey="key" innerRadius="66%" outerRadius="96%" paddingAngle={2} cornerRadius={7} strokeWidth={0}>
            {data.map((item) => <Cell key={item.key} fill={item.fill} />)}
          </Pie>
        </PieChart>
      </ChartContainer>
      <div className="pointer-events-none absolute inset-0 grid place-items-center text-center">
        <div><p className="text-2xl font-semibold tabular-nums"><AnimatedNumber value={indicators.total} /></p><p className="text-muted-foreground text-xs">solicitudes</p></div>
      </div>
    </div>
  )
}

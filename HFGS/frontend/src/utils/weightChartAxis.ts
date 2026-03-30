/**
 * 体重折线图纵轴：按数据聚焦区间，避免 0～80 把微小波动压成一条平线。
 * 范围不大时刻度步长为 1 kg；跨度很大时交给 ECharts 自动分档。
 */
export function buildWeightChartYAxis(
  name: string,
  weights: Array<number | undefined | null>
): Record<string, unknown> {
  const vals = weights.filter((w): w is number => typeof w === 'number' && !Number.isNaN(w))
  const base: Record<string, unknown> = {
    type: 'value',
    name,
    scale: true,
    minInterval: 1
  }
  if (!vals.length) return base

  const wMin = Math.min(...vals)
  const wMax = Math.max(...vals)
  let yMin: number
  let yMax: number
  if (wMin === wMax) {
    yMin = wMin - 2
    yMax = wMax + 2
  } else {
    const pad = Math.max(1, (wMax - wMin) * 0.35)
    yMin = wMin - pad
    yMax = wMax + pad
  }
  yMin = Math.floor(yMin)
  yMax = Math.ceil(yMax)
  if (yMax - yMin < 4) {
    const mid = (yMin + yMax) / 2
    yMin = Math.floor(mid - 2)
    yMax = Math.ceil(mid + 2)
  }

  const span = yMax - yMin
  if (span <= 18) {
    base.interval = 1
  }

  base.min = yMin
  base.max = yMax
  return base
}

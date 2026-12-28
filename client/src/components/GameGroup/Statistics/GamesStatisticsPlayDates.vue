<script setup lang="ts">
import type { GameGroupStatistics } from '@/model/GameGroupStatistics'
import { init } from 'echarts'
import { onMounted, useTemplateRef, watch, type PropType } from 'vue'

const chart = useTemplateRef('chart')

const props = defineProps({
  gameGroupStatistics: {
    type: Object as PropType<GameGroupStatistics>,
    required: true
  }
})


watch(
  () => props.gameGroupStatistics,
  () => {
    updateChart();
  }
)


onMounted(async () => {
  updateChart();
})

function updateChart() {
  var myChart = init(chart.value)

  new ResizeObserver(() => myChart.resize()).observe(chart.value!)

  const allDates = Array.from({ length: 12 }).map((_, i) => {
    const d = new Date()
    d.setMonth(d.getMonth() - 11 + i)
    d.setDate(1)
    return d
  })

  const playdates: Date[] = props.gameGroupStatistics.events.map((pd) => new Date(pd.start))
  const yData = allDates.map(
    (monthDate) =>
      playdates.filter(
        (pd) =>
          pd.getFullYear() === monthDate.getFullYear() && pd.getMonth() === monthDate.getMonth()
      ).length
  )

  const option = {
    xAxis: {
      type: 'category',
      data: allDates.map((date) => formatDate(date)),
      axisLabel: {
        interval: 0, // Show all labels
        overflow: 'none',
        rotate: 30
      }
    },
    yAxis: {
      type: 'value',
      minInterval: 1
    },
    title: {
      show: true,
      text: 'Events per month'
    },
    series: [
      {
        data: yData,
        type: 'bar',
        name: 'Played',
        label: {
          show: false,
          position: 'top',
          formatter: '{c}'
        }
      }
    ]
  }

  option && myChart.setOption(option)
}

function formatDate(date: Date) {
  return date.toLocaleDateString(undefined, { year: '2-digit', month: 'short' })
}
</script>

<template>
  <div style="width: 100%">
    <div
      style="width: 100%; height: 400px"
      ref="chart"
    />
  </div>
</template>

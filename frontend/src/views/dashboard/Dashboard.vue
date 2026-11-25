<template>
  <!-- 仪表盘首页 -->
  <div class="dashboard-container">
    <!-- 第一行：统计卡片 -->
    <el-row :gutter="16" class="summary-row">
      <el-col :span="6" v-for="item in summaryCards" :key="item.key">
        <div class="summary-card" :style="{ borderTop: `3px solid ${item.color}` }">
          <div class="summary-card-body">
            <div class="summary-info">
              <div class="summary-value" :style="{ color: item.color }">{{ item.value }}</div>
              <div class="summary-label">{{ item.label }}</div>
            </div>
            <div class="summary-icon" :style="{ color: item.color }">
              <el-icon :size="36"><component :is="item.icon" /></el-icon>
            </div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 第二行：三个图表并排 -->
    <el-row :gutter="16" class="chart-row">
      <!-- 左：农产品分类占比饼图 -->
      <el-col :span="8">
        <el-card shadow="hover" class="chart-card" :body-style="{ padding: '12px' }">
          <template #header>
            <span class="chart-title">农产品分类占比</span>
          </template>
          <div ref="categoryChartRef" class="chart-box"></div>
        </el-card>
      </el-col>
      <!-- 中：近7天销售趋势折线图 -->
      <el-col :span="8">
        <el-card shadow="hover" class="chart-card" :body-style="{ padding: '12px' }">
          <template #header>
            <span class="chart-title">近7天销售趋势</span>
          </template>
          <div ref="salesTrendChartRef" class="chart-box"></div>
        </el-card>
      </el-col>
      <!-- 右：销售额TOP5柱状图（横向） -->
      <el-col :span="8">
        <el-card shadow="hover" class="chart-card" :body-style="{ padding: '12px' }">
          <template #header>
            <span class="chart-title">销售额TOP5</span>
          </template>
          <div ref="topProductsChartRef" class="chart-box"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 第三行：三个图表并排 -->
    <el-row :gutter="16" class="chart-row">
      <!-- 左：出入库统计 -->
      <el-col :span="8">
        <el-card shadow="hover" class="chart-card" :body-style="{ padding: '12px' }">
          <template #header>
            <span class="chart-title">出入库统计</span>
          </template>
          <div ref="stockRecordChartRef" class="chart-box"></div>
        </el-card>
      </el-col>
      <!-- 中：近6个月销售趋势（面积图） -->
      <el-col :span="8">
        <el-card shadow="hover" class="chart-card" :body-style="{ padding: '12px' }">
          <template #header>
            <span class="chart-title">近6个月销售趋势</span>
          </template>
          <div ref="salesMonthlyChartRef" class="chart-box"></div>
        </el-card>
      </el-col>
      <!-- 右：库存预警列表（柱状图） -->
      <el-col :span="8">
        <el-card shadow="hover" class="chart-card" :body-style="{ padding: '12px' }">
          <template #header>
            <span class="chart-title">库存预警</span>
          </template>
          <div ref="stockWarningChartRef" class="chart-box"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
/**
 * 仪表盘首页
 * 展示系统概览统计数据和多维度图表
 */
import { ref, reactive, onMounted, onBeforeUnmount, nextTick } from 'vue'
import * as echarts from 'echarts'
import {
  getSummary,
  getCategoryStats,
  getStockWarning,
  getSalesTrend,
  getSalesMonthly,
  getTopProducts,
  getStockRecordStats
} from '@/api/dashboard'

// ==================== 统计卡片数据 ====================
const summaryCards = reactive([
  { key: 'totalProducts', label: '总产品数', value: 0, icon: 'Box', color: '#1B5E20' },
  { key: 'totalOrders', label: '总订单数', value: 0, icon: 'Document', color: '#2E7D32' },
  { key: 'totalSales', label: '销售总额', value: '¥0', icon: 'Money', color: '#4CAF50' },
  { key: 'stockWarning', label: '库存预警数', value: 0, icon: 'WarningFilled', color: '#C62828' }
])

// ==================== 图表 DOM 引用 ====================
const categoryChartRef = ref(null)
const salesTrendChartRef = ref(null)
const topProductsChartRef = ref(null)
const stockRecordChartRef = ref(null)
const salesMonthlyChartRef = ref(null)
const stockWarningChartRef = ref(null)

const chartEntries = []
let resizeObserver = null

function initChart(domRef) {
  if (!domRef) return null
  const instance = echarts.init(domRef)
  chartEntries.push({ dom: domRef, instance })
  if (resizeObserver) {
    resizeObserver.observe(domRef)
  }
  return instance
}

let resizeTimer = null
function resizeAll() {
  if (resizeTimer) cancelAnimationFrame(resizeTimer)
  resizeTimer = requestAnimationFrame(() => {
    chartEntries.forEach(({ instance }) => {
      if (instance) {
        instance.resize({
          animation: {
            duration: 300,
            easing: 'cubicInOut'
          }
        })
      }
    })
  })
}

// ==================== 获取统计概览数据 ====================
async function loadSummary() {
  try {
    const res = await getSummary()
    const data = res.data || {}
    summaryCards[0].value = data.productCount ?? 0
    summaryCards[1].value = data.orderCount ?? 0
    summaryCards[2].value = `¥${(data.totalSales ?? 0).toLocaleString()}`
    summaryCards[3].value = data.warningCount ?? 0
  } catch (e) {
    console.error('获取概览数据失败：', e)
  }
}

// ==================== 分类占比饼图 ====================
async function loadCategoryChart() {
  try {
    const res = await getCategoryStats()
    const data = res.data || []
    const chart = initChart(categoryChartRef.value)
    if (!chart) return
    chart.setOption({
      tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
      color: ['#1B5E20', '#2E7D32', '#4CAF50', '#81C784', '#A5D6A7', '#C8E6C9', '#00796B', '#009688'],
      legend: { bottom: 0, itemWidth: 12, itemHeight: 8, textStyle: { fontSize: 11 } },
      series: [{
        type: 'pie',
        radius: ['35%', '65%'],
        center: ['50%', '45%'],
        label: { fontSize: 11 },
        data: data.map(item => ({ name: item.name, value: item.value }))
      }]
    })
  } catch (e) {
    console.error('获取分类统计失败：', e)
  }
}

// ==================== 近7天销售趋势折线图 ====================
function getLast7Days() {
  const days = []
  for (let i = 6; i >= 0; i--) {
    const d = new Date()
    d.setDate(d.getDate() - i)
    days.push(d.toISOString().slice(0, 10))
  }
  return days
}

async function loadSalesTrendChart() {
  try {
    const res = await getSalesTrend()
    const data = res.data || []
    const chart = initChart(salesTrendChartRef.value)
    if (!chart) return
    const dataMap = {}
    data.forEach(item => { dataMap[item.date] = Number(item.amount) || 0 })
    const allDates = getLast7Days()
    const values = allDates.map(d => dataMap[d] || 0)
    const labels = allDates.map(d => d.slice(5))
    chart.setOption({
      tooltip: { trigger: 'axis' },
      grid: { left: '10%', right: '5%', top: '10%', bottom: '15%' },
      xAxis: {
        type: 'category',
        data: labels,
        axisLabel: { fontSize: 10 }
      },
      yAxis: { type: 'value', axisLabel: { fontSize: 10 } },
      series: [{
        type: 'line',
        data: values,
        smooth: true,
        lineStyle: { color: '#2E7D32', width: 2 },
        itemStyle: { color: '#2E7D32' },
        areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(46,125,50,0.3)' },
          { offset: 1, color: 'rgba(46,125,50,0.05)' }
        ])}
      }]
    })
  } catch (e) {
    console.error('获取销售趋势失败：', e)
  }
}

// ==================== 销售额TOP5横向柱状图 ====================
async function loadTopProductsChart() {
  try {
    const res = await getTopProducts()
    const data = res.data || []
    const chart = initChart(topProductsChartRef.value)
    if (!chart) return
    // 后端返回 [{name, amount}, ...] 格式，横向柱状图需要反转数据顺序
    const names = data.map(item => item.name).reverse()
    const values = data.map(item => Number(item.amount) || 0).reverse()
    chart.setOption({
      tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
      grid: { left: '30%', right: '10%', top: '5%', bottom: '10%' },
      xAxis: { type: 'value', axisLabel: { fontSize: 10 } },
      yAxis: {
        type: 'category',
        data: names,
        axisLabel: { fontSize: 10, width: 70, overflow: 'truncate' }
      },
      series: [{
        type: 'bar',
        data: values,
        barWidth: '50%',
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
            { offset: 0, color: '#1B5E20' },
            { offset: 1, color: '#4CAF50' }
          ]),
          borderRadius: [0, 4, 4, 0]
        }
      }]
    })
  } catch (e) {
    console.error('获取TOP5产品失败：', e)
  }
}

// ==================== 出入库统计柱状图 ====================
async function loadStockRecordChart() {
  try {
    const res = await getStockRecordStats()
    const rawData = res.data || []
    const chart = initChart(stockRecordChartRef.value)
    if (!chart) return
    const inMap = {}
    const outMap = {}
    rawData.forEach(item => {
      const t = Number(item.type)
      if (t === 1) inMap[item.date] = Number(item.total) || 0
      else if (t === 2) outMap[item.date] = Number(item.total) || 0
    })
    const allDates = getLast7Days()
    const inValues = allDates.map(d => inMap[d] || 0)
    const outValues = allDates.map(d => outMap[d] || 0)
    const labels = allDates.map(d => d.slice(5))
    chart.setOption({
      tooltip: { trigger: 'axis' },
      legend: { bottom: 0, itemWidth: 12, itemHeight: 8, textStyle: { fontSize: 11 } },
      grid: { left: '10%', right: '5%', top: '10%', bottom: '18%' },
      xAxis: {
        type: 'category',
        data: labels,
        axisLabel: { fontSize: 10 }
      },
      yAxis: { type: 'value', axisLabel: { fontSize: 10 } },
      series: [
        {
          name: '入库',
          type: 'bar',
          data: inValues,
          itemStyle: { color: '#2E7D32' }
        },
        {
          name: '出库',
          type: 'bar',
          data: outValues,
          itemStyle: { color: '#81C784' }
        }
      ]
    })
  } catch (e) {
    console.error('获取出入库统计失败：', e)
  }
}

// ==================== 近6个月销售趋势面积图 ====================
async function loadSalesMonthlyChart() {
  try {
    const res = await getSalesMonthly()
    const data = res.data || []
    const chart = initChart(salesMonthlyChartRef.value)
    if (!chart) return
    // 后端返回 [{month, amount}, ...] 格式
    const months = data.map(item => item.month)
    const values = data.map(item => Number(item.amount) || 0)
    chart.setOption({
      tooltip: { trigger: 'axis' },
      grid: { left: '12%', right: '5%', top: '10%', bottom: '15%' },
      xAxis: {
        type: 'category',
        data: months,
        axisLabel: { fontSize: 10 },
        boundaryGap: false
      },
      yAxis: { type: 'value', axisLabel: { fontSize: 10 } },
      series: [{
        type: 'line',
        data: values,
        smooth: true,
        lineStyle: { color: '#1B5E20', width: 2 },
        itemStyle: { color: '#1B5E20' },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(27,94,32,0.4)' },
            { offset: 1, color: 'rgba(27,94,32,0.05)' }
          ])
        }
      }]
    })
  } catch (e) {
    console.error('获取月度销售数据失败：', e)
  }
}

// ==================== 库存预警柱状图 ====================
async function loadStockWarningChart() {
  try {
    const res = await getStockWarning()
    const data = res.data || []
    const chart = initChart(stockWarningChartRef.value)
    if (!chart) return
    // 后端返回 Stock 对象列表，含 productName, quantity, warningThreshold 字段
    const names = data.map(item => item.productName)
    const stocks = data.map(item => item.quantity)
    const thresholds = data.map(item => item.warningThreshold)
    chart.setOption({
      tooltip: { trigger: 'axis' },
      legend: { bottom: 0, itemWidth: 12, itemHeight: 8, textStyle: { fontSize: 11 } },
      grid: { left: '10%', right: '5%', top: '10%', bottom: '18%' },
      xAxis: {
        type: 'category',
        data: names,
        axisLabel: { fontSize: 9, rotate: 20 }
      },
      yAxis: { type: 'value', axisLabel: { fontSize: 10 } },
      series: [
        {
          name: '当前库存',
          type: 'bar',
          data: stocks,
          itemStyle: { color: '#C62828' },
          barWidth: '30%'
        },
        {
          name: '预警阈值',
          type: 'bar',
          data: thresholds,
          itemStyle: { color: '#E0E0E0' },
          barWidth: '30%'
        }
      ]
    })
  } catch (e) {
    console.error('获取库存预警数据失败：', e)
  }
}

// ==================== 生命周期 ====================
onMounted(async () => {
  await nextTick()

let resizeObserverTimer = null
  resizeObserver = new ResizeObserver((entries) => {
    if (resizeObserverTimer) clearTimeout(resizeObserverTimer)
    resizeObserverTimer = setTimeout(() => {
      for (const entry of entries) {
        const found = chartEntries.find(e => e.dom === entry.target)
        if (found && found.instance) {
          found.instance.resize({
            animation: {
              duration: 300,
              easing: 'cubicInOut'
            }
          })
        }
      }
    }, 50)
  })

  loadSummary()
  loadCategoryChart()
  loadSalesTrendChart()
  loadTopProductsChart()
  loadStockRecordChart()
  loadSalesMonthlyChart()
  loadStockWarningChart()

  window.addEventListener('resize', resizeAll)

  const aside = document.querySelector('.layout-aside')
  if (aside) {
    aside.addEventListener('transitionend', onTransitionEnd)
  }
})

function onTransitionEnd(e) {
  if (e.propertyName === 'width') {
    resizeAll()
  }
}

onBeforeUnmount(() => {
  if (resizeObserver) {
    resizeObserver.disconnect()
    resizeObserver = null
  }
  chartEntries.forEach(({ instance }) => {
    instance && instance.dispose()
  })
  window.removeEventListener('resize', resizeAll)

  const aside = document.querySelector('.layout-aside')
  if (aside) {
    aside.removeEventListener('transitionend', onTransitionEnd)
  }
})
</script>

<style scoped>
/* 仪表盘容器 */
.dashboard-container {
  padding: 12px;
}

/* 统计卡片行 */
.summary-row {
  margin-bottom: 12px;
}

.summary-card {
  background: #fff;
  border-radius: 8px;
  padding: 16px 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  transition: transform 0.3s, box-shadow 0.3s;
}

.summary-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
}

.summary-card-body {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.summary-value {
  font-size: 26px;
  font-weight: 700;
  line-height: 1.2;
}

.summary-label {
  font-size: 13px;
  color: #78909C;
  margin-top: 4px;
}

.summary-icon {
  opacity: 0.75;
}

/* 图表行 */
.chart-row {
  margin-bottom: 12px;
}

.chart-card {
  min-width: 0;
}

.chart-card :deep(.el-card__header) {
  padding: 8px 12px;
  border-bottom: 1px solid #EEEEEE;
}

.chart-title {
  font-size: 13px;
  font-weight: 600;
  color: #263238;
}

/* 图表容器高度 */
.chart-box {
  width: 100%;
  height: 220px;
  overflow: hidden;
}
</style>

<template>
  <div class="stats-container">
    <div class="page-header">
      <h2>📊 运营数据看板</h2>
      <p class="subtitle">全馆核心运营数据及场地热度监控，辅助运营决策</p>
    </div>

    <!-- 顶部核心数据卡片区域 -->
    <div class="top-stats-grid">
      <!-- 总营业额 -->
      <div class="stat-card-item">
        <div class="stat-icon icon-money">💰</div>
        <div class="stat-info">
          <div class="stat-label">总营业额 (课程+场地)</div>
          <div class="stat-value">
            <span v-if="overviewLoading" class="loading-text">加载中...</span>
            <span v-else>¥ {{ generalStats.totalRevenue.toLocaleString() }}</span>
          </div>
        </div>
      </div>

      <!-- 本月新增用户 -->
      <div class="stat-card-item">
        <div class="stat-icon icon-user">👥</div>
        <div class="stat-info">
          <div class="stat-label">本月新增用户</div>
          <div class="stat-value">
            <span v-if="overviewLoading" class="loading-text">加载中...</span>
            <span v-else>{{ generalStats.newUsers }} <span class="unit">人</span></span>
          </div>
        </div>
      </div>

      <!-- 本周场地总预约 -->
      <div class="stat-card-item">
        <div class="stat-icon icon-booking">🏟️</div>
        <div class="stat-info">
          <div class="stat-label">本周场地总预约</div>
          <div class="stat-value">
             <span v-if="loading" class="loading-text">加载中...</span>
             <span v-else>{{ generalStats.totalBookings }} <span class="unit">次</span></span>
          </div>
        </div>
      </div>
    </div>

    <!-- 图表区域 -->
    <div class="chart-section">
      <div class="chart-header">
        <h3 class="section-title">本周场地预约热度</h3>
        <div class="chart-controls">
          <button 
            :class="['control-btn', chartType === 'pie' ? 'active' : '']" 
            @click="switchChartType('pie')"
          >
            饼图分析
          </button>
          <button 
            :class="['control-btn', chartType === 'bar' ? 'active' : '']" 
            @click="switchChartType('bar')"
          >
            柱状统计
          </button>
        </div>
      </div>

      <div class="chart-wrapper">
        <div v-if="loading" class="loading-state">数据加载中...</div>
        <div v-else-if="tableData.length === 0" class="no-data">
          本周暂无预约数据
        </div>
        <div v-else ref="chartRef" class="echart-box"></div>
      </div>
    </div>

    <!-- 数据表格区域 -->
    <div class="data-table">
      <h3>详细数据列表 (本周)</h3>
      <table>
        <thead>
          <tr>
            <th>排名</th>
            <th>场地名称</th>
            <th>本周预约次数</th>
            <th>热度占比</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="(item, index) in tableData" :key="index">
            <td>
              <span :class="['rank-badge', index < 3 ? 'top-three' : '']">{{ index + 1 }}</span>
            </td>
            <td>{{ getName(item) }}</td>
            <td>{{ getValue(item) }} 次</td>
            <td>
              <div class="progress-bar">
                <div class="progress-fill" :style="{ width: calculatePercent(getValue(item)) + '%' }"></div>
              </div>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue';
import request from '@/utils/request';
import * as echarts from 'echarts';

const chartRef = ref(null);
const tableData = ref([]);
const loading = ref(false);
const overviewLoading = ref(false); 
const chartType = ref('pie'); 
let myChart = null;

// 全局核心数据状态
const generalStats = ref({
  totalRevenue: 0,
  newUsers: 0,
  totalBookings: 0
});

// --- 真实获取核心统计数据 ---
const fetchGeneralStats = async () => {
  overviewLoading.value = true;
  try {
    // 真正请求后端的统计接口
    const res = await request.get('/api/stats/overview');
    
    if (res.code === '200' && res.data) {
      // 赋值真实的后端数据
      generalStats.value.totalRevenue = res.data.totalRevenue || 0;
      generalStats.value.newUsers = res.data.newUsers || 0;
    } else {
      console.warn("概览数据请求失败:", res.msg);
    }
  } catch (error) {
    console.error("获取概览数据请求异常:", error);
  } finally {
    overviewLoading.value = false;
  }
};

const getName = (item) => item.name || item.NAME || '未知场地';
const getValue = (item) => item.value || item.VALUE || 0;

const calculatePercent = (val) => {
  if (tableData.value.length === 0) return 0;
  const max = Math.max(...tableData.value.map(item => getValue(item)));
  return max === 0 ? 0 : (val / max) * 100;
};

const switchChartType = (type) => {
  if (chartType.value === type) return;
  chartType.value = type;
  if (tableData.value.length > 0) {
    initChart(tableData.value);
  }
};

const fetchData = async () => {
  loading.value = true;
  try {
    const res = await request.get('/api/booking/stats');

    if (res.code === '200' && res.data) {
      tableData.value = res.data;
      
      let total = 0;
      res.data.forEach(item => {
        total += getValue(item);
      });
      generalStats.value.totalBookings = total;

      if (tableData.value.length > 0) {
        nextTick(() => {
          initChart(res.data);
        });
      }
    }
  } catch (error) {
    console.error("获取统计数据失败", error);
  } finally {
    loading.value = false;
  }
};

const initChart = (data) => {
  if (myChart) myChart.dispose();
  if (!chartRef.value) return;

  myChart = echarts.init(chartRef.value);
  
  let option = {};

  if (chartType.value === 'pie') {
    const pieData = data.map(item => ({
      name: getName(item),
      value: getValue(item)
    }));

    option = {
      title: {
        text: '各场地热度分布',
        left: 'center',
        top: '20px',
        textStyle: { fontSize: 18, color: '#333' }
      },
      tooltip: {
        trigger: 'item',
        formatter: '{b}: {c}次 ({d}%)' 
      },
      legend: {
        orient: 'vertical',
        left: '5%',
        top: 'middle'
      },
      series: [
        {
          name: '预约热度',
          type: 'pie',
          radius: ['40%', '70%'], 
          avoidLabelOverlap: false,
          itemStyle: {
            borderRadius: 10,
            borderColor: '#fff',
            borderWidth: 2
          },
          label: {
            show: false,
            position: 'center'
          },
          emphasis: {
            label: {
              show: true,
              fontSize: 20,
              fontWeight: 'bold',
              formatter: '{b}\n{d}%' 
            },
            itemStyle: {
              shadowBlur: 10,
              shadowOffsetX: 0,
              shadowColor: 'rgba(0, 0, 0, 0.5)'
            }
          },
          labelLine: { show: false },
          data: pieData
        }
      ]
    };
  } else {
    const names = data.map(item => getName(item));
    const values = data.map(item => getValue(item));

    option = {
      title: {
        text: '场地热度对比直方图',
        left: 'center',
        textStyle: { color: '#333' }
      },
      tooltip: {
        trigger: 'axis',
        axisPointer: { type: 'shadow' }
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '3%',
        containLabel: true
      },
      xAxis: {
        type: 'category',
        data: names,
        axisTick: { alignWithLabel: true },
        axisLabel: { interval: 0, rotate: 30 }
      },
      yAxis: {
        type: 'value',
        name: '预约次数'
      },
      series: [
        {
          name: '本周预约次数',
          type: 'bar',
          barWidth: '40%',
          data: values,
          itemStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: '#83bff6' },
              { offset: 0.5, color: '#188df0' },
              { offset: 1, color: '#188df0' }
            ]),
            borderRadius: [4, 4, 0, 0]
          },
          label: {
            show: true,
            position: 'top'
          }
        }
      ]
    };
  }

  myChart.setOption(option);
};

const handleResize = () => {
  myChart && myChart.resize();
};

onMounted(() => {
  fetchGeneralStats(); 
  fetchData();         
  window.addEventListener('resize', handleResize);
});

onUnmounted(() => {
  window.removeEventListener('resize', handleResize);
  if (myChart) myChart.dispose();
});
</script>

<style scoped>
.stats-container {
  padding: 20px;
  background-color: #f5f7fa; 
  border-radius: 8px;
  min-height: 80vh;
}

.page-header {
  margin-bottom: 20px;
  border-bottom: 1px solid #e4e7ed;
  padding-bottom: 15px;
}

.subtitle {
  color: #909399;
  font-size: 14px;
  margin-top: 5px;
}

.loading-text {
  font-size: 16px;
  color: #909399;
  font-weight: normal;
}

/* --- 顶部卡片区样式 --- */
.top-stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.stat-card-item {
  background: #ffffff;
  border: 1px solid #ebeef5;
  border-radius: 12px;
  padding: 20px 25px;
  display: flex;
  align-items: center;
  gap: 20px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
  transition: transform 0.3s, box-shadow 0.3s;
}

.stat-card-item:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
}

.stat-icon {
  font-size: 32px;
  width: 65px;
  height: 65px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 16px;
}

.icon-money { background: #e1f3d8; color: #67c23a; }
.icon-user { background: #d9ecff; color: #409eff; }
.icon-booking { background: #faecd8; color: #e6a23c; }

.stat-info {
  display: flex;
  flex-direction: column;
}

.stat-label {
  color: #909399;
  font-size: 14px;
  margin-bottom: 8px;
  font-weight: 500;
}

.stat-value {
  color: #303133;
  font-size: 28px;
  font-weight: bold;
}

.unit {
  font-size: 14px;
  color: #606266;
  font-weight: normal;
}

/* 图表区域样式优化 */
.chart-section {
  background-color: #ffffff;
  border-radius: 12px;
  padding: 20px 25px;
  margin-bottom: 30px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
  border: 1px solid #ebeef5;
}

.chart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.section-title {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  border-left: 5px solid #409eff;
  padding-left: 12px;
}

.chart-controls {
  display: flex;
  gap: 10px;
}

.control-btn {
  padding: 8px 18px;
  border: 1px solid #dcdfe6;
  background-color: #fff;
  color: #606266;
  border-radius: 6px;
  cursor: pointer;
  font-size: 14px;
  font-weight: 500;
  transition: all 0.3s;
}

.control-btn:hover {
  color: #409eff;
  border-color: #c6e2ff;
  background-color: #ecf5ff;
}

.control-btn.active {
  color: #fff;
  background-color: #409eff;
  border-color: #409eff;
  box-shadow: 0 2px 6px rgba(64, 158, 255, 0.4);
}

.chart-wrapper {
  width: 100%;
  height: 400px;
  position: relative;
  background: white;
  border-radius: 4px;
}

.echart-box {
  width: 100%;
  height: 100%;
}

.loading-state, .no-data {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100%;
  color: #909399;
  font-size: 16px;
  background-color: #fff;
}

.data-table {
  background-color: #ffffff;
  border-radius: 12px;
  padding: 20px 25px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
  border: 1px solid #ebeef5;
  width: 100%;
  box-sizing: border-box;
}

.data-table h3 {
  font-size: 18px;
  margin-bottom: 20px;
  color: #303133;
  font-weight: 600;
}

table {
  width: 100%;
  border-collapse: collapse;
}

th, td {
  padding: 14px 12px;
  text-align: left;
  border-bottom: 1px solid #ebeef5;
}

th {
  background-color: #f5f7fa;
  color: #606266;
  font-weight: bold;
}

tr:hover {
  background-color: #fafafa;
}

.rank-badge {
  display: inline-block;
  width: 26px;
  height: 26px;
  line-height: 26px;
  text-align: center;
  background-color: #f0f2f5;
  color: #909399;
  border-radius: 50%;
  font-size: 13px;
  font-weight: bold;
}

.rank-badge.top-three {
  background-color: #ff9900;
  color: white;
  box-shadow: 0 2px 6px rgba(255, 153, 0, 0.3);
}

.progress-bar {
  width: 100%;
  max-width: 250px;
  height: 12px;
  background-color: #ebeef5;
  border-radius: 6px;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  background-color: #409eff;
  border-radius: 6px;
  transition: width 0.8s cubic-bezier(0.25, 0.8, 0.25, 1);
}
</style>
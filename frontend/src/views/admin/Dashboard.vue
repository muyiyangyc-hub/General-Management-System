<template>
  <div class="admin-dashboard">
    <!-- 1. 数据统计卡片 -->
    <div class="dashboard-stats">
      <div class="stat-card">
        <div class="stat-icon pending">🔔</div>
        <div class="stat-main">
          <div class="stat-value">{{ pendingRefundCount }}</div>
          <div class="stat-label">待处理退款</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon success">✔️</div>
        <div class="stat-main">
          <div class="stat-value">{{ successCount }}</div>
          <div class="stat-label">当前有效预约</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon total">📋</div>
        <div class="stat-main">
          <div class="stat-value">{{ allBookings.length }}</div>
          <div class="stat-label">历史总记录</div>
        </div>
      </div>
    </div>

    <!-- 2. 审核表格容器 -->
    <div class="management-container">
      <div class="container-header">
        <h2>退款/取消申请审核</h2>
        <div class="tab-filters">
          <button 
            v-for="t in ['待处理', '已成功', '全部']" 
            :key="t"
            :class="{ active: currentTab === t }"
            @click="currentTab = t"
          >
            {{ t }}
          </button>
        </div>
      </div>

      <div class="table-wrapper">
        <table class="admin-table">
          <thead>
            <tr>
              <th>ID</th>
              <th>学号</th>
              <th>场地位置</th>
              <th>预约时间</th>
              <th>当前状态</th>
              <th>提交时间</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="item in filteredBookings" :key="item.id">
              <td>#{{ item.id }}</td>
              <td><span class="uid">{{ item.userId }}</span></td>
              <td><span class="remark-pill">{{ item.remark || '普通场地' }}</span></td>
              <td class="time-cell">
                <div class="date-text">{{ item.bookingDate }}</div>
                <div class="time-text">{{ formatTime(item.startTime) }}-{{ formatTime(item.endTime) }}</div>
              </td>
              <td>
                <span class="status-indicator" :class="'status-' + item.status">
                  {{ formatStatus(item.status) }}
                </span>
              </td>
              <td class="date-cell">{{ formatDate(item.createTime) }}</td>
              <td>
                <!-- 场景: 退款审核中 (4) -->
                <div v-if="item.status === 4" class="btn-group">
                  <button class="btn-refund" @click="openAuditModal(item, 1, '同意退款')">同意退款</button>
                  <button class="btn-keep" @click="openAuditModal(item, 2, '拒绝退款')">拒绝</button>
                </div>
                <!-- 场景: 其他状态 -->
                <span v-else class="text-muted">无需操作</span>
              </td>
            </tr>
          </tbody>
        </table>
        
        <!-- 空状态展示 -->
        <div v-if="filteredBookings.length === 0" class="empty-placeholder">
          <div class="empty-emoji">🍃</div>
          <p>太棒了，所有申请都处理完了！</p>
        </div>
      </div>
    </div>

    <!-- ================= 审核弹窗 ================= -->
    <Transition name="pop">
      <div v-if="auditModal.visible" class="modal-overlay">
        <div class="audit-card" :class="auditModal.type === 1 ? 'theme-green' : 'theme-red'">
          <div class="modal-header-icon">
            {{ auditModal.type === 1 ? '🛡️' : '⚠️' }}
          </div>
          
          <h2 class="modal-title">{{ auditModal.title }}</h2>
          
          <div class="modal-content">
            <div class="info-item">
              <span class="label">申请学号:</span>
              <span class="val">{{ auditModal.data?.userId }}</span>
            </div>
            <div class="info-item">
              <span class="label">当前状态:</span>
              <span class="val">{{ formatStatus(auditModal.data?.status) }}</span>
            </div>
            <div class="info-item">
              <span class="label">涉及场地:</span>
              <span class="val highlight">{{ auditModal.data?.remark }}</span>
            </div>
          </div>
          
          <p class="modal-hint" v-if="auditModal.data?.status === 4 && auditModal.type === 1">
            <span class="hint-icon">ℹ️</span> 确认后该预约将变为“已取消”，场地将释放给其他同学使用。
          </p>
          <p class="modal-hint" v-if="auditModal.data?.status === 4 && auditModal.type === 2">
            <span class="hint-icon">ℹ️</span> 确认后该预约将恢复为“预约成功”，用户无法再次发起取消。
          </p>

          <div class="modal-actions">
            <button class="btn-cancel" @click="closeModal">取消</button>
            <button 
              class="btn-confirm" 
              :disabled="auditModal.submitting"
              @click="submitAudit"
            >
              {{ auditModal.submitting ? '提交中...' : '确认操作' }}
            </button>
          </div>
        </div>
      </div>
    </Transition>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, reactive } from 'vue';
import axios from 'axios';

const allBookings = ref([]);
const loading = ref(false);
const currentTab = ref('待处理');

const auditModal = reactive({
  visible: false,
  type: 1, // 1=正面操作, 2=负面操作
  data: null,
  title: '',
  submitting: false
});

// 状态字典: 0=待审, 1=成功, 2=驳回, 3=取消, 4=退款中
const formatStatus = (s) => ['待审核', '已预约', '已驳回', '已取消', '退款审核中'][s] || '未知';
const formatDate = (d) => d ? d.replace('T', ' ').substring(5, 16) : '-';
const formatTime = (t) => t ? t.substring(0, 5) : '';

// 获取全馆数据
const fetchAllData = async () => {
  loading.value = true;
  try {
    const res = await axios.get('http://localhost:8080/api/booking/all');
    if (res.data.code === '200') {
      allBookings.value = res.data.data;
    }
  } catch (e) {
    console.error(e);
  } finally {
    loading.value = false;
  }
};

// 列表过滤
const filteredBookings = computed(() => {
  if (currentTab.value === '全部') return allBookings.value;
  // 待处理 = 仅退款审核中(4) (不再包含状态0，因为预约直接成功了)
  if (currentTab.value === '待处理') return allBookings.value.filter(b => b.status === 4);
  if (currentTab.value === '已成功') return allBookings.value.filter(b => b.status === 1);
  return [];
});

// 统计
// 只统计退款申请
const pendingRefundCount = computed(() => allBookings.value.filter(b => b.status === 4).length);
const successCount = computed(() => allBookings.value.filter(b => b.status === 1).length);

const openAuditModal = (item, type, title) => {
  auditModal.data = item;
  auditModal.type = type;
  auditModal.title = title;
  auditModal.visible = true;
};

const closeModal = () => {
  auditModal.visible = false;
  auditModal.data = null;
};

const submitAudit = async () => {
  if (!auditModal.data) return;
  
  auditModal.submitting = true;
  try {
    const res = await axios.post('http://localhost:8080/api/booking/audit', {
      id: auditModal.data.id,
      status: auditModal.type
    });
    
    if (res.data.code === '200') {
      closeModal();
      fetchAllData(); // 成功后刷新
    } else {
      alert(res.data.msg);
    }
  } catch (e) {
    alert('操作失败，请检查后端');
  } finally {
    auditModal.submitting = false;
  }
};

onMounted(() => {
  fetchAllData();
});
</script>

<style scoped>
.admin-dashboard { padding: 10px; font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, Helvetica, Arial, sans-serif; }

/* 统计卡片布局 */
.dashboard-stats { display: grid; grid-template-columns: repeat(3, 1fr); gap: 20px; margin-bottom: 25px; }
.stat-card {
  background: white; border-radius: 12px; padding: 20px;
  display: flex; align-items: center; box-shadow: 0 4px 15px rgba(0,0,0,0.05);
}
.stat-icon {
  width: 50px; height: 50px; border-radius: 10px;
  display: flex; align-items: center; justify-content: center;
  font-size: 24px; margin-right: 15px;
}
.stat-icon.pending { background: #fff7e6; }
.stat-icon.success { background: #f6ffed; }
.stat-icon.total { background: #e6f7ff; }

.stat-value { font-size: 24px; font-weight: bold; color: #2c3e50; }
.stat-label { font-size: 13px; color: #95a5a6; }

/* 表格容器样式 */
.management-container {
  background: white; border-radius: 15px; padding: 25px;
  box-shadow: 0 4px 15px rgba(0,0,0,0.05); min-height: 500px;
}
.container-header {
  display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px;
}
.container-header h2 { font-size: 18px; color: #333; margin: 0; }

.tab-filters { background: #f5f7fa; padding: 4px; border-radius: 8px; }
.tab-filters button {
  border: none; background: transparent; padding: 6px 15px;
  border-radius: 6px; cursor: pointer; color: #7f8c8d; font-size: 13px;
}
.tab-filters button.active { background: white; color: #42b983; box-shadow: 0 2px 5px rgba(0,0,0,0.05); font-weight: bold; }

/* 表格细项 */
.admin-table { width: 100%; border-collapse: collapse; }
.admin-table th { text-align: left; padding: 12px; background: #fafafa; color: #999; font-weight: 500; font-size: 13px; border-bottom: 1px solid #f0f0f0; }
.admin-table td { padding: 15px 12px; border-bottom: 1px solid #f5f5f5; font-size: 14px; color: #333; }

.remark-pill { background: #e6fffa; color: #38b2ac; padding: 4px 10px; border-radius: 4px; font-size: 12px; font-weight: 500; }
.uid { color: #666; font-size: 13px; font-family: monospace; }
.time-cell .date-text { font-weight: 500; }
.time-cell .small { color: #bdc3c7; font-size: 12px; }

.status-indicator::before { content: '●'; margin-right: 5px; font-size: 10px; }
.status-0 { color: #fa8c16; } /* 待审核 */
.status-1 { color: #52c41a; } /* 成功 */
.status-2 { color: #f5222d; } /* 驳回 */
.status-3 { color: #bdc3c7; } /* 取消 */
.status-4 { color: #722ed1; } /* 退款审核中 - 紫色 */

.btn-group { display: flex; gap: 8px; }
.btn-group button { border: none; padding: 5px 12px; border-radius: 4px; cursor: pointer; font-size: 12px; transition: transform 0.1s; }
.btn-group button:active { transform: scale(0.95); }
.btn-approve { background: #e6f7ed; color: #2ecc71; border: 1px solid #b7eb8f; }
.btn-reject { background: #fff1f0; color: #f5222d; border: 1px solid #ffa39e; }
.btn-refund { background: #f9f0ff; color: #722ed1; border: 1px solid #d3adf7; }
.btn-keep { background: #f5f5f5; color: #666; border: 1px solid #e0e0e0; }

.empty-placeholder { text-align: center; padding: 60px; color: #bdc3c7; }
.empty-emoji { font-size: 40px; margin-bottom: 10px; }

/* 弹窗样式 */
.modal-overlay { position: fixed; top: 0; left: 0; right: 0; bottom: 0; background: rgba(0, 0, 0, 0.5); backdrop-filter: blur(3px); display: flex; align-items: center; justify-content: center; z-index: 2000; }
.audit-card { background: white; width: 340px; border-radius: 16px; padding: 30px; box-shadow: 0 15px 40px rgba(0,0,0,0.15); text-align: center; position: relative; overflow: hidden; }
.audit-card::before { content: ''; position: absolute; top: 0; left: 0; right: 0; height: 6px; }
.theme-green::before { background: #2ecc71; }
.theme-red::before { background: #ff4d4f; }
.modal-header-icon { font-size: 40px; margin-bottom: 15px; }
.modal-title { font-size: 18px; font-weight: bold; margin-bottom: 20px; color: #333; }
.modal-content { background: #f9f9f9; border-radius: 8px; padding: 15px; margin-bottom: 15px; text-align: left; }
.info-item { display: flex; justify-content: space-between; margin-bottom: 8px; font-size: 14px; }
.info-item .label { color: #999; }
.info-item .val { color: #555; font-weight: 500; }
.info-item .highlight { color: #333; font-weight: bold; }
.modal-hint { font-size: 12px; color: #fa8c16; margin-bottom: 20px; text-align: left; background: #fff7e6; padding: 8px; border-radius: 4px; line-height: 1.5; }
.modal-actions { display: flex; gap: 10px; }
.modal-actions button { flex: 1; padding: 12px; border-radius: 8px; font-size: 14px; font-weight: bold; cursor: pointer; border: none; }
.btn-cancel { background: #f0f0f0; color: #666; }
.theme-green .btn-confirm { background: #2ecc71; color: white; }
.theme-red .btn-confirm { background: #ff4d4f; color: white; }
.pop-enter-active, .pop-leave-active { transition: all 0.3s cubic-bezier(0.175, 0.885, 0.32, 1.275); }
.pop-enter-from, .pop-leave-to { opacity: 0; transform: scale(0.8); }
</style>
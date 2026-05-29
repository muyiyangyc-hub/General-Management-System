<template>
  <div class="student-manage-container">
    <div class="header-section">
      <div>
        <h2 class="page-title">学员管理中心</h2>
        <p class="sub-title">查看所有报名学员，处理退课申请</p>
      </div>
      
      <!-- 简单的筛选 -->
      <div class="filter-box">
        <select v-model="filterStatus" class="status-select">
          <option value="all">全部状态</option>
          <option value="1">已报名</option>
          <option value="2">退课审核中</option>
        </select>
        <div class="search-input">
          <input v-model="searchText" type="text" placeholder="搜索学员姓名..." />
          <span class="icon">🔍</span>
        </div>
      </div>
    </div>

    <!-- 数据表格 -->
    <div class="table-card">
      <div v-if="loading" class="loading-state">加载数据中...</div>
      <div v-else-if="filteredList.length === 0" class="empty-state">
        暂无符合条件的学员
      </div>
      
      <table v-else class="data-table">
        <thead>
          <tr>
            <th>学员信息</th>
            <th>报名课程</th>
            <th>报名时间</th>
            <th>状态</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="item in filteredList" :key="item.orderId">
            <td>
              <div class="user-cell">
                <div class="avatar">{{ item.studentName ? item.studentName[0] : 'S' }}</div>
                <div>
                  <div class="name">{{ item.studentName }}</div>
                  <div class="phone">{{ item.studentPhone }}</div>
                </div>
              </div>
            </td>
            <td>
              <span class="course-tag">{{ item.courseName || '未知课程' }}</span>
            </td>
            <td class="text-gray">{{ formatDate(item.orderTime) }}</td>
            <td>
              <span 
                class="status-pill" 
                :class="{ 
                  'success': item.status === 1,
                  'warning': item.status === 2
                }"
              >
                {{ item.status === 1 ? '正常上课' : (item.status === 2 ? '申请退课' : '已退课') }}
              </span>
              <div v-if="item.status === 2" class="reason-tip">
                理由: {{ item.cancelReason }}
              </div>
            </td>
            <td>
              <div v-if="item.status === 2" class="action-group">
                <!-- 修改：点击触发打开确认弹窗 -->
                <button class="btn-mini reject" @click="openConfirm(item, false)">驳回</button>
                <button class="btn-mini approve" @click="openConfirm(item, true)">同意</button>
              </div>
              <span v-else class="text-gray">无操作</span>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <!-- ✨ 美化版：操作确认弹窗 ✨ -->
    <Transition name="fade">
      <div v-if="showConfirmModal" class="modal-overlay" @click.self="closeConfirm">
        <div class="confirm-card">
          <div class="icon-wrapper" :class="confirmConfig.isApprove ? 'approve' : 'reject'">
            {{ confirmConfig.isApprove ? '✅' : '⚠️' }}
          </div>
          
          <h3 class="confirm-title">
            {{ confirmConfig.isApprove ? '同意退款申请？' : '驳回退款申请？' }}
          </h3>
          
          <div class="confirm-content">
            您正在处理学员 <span class="highlight">{{ confirmConfig.studentName }}</span> 的退课申请。
            <p v-if="confirmConfig.isApprove" class="sub-text">
              同意后，报名费用将自动退回至学员账户，且该名额将被释放。
            </p>
            <p v-else class="sub-text">
              驳回后，该学员将保持报名状态。
            </p>
          </div>

          <div class="confirm-actions">
            <button class="btn-cancel" @click="closeConfirm">取消</button>
            <button 
              class="btn-confirm" 
              :class="confirmConfig.isApprove ? 'btn-green' : 'btn-red'"
              @click="executeAudit"
            >
              确认{{ confirmConfig.isApprove ? '同意' : '驳回' }}
            </button>
          </div>
        </div>
      </div>
    </Transition>

    <!-- 全局消息提示 (Toast) -->
    <Transition name="toast-slide">
      <div v-if="toast.show" class="toast-message" :class="toast.type">
        <div class="toast-content">
          <span class="toast-icon">{{ toast.type === 'success' ? '✅' : '⚠️' }}</span>
          <span class="toast-text">{{ toast.message }}</span>
        </div>
      </div>
    </Transition>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, reactive } from 'vue';
import request from '@/utils/request';

const user = JSON.parse(localStorage.getItem('user') || '{}');
const allStudents = ref([]);
const loading = ref(false);
const filterStatus = ref('all');
const searchText = ref('');

// --- 确认弹窗状态 ---
const showConfirmModal = ref(false);
const confirmConfig = reactive({
  orderId: null,
  isApprove: true,
  studentName: ''
});

// --- Toast 消息状态 ---
const toast = reactive({
  show: false,
  message: '',
  type: 'success'
});

const showToast = (message, type = 'success') => {
  toast.message = message;
  toast.type = type;
  toast.show = true;
  setTimeout(() => {
    toast.show = false;
  }, 3000);
};

const fetchAllData = async () => {
  loading.value = true;
  try {
    const courseRes = await request.get('/api/course/list', { params: { coachId: user.id } });
    if (courseRes.code !== '200') return;
    
    const courses = courseRes.data;
    const promises = courses.map(c => 
      request.get('/api/course/students', { params: { courseId: c.id } })
        .then(res => {
          if(res.code === '200') {
            return res.data.map(s => ({ ...s, courseName: c.title || c.courseName }));
          }
          return [];
        })
    );

    const results = await Promise.all(promises);
    allStudents.value = results.flat();
    
  } catch (e) {
    console.error(e);
    showToast('加载数据失败', 'error');
  } finally {
    loading.value = false;
  }
};

const filteredList = computed(() => {
  return allStudents.value.filter(item => {
    if (filterStatus.value !== 'all' && item.status.toString() !== filterStatus.value) return false;
    if (searchText.value && !item.studentName.includes(searchText.value)) return false;
    return true;
  });
});

// --- 确认弹窗逻辑 ---

const openConfirm = (item, isApprove) => {
  confirmConfig.orderId = item.orderId;
  confirmConfig.isApprove = isApprove;
  confirmConfig.studentName = item.studentName;
  showConfirmModal.value = true;
};

const closeConfirm = () => {
  showConfirmModal.value = false;
};

const executeAudit = async () => {
  try {
    const res = await request.post('/api/course/auditRefund', {
      orderId: confirmConfig.orderId,
      pass: confirmConfig.isApprove
    });
    
    if (res.code === '200') {
      showToast(confirmConfig.isApprove ? '已同意退款' : '已驳回申请', confirmConfig.isApprove ? 'success' : 'warning');
      fetchAllData();
    } else {
      showToast(res.msg, 'error');
    }
  } catch (e) {
    console.error(e);
    showToast('网络请求错误', 'error');
  } finally {
    closeConfirm();
  }
};

const formatDate = (str) => {
  if (!str) return '-';
  return str.replace('T', ' ').slice(0, 10);
};

onMounted(() => {
  fetchAllData();
});
</script>

<style scoped>
.student-manage-container { padding: 20px; max-width: 1200px; margin: 0 auto; }
.header-section { display: flex; justify-content: space-between; align-items: flex-end; margin-bottom: 25px; }
.page-title { margin: 0 0 5px 0; color: #2c3e50; font-size: 24px; }
.sub-title { margin: 0; color: #7f8c8d; font-size: 14px; }

.filter-box { display: flex; gap: 15px; }
.status-select { padding: 8px 15px; border: 1px solid #ddd; border-radius: 8px; outline: none; color: #555; background: white; }
.search-input { position: relative; }
.search-input input { padding: 8px 15px 8px 35px; border: 1px solid #ddd; border-radius: 8px; outline: none; width: 200px; transition: all 0.3s; }
.search-input input:focus { border-color: #3498db; width: 240px; }
.search-input .icon { position: absolute; left: 10px; top: 50%; transform: translateY(-50%); color: #999; }

.table-card { background: white; border-radius: 12px; box-shadow: 0 4px 20px rgba(0,0,0,0.03); overflow: hidden; }
.data-table { width: 100%; border-collapse: collapse; }
.data-table th { background: #f8f9fa; padding: 15px 20px; text-align: left; color: #7f8c8d; font-weight: 600; font-size: 13px; border-bottom: 1px solid #eee; }
.data-table td { padding: 15px 20px; border-bottom: 1px solid #f9f9f9; vertical-align: middle; }
.data-table tr:hover { background-color: #fcfcfc; }

.user-cell { display: flex; align-items: center; gap: 12px; }
.avatar { width: 36px; height: 36px; background: linear-gradient(135deg, #a8edea, #fed6e3); border-radius: 50%; display: flex; align-items: center; justify-content: center; color: #555; font-weight: bold; font-size: 14px; }
.name { font-weight: 600; color: #2c3e50; font-size: 14px; }
.phone { font-size: 12px; color: #95a5a6; }

.course-tag { background: #f0f7ff; color: #3498db; padding: 4px 10px; border-radius: 4px; font-size: 12px; }
.text-gray { color: #95a5a6; font-size: 13px; }

.status-pill { display: inline-block; padding: 4px 12px; border-radius: 20px; font-size: 12px; font-weight: 500; background: #f5f5f5; color: #999; }
.status-pill.success { background: #e6fffa; color: #27ae60; }
.status-pill.warning { background: #fffbe6; color: #f39c12; }

.reason-tip { font-size: 12px; color: #e74c3c; margin-top: 4px; max-width: 150px; }

.action-group { display: flex; gap: 8px; }
.btn-mini { padding: 4px 12px; border-radius: 4px; font-size: 12px; cursor: pointer; border: 1px solid transparent; transition: all 0.2s; }
.btn-mini.reject { background: white; border-color: #e74c3c; color: #e74c3c; }
.btn-mini.reject:hover { background: #fff1f0; }
.btn-mini.approve { background: #2ecc71; color: white; border-color: #2ecc71; }
.btn-mini.approve:hover { background: #27ae60; }

.loading-state, .empty-state { padding: 60px; text-align: center; color: #999; }

/* --- 确认弹窗样式 --- */
.modal-overlay { position: fixed; top: 0; left: 0; width: 100%; height: 100%; background: rgba(0,0,0,0.5); z-index: 1000; display: flex; justify-content: center; align-items: center; backdrop-filter: blur(4px); }
.confirm-card { background: white; width: 320px; padding: 30px; border-radius: 16px; text-align: center; box-shadow: 0 20px 60px rgba(0, 0, 0, 0.15); animation: pop-up 0.3s ease; }

.icon-wrapper { width: 60px; height: 60px; border-radius: 50%; display: flex; align-items: center; justify-content: center; font-size: 30px; margin: 0 auto 15px; }
.icon-wrapper.approve { background: #e6fffa; color: #2ecc71; }
.icon-wrapper.reject { background: #fff5f5; color: #e74c3c; }

.confirm-title { margin: 0 0 10px; color: #2c3e50; font-size: 18px; font-weight: 700; }
.confirm-content { color: #555; font-size: 14px; line-height: 1.6; margin-bottom: 25px; }
.highlight { font-weight: bold; color: #3498db; margin: 0 4px; }
.sub-text { font-size: 12px; color: #95a5a6; margin-top: 5px; }

.confirm-actions { display: flex; justify-content: center; gap: 15px; }
.btn-cancel { flex: 1; padding: 10px; border: 1px solid #eee; background: white; border-radius: 8px; cursor: pointer; color: #666; transition: all 0.2s; }
.btn-cancel:hover { background: #f9f9f9; }
.btn-confirm { flex: 1; padding: 10px; border: none; border-radius: 8px; cursor: pointer; color: white; font-weight: bold; box-shadow: 0 4px 10px rgba(0,0,0,0.1); transition: all 0.2s; }
.btn-confirm:hover { transform: translateY(-1px); }
.btn-green { background: #2ecc71; }
.btn-green:hover { background: #27ae60; }
.btn-red { background: #e74c3c; }
.btn-red:hover { background: #c0392b; }

/* --- Toast 样式 --- */
.toast-message { position: fixed; top: 30px; left: 50%; transform: translateX(-50%); background: white; padding: 12px 24px; border-radius: 50px; box-shadow: 0 10px 30px rgba(0,0,0,0.15); z-index: 2000; display: flex; align-items: center; min-width: 300px; max-width: 90%; border: 1px solid rgba(0,0,0,0.05); }
.toast-message.success { border-left: 5px solid #2ecc71; }
.toast-message.error { border-left: 5px solid #e74c3c; }
.toast-message.warning { border-left: 5px solid #f39c12; }
.toast-content { display: flex; align-items: center; width: 100%; }
.toast-icon { font-size: 20px; margin-right: 12px; }
.toast-text { font-size: 14px; font-weight: 500; color: #2c3e50; }

@keyframes pop-up { from { opacity: 0; transform: scale(0.9); } to { opacity: 1; transform: scale(1); } }
.fade-enter-active, .fade-leave-active { transition: opacity 0.2s; }
.fade-enter-from, .fade-leave-to { opacity: 0; }
.toast-slide-enter-active, .toast-slide-leave-active { transition: all 0.4s cubic-bezier(0.68, -0.55, 0.265, 1.55); }
.toast-slide-enter-from, .toast-slide-leave-to { opacity: 0; transform: translateX(-50%) translateY(-30px); }
</style>
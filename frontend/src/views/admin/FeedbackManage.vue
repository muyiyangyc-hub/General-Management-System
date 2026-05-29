<template>
  <div class="feedback-manage">
    <div class="header">
      <h2>反馈与投诉管理</h2>
      <button class="btn-refresh" @click="fetchData">🔄 刷新列表</button>
    </div>

    <div class="table-card">
      <table class="data-table">
        <thead>
          <tr>
            <th>提交时间</th>
            <th>类型</th>
            <th width="200">标题</th>
            <th>详细内容</th>
            <th>联系方式</th>
            <th>状态</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="item in list" :key="item.id">
            <!-- 使用增强版的日期格式化 -->
            <td>{{ formatDate(item.createTime) }}</td>
            <td>
              <span class="type-tag" :class="item.type">{{ getTypeText(item.type) }}</span>
            </td>
            <td class="bold-text">{{ item.title }}</td>
            <td class="content-cell" :title="item.content">{{ item.content }}</td>
            <td>{{ item.contact || '-' }}</td>
            <td>
              <span class="status-badge" :class="item.status === 1 ? 'done' : 'pending'">
                {{ item.status === 1 ? '已处理' : '待处理' }}
              </span>
            </td>
            <td>
              <button 
                v-if="item.status === 0" 
                class="btn-handle"
                @click="openHandleConfirm(item)"
              >
                标记处理
              </button>
              <span v-else class="text-gray">已归档</span>
            </td>
          </tr>
        </tbody>
      </table>
      
      <div v-if="list.length === 0" class="empty-state">
        暂无反馈记录
      </div>
    </div>

    <!-- ✨ 美化版：处理确认弹窗 ✨ -->
    <Transition name="fade">
      <div v-if="showConfirmModal" class="modal-overlay" @click.self="closeConfirm">
        <div class="confirm-card">
          <div class="icon-wrapper">
            ✅
          </div>
          
          <h3 class="confirm-title">确认标记为已处理？</h3>
          
          <div class="confirm-content">
            您即将把该条反馈标记为<span class="highlight">“已处理”</span>状态。
            <p class="sub-text">
              请确保您已经联系了用户或解决了相关问题。<br>此操作通常不可撤销。
            </p>
          </div>

          <div class="confirm-actions">
            <button class="btn-cancel" @click="closeConfirm">取消</button>
            <button class="btn-confirm" @click="executeHandle">确认处理</button>
          </div>
        </div>
      </div>
    </Transition>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import request from '@/utils/request';

const list = ref([]);
const showConfirmModal = ref(false);
const currentId = ref(null);

const fetchData = async () => {
  try {
    const res = await request.get('/api/feedback/list');
    if (res.code === '200') {
      list.value = res.data;
    }
  } catch (error) {
    console.error('获取反馈列表失败:', error);
  }
};

// 打开确认弹窗
const openHandleConfirm = (item) => {
  currentId.value = item.id;
  showConfirmModal.value = true;
};

// 关闭确认弹窗
const closeConfirm = () => {
  showConfirmModal.value = false;
  currentId.value = null;
};

// 执行处理逻辑
const executeHandle = async () => {
  if (!currentId.value) return;
  
  try {
    const res = await request.post(`/api/feedback/handle/${currentId.value}`);
    if (res.code === '200') {
      // alert('操作成功'); // 可选：替换为 Toast
      fetchData();
    } else {
      alert(res.msg);
    }
  } catch (error) {
    console.error(error);
  } finally {
    closeConfirm();
  }
};

// 增强版日期格式化
const formatDate = (val) => {
  if (!val) return '-';
  if (Array.isArray(val)) {
    const [year, month, day, hour, minute] = val;
    return `${year}-${String(month).padStart(2, '0')}-${String(day).padStart(2, '0')} ${String(hour).padStart(2, '0')}:${String(minute).padStart(2, '0')}`;
  }
  return String(val).replace('T', ' ').slice(0, 16);
};

const getTypeText = (type) => {
  const map = {
    bug: '系统故障',
    suggestion: '功能建议',
    complaint: '投诉举报',
    other: '其他'
  };
  return map[type] || type;
};

onMounted(() => {
  fetchData();
});
</script>

<style scoped>
.feedback-manage { padding: 20px; }
.header { margin-bottom: 20px; display: flex; justify-content: space-between; align-items: center; }
.header h2 { color: #333; margin: 0; }

.btn-refresh {
  padding: 6px 12px;
  background: #f0f2f5;
  border: 1px solid #d9d9d9;
  border-radius: 4px;
  cursor: pointer;
  font-size: 13px;
  transition: all 0.3s;
}
.btn-refresh:hover { background: #e6f7ff; color: #1890ff; border-color: #1890ff; }

.table-card { background: white; border-radius: 8px; box-shadow: 0 2px 10px rgba(0,0,0,0.05); padding: 20px; overflow-x: auto; }
.data-table { width: 100%; border-collapse: collapse; min-width: 800px; }
.data-table th, .data-table td { padding: 15px; text-align: left; border-bottom: 1px solid #f0f0f0; font-size: 14px; }
.data-table th { background: #f9f9f9; color: #666; font-weight: 600; }

.bold-text { font-weight: 600; color: #2c3e50; }
.content-cell { max-width: 300px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; color: #666; }

.type-tag { padding: 4px 8px; border-radius: 4px; font-size: 12px; }
.type-tag.bug { background: #fff1f0; color: #e74c3c; }
.type-tag.suggestion { background: #e6fffa; color: #2ecc71; }
.type-tag.complaint { background: #fffbe6; color: #f39c12; }
.type-tag.other { background: #f0f7ff; color: #3498db; }

.status-badge { padding: 4px 10px; border-radius: 20px; font-size: 12px; }
.status-badge.pending { background: #fffbe6; color: #f39c12; border: 1px solid #ffe58f; }
.status-badge.done { background: #f0fdf4; color: #27ae60; border: 1px solid #b7eb8f; }

.btn-handle { background: #3498db; color: white; border: none; padding: 6px 12px; border-radius: 4px; cursor: pointer; font-size: 12px; transition: background 0.3s; }
.btn-handle:hover { background: #2980b9; }
.text-gray { color: #999; font-size: 12px; }

.empty-state { text-align: center; padding: 40px; color: #999; }

/* --- 确认弹窗样式 --- */
.modal-overlay { position: fixed; top: 0; left: 0; width: 100%; height: 100%; background: rgba(0,0,0,0.5); z-index: 1000; display: flex; justify-content: center; align-items: center; backdrop-filter: blur(4px); }
.confirm-card { background: white; width: 320px; padding: 30px; border-radius: 16px; text-align: center; box-shadow: 0 20px 60px rgba(0, 0, 0, 0.15); animation: pop-up 0.3s ease; }

.icon-wrapper { width: 60px; height: 60px; border-radius: 50%; display: flex; align-items: center; justify-content: center; font-size: 30px; margin: 0 auto 15px; background: #e6fffa; color: #2ecc71; }

.confirm-title { margin: 0 0 10px; color: #2c3e50; font-size: 18px; font-weight: 700; }
.confirm-content { color: #555; font-size: 14px; line-height: 1.6; margin-bottom: 25px; }
.highlight { font-weight: bold; color: #2ecc71; margin: 0 4px; }
.sub-text { font-size: 12px; color: #95a5a6; margin-top: 8px; }

.confirm-actions { display: flex; justify-content: center; gap: 15px; }
.btn-cancel { flex: 1; padding: 10px; border: 1px solid #eee; background: white; border-radius: 8px; cursor: pointer; color: #666; transition: all 0.2s; }
.btn-cancel:hover { background: #f9f9f9; }
.btn-confirm { flex: 1; padding: 10px; border: none; border-radius: 8px; cursor: pointer; color: white; font-weight: bold; box-shadow: 0 4px 10px rgba(46, 204, 113, 0.2); transition: all 0.2s; background: #2ecc71; }
.btn-confirm:hover { background: #27ae60; transform: translateY(-1px); }

@keyframes pop-up { from { opacity: 0; transform: scale(0.9); } to { opacity: 1; transform: scale(1); } }
.fade-enter-active, .fade-leave-active { transition: opacity 0.2s; }
.fade-enter-from, .fade-leave-to { opacity: 0; }
</style>
<template>
  <div class="work-container">
    <div class="page-header">
      <h2>🔧 维修工单中心</h2>
      <div class="filter-tabs">
        <button 
          v-for="s in [{l:'全部',v:null}, {l:'待处理',v:0}, {l:'处理中',v:1}, {l:'已修复',v:2}]" 
          :key="s.l"
          :class="{ active: currentStatus === s.v }"
          @click="changeFilter(s.v)"
        >
          {{ s.l }}
        </button>
      </div>
    </div>

    <!-- 工单表格 -->
    <div class="table-card">
      <table class="work-table">
        <thead>
          <tr>
            <th width="60">ID</th>
            <th>报修内容</th>
            <th width="100">现场照片</th> 
            <th width="150">提交时间</th>
            <th width="100">当前状态</th>
            <th width="120">操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="item in list" :key="item.id">
            <td>#{{ item.id }}</td>
            <td>
              <div class="title-text">{{ item.title }}</div>
              <div class="desc-text">{{ item.content }}</div>
            </td>
            <td>
              <!-- 图片预览按钮 -->
              <div v-if="item.image" class="thumb-wrapper" @click="openImageModal(item.image)">
                <img :src="item.image" class="table-thumb" alt="故障图">
                <span class="zoom-icon">🔍</span>
              </div>
              <span v-else class="no-img">无图</span>
            </td>
            <td class="time-col">{{ formatDate(item.createTime) }}</td>
            <td>
              <span class="status-badge" :class="'s-' + item.status">
                {{ formatStatus(item.status) }}
              </span>
            </td>
            <td>
              <div class="action-btns">
                <button v-if="item.status === 0" class="btn-start" @click="handleStatus(item, 1)">接单处理</button>
                <button v-if="item.status === 1" class="btn-done" @click="handleStatus(item, 2)">完成修复</button>
                <span v-if="item.status === 2" class="text-gray">已归档</span>
              </div>
            </td>
          </tr>
        </tbody>
      </table>
      <div v-if="list.length === 0" class="empty">暂无相关工单</div>
    </div>

    <!-- 图片预览弹窗 -->
    <Transition name="fade">
      <div v-if="showImageModal" class="modal-overlay" @click.self="showImageModal = false">
        <div class="image-card">
          <img :src="currentImage" class="full-image" alt="预览">
          <button class="close-btn" @click="showImageModal = false">×</button>
        </div>
      </div>
    </Transition>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import axios from 'axios';

const list = ref([]);
const currentStatus = ref(null); // null表示全部

// 图片预览状态
const showImageModal = ref(false);
const currentImage = ref('');

const formatStatus = (s) => ['待处理', '维修中', '已修复'][s];
const formatDate = (d) => d ? d.replace('T', ' ').substring(5, 16) : '-';

const fetchList = async () => {
  try {
    const params = {};
    if (currentStatus.value !== null) params.status = currentStatus.value;
    
    const res = await axios.get('http://localhost:8080/api/repair/list', { params });
    if (res.data.code === '200') {
      list.value = res.data.data;
    }
  } catch (e) {
    console.error(e);
  }
};

const changeFilter = (status) => {
  currentStatus.value = status;
  fetchList();
};

const handleStatus = async (item, status) => {
  try {
    const res = await axios.post('http://localhost:8080/api/repair/status', {
      id: item.id,
      status: status
    });
    if (res.data.code === '200') {
      fetchList();
    } else {
      alert(res.data.msg);
    }
  } catch (e) {
    alert('操作失败');
  }
};

const openImageModal = (url) => {
  currentImage.value = url;
  showImageModal.value = true;
};

onMounted(() => {
  fetchList();
});
</script>

<style scoped>
.work-container { padding: 20px; font-family: sans-serif; }
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.page-header h2 { margin: 0; color: #2c3e50; }

.filter-tabs { background: white; padding: 4px; border-radius: 8px; box-shadow: 0 2px 8px rgba(0,0,0,0.05); }
.filter-tabs button {
  border: none; background: transparent; padding: 8px 16px; cursor: pointer;
  border-radius: 6px; color: #666; font-size: 14px;
}
.filter-tabs button.active { background: #42b983; color: white; font-weight: bold; }

.table-card { background: white; border-radius: 12px; padding: 20px; box-shadow: 0 4px 12px rgba(0,0,0,0.05); }
.work-table { width: 100%; border-collapse: collapse; }
.work-table th { text-align: left; padding: 12px; border-bottom: 1px solid #eee; color: #999; font-size: 13px; }
.work-table td { padding: 15px 12px; border-bottom: 1px solid #f9f9f9; vertical-align: top; }

.title-text { font-weight: bold; color: #333; margin-bottom: 4px; }
.desc-text { font-size: 13px; color: #666; }
.time-col { color: #999; font-size: 13px; }

/* 图片缩略图样式 */
.thumb-wrapper {
  width: 60px; height: 60px; border-radius: 6px; overflow: hidden;
  cursor: pointer; border: 1px solid #eee; position: relative;
}
.table-thumb { width: 100%; height: 100%; object-fit: cover; transition: transform 0.2s; }
.thumb-wrapper:hover .table-thumb { transform: scale(1.1); }
.zoom-icon {
  position: absolute; inset: 0; background: rgba(0,0,0,0.3); color: white;
  display: flex; align-items: center; justify-content: center; opacity: 0; transition: opacity 0.2s;
}
.thumb-wrapper:hover .zoom-icon { opacity: 1; }
.no-img { font-size: 12px; color: #ccc; }

.status-badge { font-size: 12px; padding: 3px 8px; border-radius: 4px; }
.s-0 { background: #fff7e6; color: #fa8c16; }
.s-1 { background: #e6f7ff; color: #1890ff; }
.s-2 { background: #f6ffed; color: #52c41a; }

.action-btns button {
  border: none; padding: 6px 12px; border-radius: 4px; cursor: pointer; font-size: 12px;
}
.btn-start { background: #1890ff; color: white; }
.btn-done { background: #52c41a; color: white; }
.text-gray { color: #ccc; font-size: 12px; }

.empty { text-align: center; padding: 40px; color: #999; }

/* 图片预览弹窗 */
.modal-overlay {
  position: fixed; top: 0; left: 0; width: 100%; height: 100%;
  background: rgba(0, 0, 0, 0.8); display: flex; justify-content: center; align-items: center; z-index: 2000;
}
.image-card { position: relative; max-width: 90%; max-height: 90%; }
.full-image { max-width: 100%; max-height: 80vh; border-radius: 8px; box-shadow: 0 5px 20px rgba(0,0,0,0.5); }
.close-btn {
  position: absolute; top: -40px; right: -40px; background: none; border: none;
  color: white; font-size: 40px; cursor: pointer;
}

.fade-enter-active, .fade-leave-active { transition: opacity 0.3s; }
.fade-enter-from, .fade-leave-to { opacity: 0; }
</style>
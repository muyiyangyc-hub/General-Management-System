<template>
  <div class="repair-container">
    <div class="page-header">
      <h2>🛠️ 器材报修与反馈</h2>
      <p>发现设施损坏？请上传现场照片，帮助我们更快定位问题。</p>
    </div>

    <div class="content-row">
      <!-- 1. 提交报修表单 -->
      <div class="form-card">
        <div class="card-header">
          <h3>提交新报修</h3>
        </div>
        <div class="form-body">
          <div class="form-group">
            <label>问题标题 <span class="required">*</span></label>
            <input 
              v-model="form.title" 
              type="text" 
              placeholder="例如：3号跑步机无法启动"
              :class="{ 'error-input': errors.title }"
              @input="errors.title = false"
            >
            <span v-if="errors.title" class="error-msg">请输入标题</span>
          </div>
          
          <div class="form-group">
            <label>详细描述 <span class="required">*</span></label>
            <textarea 
              v-model="form.content" 
              rows="4" 
              placeholder="请描述故障详情..."
              :class="{ 'error-input': errors.content }"
              @input="errors.content = false"
            ></textarea>
            <span v-if="errors.content" class="error-msg">请输入详细描述</span>
          </div>

          <!-- 图片上传区域 -->
          <div class="form-group">
            <label>现场照片 <span class="optional">(可选)</span></label>
            <div class="upload-area">
              <!-- 已上传显示预览 -->
              <div v-if="form.image" class="preview-box">
                <img :src="form.image" alt="preview" class="preview-img">
                <button class="btn-remove-img" @click="removeImage">×</button>
              </div>
              
              <!-- 上传按钮 -->
              <div v-else class="upload-btn-wrapper" @click="triggerFileInput">
                <input 
                  type="file" 
                  ref="fileInput" 
                  accept="image/*" 
                  class="hidden-input" 
                  @change="handleFileChange"
                >
                <div class="upload-placeholder">
                  <span class="upload-icon">📷</span>
                  <span class="upload-text">{{ uploading ? '上传中...' : '点击上传图片' }}</span>
                </div>
              </div>
            </div>
          </div>

          <button class="btn-submit" @click="submitRepair" :disabled="submitting || uploading">
            {{ submitting ? '提交中...' : '提交报修' }}
          </button>
        </div>
      </div>

      <!-- 2. 历史报修记录 -->
      <div class="history-list">
        <h3>我的报修记录</h3>
        <div v-if="loading" class="loading-state">
           <div class="spinner"></div>
        </div>
        <div v-else-if="myRepairs.length === 0" class="empty-tip">
          <span class="empty-icon">📝</span>
          暂无报修记录
        </div>
        
        <div v-else class="scroll-box">
          <div v-for="item in myRepairs" :key="item.id" class="repair-item">
            <div class="item-header">
              <span class="item-title">{{ item.title }}</span>
              <span class="status-tag" :class="'status-' + item.status">
                {{ formatStatus(item.status) }}
              </span>
            </div>
            
            <!-- 显示缩略图 -->
            <div v-if="item.image" class="item-thumb-box">
              <img :src="item.image" class="item-thumb" alt="故障图">
            </div>

            <p class="item-desc">{{ item.content }}</p>
            <div class="item-footer">
              <span class="time">{{ formatDate(item.createTime) }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 提示弹窗 -->
    <Transition name="fade">
      <div v-if="tipModal.visible" class="modal-overlay" @click.self="closeTip">
        <div class="tip-card">
          <div class="icon-wrapper" :class="tipModal.type">
            <span v-if="tipModal.type === 'success'">🎉</span>
            <span v-else-if="tipModal.type === 'error'">❌</span>
            <span v-else>⚠️</span>
          </div>
          <h3 class="tip-title">{{ tipModal.title }}</h3>
          <p class="tip-msg">{{ tipModal.message }}</p>
          <button class="btn-ok" @click="closeTip">知道了</button>
        </div>
      </div>
    </Transition>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue';
import axios from 'axios';

const user = JSON.parse(localStorage.getItem('user') || '{}');
const submitting = ref(false);
const uploading = ref(false);
const myRepairs = ref([]);
const loading = ref(false);
const fileInput = ref(null);

const form = reactive({
  title: '',
  content: '',
  image: '' // 存储图片URL
});

const errors = reactive({
  title: false,
  content: false
});

const tipModal = reactive({
  visible: false,
  type: 'warning',
  title: '',
  message: ''
});

const formatStatus = (s) => ['待处理', '维修中', '已修复'][s] || '未知';
const formatDate = (d) => d ? d.replace('T', ' ').substring(0, 16) : '-';

const showTip = (type, title, message) => {
  tipModal.type = type;
  tipModal.title = title;
  tipModal.message = message;
  tipModal.visible = true;
};

const closeTip = () => {
  tipModal.visible = false;
};

// 触发文件选择
const triggerFileInput = () => {
  fileInput.value.click();
};

// 处理文件上传
const handleFileChange = async (e) => {
  const file = e.target.files[0];
  if (!file) return;

  // 简单限制大小 (2MB)
  if (file.size > 2 * 1024 * 1024) {
    showTip('error', '文件过大', '请上传小于 2MB 的图片');
    return;
  }

  const formData = new FormData();
  formData.append('file', file);

  uploading.value = true;
  try {
    // 调用后端文件上传接口
    const res = await axios.post('http://localhost:8080/api/file/upload', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    });
    if (res.data.code === '200') {
      form.image = res.data.data; // 后端返回的图片URL
    } else {
      showTip('error', '上传失败', res.data.msg);
    }
  } catch (err) {
    console.error(err);
    showTip('error', '网络错误', '图片上传失败，请检查后端 FileController 是否正常');
  } finally {
    uploading.value = false;
    e.target.value = ''; // 清空 input
  }
};

const removeImage = () => {
  form.image = '';
};

const validateForm = () => {
  let isValid = true;
  if (!form.title.trim()) { errors.title = true; isValid = false; }
  if (!form.content.trim()) { errors.content = true; isValid = false; }
  return isValid;
};

const submitRepair = async () => {
  if (!validateForm()) return;
  
  if (!user.id) {
    showTip('error', '未登录', '请先登录后再提交报修');
    return;
  }

  submitting.value = true;
  try {
    const res = await axios.post('http://localhost:8080/api/repair/add', {
      userId: user.id, // 对应后端 Repair.userId -> 数据库 user_id
      title: form.title,
      content: form.content,
      image: form.image // 提交图片URL
    });
    
    if (res.data.code === '200') {
      showTip('success', '提交成功', '您的报修申请已提交，维修人员将尽快处理。');
      form.title = '';
      form.content = '';
      form.image = '';
      fetchMyRepairs();
    } else {
      showTip('error', '提交失败', res.data.msg);
    }
  } catch (e) {
    console.error(e);
    showTip('error', '系统错误', '无法连接到服务器');
  } finally {
    submitting.value = false;
  }
};

const fetchMyRepairs = async () => {
  if (!user.id) return;
  loading.value = true;
  try {
    const res = await axios.get(`http://localhost:8080/api/repair/my?userId=${user.id}`);
    if (res.data.code === '200') {
      myRepairs.value = res.data.data;
    }
  } catch (e) {
    console.error(e);
  } finally {
    loading.value = false;
  }
};

onMounted(() => {
  fetchMyRepairs();
});
</script>

<style scoped>
.repair-container {
  padding: 20px;
  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, Helvetica, Arial, sans-serif;
  max-width: 1000px;
  margin: 0 auto;
}

.page-header { margin-bottom: 30px; }
.page-header h2 { color: #2c3e50; margin-bottom: 5px; }
.page-header p { color: #7f8c8d; font-size: 14px; }

.content-row { display: flex; gap: 30px; }

/* 左侧表单卡片 */
.form-card {
  flex: 1;
  background: white; border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0,0,0,0.05);
  height: fit-content;
  overflow: hidden;
}

.card-header { padding: 20px 25px; border-bottom: 1px solid #f5f5f5; background: #fafafa; }
.card-header h3 { margin: 0; color: #333; font-size: 18px; border-left: 4px solid #42b983; padding-left: 10px; }

.form-body { padding: 25px; }

.form-group { margin-bottom: 20px; }
.form-group label { display: block; margin-bottom: 8px; color: #555; font-weight: 500; font-size: 14px; }
.required { color: #ff4d4f; margin-left: 4px; }
.optional { color: #999; font-weight: normal; margin-left: 4px; font-size: 12px; }

.form-group input[type="text"], .form-group textarea {
  width: 100%; padding: 12px; border: 1px solid #e0e0e0; border-radius: 8px;
  font-size: 14px; transition: all 0.3s; background: #f9f9f9;
}
.form-group input:focus, .form-group textarea:focus {
  background: white; border-color: #42b983; outline: none;
  box-shadow: 0 0 0 3px rgba(66, 185, 131, 0.1);
}

.error-input { border-color: #ff4d4f !important; background: #fff1f0 !important; }
.error-msg { font-size: 12px; color: #ff4d4f; margin-top: 5px; display: block; }

/* 上传样式 */
.upload-area { margin-top: 5px; }
.hidden-input { display: none; }
.upload-placeholder {
  border: 2px dashed #ddd; border-radius: 8px; padding: 20px;
  text-align: center; cursor: pointer; transition: all 0.3s; background: #fdfdfd;
}
.upload-placeholder:hover { border-color: #42b983; background: #f0fdf4; }
.upload-icon { font-size: 24px; display: block; margin-bottom: 5px; }
.upload-text { font-size: 13px; color: #888; }

.preview-box { position: relative; width: 100%; height: 180px; border-radius: 8px; overflow: hidden; border: 1px solid #eee; }
.preview-img { width: 100%; height: 100%; object-fit: cover; }
.btn-remove-img {
  position: absolute; top: 10px; right: 10px; background: rgba(0,0,0,0.6);
  color: white; border: none; width: 24px; height: 24px; border-radius: 50%;
  cursor: pointer; font-weight: bold;
}

.btn-submit {
  width: 100%; padding: 14px; background: #42b983; color: white; border: none;
  border-radius: 8px; font-weight: bold; font-size: 16px; cursor: pointer;
  transition: all 0.2s; box-shadow: 0 4px 10px rgba(66, 185, 131, 0.3);
}
.btn-submit:hover { background: #3aa876; }
.btn-submit:disabled { background: #ccc; cursor: not-allowed; box-shadow: none; }

/* 历史列表 */
.history-list {
  flex: 1.2; background: white; border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0,0,0,0.05); padding: 25px;
  display: flex; flex-direction: column; height: 650px;
}
.history-list h3 { margin: 0 0 20px 0; color: #333; font-size: 18px; }
.scroll-box { overflow-y: auto; flex: 1; padding-right: 5px; }

.repair-item {
  border: 1px solid #f0f0f0; border-radius: 12px; padding: 15px; margin-bottom: 15px;
  background: #fff; transition: transform 0.2s;
}
.repair-item:hover { transform: translateY(-2px); box-shadow: 0 2px 8px rgba(0,0,0,0.05); }

.item-header { display: flex; justify-content: space-between; margin-bottom: 8px; align-items: center; }
.item-title { font-weight: bold; color: #2c3e50; font-size: 15px; }
.status-tag { font-size: 12px; padding: 3px 10px; border-radius: 20px; font-weight: 500; }
.status-0 { background: #fff7e6; color: #fa8c16; }
.status-1 { background: #e6f7ff; color: #1890ff; }
.status-2 { background: #f6ffed; color: #52c41a; }

.item-thumb-box { margin: 10px 0; }
.item-thumb { width: 80px; height: 80px; object-fit: cover; border-radius: 6px; border: 1px solid #eee; }

.item-desc { color: #666; font-size: 14px; line-height: 1.6; margin-bottom: 12px; }
.item-footer { text-align: right; }
.time { font-size: 12px; color: #999; }
.empty-tip { display: flex; flex-direction: column; align-items: center; justify-content: center; height: 100%; color: #999; }
.empty-icon { font-size: 40px; margin-bottom: 10px; }
.loading-state { display: flex; justify-content: center; padding: 50px; }
.spinner { width: 30px; height: 30px; border: 3px solid #f3f3f3; border-top: 3px solid #42b983; border-radius: 50%; animation: spin 1s linear infinite; }

/* 提示弹窗 */
.modal-overlay { position: fixed; top: 0; left: 0; width: 100%; height: 100%; background: rgba(0,0,0,0.5); backdrop-filter: blur(3px); display: flex; justify-content: center; align-items: center; z-index: 2000; }
.tip-card { background: white; width: 320px; border-radius: 16px; padding: 30px 25px; text-align: center; box-shadow: 0 15px 40px rgba(0,0,0,0.2); animation: pop-in 0.3s ease; }
.icon-wrapper { font-size: 40px; margin-bottom: 15px; }
.tip-title { font-size: 18px; font-weight: bold; color: #333; margin-bottom: 10px; }
.tip-msg { font-size: 14px; color: #666; line-height: 1.6; margin-bottom: 25px; }
.btn-ok { width: 100%; padding: 12px; border: none; border-radius: 8px; background: #42b983; color: white; font-size: 14px; font-weight: bold; cursor: pointer; transition: background 0.2s; }
.btn-ok:hover { background: #3aa876; }

@keyframes spin { 0% { transform: rotate(0deg); } 100% { transform: rotate(360deg); } }
@keyframes pop-in { from { opacity: 0; transform: scale(0.9); } to { opacity: 1; transform: scale(1); } }
.fade-enter-active, .fade-leave-active { transition: opacity 0.3s; }
.fade-enter-from, .fade-leave-to { opacity: 0; }
@media (max-width: 768px) { .content-row { flex-direction: column; } }
</style>
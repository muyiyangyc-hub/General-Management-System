<template>
  <div class="coach-courses-container">
    <!-- 顶部操作栏 -->
    <div class="header-section">
      <div>
        <h2 class="page-title">我的课程管理</h2>
        <p class="sub-title">管理您发布的课程，查看排课情况</p>
      </div>
      <button class="btn-primary add-btn" @click="openModal">
        <span class="icon">+</span> 发布新课程
      </button>
    </div>

    <!-- 课程列表 (卡片式) -->
    <div v-if="loading" class="loading-state">加载中...</div>
    <div v-else-if="courses.length === 0" class="empty-state">
      <div class="empty-icon">📚</div>
      <p>您还没有发布任何课程</p>
      <button class="btn-text" @click="openModal">去发布一门?</button>
    </div>
    
    <div v-else class="course-grid">
      <div v-for="course in courses" :key="course.id" class="course-card">
        <div class="card-image-wrapper">
          <img :src="course.image || 'https://via.placeholder.com/300x200?text=No+Image'" alt="课程封面" class="card-image"/>
          <div class="card-badge">¥{{ course.price }}</div>
        </div>
        <div class="card-content">
          <h3 class="course-name">{{ course.title }}</h3>
          <p class="course-desc">{{ course.description }}</p>
          <div class="course-meta">
            <span><i class="icon-users"></i> 容量: {{ course.capacity }}人 (已报: {{ course.enrolled }})</span>
            <span><i class="icon-clock"></i> {{ formatDate(course.startTime) }} ({{ course.duration || 60 }}分钟)</span>
          </div>
          
          <!-- 操作按钮组 (已移除学员按钮) -->
          <div class="card-actions">
            <button class="btn-outline-primary" @click="handleEdit(course)">编辑</button>
            <button class="btn-outline-danger" @click="confirmDeleteAction(course.id)">下架</button>
          </div>
        </div>
      </div>
    </div>

    <!-- 1. 发布/编辑课程弹窗 -->
    <Transition name="modal-fade">
      <div v-if="showModal" class="modal-overlay" @click.self="closeModal">
        <div class="modal-container">
          <div class="modal-header">
            <h3>{{ isEdit ? '编辑课程' : '发布新课程' }}</h3>
            <button class="close-btn" @click="closeModal">×</button>
          </div>
          
          <div class="modal-body">
            <form @submit.prevent="handleSubmit">
              <div class="form-group">
                <label>课程名称</label>
                <div class="input-wrapper">
                  <span class="input-icon">🏷️</span>
                  <input v-model="form.title" type="text" placeholder="例如：高强度燃脂搏击操" required />
                </div>
              </div>

              <div class="form-row">
                <div class="form-group half">
                  <label>课程价格 (元)</label>
                  <div class="input-wrapper">
                    <span class="input-icon">💰</span>
                    <input v-model="form.price" type="number" min="0" step="0.01" placeholder="0.00" required />
                  </div>
                </div>
                <div class="form-group half">
                  <label>最大人数</label>
                  <div class="input-wrapper">
                    <span class="input-icon">👥</span>
                    <input v-model="form.capacity" type="number" min="1" placeholder="例如：20" required />
                  </div>
                </div>
              </div>

              <div class="form-row">
                <div class="form-group half">
                  <label>开课时间</label>
                  <div class="input-wrapper">
                    <span class="input-icon">📅</span>
                    <input v-model="form.startTime" type="datetime-local" :min="minTime" required />
                  </div>
                  <p class="input-hint" v-if="!isEdit">只能选择当前时间之后</p>
                </div>
                <div class="form-group half">
                  <label>时长 (分钟)</label>
                  <div class="input-wrapper">
                    <span class="input-icon">⏱️</span>
                    <input v-model="form.duration" type="number" min="10" step="10" placeholder="60" required />
                  </div>
                </div>
              </div>

              <div class="form-group">
                <label>封面图片</label>
                <input type="file" ref="fileInputRef" @change="handleFileUpload" accept="image/*" style="display: none" />
                <div class="upload-box" :class="{ 'has-image': form.image }" @click="triggerFileInput">
                  <template v-if="form.image">
                    <img :src="form.image" alt="Preview" class="upload-preview-img" />
                    <div class="upload-overlay"><span class="icon">📷</span><span>点击更换图片</span></div>
                  </template>
                  <template v-else>
                    <div class="upload-placeholder">
                      <span class="upload-icon">☁️</span>
                      <span class="upload-text">点击上传封面图片</span>
                    </div>
                  </template>
                  <div v-if="uploading" class="upload-loading"><span>上传中...</span></div>
                </div>
              </div>

              <div class="form-group">
                <label>课程描述</label>
                <textarea v-model="form.description" rows="3" placeholder="简要介绍课程内容..."></textarea>
              </div>

              <div class="modal-footer">
                <button type="button" class="btn-ghost" @click="closeModal">取消</button>
                <button type="submit" class="btn-primary submit-btn" :disabled="uploading">
                  {{ isEdit ? '保存修改' : '立即发布' }}
                </button>
              </div>
            </form>
          </div>
        </div>
      </div>
    </Transition>

    <!-- 2. 确认下架弹窗 -->
    <Transition name="modal-fade">
      <div v-if="showConfirmModal" class="modal-overlay" @click.self="closeConfirmModal">
        <div class="confirm-modal">
          <div class="confirm-icon-wrapper">
            <span class="confirm-icon">⚠️</span>
          </div>
          <h3 class="confirm-title">确认下架课程？</h3>
          <p class="confirm-desc">您确定要下架该课程吗？下架后学生将无法看到此课程。此操作不可撤销。</p>
          <div class="confirm-actions">
            <button class="btn-ghost" @click="closeConfirmModal">我再想想</button>
            <button class="btn-danger-fill" @click="executeDelete">确认下架</button>
          </div>
        </div>
      </div>
    </Transition>

    <!-- Toast -->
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
import { ref, reactive, onMounted } from 'vue';
import request from '@/utils/request';

const courses = ref([]);
const loading = ref(false);
const showModal = ref(false);
const isEdit = ref(false);
const uploading = ref(false);
const fileInputRef = ref(null);

const user = JSON.parse(localStorage.getItem('user') || '{}');

const showConfirmModal = ref(false);
const pendingDeleteId = ref(null);
const minTime = ref('');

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

const form = reactive({
  id: null,
  title: '',
  description: '',
  image: '',
  price: 0,
  capacity: 10,
  startTime: '',
  duration: 60
});

const updateMinTime = () => {
  const now = new Date();
  const year = now.getFullYear();
  const month = String(now.getMonth() + 1).padStart(2, '0');
  const day = String(now.getDate()).padStart(2, '0');
  const hours = String(now.getHours()).padStart(2, '0');
  const minutes = String(now.getMinutes()).padStart(2, '0');
  minTime.value = `${year}-${month}-${day}T${hours}:${minutes}`;
};

const fetchCourses = async () => {
  loading.value = true;
  try {
    const res = await request.get('/api/course/list', {
      params: { coachId: user.id }
    });
    if (res.code === '200') {
      courses.value = res.data;
    }
  } catch (error) {
    console.error(error);
    showToast('获取课程列表失败', 'error');
  } finally {
    loading.value = false;
  }
};

// --- 课程管理逻辑 ---

const openModal = () => {
  isEdit.value = false;
  resetForm();
  updateMinTime();
  showModal.value = true;
};

const handleEdit = (item) => {
  isEdit.value = true;
  Object.assign(form, item);
  if (!form.title && item.courseName) form.title = item.courseName;
  if (form.startTime) {
      form.startTime = form.startTime.replace(' ', 'T').slice(0, 16);
  }
  updateMinTime(); 
  showModal.value = true;
};

const closeModal = () => {
  showModal.value = false;
};

const resetForm = () => {
  form.id = null;
  form.title = '';
  form.description = '';
  form.image = '';
  form.price = 0;
  form.capacity = 10;
  form.startTime = '';
  form.duration = 60;
};

const triggerFileInput = () => {
  fileInputRef.value.click();
};

const handleFileUpload = async (event) => {
  const file = event.target.files[0];
  if (!file) return;

  if (!file.type.startsWith('image/')) {
    showToast('请选择图片文件', 'error');
    return;
  }
  if (file.size > 2 * 1024 * 1024) {
    showToast('图片大小不能超过 2MB', 'error');
    return;
  }

  const formData = new FormData();
  formData.append('file', file);

  uploading.value = true;
  try {
    const res = await request.post('/api/file/upload', formData);
    if (res.code === '200') {
      form.image = res.data;
      showToast('封面上传成功');
    } else {
      showToast('上传失败: ' + (res.msg || '未知错误'), 'error');
    }
  } catch (error) {
    console.error(error);
    showToast('上传出错', 'error');
  } finally {
    uploading.value = false;
    if (fileInputRef.value) fileInputRef.value.value = '';
  }
};

const handleSubmit = async () => {
  const selectedTime = new Date(form.startTime);
  const now = new Date();
  if (selectedTime < now && !isEdit.value) {
    showToast('开课时间不能早于当前时间', 'error');
    return;
  }

  const data = {
    ...form,
    coachId: user.id,
    startTime: form.startTime.replace('T', ' ') + ':00'
  };

  try {
    let res;
    if (isEdit.value) {
        res = await request.post('/api/course/update', data);
    } else {
        res = await request.post('/api/course/add', data);
    }

    if (res.code === '200') {
      showToast(isEdit.value ? '课程修改成功' : '课程发布成功');
      closeModal();
      fetchCourses();
    } else {
      showToast(res.msg || '操作失败', 'error');
    }
  } catch (error) {
    console.error(error);
    showToast('网络请求错误', 'error');
  }
};

const confirmDeleteAction = (id) => {
  pendingDeleteId.value = id;
  showConfirmModal.value = true;
};

const closeConfirmModal = () => {
  showConfirmModal.value = false;
  pendingDeleteId.value = null;
};

const executeDelete = async () => {
  if (!pendingDeleteId.value) return;
  try {
    const res = await request.post('/api/course/delete/' + pendingDeleteId.value);
    if (res.code === '200') {
      showToast('课程已下架');
      fetchCourses();
    } else {
      showToast(res.msg, 'error');
    }
  } catch (error) {
    console.error(error);
    showToast('网络请求失败', 'error');
  } finally {
    closeConfirmModal();
  }
};

const formatDate = (str) => {
  if (!str) return '';
  return str.replace('T', ' ').slice(0, 16);
};

onMounted(() => {
  fetchCourses();
});
</script>

<style scoped>
.coach-courses-container { padding: 20px; max-width: 1200px; margin: 0 auto; }
.header-section { display: flex; justify-content: space-between; align-items: center; margin-bottom: 30px; }
.page-title { font-size: 24px; font-weight: 700; color: #2c3e50; margin-bottom: 5px; }
.sub-title { color: #7f8c8d; font-size: 14px; }

.btn-primary { background: linear-gradient(135deg, #3498db, #2980b9); color: white; border: none; padding: 10px 20px; border-radius: 8px; cursor: pointer; font-weight: 600; display: flex; align-items: center; gap: 8px; transition: all 0.3s ease; box-shadow: 0 4px 6px rgba(52, 152, 219, 0.2); }
.btn-primary:hover { transform: translateY(-2px); box-shadow: 0 6px 12px rgba(52, 152, 219, 0.3); }
.btn-ghost { background: transparent; color: #7f8c8d; border: 1px solid #bdc3c7; padding: 8px 20px; border-radius: 8px; cursor: pointer; margin-right: 10px; transition: all 0.2s; }
.btn-ghost:hover { background: #f1f2f6; color: #2c3e50; }
.btn-danger-fill { background: #e74c3c; color: white; border: none; padding: 8px 20px; border-radius: 8px; cursor: pointer; font-weight: 600; transition: all 0.2s; }
.btn-danger-fill:hover { background: #c0392b; }

.course-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(280px, 1fr)); gap: 25px; }
.course-card { background: white; border-radius: 12px; overflow: hidden; box-shadow: 0 4px 15px rgba(0,0,0,0.05); transition: transform 0.3s ease, box-shadow 0.3s ease; border: 1px solid #f0f0f0; }
.course-card:hover { transform: translateY(-5px); box-shadow: 0 10px 25px rgba(0,0,0,0.1); }
.card-image-wrapper { height: 160px; background: #eee; position: relative; }
.card-image { width: 100%; height: 100%; object-fit: cover; }
.card-badge { position: absolute; top: 10px; right: 10px; background: rgba(255, 255, 255, 0.9); color: #e74c3c; padding: 4px 12px; border-radius: 20px; font-weight: bold; font-size: 14px; box-shadow: 0 2px 4px rgba(0,0,0,0.1); }
.card-content { padding: 20px; }
.course-name { font-size: 18px; font-weight: 600; margin-bottom: 8px; color: #2c3e50; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.course-desc { font-size: 13px; color: #7f8c8d; margin-bottom: 15px; height: 40px; overflow: hidden; line-height: 1.5; }
.course-meta { display: flex; justify-content: space-between; font-size: 12px; color: #95a5a6; margin-bottom: 15px; padding-bottom: 15px; border-bottom: 1px solid #f5f6fa; }
.card-actions { display: flex; justify-content: space-between; gap: 8px; }
.btn-outline-primary, .btn-outline-danger { flex: 1; padding: 6px; border-radius: 6px; font-size: 13px; cursor: pointer; background: white; transition: all 0.2s; white-space: nowrap; }
.btn-outline-primary { border: 1px solid #3498db; color: #3498db; }
.btn-outline-primary:hover { background: #3498db; color: white; }
.btn-outline-danger { border: 1px solid #e74c3c; color: #e74c3c; }
.btn-outline-danger:hover { background: #e74c3c; color: white; }

.empty-state { text-align: center; padding: 60px 0; color: #95a5a6; }
.empty-icon { font-size: 48px; margin-bottom: 10px; }
.btn-text { background: none; border: none; color: #3498db; cursor: pointer; text-decoration: underline; }

/* Modal General */
.modal-overlay { position: fixed; top: 0; left: 0; width: 100%; height: 100%; background: rgba(0, 0, 0, 0.4); backdrop-filter: blur(5px); display: flex; justify-content: center; align-items: center; z-index: 1000; }
.modal-container { background: white; width: 90%; max-width: 550px; border-radius: 16px; box-shadow: 0 20px 60px rgba(0, 0, 0, 0.15); display: flex; flex-direction: column; overflow: hidden; max-height: 90vh; animation: modal-pop 0.3s cubic-bezier(0.34, 1.56, 0.64, 1); }

.modal-header { padding: 20px 25px; border-bottom: 1px solid #f0f0f0; display: flex; justify-content: space-between; align-items: center; background: #fcfcfc; }
.modal-header h3 { margin: 0; font-size: 18px; color: #2c3e50; font-weight: 700; }

.close-btn { background: none; border: none; font-size: 24px; color: #95a5a6; cursor: pointer; line-height: 1; transition: color 0.2s; }
.close-btn:hover { color: #e74c3c; }
.modal-body { padding: 25px; overflow-y: auto; }

/* Form styles */
.form-group { margin-bottom: 20px; }
.form-row { display: flex; gap: 15px; }
.form-group.half { flex: 1; }
label { display: block; font-size: 13px; font-weight: 600; color: #34495e; margin-bottom: 8px; }
.input-wrapper { position: relative; display: flex; align-items: center; }
.input-icon { position: absolute; left: 12px; font-size: 16px; z-index: 2; color: #95a5a6; }
.input-hint { font-size: 12px; color: #e67e22; margin-top: 4px; }

input[type="text"], input[type="number"], input[type="datetime-local"], textarea { width: 100%; padding: 12px 12px 12px 40px; border: 1px solid #e0e0e0; border-radius: 8px; font-size: 14px; color: #2c3e50; transition: all 0.3s; background: #f9f9f9; }
textarea { padding: 12px; resize: vertical; }
input:focus, textarea:focus { outline: none; border-color: #3498db; background: white; box-shadow: 0 0 0 3px rgba(52, 152, 219, 0.1); }
.upload-box { width: 100%; height: 160px; border: 2px dashed #dcdfe6; border-radius: 8px; background-color: #f9f9f9; cursor: pointer; position: relative; overflow: hidden; transition: all 0.3s; display: flex; justify-content: center; align-items: center; }
.upload-box:hover { border-color: #3498db; background-color: #f0f7ff; }
.upload-box.has-image { border-style: solid; border-color: #e0e0e0; }
.upload-placeholder { display: flex; flex-direction: column; align-items: center; color: #909399; }
.upload-icon { font-size: 32px; margin-bottom: 8px; }
.upload-text { font-size: 14px; font-weight: 500; }
.upload-preview-img { width: 100%; height: 100%; object-fit: cover; }
.upload-overlay { position: absolute; top: 0; left: 0; width: 100%; height: 100%; background: rgba(0, 0, 0, 0.5); display: flex; flex-direction: column; justify-content: center; align-items: center; color: white; opacity: 0; transition: opacity 0.3s; }
.upload-box:hover .upload-overlay { opacity: 1; }
.upload-loading { position: absolute; top: 0; left: 0; width: 100%; height: 100%; background: rgba(255, 255, 255, 0.8); display: flex; justify-content: center; align-items: center; color: #3498db; font-weight: bold; z-index: 10; }
.modal-footer { margin-top: 10px; display: flex; justify-content: flex-end; }
.submit-btn { padding: 10px 30px; }
.submit-btn:disabled { background: #bdc3c7; cursor: not-allowed; box-shadow: none; }
@keyframes modal-pop { from { opacity: 0; transform: scale(0.9) translateY(20px); } to { opacity: 1; transform: scale(1) translateY(0); } }
.modal-fade-enter-active, .modal-fade-leave-active { transition: opacity 0.3s ease; }
.modal-fade-enter-from, .modal-fade-leave-to { opacity: 0; }

.confirm-modal { background: white; width: 320px; padding: 30px; border-radius: 16px; text-align: center; box-shadow: 0 20px 60px rgba(0, 0, 0, 0.15); animation: modal-pop 0.3s cubic-bezier(0.34, 1.56, 0.64, 1); }
.confirm-icon-wrapper { width: 60px; height: 60px; background: #fff5f5; border-radius: 50%; display: flex; align-items: center; justify-content: center; margin: 0 auto 15px; }
.confirm-icon { font-size: 30px; }
.confirm-title { margin: 0 0 10px; color: #2c3e50; font-size: 18px; font-weight: 700; }
.confirm-desc { color: #7f8c8d; font-size: 14px; line-height: 1.6; margin-bottom: 25px; }
.confirm-actions { display: flex; justify-content: center; gap: 15px; }

.toast-message { position: fixed; top: 30px; left: 50%; transform: translateX(-50%); background: white; padding: 12px 24px; border-radius: 50px; box-shadow: 0 10px 30px rgba(0,0,0,0.15); z-index: 2000; display: flex; align-items: center; min-width: 300px; max-width: 90%; border: 1px solid rgba(0,0,0,0.05); }
.toast-message.success { border-left: 5px solid #2ecc71; }
.toast-message.error { border-left: 5px solid #e74c3c; }
.toast-message.warning { border-left: 5px solid #f39c12; }
.toast-content { display: flex; align-items: center; width: 100%; }
.toast-icon { font-size: 20px; margin-right: 12px; }
.toast-text { font-size: 14px; font-weight: 500; color: #2c3e50; }
.toast-slide-enter-active, .toast-slide-leave-active { transition: all 0.4s cubic-bezier(0.68, -0.55, 0.265, 1.55); }
.toast-slide-enter-from, .toast-slide-leave-to { opacity: 0; transform: translateX(-50%) translateY(-30px); }
</style>
<template>
  <div class="market-container">
    <!-- 顶部 Header -->
    <div class="header-section">
      <div class="header-content">
        <div>
          <h2 class="page-title">课程与辅导</h2>
          <p class="sub-title">精选专业教练课程，助力你的运动进阶</p>
        </div>
        <div class="search-box">
          <span class="search-icon">🔍</span>
          <input 
            v-model="searchText" 
            type="text" 
            placeholder="搜索课程名称..." 
          />
        </div>
      </div>
    </div>

    <!-- 加载状态 -->
    <div v-if="loading" class="loading-state">
      <div class="spinner"></div>
      <p>正在加载精彩课程...</p>
    </div>

    <!-- 课程列表 -->
    <div v-else class="course-list-wrapper">
      <div v-if="filteredCourses.length === 0" class="empty-state">
        <div class="empty-icon">📚</div>
        <p>暂无相关课程</p>
      </div>

      <div v-else class="course-grid">
        <div v-for="course in filteredCourses" :key="course.id" class="course-card">
          <div class="card-cover">
            <img :src="course.image || 'https://via.placeholder.com/400x200?text=Gym+Course'" alt="cover" />
            <div class="category-badge">专业辅导</div>
          </div>
          
          <div class="card-body">
            <h3 class="course-title">{{ course.title || course.courseName }}</h3>
            <p class="course-desc">{{ course.description || '暂无描述' }}</p>
            
            <div class="info-row">
              <div class="info-item">
                <span class="icon">📅</span>
                <span>{{ formatDate(course.startTime) }}</span>
              </div>
              <div class="info-item">
                <span class="icon">⏱️</span>
                <span>{{ course.duration || 60 }}分钟</span>
              </div>
            </div>

            <div class="progress-bar-wrapper">
              <div class="progress-info">
                <span>报名进度</span>
                <span :class="{ 'full-text': course.enrolled >= course.capacity }">
                  {{ course.enrolled }}/{{ course.capacity }}
                </span>
              </div>
              <div class="progress-track">
                <div 
                  class="progress-fill" 
                  :style="{ width: Math.min((course.enrolled / course.capacity) * 100, 100) + '%' }"
                  :class="{ 'full': course.enrolled >= course.capacity }"
                ></div>
              </div>
            </div>

            <div class="card-footer">
              <div class="price-tag">
                <span class="currency">¥</span>
                <span class="amount">{{ course.price }}</span>
              </div>
              <button 
                class="btn-signup" 
                :disabled="course.enrolled >= course.capacity || submitting"
                @click="openConfirmModal(course)"
              >
                {{ course.enrolled >= course.capacity ? '名额已满' : '立即报名' }}
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 1. 报名确认弹窗 -->
    <Transition name="fade">
      <div v-if="showConfirm" class="modal-overlay" @click.self="showConfirm = false">
        <div class="confirm-card">
          <div class="confirm-header">
            <h3>确认报名</h3>
          </div>
          <div class="confirm-body">
            <p class="confirm-text">您即将报名课程：</p>
            <div class="course-preview">
              <div class="cp-title">{{ selectedCourse?.title || selectedCourse?.courseName }}</div>
              <div class="cp-price">费用：¥{{ selectedCourse?.price }}</div>
            </div>
            <p class="balance-tip">
              报名成功后将自动从余额扣除费用。<br>
              请确认您的时间安排，准时参加。
            </p>
          </div>
          <div class="confirm-actions">
            <button class="btn-cancel" @click="showConfirm = false">取消</button>
            <button class="btn-confirm" @click="handleBook" :disabled="submitting">
              {{ submitting ? '处理中...' : '确认支付并报名' }}
            </button>
          </div>
        </div>
      </div>
    </Transition>

    <!-- 2. ✨ 美化版：报名成功弹窗 ✨ -->
    <Transition name="pop-up">
      <div v-if="showSuccess" class="modal-overlay">
        <div class="success-ticket">
          <!-- 顶部装饰 -->
          <div class="ticket-header-deco"></div>
          
          <!-- 成功图标动画 -->
          <div class="icon-container">
            <div class="success-circle">
              <span class="check-mark">✔</span>
            </div>
          </div>

          <h2 class="success-title">报名成功！</h2>
          <p class="success-subtitle">您已成功加入课程，请准时参加</p>

          <!-- 票据详情 -->
          <div class="ticket-content">
            <div class="ticket-row">
              <span class="label">课程名称</span>
              <span class="value bold">{{ successInfo.courseName }}</span>
            </div>
            <div class="dashed-line"></div>
            <div class="ticket-row">
              <span class="label">开课时间</span>
              <span class="value highlight">{{ successInfo.time }}</span>
            </div>
            <div class="ticket-row">
              <span class="label">课程时长</span>
              <span class="value">{{ successInfo.duration }}分钟</span>
            </div>
            <div class="ticket-row">
              <span class="label">支付费用</span>
              <span class="value price">¥{{ successInfo.price }}</span>
            </div>
          </div>

          <!-- 底部按钮 -->
          <div class="ticket-footer">
            <p class="tips">温馨提示：开课前2小时内不可取消</p>
            <button class="btn-done" @click="closeSuccess">我知道了</button>
          </div>
        </div>
      </div>
    </Transition>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, reactive } from 'vue';
import request from '@/utils/request';

const courses = ref([]);
const loading = ref(true);
const searchText = ref('');
const submitting = ref(false);

// 弹窗状态
const showConfirm = ref(false);
const showSuccess = ref(false);
const selectedCourse = ref(null);

// 成功信息暂存
const successInfo = reactive({
  courseName: '',
  time: '',
  duration: 0,
  price: 0
});

const user = JSON.parse(localStorage.getItem('user') || '{}');

// 过滤搜索
const filteredCourses = computed(() => {
  if (!searchText.value) return courses.value;
  const key = searchText.value.toLowerCase();
  return courses.value.filter(c => 
    (c.title || c.courseName).toLowerCase().includes(key) || 
    (c.description && c.description.toLowerCase().includes(key))
  );
});

// 获取课程列表
const fetchCourses = async () => {
  loading.value = true;
  try {
    const res = await request.get('/api/course/list');
    if (res.code === '200') {
      courses.value = res.data;
    }
  } catch (error) {
    console.error(error);
  } finally {
    loading.value = false;
  }
};

// 打开确认弹窗
const openConfirmModal = (course) => {
  selectedCourse.value = course;
  showConfirm.value = true;
};

// 执行报名
const handleBook = async () => {
  if (!user.id) {
    alert('请先登录');
    return;
  }
  
  submitting.value = true;
  try {
    const res = await request.post('/api/course/book', {
      studentId: user.id,
      courseId: selectedCourse.value.id
    });

    if (res.code === '200') {
      // 1. 关闭确认窗
      showConfirm.value = false;
      
      // 2. 准备成功数据
      successInfo.courseName = selectedCourse.value.title || selectedCourse.value.courseName;
      successInfo.time = formatDate(selectedCourse.value.startTime);
      successInfo.duration = selectedCourse.value.duration || 60;
      successInfo.price = selectedCourse.value.price;

      // 3. 显示成功弹窗
      showSuccess.value = true;

      // 4. 刷新列表（更新名额）
      fetchCourses();
    } else {
      alert(res.msg || '报名失败');
    }
  } catch (error) {
    console.error(error);
    alert('网络错误');
  } finally {
    submitting.value = false;
  }
};

const closeSuccess = () => {
  showSuccess.value = false;
  selectedCourse.value = null;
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
.market-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
  font-family: -apple-system, BlinkMacSystemFont, "PingFang SC", "Helvetica Neue", sans-serif;
}

/* Header */
.header-section {
  background: linear-gradient(135deg, #fdfbfb 0%, #ebedee 100%);
  padding: 30px;
  border-radius: 20px;
  margin-bottom: 30px;
  box-shadow: 0 4px 20px rgba(0,0,0,0.03);
}
.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.page-title {
  font-size: 28px;
  color: #2c3e50;
  margin: 0 0 8px 0;
  font-weight: 800;
}
.sub-title {
  color: #7f8c8d;
  margin: 0;
  font-size: 14px;
}
.search-box {
  position: relative;
  width: 300px;
}
.search-icon {
  position: absolute;
  left: 15px;
  top: 50%;
  transform: translateY(-50%);
  color: #95a5a6;
}
.search-box input {
  width: 100%;
  padding: 12px 15px 12px 40px;
  border: 1px solid #e0e0e0;
  border-radius: 50px;
  font-size: 14px;
  transition: all 0.3s;
  background: white;
  box-shadow: 0 2px 10px rgba(0,0,0,0.02);
}
.search-box input:focus {
  outline: none;
  border-color: #3498db;
  box-shadow: 0 4px 15px rgba(52, 152, 219, 0.15);
}

/* Loading & Empty */
.loading-state, .empty-state {
  text-align: center;
  padding: 60px 0;
  color: #95a5a6;
}
.spinner {
  width: 40px;
  height: 40px;
  border: 3px solid #f3f3f3;
  border-top: 3px solid #3498db;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin: 0 auto 15px;
}
@keyframes spin { 0% { transform: rotate(0deg); } 100% { transform: rotate(360deg); } }
.empty-icon { font-size: 48px; margin-bottom: 10px; }

/* Course Grid */
.course-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 25px;
}

/* Card Style */
.course-card {
  background: white;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 10px 20px rgba(0,0,0,0.05);
  transition: transform 0.3s ease, box-shadow 0.3s ease;
  border: 1px solid #f0f0f0;
  display: flex;
  flex-direction: column;
}
.course-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 15px 30px rgba(0,0,0,0.1);
}
.card-cover {
  height: 180px;
  position: relative;
  overflow: hidden;
}
.card-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s ease;
}
.course-card:hover .card-cover img {
  transform: scale(1.05);
}
.category-badge {
  position: absolute;
  top: 15px;
  right: 15px;
  background: rgba(255, 255, 255, 0.95);
  color: #2c3e50;
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: bold;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}

.card-body {
  padding: 20px;
  flex: 1;
  display: flex;
  flex-direction: column;
}
.course-title {
  margin: 0 0 10px;
  font-size: 18px;
  font-weight: 700;
  color: #2c3e50;
  line-height: 1.4;
}
.course-desc {
  font-size: 13px;
  color: #7f8c8d;
  margin-bottom: 20px;
  line-height: 1.6;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  height: 42px;
}

.info-row {
  display: flex;
  gap: 15px;
  margin-bottom: 15px;
}
.info-item {
  display: flex;
  align-items: center;
  font-size: 13px;
  color: #34495e;
  background: #f8f9fa;
  padding: 6px 10px;
  border-radius: 8px;
}
.info-item .icon { margin-right: 6px; }

.progress-bar-wrapper {
  margin-bottom: 20px;
}
.progress-info {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: #95a5a6;
  margin-bottom: 6px;
}
.full-text { color: #e74c3c; font-weight: bold; }
.progress-track {
  height: 6px;
  background: #edf2f7;
  border-radius: 3px;
  overflow: hidden;
}
.progress-fill {
  height: 100%;
  background: #3498db;
  border-radius: 3px;
  transition: width 0.3s ease;
}
.progress-fill.full { background: #e74c3c; }

.card-footer {
  margin-top: auto;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 15px;
  border-top: 1px dashed #eee;
}
.price-tag {
  color: #e74c3c;
  font-weight: 800;
}
.currency { font-size: 14px; margin-right: 2px; }
.amount { font-size: 22px; }

.btn-signup {
  background: linear-gradient(135deg, #3498db, #2980b9);
  color: white;
  border: none;
  padding: 10px 24px;
  border-radius: 25px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
  box-shadow: 0 4px 10px rgba(52, 152, 219, 0.3);
}
.btn-signup:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 6px 15px rgba(52, 152, 219, 0.4);
}
.btn-signup:disabled {
  background: #bdc3c7;
  cursor: not-allowed;
  box-shadow: none;
}

/* --- 1. 确认弹窗样式 --- */
.modal-overlay {
  position: fixed;
  top: 0; left: 0; width: 100%; height: 100%;
  background: rgba(0, 0, 0, 0.6);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
  backdrop-filter: blur(4px);
}
.confirm-card {
  background: white;
  width: 90%;
  max-width: 400px;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 20px 60px rgba(0,0,0,0.2);
  animation: scaleUp 0.3s cubic-bezier(0.175, 0.885, 0.32, 1.275);
}
.confirm-header {
  padding: 20px;
  border-bottom: 1px solid #f0f0f0;
  text-align: center;
}
.confirm-header h3 { margin: 0; color: #2c3e50; }
.confirm-body { padding: 25px; }
.confirm-text { margin: 0 0 15px; color: #7f8c8d; font-size: 14px; text-align: center; }
.course-preview {
  background: #f8f9fa;
  padding: 15px;
  border-radius: 10px;
  text-align: center;
  margin-bottom: 20px;
  border: 1px solid #eee;
}
.cp-title { font-weight: bold; color: #2c3e50; font-size: 16px; margin-bottom: 5px; }
.cp-price { color: #e74c3c; font-weight: bold; }
.balance-tip {
  font-size: 12px;
  color: #95a5a6;
  text-align: center;
  line-height: 1.6;
}
.confirm-actions {
  display: flex;
  border-top: 1px solid #f0f0f0;
}
.btn-cancel, .btn-confirm {
  flex: 1;
  padding: 15px;
  border: none;
  font-size: 15px;
  cursor: pointer;
  background: white;
  transition: background 0.2s;
}
.btn-cancel { color: #7f8c8d; border-right: 1px solid #f0f0f0; }
.btn-cancel:hover { background: #f8f9fa; }
.btn-confirm { color: #3498db; font-weight: bold; }
.btn-confirm:hover { background: #f0f7ff; }

/* --- 2. 成功弹窗 (Ticket Style) --- */
.success-ticket {
  background: white;
  width: 340px;
  border-radius: 20px;
  position: relative;
  text-align: center;
  overflow: hidden;
  box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.25);
  animation: slideUp 0.4s ease-out;
}
.ticket-header-deco {
  height: 8px;
  background: linear-gradient(90deg, #2ecc71, #27ae60);
}
.icon-container {
  margin-top: 30px;
  margin-bottom: 15px;
  display: flex;
  justify-content: center;
}
.success-circle {
  width: 70px;
  height: 70px;
  background: #e8f8f5;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 0 0 8px rgba(46, 204, 113, 0.1);
}
.check-mark {
  font-size: 36px;
  color: #2ecc71;
}
.success-title {
  margin: 0;
  font-size: 24px;
  color: #2c3e50;
}
.success-subtitle {
  color: #7f8c8d;
  font-size: 14px;
  margin: 10px 0 25px;
}

/* 票据中间部分 - 模拟撕票线 */
.ticket-content {
  background: #fbfbfb;
  margin: 0 25px;
  padding: 20px;
  border-radius: 12px;
  border: 1px dashed #dcdfe6;
  position: relative;
}
/* 左右两个半圆缺口 */
.ticket-content:before, .ticket-content:after {
  content: '';
  position: absolute;
  top: 50%;
  width: 20px;
  height: 20px;
  background: white; /* 这里必须和弹窗背景色一致，实际上是 overlay 的颜色会穿帮，所以通常用 white */
  /* 如果弹窗背景不是纯色，需要做成遮罩。这里背景是白色，所以缺口用白色覆盖即可，但这里是在 grey box 上挖孔 */
  background: #fff; 
  border-radius: 50%;
  transform: translateY(-50%);
  /* 让缺口看起来像是在内部挖的，其实是用外部背景色盖住 */
  box-shadow: inset 0 0 0 0 rgba(0,0,0,0); 
}
/* 修正缺口逻辑：缺口应该是 overlay 的背景色？不，通常是 Ticket 的父容器背景色 */
/* 这里的父容器是 success-ticket(white)，所以缺口也是 white */
.ticket-content:before { left: -30px; box-shadow: 3px 0 0 0 #fff; } /* 稍微偏移调整 */
.ticket-content:after { right: -30px; box-shadow: -3px 0 0 0 #fff; }

.ticket-row {
  display: flex;
  justify-content: space-between;
  margin-bottom: 12px;
  font-size: 14px;
}
.ticket-row:last-child { margin-bottom: 0; }
.label { color: #95a5a6; }
.value { color: #2c3e50; font-weight: 600; text-align: right; flex: 1; margin-left: 10px; }
.value.bold { font-size: 15px; color: #34495e; }
.value.highlight { color: #3498db; }
.value.price { color: #e74c3c; font-size: 16px; }
.dashed-line {
  border-top: 1px dashed #e0e0e0;
  margin: 12px 0;
}

.ticket-footer {
  padding: 25px;
}
.tips {
  font-size: 12px;
  color: #bdc3c7;
  margin-bottom: 15px;
}
.btn-done {
  width: 100%;
  padding: 12px;
  background: #2ecc71;
  color: white;
  border: none;
  border-radius: 12px;
  font-size: 16px;
  font-weight: bold;
  cursor: pointer;
  box-shadow: 0 4px 15px rgba(46, 204, 113, 0.4);
  transition: transform 0.2s;
}
.btn-done:hover { transform: scale(1.02); }
.btn-done:active { transform: scale(0.98); }

/* Animations */
@keyframes scaleUp { from { transform: scale(0.9); opacity: 0; } to { transform: scale(1); opacity: 1; } }
@keyframes slideUp { from { transform: translateY(50px); opacity: 0; } to { transform: translateY(0); opacity: 1; } }
.fade-enter-active, .fade-leave-active { transition: opacity 0.3s; }
.fade-enter-from, .fade-leave-to { opacity: 0; }
.pop-up-enter-active, .pop-up-leave-active { transition: opacity 0.3s; }
.pop-up-enter-from, .pop-up-leave-to { opacity: 0; }
</style>
<template>
  <div class="feedback-container">
    <!-- 顶部 Banner -->
    <div class="header-section">
      <h1 class="page-title">问题反馈</h1>
      <p class="page-subtitle">您的建议是我们不断进步的动力</p>
    </div>

    <div class="content-wrapper">
      <!-- 表单区域 -->
      <div class="form-container">
        <!-- 1. 反馈类型选择 (卡片组) -->
        <div class="section-block">
          <h3 class="section-title">您想反馈哪类问题？</h3>
          <div class="type-grid">
            <div 
              v-for="type in types" 
              :key="type.value"
              class="type-card"
              :class="{ active: form.type === type.value }"
              @click="form.type = type.value"
            >
              <div class="type-icon">{{ type.icon }}</div>
              <div class="type-name">{{ type.label }}</div>
              <div class="check-mark" v-if="form.type === type.value">✔</div>
            </div>
          </div>
        </div>

        <!-- 2. 详细信息表单 (大卡片) -->
        <div class="form-card">
          <form @submit.prevent="handleSubmit">
            <div class="form-row">
              <!-- 标题 -->
              <div class="form-group half">
                <label class="input-label">标题 <span class="required">*</span></label>
                <div class="input-wrapper">
                  <input 
                    v-model="form.title" 
                    type="text" 
                    placeholder="简要概括问题" 
                    maxlength="30"
                    required 
                  />
                  <span class="word-count">{{ form.title.length }}/30</span>
                </div>
              </div>

              <!-- 联系方式 -->
              <div class="form-group half">
                <label class="input-label">联系方式 (可选)</label>
                <input 
                  v-model="form.contact" 
                  type="text" 
                  placeholder="手机号或邮箱" 
                />
              </div>
            </div>

            <!-- 详细描述 -->
            <div class="form-group">
              <label class="input-label">详细描述 <span class="required">*</span></label>
              <div class="textarea-wrapper">
                <textarea 
                  v-model="form.content" 
                  rows="6" 
                  placeholder="请详细描述问题发生的场景、操作步骤，或您的具体建议..." 
                  required
                ></textarea>
              </div>
            </div>

            <!-- 提交按钮 -->
            <div class="form-actions">
              <button type="submit" class="submit-btn" :disabled="submitting">
                <span v-if="!submitting">提交反馈</span>
                <span v-else>正在提交...</span>
              </button>
            </div>
          </form>
        </div>
      </div>

      <!-- 底部信息 -->
      <div class="info-section">
        <div class="info-text">
          <h2>其他反馈渠道</h2>
          <p>
            如果您的问题非常紧急，或者无法通过系统提交，您也可以通过以下方式直接联系我们：<br>
            📧 邮箱：gym_service@university.edu.cn &nbsp;|&nbsp; 📞 电话：(010) 6279-0000
          </p>
        </div>
      </div>
    </div>

    <!-- ✨ 成功弹窗 ✨ -->
    <Transition name="pop-up">
      <div v-if="showSuccessModal" class="modal-overlay">
        <div class="success-card">
          <div class="card-top-line"></div>
          <div class="success-icon-box">
            <div class="paper-plane">📬</div>
          </div>
          <h2 class="success-title">提交成功！</h2>
          <p class="success-desc">
            感谢您的反馈，我们会尽快处理。<br>
            您的声音对我们非常重要。
          </p>
          <button class="btn-done" @click="closeModal">我知道了</button>
        </div>
      </div>
    </Transition>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue';
import request from '@/utils/request';

const submitting = ref(false);
const showSuccessModal = ref(false);
const user = JSON.parse(localStorage.getItem('user') || '{}');

const types = [
  { label: '系统故障', value: 'bug', icon: '🐛' },
  { label: '功能建议', value: 'suggestion', icon: '💡' },
  { label: '投诉举报', value: 'complaint', icon: '💢' },
  { label: '其他问题', value: 'other', icon: '🤔' }
];

const form = reactive({
  type: 'bug',
  title: '',
  content: '',
  contact: ''
});

const handleSubmit = async () => {
  if (!form.title || !form.content) {
    alert('请完善必填信息');
    return;
  }

  submitting.value = true;

  try {
    const res = await request.post('/api/feedback/add', {
      ...form,
      userId: user.id
    });

    if (res.code === '200') {
      showSuccessModal.value = true;
      form.type = 'bug';
      form.title = '';
      form.content = '';
      form.contact = '';
    } else {
      alert(res.msg || '提交失败');
    }
  } catch (error) {
    console.error(error);
    alert('网络错误，请稍后重试');
  } finally {
    submitting.value = false;
  }
};

const closeModal = () => {
  showSuccessModal.value = false;
};
</script>

<style scoped>
.feedback-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
  font-family: -apple-system, BlinkMacSystemFont, "PingFang SC", sans-serif;
  min-height: 100vh;
}

/* 顶部 Banner */
.header-section {
  text-align: center;
  padding: 60px 0;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 16px;
  color: white;
  margin-bottom: 40px;
  box-shadow: 0 10px 20px rgba(118, 75, 162, 0.2);
}

.page-title {
  font-size: 36px;
  margin-bottom: 10px;
  font-weight: 700;
}

.page-subtitle {
  font-size: 16px;
  opacity: 0.9;
}

.content-wrapper {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 40px;
}

/* 表单容器 */
.form-container {
  width: 100%;
  max-width: 900px;
}

.section-block {
  margin-bottom: 30px;
}

.section-title {
  font-size: 18px;
  color: #2c3e50;
  margin-bottom: 15px;
  font-weight: 600;
  padding-left: 10px;
  border-left: 4px solid #667eea;
}

/* 反馈类型卡片 - 仿 Contact 卡片风格 */
.type-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.type-card {
  background: white;
  border-radius: 12px;
  padding: 20px;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  position: relative;
  box-shadow: 0 4px 15px rgba(0,0,0,0.03);
  border: 2px solid transparent;
}

.type-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 25px rgba(0,0,0,0.08);
}

.type-card.active {
  border-color: #667eea;
  background: #f4f7fe;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.15);
}

.type-icon {
  font-size: 32px;
  margin-bottom: 10px;
}

.type-name {
  font-size: 15px;
  font-weight: 600;
  color: #333;
}

.check-mark {
  position: absolute;
  top: 10px;
  right: 10px;
  color: #667eea;
  font-weight: bold;
  font-size: 14px;
}

/* 表单卡片 */
.form-card {
  background: white;
  padding: 40px;
  border-radius: 16px;
  box-shadow: 0 4px 15px rgba(0,0,0,0.05);
}

.form-row {
  display: flex;
  gap: 30px;
}
.form-group.half {
  flex: 1;
}

.form-group {
  margin-bottom: 25px;
}

.input-label {
  display: block;
  margin-bottom: 10px;
  font-weight: 600;
  color: #34495e;
  font-size: 14px;
}
.required { color: #ff4757; margin-left: 4px; }

/* 输入框美化 */
.input-wrapper, .textarea-wrapper { position: relative; }

input[type="text"], textarea {
  width: 100%;
  padding: 12px 16px;
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  font-size: 14px;
  color: #333;
  transition: all 0.3s;
  background: #fcfcfc;
  font-family: inherit;
}

input[type="text"]:focus, textarea:focus {
  outline: none;
  border-color: #667eea;
  background: white;
  box-shadow: 0 0 0 4px rgba(102, 126, 234, 0.1);
}

textarea { resize: vertical; }

.word-count {
  position: absolute;
  right: 12px;
  top: 50%;
  transform: translateY(-50%);
  font-size: 12px;
  color: #ccc;
}

/* 提交按钮 */
.form-actions {
  text-align: center;
  margin-top: 30px;
}

.submit-btn {
  padding: 12px 60px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 50px;
  font-size: 16px;
  font-weight: 700;
  cursor: pointer;
  transition: all 0.3s;
  box-shadow: 0 6px 15px rgba(118, 75, 162, 0.3);
  letter-spacing: 1px;
}

.submit-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 10px 20px rgba(118, 75, 162, 0.4);
}

.submit-btn:disabled {
  background: #bdc3c7;
  cursor: not-allowed;
  transform: none;
  box-shadow: none;
}

/* 底部信息 */
.info-section {
  background: white;
  padding: 30px;
  border-radius: 16px;
  box-shadow: 0 4px 15px rgba(0,0,0,0.05);
  text-align: center;
  width: 100%;
}
.info-text h2 { color: #2c3e50; margin-bottom: 15px; font-size: 18px; }
.info-text p { color: #555; line-height: 1.8; margin: 0 auto; font-size: 14px; }

/* 成功弹窗 */
.modal-overlay { position: fixed; top: 0; left: 0; right: 0; bottom: 0; background: rgba(0, 0, 0, 0.6); display: flex; align-items: center; justify-content: center; z-index: 2000; backdrop-filter: blur(4px); }
.success-card { background: white; width: 320px; border-radius: 20px; text-align: center; position: relative; overflow: hidden; box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.25); padding-bottom: 25px; animation: slideUp 0.4s ease-out; }
.card-top-line { height: 6px; background: linear-gradient(90deg, #3498db, #2980b9); width: 100%; }
.success-icon-box { margin: 30px auto 15px; width: 80px; height: 80px; background: #f0f7ff; border-radius: 50%; display: flex; align-items: center; justify-content: center; font-size: 40px; box-shadow: 0 0 0 10px rgba(52, 152, 219, 0.1); }
.paper-plane { animation: float 3s ease-in-out infinite; display: inline-block; }
.success-title { font-size: 22px; color: #2c3e50; margin: 0 0 10px; font-weight: 800; }
.success-desc { font-size: 14px; color: #7f8c8d; margin: 0 25px 30px; line-height: 1.6; }
.btn-done { width: calc(100% - 60px); padding: 12px; background: linear-gradient(135deg, #3498db, #2980b9); color: white; border: none; border-radius: 50px; font-size: 15px; font-weight: bold; cursor: pointer; transition: transform 0.2s; box-shadow: 0 5px 15px rgba(52, 152, 219, 0.3); }
.btn-done:hover { transform: translateY(-2px); box-shadow: 0 8px 20px rgba(52, 152, 219, 0.4); }
.btn-done:active { transform: scale(0.98); }

@keyframes slideUp { from { transform: translateY(50px); opacity: 0; } to { transform: translateY(0); opacity: 1; } }
@keyframes float { 0% { transform: translateY(0px) rotate(0deg); } 50% { transform: translateY(-8px) rotate(5deg); } 100% { transform: translateY(0px) rotate(0deg); } }
.pop-up-enter-active, .pop-up-leave-active { transition: opacity 0.3s; }
.pop-up-enter-from, .pop-up-leave-to { opacity: 0; }

@media (max-width: 768px) {
  .type-grid { grid-template-columns: repeat(2, 1fr); }
  .form-row { flex-direction: column; gap: 0; }
  .header-section { padding: 40px 20px; }
  .form-card { padding: 25px; }
}
</style>
<template>
  <div class="login-container">
    <div class="login-box">
      <div class="header">
        <h2>高校体育馆管理系统</h2>
        <p>欢迎回来，请登录您的账号</p>
      </div>
      
      <form @submit.prevent="handleLogin">
        <div class="form-group">
          <label>账号</label>
          <input 
            v-model="loginForm.username" 
            type="text" 
            placeholder="请输入账号" 
            required
          />
        </div>
        
        <div class="form-group">
          <label>密码</label>
          <input 
            v-model="loginForm.password" 
            type="password" 
            placeholder="请输入密码" 
            required
          />
        </div>

        <button type="submit" :disabled="loading" class="login-btn">
          {{ loading ? '登录中...' : '登 录' }}
        </button>

        <!-- 底部链接：左右对齐排版 -->
        <div class="footer-links">
          <span class="link-btn forgot-btn" @click="openForgotPwdModal">忘记密码？</span>
          <div>
            <span class="text-gray">还没有账号？</span>
            <span class="link-btn" @click="$router.push('/register')">立即注册</span>
          </div>
        </div>

        <div v-if="errorMessage" class="error-msg">
          {{ errorMessage }}
        </div>
      </form>
    </div>

    <!-- ================= 美化后的自定义找回密码弹窗 ================= -->
    <div class="custom-modal-overlay" v-if="forgotPwdVisible">
      <div class="custom-modal">
        <div class="modal-icon">
          <span>🔒</span>
        </div>
        <h3 class="modal-title">找回密码</h3>
        <!-- 修改：在弹窗说明中直接告知用户重置规则 -->
        <p class="modal-desc">请输入您绑定的账号或手机号。<br>管理员审核通过后，密码将重置为：<strong style="color:#e74c3c;">123456</strong></p>
        
        <div class="form-group">
          <!-- 这里的输入框复用了登录表单的样式 -->
          <input 
            v-model="forgotPwdAccount" 
            type="text" 
            placeholder="例如：student1 或 138xxxx..." 
            @keyup.enter="submitForgotPwd"
          />
        </div>

        <div class="modal-footer">
          <button class="modal-btn cancel" @click="closeForgotPwdModal">取 消</button>
          <button class="modal-btn confirm" :disabled="forgotPwdLoading" @click="submitForgotPwd">
            {{ forgotPwdLoading ? '提交中...' : '提交申请' }}
          </button>
        </div>
      </div>
    </div>
    <!-- ========================================================== -->

  </div>
</template>

<script setup>
import { ref, reactive } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import request from '@/utils/request'; 

const router = useRouter();
const loading = ref(false);
const errorMessage = ref('');

// --- 登录相关逻辑 ---
const loginForm = reactive({
  username: '',
  password: ''
});

const handleLogin = async () => {
  loading.value = true;
  errorMessage.value = '';

  try {
    const res = await request.post('/auth/login', loginForm);
    
    if (res.code === '200' || res.code === 200) {
      const user = res.data;
      localStorage.setItem('user', JSON.stringify(user));
      router.push('/home');
    } else {
      errorMessage.value = res.msg || '登录失败';
    }
  } catch (error) {
    console.error(error);
    errorMessage.value = '无法连接到服务器或登录出错';
  } finally {
    loading.value = false;
  }
};

// --- 找回密码相关逻辑 ---
const forgotPwdVisible = ref(false);
const forgotPwdAccount = ref('');
const forgotPwdLoading = ref(false);

const openForgotPwdModal = () => {
  forgotPwdAccount.value = ''; // 打开时清空输入框
  forgotPwdVisible.value = true;
};

const closeForgotPwdModal = () => {
  forgotPwdVisible.value = false;
};

const submitForgotPwd = async () => {
  if (!forgotPwdAccount.value.trim()) {
    ElMessage.warning('账号或手机号不能为空');
    return;
  }

  forgotPwdLoading.value = true;
  try {
    // 发送真实请求给后端
    const res = await request.post('/auth/forgot-password', { account: forgotPwdAccount.value.trim() });
    
    if (res.code === '200' || res.code === 200) {
      ElMessage({
        type: 'success',
        // 修改：在成功提示中再次强化记忆
        message: `申请已提交！请在管理员审核通过后，使用默认密码 123456 尝试登录。`,
        duration: 5000
      });
      // 提交成功后关闭弹窗
      closeForgotPwdModal();
    } else {
      ElMessage.error(res.msg || '提交申请失败');
    }
  } catch (error) {
    console.error(error);
    ElMessage.error('网络错误，请稍后重试');
  } finally {
    forgotPwdLoading.value = false;
  }
};
</script>

<style scoped>
.login-container {
  height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #2c3e50, #4ca1af);
  font-family: -apple-system, BlinkMacSystemFont, "PingFang SC", "Helvetica Neue", sans-serif;
  position: relative;
}

.login-box {
  width: 400px;
  padding: 40px;
  background: white;
  border-radius: 10px;
  box-shadow: 0 10px 25px rgba(0,0,0,0.1);
}

.header {
  text-align: center;
  margin-bottom: 30px;
}

.header h2 {
  color: #2c3e50;
  margin-bottom: 10px;
}

.header p {
  color: #7f8c8d;
  font-size: 14px;
}

/* 输入框通用样式 (登录表单和弹窗都在使用) */
.form-group {
  margin-bottom: 20px;
  text-align: left;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  color: #34495e;
  font-weight: 500;
}

.form-group input {
  width: 100%;
  padding: 10px 12px;
  border: 1px solid #ddd;
  border-radius: 5px;
  font-size: 16px;
  box-sizing: border-box; 
  transition: all 0.3s;
}

.form-group input:focus {
  border-color: #42b983;
  outline: none;
  box-shadow: 0 0 0 3px rgba(66, 185, 131, 0.1);
}

.login-btn {
  width: 100%;
  padding: 12px;
  background-color: #42b983;
  color: white;
  border: none;
  border-radius: 5px;
  font-size: 16px;
  cursor: pointer;
  transition: background 0.3s;
}

.login-btn:hover { background-color: #3aa876; }
.login-btn:disabled { background-color: #a0cbad; cursor: not-allowed; }

.error-msg {
  margin-top: 15px;
  color: #e74c3c;
  text-align: center;
  font-size: 14px;
}

.footer-links {
  display: flex;
  justify-content: space-between; 
  align-items: center;
  margin-top: 20px;
  font-size: 14px;
}

.text-gray { color: #666; }
.link-btn {
  color: #42b983;
  cursor: pointer;
  font-weight: 600;
  transition: color 0.2s;
  text-decoration: none;
}
.link-btn:hover {
  color: #2c8a5f;
  text-decoration: underline;
}

.forgot-btn {
  color: #7f8c8d; 
  font-weight: normal;
}
.forgot-btn:hover { color: #34495e; }

/* ================= 找回密码自定义弹窗样式 ================= */
.custom-modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100vw;
  height: 100vh;
  background: rgba(0, 0, 0, 0.4); /* 半透明遮罩 */
  backdrop-filter: blur(3px); /* 微微的背景模糊 */
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 9999;
  animation: fadeIn 0.3s ease;
}

.custom-modal {
  background: white;
  width: 380px;
  padding: 35px 30px;
  border-radius: 12px;
  box-shadow: 0 15px 40px rgba(0,0,0,0.2);
  text-align: center;
  animation: slideUp 0.3s ease;
}

.modal-icon {
  font-size: 45px;
  margin-bottom: 15px;
  line-height: 1;
}

.modal-title {
  color: #2c3e50;
  font-size: 20px;
  font-weight: 600;
  margin: 0 0 10px;
}

.modal-desc {
  color: #7f8c8d;
  font-size: 14px;
  line-height: 1.6;
  margin-bottom: 25px;
}

.modal-footer {
  display: flex;
  justify-content: space-between;
  gap: 15px;
  margin-top: 25px;
}

.modal-btn {
  flex: 1;
  padding: 12px;
  border: none;
  border-radius: 6px;
  font-size: 15px;
  font-weight: bold;
  cursor: pointer;
  transition: all 0.2s;
}

.modal-btn.cancel {
  background-color: #f1f2f6;
  color: #5c6b6d;
}

.modal-btn.cancel:hover {
  background-color: #e2e4e9;
  color: #2c3e50;
}

.modal-btn.confirm {
  background-color: #42b983;
  color: white;
}

.modal-btn.confirm:hover {
  background-color: #3aa876;
}

.modal-btn.confirm:disabled {
  background-color: #a0cbad;
  cursor: not-allowed;
}

/* 弹窗动画 */
@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

@keyframes slideUp {
  from { transform: translateY(20px); opacity: 0; }
  to { transform: translateY(0); opacity: 1; }
}
</style>
<template>
  <div class="register-container">
    <div class="register-box">
      <div class="header">
        <h2>注册新账号</h2>
        <p>加入高校体育馆，开启运动生活</p>
      </div>
      
      <form @submit.prevent="handleRegister">
        <div class="form-group">
          <label>账号 <span class="required">*</span></label>
          <input 
            v-model="form.username" 
            type="text" 
            placeholder="设置账号" 
            required
          />
        </div>

        <div class="form-group">
          <label>真实姓名 <span class="required">*</span></label>
          <input 
            v-model="form.name" 
            type="text" 
            placeholder="请输入真实姓名" 
            required
          />
        </div>
        
        <div class="form-group">
          <label>密码 <span class="required">*</span></label>
          <input 
            v-model="form.password" 
            type="password" 
            placeholder="请设置密码" 
            required
          />
        </div>

        <div class="form-group">
          <label>确认密码 <span class="required">*</span></label>
          <input 
            v-model="confirmPassword" 
            type="password" 
            placeholder="请确认密码" 
            required
          />
        </div>

        <div class="form-group">
          <label>手机号 (可选)</label>
          <input 
            v-model="form.phone" 
            type="text" 
            placeholder="请输入联系电话" 
          />
        </div>

        <button type="submit" :disabled="loading" class="register-btn">
          {{ loading ? '注册中...' : '立即注册' }}
        </button>

        <div class="links">
          <span class="text-gray">已有账号？</span>
          <router-link to="/login" class="link-btn">去登录</router-link>
        </div>
      </form>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue';
import { useRouter } from 'vue-router';
import request from '@/utils/request';
// 引入 Element Plus 的弹窗和消息提示组件
import { ElMessage, ElMessageBox } from 'element-plus';

const router = useRouter();
const loading = ref(false);
const confirmPassword = ref('');

const form = reactive({
  username: '',
  name: '',
  password: '',
  phone: '',
  role_key: 'student' 
});

const handleRegister = async () => {
  if (form.password !== confirmPassword.value) {
    // 使用顶部轻量错误提示
    ElMessage.error('两次输入的密码不一致');
    return;
  }

  loading.value = true;
  try {
    const res = await request.post('/auth/register', form);
    if (res.code === '200' || res.code === 200) {
      // 注册成功，使用中央对话框，用户点击确定后跳转
      ElMessageBox.alert('注册成功！请前往登录', '注册成功', {
        confirmButtonText: '去登录',
        type: 'success',
        center: true,
        callback: () => {
          router.push('/login');
        }
      });
    } else {
      ElMessage.error(res.msg || '注册失败');
    }
  } catch (error) {
    console.error(error);
    ElMessage.error('网络错误，请稍后重试');
  } finally {
    loading.value = false;
  }
};
</script>

<style scoped>
.register-container {
  min-height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #2c3e50, #4ca1af);
  font-family: -apple-system, BlinkMacSystemFont, "PingFang SC", sans-serif;
  padding: 20px;
  position: relative;
}

.register-box {
  width: 100%;
  max-width: 450px;
  padding: 40px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 15px 35px rgba(0,0,0,0.2);
}

.header { text-align: center; margin-bottom: 30px; }
.header h2 { color: #2c3e50; margin-bottom: 8px; font-size: 24px; }
.header p { color: #7f8c8d; font-size: 14px; }

.form-group { margin-bottom: 20px; }
.form-group label { display: block; margin-bottom: 6px; color: #34495e; font-weight: 600; font-size: 14px; }
.required { color: #e74c3c; margin-left: 4px; }

.form-group input {
  width: 100%;
  padding: 12px;
  border: 1px solid #ddd;
  border-radius: 6px;
  font-size: 14px;
  box-sizing: border-box;
  transition: all 0.3s;
}

.form-group input:focus { border-color: #42b983; outline: none; box-shadow: 0 0 0 3px rgba(66, 185, 131, 0.1); }

.register-btn {
  width: 100%;
  padding: 14px;
  background-color: #42b983;
  color: white;
  border: none;
  border-radius: 6px;
  font-size: 16px;
  font-weight: bold;
  cursor: pointer;
  transition: background 0.3s;
  margin-top: 10px;
}

.register-btn:hover { background-color: #3aa876; }
.register-btn:disabled { background-color: #a0cbad; cursor: not-allowed; }

.links { margin-top: 20px; text-align: center; font-size: 14px; }
.text-gray { color: #666; }
.link-btn { color: #42b983; text-decoration: none; font-weight: 600; margin-left: 5px; }
.link-btn:hover { text-decoration: underline; }
</style>
<template>
  <div class="user-manage-container">
    <div class="page-header">
      <div class="header-left">
        <h2>👥 用户权限管理</h2>
        <p>管理系统内的学生、教练、维修人员及管理员账号</p>
      </div>
      <button class="btn-add" @click="openModal()">+ 新增用户</button>
    </div>

    <!-- 筛选工具栏 -->
    <div class="toolbar">
      <div class="filter-group">
        <select v-model="filterRole" @change="fetchUsers" class="filter-select">
          <option value="all">所有角色</option>
          <option value="student">学生</option>
          <option value="coach">教练</option>
          <option value="maintenance">维修人员</option>
          <option value="admin">管理员</option>
        </select>
        <div class="search-box">
          <input 
            v-model="searchName" 
            @keyup.enter="fetchUsers" 
            type="text" 
            placeholder="搜索姓名..."
          >
          <button @click="fetchUsers">🔍</button>
        </div>
      </div>
    </div>

    <!-- 用户列表表格 -->
    <div class="table-card">
      <table class="user-table">
        <thead>
          <tr>
            <th>ID</th>
            <th>账号/学号</th>
            <th>真实姓名</th>
            <th>角色身份</th>
            <th>联系电话</th>
            <th>注册时间</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="item in userList" :key="item.id">
            <td>#{{ item.id }}</td>
            <td class="account-col">{{ item.username }}</td>
            <td class="name-col">{{ item.name }}</td>
            <td>
              <span class="role-badge" :class="item.roleKey">
                {{ formatRole(item.roleKey) }}
              </span>
            </td>
            <td>{{ item.phone || '-' }}</td>
            <td class="date-col">{{ formatDate(item.createTime) }}</td>
            <td>
              <div class="action-btns">
                <button class="btn-edit" @click="openModal(item)">编辑</button>
                <button class="btn-del" @click="triggerDelete(item)">删除</button>
              </div>
            </td>
          </tr>
        </tbody>
      </table>
      
      <div v-if="userList.length === 0" class="empty-state">
        没有找到符合条件的用户
      </div>
    </div>

    <!-- 1. 新增/编辑弹窗 (美化版) -->
    <Transition name="fade">
      <div v-if="showModal" class="modal-overlay" @click.self="closeModal">
        <div class="modal-card form-card">
          <!-- 顶部标题栏 -->
          <div class="modal-header">
            <div class="header-title">
              <span class="header-icon">{{ isEdit ? '✏️' : '🆕' }}</span>
              <h3>{{ isEdit ? '编辑用户信息' : '新增用户' }}</h3>
            </div>
            <button class="close-btn" @click="closeModal">×</button>
          </div>
          
          <div class="modal-body">
            <div class="form-section">
              <div class="form-row">
                <div class="form-item half">
                  <label>账号 <span class="required">*</span></label>
                  <input 
                    v-model="form.username" 
                    type="text" 
                    :disabled="isEdit" 
                    placeholder="请输入学号/工号"
                    :class="{ 'disabled-input': isEdit }"
                  >
                </div>
                <div class="form-item half">
                  <label>真实姓名 <span class="required">*</span></label>
                  <input v-model="form.name" type="text" placeholder="请输入姓名">
                </div>
              </div>

              <div class="form-item">
                <label>角色身份 <span class="required">*</span></label>
                <select v-model="form.roleKey" class="custom-select">
                  <option value="student">🎓 学生 (Student)</option>
                  <option value="coach">🏋️ 教练 (Coach)</option>
                  <option value="maintenance">🔧 维修人员 (Maintenance)</option>
                  <option value="admin">🛡️ 管理员 (Admin)</option>
                </select>
              </div>

              <div class="form-item">
                <label>联系电话</label>
                <input v-model="form.phone" type="text" placeholder="11位手机号">
              </div>

              <div class="form-item">
                <label>密码</label>
                <input 
                  v-model="form.password" 
                  type="password" 
                  :placeholder="isEdit ? '留空则不修改密码' : '设置初始密码'"
                  autocomplete="new-password"
                >
                <p v-if="!isEdit" class="hint">💡 默认建议: 123456</p>
                <p v-else class="hint">🔒 如需重置密码请在此输入新密码</p>
              </div>
            </div>
          </div>

          <div class="modal-footer">
            <button class="btn-cancel" @click="closeModal">取消</button>
            <button class="btn-submit" @click="submitForm">
              {{ isEdit ? '保存修改' : '立即创建' }}
            </button>
          </div>
        </div>
      </div>
    </Transition>

    <!-- 2. 删除确认弹窗 -->
    <Transition name="pop">
      <div v-if="deleteModal.visible" class="modal-overlay z-high">
        <div class="delete-confirm-card">
          <div class="warning-icon-wrapper">
            <span class="warning-icon">⚠️</span>
          </div>
          
          <h2 class="confirm-title">确认删除用户？</h2>
          
          <div class="confirm-content">
            <p>您即将删除用户 <span class="highlight-name">{{ deleteModal.data?.name }}</span> ({{ deleteModal.data?.username }})。</p>
            <p class="danger-text">此操作不可恢复，且该用户的所有历史预约记录也将被同步删除！</p>
          </div>

          <div class="confirm-actions">
            <button class="btn-secondary" @click="closeDeleteModal">取消</button>
            <button class="btn-danger" @click="confirmDelete" :disabled="deleteModal.submitting">
              {{ deleteModal.submitting ? '删除中...' : '确认删除' }}
            </button>
          </div>
        </div>
      </div>
    </Transition>

    <!-- 3. 操作成功提示弹窗 (新增) -->
    <Transition name="pop">
      <div v-if="successModal.visible" class="modal-overlay z-high">
        <div class="success-card">
          <div class="success-icon">🎉</div>
          <h3 class="success-title">{{ successModal.title }}</h3>
          <p class="success-desc">{{ successModal.desc }}</p>
          <button class="btn-ok" @click="successModal.visible = false">知道了</button>
        </div>
      </div>
    </Transition>

  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue';
import axios from 'axios';

const userList = ref([]);
const showModal = ref(false);
const isEdit = ref(false);
const filterRole = ref('all');
const searchName = ref('');

// 删除弹窗状态
const deleteModal = reactive({
  visible: false,
  submitting: false,
  data: null
});

// 成功弹窗状态
const successModal = reactive({
  visible: false,
  title: '',
  desc: ''
});

// 表单数据
const form = reactive({
  id: null,
  username: '',
  password: '',
  name: '',
  phone: '',
  roleKey: 'student'
});

const formatRole = (role) => {
  const map = { 
    'student': '学生', 
    'coach': '教练', 
    'maintenance': '维修人员', 
    'admin': '管理员' 
  };
  return map[role] || role;
};

const formatDate = (date) => {
  if (!date) return '-';
  return date.replace('T', ' ').substring(0, 10);
};

// 获取列表
const fetchUsers = async () => {
  try {
    const res = await axios.get('http://localhost:8080/api/user/list', {
      params: {
        name: searchName.value,
        role: filterRole.value
      }
    });
    if (res.data.code === '200') {
      userList.value = res.data.data;
    }
  } catch (e) {
    console.error(e);
  }
};

// 打开新增/编辑弹窗
const openModal = (item = null) => {
  if (item) {
    isEdit.value = true;
    form.id = item.id;
    form.username = item.username;
    form.name = item.name;
    form.phone = item.phone;
    form.roleKey = item.roleKey;
    form.password = ''; 
  } else {
    isEdit.value = false;
    form.id = null;
    form.username = '';
    form.name = '';
    form.phone = '';
    form.roleKey = 'student';
    form.password = '123456'; 
  }
  showModal.value = true;
};

const closeModal = () => {
  showModal.value = false;
};

// 提交表单
const submitForm = async () => {
  if (!form.username || !form.name) {
    alert('账号和姓名不能为空');
    return;
  }
  // 新增时必须有密码
  if (!isEdit.value && !form.password) {
    alert('新增用户必须设置密码');
    return;
  }

  const url = isEdit.value ? 'http://localhost:8080/api/user/update' : 'http://localhost:8080/api/user/add';
  
  try {
    const res = await axios.post(url, form);
    if (res.data.code === '200') {
      showModal.value = false;
      fetchUsers();
      
      // 显示美化后的成功弹窗
      successModal.title = isEdit.value ? '修改成功' : '新增成功';
      successModal.desc = `用户 "${form.name}" (${form.username}) 已成功保存到系统。`;
      successModal.visible = true;
    } else {
      alert(res.data.msg);
    }
  } catch (e) {
    alert('操作失败');
  }
};

// --- 删除逻辑 ---

const triggerDelete = (item) => {
  if (item.username === 'admin') {
    alert('系统管理员不可删除');
    return;
  }
  deleteModal.data = item;
  deleteModal.visible = true;
};

const closeDeleteModal = () => {
  deleteModal.visible = false;
  deleteModal.data = null;
};

const confirmDelete = async () => {
  if (!deleteModal.data) return;
  
  deleteModal.submitting = true;
  try {
    const res = await axios.post(`http://localhost:8080/api/user/delete/${deleteModal.data.id}`);
    if (res.data.code === '200') {
      closeDeleteModal();
      fetchUsers(); 
    } else {
      alert(res.data.msg);
    }
  } catch (e) {
    alert('删除失败，请检查网络');
  } finally {
    deleteModal.submitting = false;
  }
};

onMounted(() => {
  fetchUsers();
});
</script>

<style scoped>
.user-manage-container {
  padding: 20px;
  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, Helvetica, Arial, sans-serif;
}

.page-header {
  display: flex; justify-content: space-between; align-items: center; margin-bottom: 25px;
}
.page-header h2 { margin: 0 0 5px 0; color: #2c3e50; }
.page-header p { margin: 0; color: #7f8c8d; font-size: 14px; }

.btn-add {
  background: #42b983; color: white; border: none; padding: 10px 20px;
  border-radius: 8px; font-weight: bold; cursor: pointer; box-shadow: 0 4px 10px rgba(66, 185, 131, 0.3);
  transition: transform 0.2s;
}
.btn-add:hover { background: #3aa876; transform: translateY(-2px); }

/* 筛选工具栏 */
.toolbar {
  background: white; padding: 15px; border-radius: 12px; margin-bottom: 20px;
  display: flex; gap: 20px; align-items: center; box-shadow: 0 2px 8px rgba(0,0,0,0.03);
}
.filter-group { display: flex; gap: 15px; align-items: center; flex: 1; }
.filter-select {
  padding: 8px 12px; border: 1px solid #ddd; border-radius: 6px; color: #555;
}
.search-box { display: flex; border: 1px solid #ddd; border-radius: 6px; overflow: hidden; }
.search-box input { border: none; padding: 8px 12px; outline: none; width: 200px; }
.search-box button { background: #f5f5f5; border: none; padding: 0 15px; cursor: pointer; }
.search-box button:hover { background: #e0e0e0; }

/* 表格样式 */
.table-card {
  background: white; border-radius: 12px; padding: 20px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.05); overflow-x: auto;
}
.user-table { width: 100%; border-collapse: collapse; min-width: 800px; }
.user-table th { 
  text-align: left; padding: 15px; color: #95a5a6; font-weight: 500; 
  border-bottom: 1px solid #eee; font-size: 14px;
}
.user-table td { 
  padding: 15px; border-bottom: 1px solid #f9f9f9; font-size: 14px; color: #2c3e50;
}

.account-col { font-family: monospace; color: #555; }
.name-col { font-weight: bold; }
.date-col { color: #999; font-size: 13px; }

/* 角色标签 */
.role-badge { padding: 4px 10px; border-radius: 20px; font-size: 12px; font-weight: 500; }
.role-badge.student { background: #e6f7ff; color: #1890ff; }
.role-badge.coach { background: #fff7e6; color: #fa8c16; }
.role-badge.maintenance { background: #f9f0ff; color: #722ed1; }
.role-badge.admin { background: #f6ffed; color: #52c41a; }

.action-btns { display: flex; gap: 8px; }
.btn-edit { 
  background: #f0f5ff; color: #2f54eb; border: 1px solid #adc6ff; padding: 4px 12px; 
  border-radius: 4px; cursor: pointer; font-size: 12px; transition: all 0.2s;
}
.btn-del { 
  background: #fff1f0; color: #f5222d; border: 1px solid #ffa39e; padding: 4px 12px; 
  border-radius: 4px; cursor: pointer; font-size: 12px; transition: all 0.2s;
}
.btn-edit:hover { background: #d6e4ff; }
.btn-del:hover { background: #ffccc7; }
.empty-state { text-align: center; padding: 40px; color: #999; }

/* 通用模态框遮罩 */
.modal-overlay {
  position: fixed; top: 0; left: 0; width: 100%; height: 100%;
  background: rgba(0,0,0,0.5); display: flex; justify-content: center; align-items: center; z-index: 2000;
  backdrop-filter: blur(2px);
}
.z-high { z-index: 2100; }

/* ================= 1. 新增/编辑表单弹窗样式 ================= */
.form-card {
  background: white; width: 500px; border-radius: 16px; box-shadow: 0 15px 40px rgba(0,0,0,0.15);
  animation: slide-down 0.3s ease; overflow: hidden;
}

.modal-header {
  padding: 20px 25px; border-bottom: 1px solid #f0f0f0; background: #fafafa;
  display: flex; justify-content: space-between; align-items: center;
}
.header-title { display: flex; align-items: center; gap: 10px; }
.header-icon { font-size: 24px; }
.modal-header h3 { margin: 0; color: #2c3e50; font-size: 18px; font-weight: bold; }
.close-btn { background: none; border: none; font-size: 24px; color: #999; cursor: pointer; transition: color 0.2s; }
.close-btn:hover { color: #333; }

.modal-body { padding: 25px 30px; }

.form-section { display: flex; flex-direction: column; gap: 18px; }
.form-row { display: flex; gap: 20px; }
.form-item { display: flex; flex-direction: column; gap: 8px; }
.form-item.half { flex: 1; }

.form-item label { color: #475569; font-size: 14px; font-weight: 500; }
.required { color: #ff4d4f; margin-left: 4px; }

/* 输入框美化 */
.form-item input, .custom-select {
  padding: 12px 15px; border: 1px solid #e2e8f0; border-radius: 8px;
  font-size: 14px; color: #334155; transition: border-color 0.2s, box-shadow 0.2s;
  background: #fff;
}
.form-item input:focus, .custom-select:focus {
  border-color: #42b983; outline: none; box-shadow: 0 0 0 3px rgba(66, 185, 131, 0.1);
}
.disabled-input { background-color: #f1f5f9; cursor: not-allowed; color: #94a3b8; }

.hint { font-size: 12px; color: #94a3b8; margin: 5px 0 0; }

.modal-footer {
  padding: 20px 30px; border-top: 1px solid #f0f0f0; background: #fff;
  display: flex; justify-content: flex-end; gap: 12px; border-radius: 0 0 16px 16px;
}

.btn-cancel {
  padding: 10px 24px; border-radius: 8px; border: 1px solid #e2e8f0;
  background: white; color: #64748b; font-weight: 600; cursor: pointer;
  transition: all 0.2s;
}
.btn-cancel:hover { background: #f8fafc; border-color: #cbd5e1; }

.btn-submit {
  padding: 10px 24px; border-radius: 8px; border: none;
  background: #42b983; color: white; font-weight: 600; cursor: pointer;
  box-shadow: 0 4px 12px rgba(66, 185, 131, 0.3); transition: all 0.2s;
}
.btn-submit:hover { background: #3aa876; transform: translateY(-1px); }

/* ================= 2. 删除确认弹窗样式 ================= */
.delete-confirm-card {
  background: white; width: 340px; border-radius: 16px; padding: 30px 25px;
  text-align: center; box-shadow: 0 20px 40px rgba(0,0,0,0.2);
  animation: pop-in 0.3s cubic-bezier(0.18, 0.89, 0.32, 1.28);
}
.warning-icon-wrapper {
  width: 60px; height: 60px; background: #fff1f0; border-radius: 50%;
  display: flex; align-items: center; justify-content: center;
  margin: 0 auto 15px;
}
.warning-icon { font-size: 32px; animation: shake 0.5s ease-in-out; }
.confirm-title { font-size: 20px; color: #2c3e50; margin-bottom: 10px; font-weight: bold; }
.confirm-content { margin-bottom: 25px; font-size: 14px; color: #666; line-height: 1.6; }
.highlight-name { color: #2c3e50; font-weight: bold; background: #f5f5f5; padding: 2px 6px; border-radius: 4px; }
.danger-text { color: #ff4d4f; margin-top: 8px; font-size: 13px; }
.confirm-actions { display: flex; gap: 12px; }
.btn-secondary { 
  flex: 1; padding: 12px; border-radius: 8px; border: 1px solid #e0e0e0; 
  background: white; color: #666; font-weight: 600; cursor: pointer; transition: all 0.2s;
}
.btn-secondary:hover { background: #f5f5f5; }
.btn-danger {
  flex: 1; padding: 12px; border-radius: 8px; border: none;
  background: #ff4d4f; color: white; font-weight: 600; cursor: pointer;
  box-shadow: 0 4px 12px rgba(255, 77, 79, 0.3); transition: all 0.2s;
}
.btn-danger:hover { background: #ff7875; }
.btn-danger:disabled { opacity: 0.7; cursor: not-allowed; }

/* ================= 3. 成功提示弹窗样式 ================= */
.success-card {
  background: white; width: 320px; padding: 30px; border-radius: 20px;
  text-align: center; box-shadow: 0 15px 40px rgba(0,0,0,0.2);
  animation: pop-in 0.3s cubic-bezier(0.18, 0.89, 0.32, 1.28);
}
.success-icon { font-size: 50px; margin-bottom: 15px; animation: bounce 0.5s; }
.success-title { font-size: 20px; color: #2c3e50; margin-bottom: 10px; font-weight: bold; }
.success-desc { color: #7f8c8d; font-size: 14px; margin-bottom: 25px; line-height: 1.5; }
.btn-ok { 
  background: #42b983; color: white; border: none; padding: 10px 35px; 
  border-radius: 25px; font-weight: bold; cursor: pointer; transition: transform 0.1s; 
  box-shadow: 0 4px 12px rgba(66, 185, 131, 0.3);
}
.btn-ok:active { transform: scale(0.95); }

/* 动画定义 */
@keyframes slide-down { from { opacity: 0; transform: translateY(-20px); } to { opacity: 1; transform: translateY(0); } }
@keyframes pop-in { from { opacity: 0; transform: scale(0.9); } to { opacity: 1; transform: scale(1); } }
@keyframes shake { 0%, 100% { transform: rotate(0deg); } 25% { transform: rotate(-10deg); } 75% { transform: rotate(10deg); } }
@keyframes bounce { 0%, 20%, 50%, 80%, 100% {transform: translateY(0);} 40% {transform: translateY(-20px);} 60% {transform: translateY(-10px);} }

.fade-enter-active, .fade-leave-active { transition: opacity 0.3s; }
.fade-enter-from, .fade-leave-to { opacity: 0; }
.pop-enter-active, .pop-leave-active { transition: opacity 0.3s, transform 0.3s; }
.pop-enter-from, .pop-leave-to { opacity: 0; transform: scale(0.9); }
</style>
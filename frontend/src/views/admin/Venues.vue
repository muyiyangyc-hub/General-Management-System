<template>
  <div class="venue-manage-container">
    <div class="page-header">
      <div class="header-left">
        <h2>🏟️ 场地设施管理</h2>
        <p>管理全馆运动场地信息、价格及开放状态</p>
      </div>
      <button class="btn-add" @click="openFormModal()">+ 新增场地</button>
    </div>

    <!-- 场地列表表格 -->
    <div class="table-card">
      <div class="table-scroll-wrapper">
        <table class="venue-table">
          <thead>
            <tr>
              <th width="80">ID</th>
              <th>场地名称</th>
              <th>类型</th>
              <th>容纳人数</th>
              <th>价格/小时</th>
              <th>当前状态</th>
              <th width="180">操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="item in venueList" :key="item.id">
              <td>#{{ item.id }}</td>
              <td class="name-col">{{ item.name }}</td>
              <td>
                  <!-- 类型标签: 动态绑定 class -->
                  <span class="type-badge" :class="item.type">
                    {{ formatType(item.type) }}
                  </span>
              </td>
              <td>{{ item.capacity }} 人</td>
              <td class="price-col">￥{{ item.price }}</td>
              <td>
                <span class="status-tag" :class="item.status === 1 ? 'open' : 'closed'">
                  {{ item.status === 1 ? '开放中' : '维护中' }}
                </span>
              </td>
              <td>
                <div class="action-btns">
                  <button class="btn-edit" @click="openFormModal(item)">
                    ✏️ 编辑
                  </button>
                  <button class="btn-del" @click="openDeleteConfirm(item)">
                    🗑️ 删除
                  </button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
        
        <div v-if="venueList.length === 0" class="empty-state">
          暂无场地数据，请点击右上角新增
        </div>
      </div>
    </div>

    <!-- 1. 新增/编辑表单弹窗 -->
    <Transition name="fade">
      <div v-if="showFormModal" class="modal-overlay" @click.self="closeFormModal">
        <div class="modal-card form-card">
          <div class="modal-header">
            <div class="header-title">
              <span class="header-icon">{{ isEdit ? '✏️' : '🆕' }}</span>
              <h3>{{ isEdit ? '编辑场地信息' : '新增场地' }}</h3>
            </div>
            <button class="close-btn" @click="closeFormModal">×</button>
          </div>
          
          <div class="modal-body">
            <div class="form-item">
              <label>场地名称</label>
              <input v-model="form.name" type="text" placeholder="例如：北区羽毛球馆">
            </div>

            <div class="form-item">
              <label>运动类型</label>
              <select v-model="form.type">
                <option value="basketball">篮球</option>
                <option value="badminton">羽毛球</option>
                <option value="tennis">网球</option>
                <option value="pingpong">乒乓球</option>
                <option value="volleyball">排球</option>
                <option value="studio">多功能操房</option>
                <option value="gym">健身房</option>
              </select>
            </div>

            <div class="form-row">
              <div class="form-item half">
                <label>容纳人数</label>
                <input v-model.number="form.capacity" type="number" placeholder="20">
              </div>
              <div class="form-item half">
                <label>时租价格 (元)</label>
                <input v-model.number="form.price" type="number" placeholder="0.00">
              </div>
            </div>

            <div class="form-item">
               <label>开放状态</label>
               <div class="radio-group">
                  <label class="radio-label">
                    <input type="radio" v-model="form.status" :value="1"> 
                    <span class="radio-text">🟢 正常开放</span>
                  </label>
                  <label class="radio-label">
                    <input type="radio" v-model="form.status" :value="0"> 
                    <span class="radio-text">🔴 暂停维护</span>
                  </label>
               </div>
            </div>

            <div class="form-item">
              <label>场地描述</label>
              <textarea v-model="form.description" rows="3" placeholder="描述场地设施、位置等信息..."></textarea>
            </div>
          </div>

          <div class="modal-footer">
            <button class="btn-cancel" @click="closeFormModal">取消</button>
            <button class="btn-submit" @click="submitForm">保存提交</button>
          </div>
        </div>
      </div>
    </Transition>

    <!-- 2. 操作成功提示弹窗 -->
    <Transition name="pop">
      <div v-if="successState.visible" class="modal-overlay z-high">
        <div class="success-card">
          <div class="success-icon">🎉</div>
          <h3 class="success-title">{{ successState.title }}</h3>
          <p class="success-desc">{{ successState.desc }}</p>
          <button class="btn-ok" @click="successState.visible = false">知道了</button>
        </div>
      </div>
    </Transition>

    <!-- 3. 删除确认弹窗 -->
    <Transition name="pop">
      <div v-if="deleteState.visible" class="modal-overlay z-high">
        <div class="delete-card">
          <div class="delete-icon">⚠️</div>
          <h3 class="delete-title">确认删除？</h3>
          <p class="delete-desc">
            您确定要删除 <span class="highlight">{{ deleteState.item?.name }}</span> 吗？<br>
            此操作不可恢复，且可能影响历史订单数据。
          </p>
          <div class="delete-actions">
            <button class="btn-cancel" @click="deleteState.visible = false">取消</button>
            <button class="btn-confirm-del" @click="confirmDelete">确认删除</button>
          </div>
        </div>
      </div>
    </Transition>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue';
import axios from 'axios';

const venueList = ref([]);
const showFormModal = ref(false);
const isEdit = ref(false);

const successState = reactive({
  visible: false,
  title: '',
  desc: ''
});

const deleteState = reactive({
  visible: false,
  item: null
});

const form = reactive({
  id: null,
  name: '',
  type: 'basketball',
  capacity: 20,
  price: 0,
  status: 1,
  description: ''
});

const formatType = (type) => {
  const map = { 
    'basketball': '篮球', 'badminton': '羽毛球', 'tennis': '网球',
    'pingpong': '乒乓球', 'volleyball': '排球', 'studio': '操房', 'gym': '健身房'
  };
  return map[type] || '其他';
};

const fetchVenues = async () => {
  try {
    const res = await axios.get('http://localhost:8080/api/venue/all');
    if (res.data.code === '200') {
      venueList.value = res.data.data;
    }
  } catch (e) {
    console.error(e);
  }
};

const openFormModal = (item = null) => {
  if (item) {
    isEdit.value = true;
    Object.assign(form, item);
  } else {
    isEdit.value = false;
    form.id = null;
    form.name = '';
    form.type = 'basketball';
    form.capacity = 20;
    form.price = 0;
    form.status = 1;
    form.description = '';
  }
  showFormModal.value = true;
};

const closeFormModal = () => {
  showFormModal.value = false;
};

const openDeleteConfirm = (item) => {
  deleteState.item = item;
  deleteState.visible = true;
};

const submitForm = async () => {
  if (!form.name) {
    alert('场地名称不能为空');
    return;
  }

  const url = isEdit.value ? 'http://localhost:8080/api/venue/update' : 'http://localhost:8080/api/venue/add';
  
  try {
    const res = await axios.post(url, form);
    if (res.data.code === '200') {
      showFormModal.value = false;
      fetchVenues();
      showSuccessModal(isEdit.value ? '修改成功' : '新增成功', `场地 "${form.name}" 信息已更新`);
    } else {
      alert(res.data.msg);
    }
  } catch (e) {
    alert('操作失败');
  }
};

const confirmDelete = async () => {
  if (!deleteState.item) return;
  
  try {
    const res = await axios.post(`http://localhost:8080/api/venue/delete/${deleteState.item.id}`);
    if (res.data.code === '200') {
      deleteState.visible = false;
      fetchVenues();
      showSuccessModal('删除成功', '该场地已从系统中移除');
    } else {
      alert(res.data.msg);
    }
  } catch (e) {
    alert('删除失败');
  }
};

const showSuccessModal = (title, desc) => {
  successState.title = title;
  successState.desc = desc;
  successState.visible = true;
};

onMounted(() => {
  fetchVenues();
});
</script>

<style scoped>
.venue-manage-container {
  padding: 20px;
  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, Helvetica, Arial, sans-serif;
}

.page-header {
  display: flex; justify-content: space-between; align-items: center;
  margin-bottom: 25px;
}
.page-header h2 { margin: 0 0 5px 0; color: #2c3e50; }
.page-header p { margin: 0; color: #7f8c8d; font-size: 14px; }

.btn-add {
  background: #42b983; color: white; border: none; padding: 10px 20px;
  border-radius: 8px; font-weight: bold; cursor: pointer; box-shadow: 0 4px 10px rgba(66, 185, 131, 0.3);
  transition: transform 0.2s;
}
.btn-add:hover { background: #3aa876; transform: translateY(-2px); }

.table-card {
  background: white; border-radius: 12px; padding: 20px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.05); 
}

.table-scroll-wrapper { overflow-x: auto; width: 100%; }

.venue-table { width: 100%; border-collapse: collapse; min-width: 900px; }
.venue-table th { 
  text-align: left; padding: 15px; color: #95a5a6; font-weight: 500; 
  border-bottom: 1px solid #eee; font-size: 14px; white-space: nowrap;
}
.venue-table td { 
  padding: 15px; border-bottom: 1px solid #f9f9f9; font-size: 14px; color: #2c3e50; vertical-align: middle;
}

.name-col { font-weight: bold; font-size: 15px; }
.price-col { color: #ff6600; font-weight: bold; }

/* 状态标签 */
.status-tag { padding: 4px 10px; border-radius: 4px; font-size: 12px; display: inline-block; }
.status-tag.open { background: #e6fffa; color: #2ecc71; border: 1px solid #b7eb8f; }
.status-tag.closed { background: #fff1f0; color: #e74c3c; border: 1px solid #ffa39e; }

/* 核心修改：补充网球、排球、操房、健身房的颜色 */
.type-badge { padding: 3px 8px; border-radius: 4px; font-size: 12px; background: #f0f2f5; color: #666; display: inline-block; }
.type-badge.basketball { background: #fff3e0; color: #f39c12; }
.type-badge.badminton { background: #e8f5e9; color: #27ae60; }
.type-badge.pingpong { background: #fce4ec; color: #e91e63; }
.type-badge.tennis { background: #e3f2fd; color: #3498db; }  /* 蓝色系 */
.type-badge.volleyball { background: #fff9c4; color: #f57f17; } /* 黄色系 */
.type-badge.studio { background: #f3e5f5; color: #8e44ad; }    /* 紫色系 */
.type-badge.gym { background: #eceff1; color: #546e7a; }       /* 灰色系 */

.action-btns { display: flex; gap: 8px; }
.btn-edit { 
  background: #1890ff; color: white; border: none; padding: 6px 12px; 
  border-radius: 6px; cursor: pointer; font-size: 12px; font-weight: bold;
  transition: opacity 0.2s;
}
.btn-del { 
  background: #ff4d4f; color: white; border: none; padding: 6px 12px; 
  border-radius: 6px; cursor: pointer; font-size: 12px; font-weight: bold;
  transition: opacity 0.2s;
}
.btn-edit:hover, .btn-del:hover { opacity: 0.8; }

.empty-state { text-align: center; padding: 40px; color: #999; }

/* 模态框通用样式 */
.modal-overlay {
  position: fixed; top: 0; left: 0; width: 100%; height: 100%;
  background: rgba(0,0,0,0.5); display: flex; justify-content: center; align-items: center; z-index: 2000;
  backdrop-filter: blur(3px);
}
.z-high { z-index: 2100; }

/* 表单弹窗 */
.form-card {
  background: white; width: 500px; border-radius: 16px; box-shadow: 0 15px 40px rgba(0,0,0,0.15);
  animation: slide-down 0.3s ease; overflow: hidden;
}
.modal-header { padding: 20px 25px; border-bottom: 1px solid #f0f0f0; background: #fafafa; display: flex; justify-content: space-between; align-items: center; }
.header-title { display: flex; align-items: center; gap: 10px; }
.header-icon { font-size: 24px; }
.modal-header h3 { margin: 0; color: #2c3e50; font-size: 18px; font-weight: bold; }
.close-btn { background: none; border: none; font-size: 24px; color: #999; cursor: pointer; transition: color 0.2s; }
.close-btn:hover { color: #333; }

.modal-body { padding: 25px 30px; }

.form-item { margin-bottom: 15px; }
.form-item label { display: block; margin-bottom: 5px; color: #666; font-size: 14px; }
.form-item input, .form-item select, .form-item textarea {
  width: 100%; padding: 10px; border: 1px solid #ddd; border-radius: 6px; font-size: 14px;
}
.form-row { display: flex; gap: 20px; }
.form-item.half { flex: 1; }

.radio-group { display: flex; gap: 20px; padding-top: 5px; }
.radio-label { display: flex; align-items: center; cursor: pointer; }
.radio-text { margin-left: 5px; font-size: 14px; }

.modal-footer {
  padding: 20px 30px; border-top: 1px solid #f0f0f0; background: #fff;
  display: flex; justify-content: flex-end; gap: 12px; border-radius: 0 0 16px 16px;
}
.btn-cancel { padding: 10px 24px; border-radius: 8px; border: 1px solid #e2e8f0; background: white; color: #64748b; font-weight: 600; cursor: pointer; transition: all 0.2s; }
.btn-cancel:hover { background: #f8fafc; border-color: #cbd5e1; }
.btn-submit { padding: 10px 24px; border-radius: 8px; border: none; background: #42b983; color: white; font-weight: 600; cursor: pointer; box-shadow: 0 4px 12px rgba(66, 185, 131, 0.3); transition: all 0.2s; }
.btn-submit:hover { background: #3aa876; transform: translateY(-1px); }

/* 成功弹窗 */
.success-card {
  background: white; width: 320px; padding: 30px; border-radius: 20px;
  text-align: center; box-shadow: 0 15px 40px rgba(0,0,0,0.2);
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

/* 删除确认弹窗 */
.delete-card {
  background: white; width: 340px; padding: 30px; border-radius: 20px;
  text-align: center; box-shadow: 0 15px 40px rgba(0,0,0,0.2);
}
.delete-icon { font-size: 50px; margin-bottom: 15px; }
.delete-title { font-size: 20px; color: #2c3e50; margin-bottom: 10px; font-weight: bold; }
.delete-desc { color: #7f8c8d; font-size: 14px; margin-bottom: 25px; line-height: 1.5; }
.highlight { color: #ff4d4f; font-weight: bold; padding: 0 4px; }
.delete-actions { display: flex; gap: 12px; }
.btn-confirm-del { flex: 1; padding: 12px; border-radius: 10px; font-weight: bold; cursor: pointer; font-size: 14px; background: #ff4d4f; color: white; border: none; box-shadow: 0 4px 12px rgba(255, 77, 79, 0.3); }
.btn-confirm-del:hover { background: #ff7875; }

/* 动画定义 */
@keyframes slide-down { from { opacity: 0; transform: translateY(-20px); } to { opacity: 1; transform: translateY(0); } }
@keyframes bounce { 0%, 20%, 50%, 80%, 100% {transform: translateY(0);} 40% {transform: translateY(-20px);} 60% {transform: translateY(-10px);} }

.fade-enter-active, .fade-leave-active { transition: opacity 0.3s; }
.fade-enter-from, .fade-leave-to { opacity: 0; }
.pop-enter-active, .pop-leave-active { transition: opacity 0.3s, transform 0.3s cubic-bezier(0.175, 0.885, 0.32, 1.275); }
.pop-enter-from, .pop-leave-to { opacity: 0; transform: scale(0.9); }
</style>
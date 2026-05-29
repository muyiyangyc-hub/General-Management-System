<template>
  <div class="personal-container">
    <!-- 顶部个人信息卡片 -->
    <div class="profile-header">
      <div class="profile-content">
        <!-- 头像区域 -->
        <div class="avatar-group" @click="triggerAvatarUpload">
          <div class="avatar-wrapper">
            <img 
              v-if="user.avatar" 
              :src="user.avatar" 
              class="avatar-img" 
              alt="Avatar" 
            />
            <div v-else class="avatar-placeholder">
              {{ user.name ? user.name.charAt(0).toUpperCase() : 'U' }}
            </div>
            <!-- 悬浮遮罩 -->
            <div class="avatar-overlay">
              <span class="camera-icon">📷</span>
            </div>
          </div>
          <div class="avatar-tip">点击更换头像</div>
        </div>
        <!-- 隐藏的文件上传 Input -->
        <input 
          type="file" 
          ref="fileInputRef" 
          accept="image/*" 
          style="display: none" 
          @change="handleAvatarUpload" 
        />

        <!-- 用户信息 -->
        <div class="user-details">
          <div class="name-block">
            <h2 class="username">{{ user.name || user.username }}</h2>
            <span class="role-badge">学生用户</span>
          </div>
          <div class="info-grid">
            <div class="info-item">
              <span class="label">学号/工号：</span>
              <span class="value">{{ user.username }}</span>
            </div>
            <div class="info-item">
              <span class="label">手机号码：</span>
              <span class="value">{{ user.phone || '未绑定' }}</span>
            </div>
          </div>
          <button class="btn-edit" @click="openEditProfileModal">
            ✏️ 修改个人资料
          </button>
        </div>
      </div>

      <!-- 数据统计条 -->
      <div class="stats-bar">
        <div class="stat-box">
          <div class="stat-value money">
            <span class="currency">¥</span>{{ user.balance || 0 }}
          </div>
          <div class="stat-label">账户余额</div>
          <button class="btn-mini-recharge" @click="openRechargeModal">充值</button>
        </div>
        <div class="stat-divider"></div>
        <div class="stat-box">
          <div class="stat-value">{{ myCourses.length }}</div>
          <div class="stat-label">我的课程</div>
        </div>
        <div class="stat-divider"></div>
        <div class="stat-box">
          <div class="stat-value">{{ myBookings.length }}</div>
          <div class="stat-label">预约记录</div>
        </div>
      </div>
    </div>

    <!-- 内容区域 -->
    <div class="main-content">
      <!-- 选项卡 -->
      <div class="tabs-wrapper">
        <div 
          class="tab-item" 
          :class="{ active: activeTab === 'course' }"
          @click="activeTab = 'course'"
        >
          我的课程
        </div>
        <div 
          class="tab-item" 
          :class="{ active: activeTab === 'booking' }"
          @click="activeTab = 'booking'"
        >
          场地预约
        </div>
      </div>

      <!-- 1. 我的课程列表 -->
      <div v-if="activeTab === 'course'" class="list-section">
        <div v-if="loading" class="loading-state">
          <div class="spinner"></div> 加载中...
        </div>
        <div v-else-if="myCourses.length === 0" class="empty-state">
          <div class="empty-icon">📚</div>
          <p>暂无报名课程，快去选课中心看看吧</p>
          <button class="btn-go" @click="$router.push('/student/courses')">去选课</button>
        </div>
        
        <div v-else class="card-grid">
          <div v-for="item in myCourses" :key="item.orderId" class="data-card">
            <div class="card-top">
              <h3 class="card-title">{{ item.course.title || item.course.courseName }}</h3>
              <span class="status-tag" :class="getStatusClass(item.status)">
                {{ getStatusText(item.status) }}
              </span>
            </div>
            <div class="card-body">
              <div class="info-row">
                <span class="icon">📅</span> 
                <span>{{ formatDate(item.course.startTime) }}</span>
              </div>
              <div class="info-row">
                <span class="icon">⏱️</span> 
                <span>{{ item.course.duration || 60 }}分钟</span>
              </div>
              <div class="info-row">
                <span class="icon">💰</span> 
                <span>实付: ¥{{ item.course.price }}</span>
              </div>
            </div>
            <div class="card-action">
              <button 
                v-if="item.status === 1" 
                class="btn-outline danger"
                @click="openRefundModal(item)"
              >
                申请退课
              </button>
              <span v-else-if="item.status === 2" class="audit-text">
                ⏳ 退款审核中
              </span>
            </div>
          </div>
        </div>
      </div>

      <!-- 2. 场地预约列表 -->
      <div v-if="activeTab === 'booking'" class="list-section">
        <div v-if="loading" class="loading-state">
          <div class="spinner"></div> 加载中...
        </div>
        <div v-else-if="myBookings.length === 0" class="empty-state">
          <div class="empty-icon">📅</div>
          <p>暂无预约记录</p>
          <button class="btn-go" @click="$router.push('/student/booking')">去预约</button>
        </div>

        <div v-else class="card-grid">
          <div v-for="item in myBookings" :key="item.id" class="data-card">
            <div class="card-top">
              <h3 class="card-title">
                <span class="venue-emoji">{{ getVenueEmoji(getVenueName(item)) }}</span>
                {{ getVenueName(item) }}
              </h3>
              
              <span class="status-tag" :class="getBookingStatusClass(item)">
                {{ getBookingStatusText(item) }}
              </span>
            </div>
            <div class="card-body">
              <div class="info-row">
                <span class="icon">🗓️</span> 
                <span>{{ item.bookingDate }}</span>
              </div>
              <div class="info-row">
                <span class="icon">{{ getVenueEmoji(getVenueName(item)) }}</span> 
                <span>{{ formatTime(item.startTime) }} - {{ formatTime(item.endTime) }}</span>
              </div>
              <div class="info-row" v-if="item.remark">
                <span class="icon">{{ getVenueEmoji(getVenueName(item)) }}</span> 
                <span class="remark-text">{{ item.remark }}</span>
              </div>
            </div>
            <div class="card-action">
              <!-- 取消按钮：仅限未过期且未取消的订单 -->
              <button 
                v-if="(item.status === 0 || item.status === 1) && !isExpired(item)" 
                class="btn-outline gray"
                @click="openCancelBookingModal(item)"
              >
                取消预约
              </button>
              
              <!-- 删除按钮 -->
              <button 
                v-if="canDelete(item)"
                class="btn-text delete-btn"
                @click="openDeleteConfirmModal(item.id)"
              >
                🗑️ 删除记录
              </button>
              
              <span v-if="item.status === 1 && isExpired(item) && !canDelete(item)" class="expired-text">
                🏁 已完成
              </span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 弹窗 1：修改个人信息 -->
    <Transition name="fade">
      <div v-if="showEditProfile" class="modal-overlay" @click.self="showEditProfile = false">
        <div class="modal-card" @click.stop>
          <div class="modal-header">
            <h3>修改个人信息</h3>
            <button class="close-btn" @click="showEditProfile = false">×</button>
          </div>
          <div class="modal-body">
            <div class="form-item">
              <label>姓名</label>
              <input v-model="profileForm.name" type="text" placeholder="您的真实姓名" />
            </div>
            <div class="form-item">
              <label>手机号</label>
              <input v-model="profileForm.phone" type="text" placeholder="联系电话" />
            </div>
            <div class="form-item">
              <label>新密码</label>
              <input v-model="profileForm.password" type="password" placeholder="留空则不修改密码" />
            </div>
          </div>
          <div class="modal-footer">
            <button class="btn-cancel" @click="showEditProfile = false">取消</button>
            <button class="btn-confirm" @click="submitProfile" :disabled="submitting">
              {{ submitting ? '保存中...' : '保存' }}
            </button>
          </div>
        </div>
      </div>
    </Transition>

    <!-- 弹窗 2：充值 -->
    <Transition name="fade">
      <div v-if="showRecharge" class="modal-overlay" @click.self="showRecharge = false">
        <div class="modal-card" @click.stop>
          <div class="modal-header">
            <h3>账户充值</h3>
            <button class="close-btn" @click="showRecharge = false">×</button>
          </div>
          <div class="modal-body">
            <div class="balance-display">
              <span class="label">当前余额</span>
              <span class="amount">¥{{ user.balance || 0 }}</span>
            </div>
            <div class="amount-grid">
              <div 
                v-for="amount in [50, 100, 200, 500]" 
                :key="amount"
                class="amount-item"
                :class="{ active: rechargeAmount === amount }"
                @click="rechargeAmount = amount"
              >
                ¥{{ amount }}
              </div>
            </div>
            <div class="form-item custom-money">
              <label>自定义金额</label>
              <input 
                v-model="rechargeAmount" 
                type="number" 
                min="1" 
                placeholder="输入金额" 
                @click.stop 
              />
            </div>
          </div>
          <div class="modal-footer">
            <button class="btn-cancel" @click="showRecharge = false">取消</button>
            <button class="btn-confirm recharge-btn" @click="submitRecharge" :disabled="submitting">
              {{ submitting ? '支付中...' : '确认充值' }}
            </button>
          </div>
        </div>
      </div>
    </Transition>

    <!-- 弹窗 3：申请退课 -->
    <Transition name="fade">
      <div v-if="showRefundInput" class="modal-overlay" @click.self="showRefundInput = false">
        <div class="modal-card" @click.stop>
          <div class="modal-header"><h3>申请退课</h3></div>
          <div class="modal-body">
            <p class="tip-text">请填写退课原因，提交后等待审核。</p>
            <textarea v-model="refundReason" rows="3" class="input-area" placeholder="请输入原因..."></textarea>
          </div>
          <div class="modal-footer">
            <button class="btn-cancel" @click="showRefundInput = false">取消</button>
            <button class="btn-confirm" @click="submitRefund" :disabled="submitting">提交</button>
          </div>
        </div>
      </div>
    </Transition>

    <!-- 弹窗 4：取消预约确认 -->
    <Transition name="fade">
      <div v-if="showCancelBookingModal" class="modal-overlay" @click.self="closeCancelBookingModal">
        <div class="modal-card" @click.stop>
          <div class="modal-header"><h3>取消预约</h3></div>
          <div class="modal-body">
            <p>确定要取消 <strong>{{ getVenueName(currentCancelItem) }}</strong> 的预约吗？</p>
            <p class="tip-text red">取消操作无法撤销，该时段将释放给其他用户。</p>
          </div>
          <div class="modal-footer">
            <button class="btn-cancel" @click="closeCancelBookingModal">暂不取消</button>
            <button class="btn-confirm danger" @click="confirmCancelBooking" :disabled="submitting">确认取消</button>
          </div>
        </div>
      </div>
    </Transition>

    <!-- 弹窗 6：删除记录确认 -->
    <Transition name="fade">
      <div v-if="showDeleteConfirmModal" class="modal-overlay" @click.self="showDeleteConfirmModal = false">
        <div class="modal-card" @click.stop>
          <div class="modal-header"><h3>删除记录</h3></div>
          <div class="modal-body">
            <p>确定要删除这条预约记录吗？</p>
            <p class="tip-text">删除后将无法查看此条历史记录。</p>
          </div>
          <div class="modal-footer">
            <button class="btn-cancel" @click="showDeleteConfirmModal = false">取消</button>
            <button class="btn-confirm danger" @click="confirmDeleteBooking" :disabled="submitting">确认删除</button>
          </div>
        </div>
      </div>
    </Transition>

    <!-- 弹窗 5：统一成功反馈 -->
    <Transition name="pop-up">
      <div v-if="showSuccessModal" class="modal-overlay" @click.self="closeSuccessModal">
        <div class="success-card" @click.stop>
          <div class="card-top-line"></div>
          <div class="success-icon-box">
            <div class="paper-plane">{{ successModalContent.icon || '🎉' }}</div>
          </div>
          <h2 class="success-title">{{ successModalContent.title }}</h2>
          <p class="success-subtitle">{{ successModalContent.desc }}</p>
          <button class="btn-done" @click="closeSuccessModal">我知道了</button>
        </div>
      </div>
    </Transition>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue';
import request from '@/utils/request';
// 引入 Element Plus 的美化弹窗组件
import { ElMessageBox, ElMessage } from 'element-plus';

const user = ref(JSON.parse(localStorage.getItem('user') || '{}'));
const activeTab = ref('course');
const loading = ref(false);
const submitting = ref(false);

const myCourses = ref([]);
const myBookings = ref([]);
const venueList = ref([]);
const fileInputRef = ref(null);

const showEditProfile = ref(false);
const profileForm = reactive({ name: '', phone: '', password: '' });
const showRecharge = ref(false);
const rechargeAmount = ref(100);
const showRefundInput = ref(false);
const currentRefundItem = ref(null);
const refundReason = ref('');
const showCancelBookingModal = ref(false);
const currentCancelItem = ref(null);
const showSuccessModal = ref(false);
const successModalContent = reactive({ title: '', desc: '', icon: '✅' });

const showDeleteConfirmModal = ref(false);
const currentDeleteId = ref(null);

const fetchData = async () => {
  loading.value = true;
  try {
    const userRes = await request.get('/api/user/' + user.value.id);
    if (userRes.code === '200') {
      user.value = userRes.data;
      localStorage.setItem('user', JSON.stringify(user.value));
    }
    const [res1, res2, res3] = await Promise.all([
      request.get('/api/course/my', { params: { studentId: user.value.id } }),
      request.get('/api/booking/my', { params: { userId: user.value.id } }),
      request.get('/api/venue/list')
    ]);
    if (res1.code === '200') myCourses.value = res1.data;
    if (res2.code === '200') myBookings.value = res2.data;
    if (res3.code === '200') venueList.value = res3.data;
  } catch (error) {
    console.error(error);
  } finally {
    loading.value = false;
  }
};

const getVenueName = (item) => {
  if (!item) return '';
  if (item.venueName) return item.venueName;
  const venue = venueList.value.find(v => v.id === item.venueId);
  return venue ? venue.name : '未知场馆';
};

const getVenueEmoji = (venueName) => {
  if (!venueName) return '🏟️';
  if (venueName.includes('篮球')) return '🏀';
  if (venueName.includes('羽毛球')) return '🏸';
  if (venueName.includes('网球')) return '🎾';
  if (venueName.includes('乒乓')) return '🏓';
  if (venueName.includes('排球')) return '🏐';
  if (venueName.includes('操房') || venueName.includes('瑜伽')) return '🧘';
  if (venueName.includes('游泳') || venueName.includes('水')) return '🏊';
  if (venueName.includes('冰') || venueName.includes('雪')) return '⛸️';
  if (venueName.includes('足球') || venueName.includes('室外')) return '⚽';
  return '🏟️';
};

const isExpired = (item) => {
  if (!item || !item.bookingDate || !item.endTime) return false;
  const timeStr = item.endTime.length === 5 ? item.endTime + ':00' : item.endTime;
  const dtStr = `${item.bookingDate}T${timeStr}`;
  const endTime = new Date(dtStr);
  return new Date() > endTime;
};

const canDelete = (item) => {
  if (item.status === 2 || item.status === 3) return true;
  if (item.status === 1 && isExpired(item)) return true;
  return false;
};

const triggerAvatarUpload = () => fileInputRef.value.click();
const handleAvatarUpload = async (event) => {
  const file = event.target.files[0];
  if (!file) return;
  const formData = new FormData();
  formData.append('file', file);
  try {
    const res = await request.post('/api/file/upload', formData);
    if (res.code === '200') {
      await request.post('/api/user/update', { id: user.value.id, avatar: res.data });
      successModalContent.icon = '📸'; 
      successModalContent.title = '头像更新成功'; 
      successModalContent.desc = '您的新头像已保存。'; 
      showSuccessModal.value = true;
      fetchData(); 
    } else { 
      ElMessage.error('上传失败: ' + res.msg); 
    }
  } catch (e) { 
    ElMessage.error('上传出错'); 
  }
};

const openEditProfileModal = () => { profileForm.name = user.value.name; profileForm.phone = user.value.phone; profileForm.password = ''; showEditProfile.value = true; };
const submitProfile = async () => {
  submitting.value = true;
  try {
    const payload = { id: user.value.id, name: profileForm.name, phone: profileForm.phone };
    if (profileForm.password) payload.password = profileForm.password;
    const res = await request.post('/api/user/update', payload);
    if (res.code === '200') { 
      showEditProfile.value = false; 
      successModalContent.icon = '✏️'; 
      successModalContent.title = '资料修改成功'; 
      successModalContent.desc = '您的个人信息已更新。'; 
      showSuccessModal.value = true; 
      fetchData(); 
    } else { 
      ElMessage.error(res.msg); 
    }
  } catch (e) { console.error(e); } finally { submitting.value = false; }
};

const openRechargeModal = () => { rechargeAmount.value = 100; showRecharge.value = true; };
const submitRecharge = async () => {
  if (rechargeAmount.value <= 0) { ElMessage.warning('金额必须大于0'); return; }
  submitting.value = true;
  try {
    const res = await request.post('/api/user/recharge', { userId: user.value.id, amount: rechargeAmount.value });
    if (res.code === '200') { 
      showRecharge.value = false; 
      successModalContent.icon = '💰'; 
      successModalContent.title = '充值成功'; 
      successModalContent.desc = `成功充值 ¥${rechargeAmount.value}。`; 
      showSuccessModal.value = true; 
      fetchData(); 
    } else { 
      ElMessage.error(res.msg); 
    }
  } catch (e) { 
    console.error(e); 
    ElMessage.error('网络错误'); 
  } finally { 
    submitting.value = false; 
  }
};

const openRefundModal = (item) => { currentRefundItem.value = item; refundReason.value = ''; showRefundInput.value = true; };
const submitRefund = async () => {
  submitting.value = true;
  try {
    const res = await request.post('/api/course/cancel', { orderId: currentRefundItem.value.orderId, reason: refundReason.value });
    if (res.code === '200') { 
      showRefundInput.value = false; 
      successModalContent.icon = '📤'; 
      successModalContent.title = '退课申请已提交'; 
      successModalContent.desc = '请等待审核。'; 
      showSuccessModal.value = true; 
      fetchData(); 
    } else { 
      ElMessage.error(res.msg); 
    }
  } catch (e) { console.error(e); } finally { submitting.value = false; }
};

const openCancelBookingModal = (item) => { currentCancelItem.value = item; showCancelBookingModal.value = true; };
const closeCancelBookingModal = () => { showCancelBookingModal.value = false; currentCancelItem.value = null; };

// ================= 【核心优化：带有高级提示的取消逻辑】 =================
const confirmCancelBooking = async () => {
  submitting.value = true;
  try {
    const res = await request.post('/api/booking/cancel/' + currentCancelItem.value.id);
    if (res.code === '200' || res.code === 200) { 
      closeCancelBookingModal(); 
      successModalContent.icon = '📅'; 
      successModalContent.title = '取消申请已提交'; 
      successModalContent.desc = '正在等待管理员审核。'; 
      showSuccessModal.value = true; 
      fetchData(); 
    } else { 
      closeCancelBookingModal(); // 先关闭普通的确认框
      
      // 弹出美化后的无法取消提示框
      ElMessageBox.alert(
        `
        <div style="text-align: center; padding: 10px 0;">
          <div style="font-size: 54px; margin-bottom: 15px; line-height: 1;">⏳</div>
          <div style="font-size: 18px; color: #303133; font-weight: bold; margin-bottom: 10px;">取消失败</div>
          <div style="font-size: 14px; color: #606266; line-height: 1.6; padding: 0 10px;">
            ${res.msg || '预约时间已过或已开始，无法操作。'}
          </div>
          <div style="margin-top: 20px; background: #f5f7fa; padding: 12px; border-radius: 8px; font-size: 12px; color: #909399; text-align: left; line-height: 1.5;">
            💡 <b>温馨提示：</b><br/>
            系统规定不可取消已开始的行程。如因场馆原因（如设备故障、闭馆等）导致您无法使用，请前往【器材报修与反馈】页面申请人工介入退款。
          </div>
        </div>
        `,
        '', 
        {
          dangerouslyUseHTMLString: true,
          confirmButtonText: '我知道了',
          center: true,
          showClose: false,
          customStyle: { 
            borderRadius: '16px',
            paddingBottom: '20px',
            width: '360px' 
          }
        }
      ).catch(() => {}); // 捕获关闭事件，防止控制台报 Uncaught (in promise)
    }
  } catch (e) { 
    console.error(e); 
    ElMessage.error('网络或系统异常'); 
  } finally { 
    submitting.value = false; 
  }
};
// =========================================================================

const openDeleteConfirmModal = (id) => {
  currentDeleteId.value = id;
  showDeleteConfirmModal.value = true;
};

const confirmDeleteBooking = async () => {
  if (!currentDeleteId.value) return;
  submitting.value = true;
  try {
    const res = await request.post('/api/booking/delete/' + currentDeleteId.value);
    if (res.code === '200') {
      showDeleteConfirmModal.value = false;
      successModalContent.icon = '🗑️';
      successModalContent.title = '删除成功';
      successModalContent.desc = '预约记录已删除。';
      showSuccessModal.value = true;
      fetchData();
    } else {
      ElMessage.error(res.msg);
    }
  } catch (e) {
    console.error(e);
    ElMessage.error('网络错误');
  } finally {
    submitting.value = false;
  }
};

const closeSuccessModal = () => { showSuccessModal.value = false; };

const getStatusText = (s) => ({0:'已退课',1:'已报名',2:'审核中'}[s]);
const getStatusClass = (s) => ({1:'success',2:'warning'}[s]||'gray');
const getBookingStatusText = (item) => {
  const s = item.status;
  if (s === 1 && isExpired(item)) return '已完成';
  return {0:'待审核', 1:'预约成功', 2:'已驳回', 3:'已取消', 4:'退款中'}[s] || '';
};
const getBookingStatusClass = (item) => {
  const s = item.status;
  if (s === 1 && isExpired(item)) return 'gray';
  return {1:'success', 0:'warning', 2:'danger', 4:'warning'}[s] || 'gray';
};
const formatDate = (s) => s ? s.replace('T',' ').slice(0,16) : '';
const formatTime = (s) => s ? s.slice(0,5) : '';

onMounted(() => {
  fetchData();
});
</script>

<style scoped>
.personal-container { max-width: 1200px; margin: 0 auto; padding: 30px; font-family: -apple-system, BlinkMacSystemFont, "PingFang SC", sans-serif; min-height: 100vh; }
.profile-header { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); border-radius: 20px; padding: 40px; color: white; box-shadow: 0 10px 30px rgba(102, 126, 234, 0.25); margin-bottom: 40px; position: relative; overflow: hidden; }
.profile-content { display: flex; align-items: center; position: relative; z-index: 2; }
.avatar-group { display: flex; flex-direction: column; align-items: center; margin-right: 30px; cursor: pointer; }
.avatar-wrapper { width: 100px; height: 100px; border-radius: 50%; border: 4px solid rgba(255,255,255,0.3); overflow: hidden; position: relative; background: white; transition: all 0.3s ease; }
.avatar-wrapper:hover { border-color: white; transform: scale(1.05); }
.avatar-img { width: 100%; height: 100%; object-fit: cover; }
.avatar-placeholder { width: 100%; height: 100%; background: #f0f2f5; color: #667eea; display: flex; align-items: center; justify-content: center; font-size: 40px; font-weight: bold; }
.avatar-overlay { position: absolute; top:0; left:0; width:100%; height:100%; background: rgba(0,0,0,0.5); display: flex; align-items: center; justify-content: center; opacity: 0; transition: opacity 0.3s; }
.avatar-wrapper:hover .avatar-overlay { opacity: 1; }
.avatar-tip { margin-top: 8px; font-size: 12px; opacity: 0.8; }
.user-details { flex: 1; }
.name-block { display: flex; align-items: center; gap: 12px; margin-bottom: 12px; }
.username { font-size: 28px; font-weight: 800; margin: 0; }
.role-badge { background: rgba(255,255,255,0.2); padding: 4px 10px; border-radius: 20px; font-size: 12px; font-weight: 500; backdrop-filter: blur(4px); }
.info-grid { display: flex; gap: 20px; margin-bottom: 15px; }
.info-item { font-size: 14px; opacity: 0.9; }
.btn-edit { background: rgba(255,255,255,0.15); border: 1px solid rgba(255,255,255,0.4); color: white; padding: 6px 16px; border-radius: 20px; font-size: 13px; cursor: pointer; transition: all 0.2s; }
.btn-edit:hover { background: white; color: #667eea; }
.stats-bar { margin-top: 30px; background: rgba(255,255,255,0.1); border-radius: 12px; padding: 20px; display: flex; align-items: center; justify-content: space-around; backdrop-filter: blur(10px); }
.stat-box { text-align: center; }
.stat-value { font-size: 24px; font-weight: bold; margin-bottom: 4px; }
.stat-value.money { color: #ffd700; text-shadow: 0 1px 2px rgba(0,0,0,0.1); }
.currency { font-size: 16px; margin-right: 2px; }
.stat-label { font-size: 13px; opacity: 0.8; }
.stat-divider { width: 1px; height: 30px; background: rgba(255,255,255,0.2); }
.btn-mini-recharge { margin-top: 5px; background: #ffd700; color: #667eea; border: none; padding: 2px 10px; border-radius: 10px; font-size: 12px; font-weight: bold; cursor: pointer; }
.btn-mini-recharge:hover { background: #fff; }
.tabs-wrapper { display: flex; justify-content: center; margin-bottom: 30px; }
.tab-item { padding: 12px 40px; cursor: pointer; font-size: 16px; color: #666; border-bottom: 3px solid transparent; transition: all 0.3s; font-weight: 500; }
.tab-item.active { color: #667eea; border-bottom-color: #667eea; font-weight: 700; }
.tab-item:hover { color: #667eea; }
.card-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(320px, 1fr)); gap: 25px; }
.data-card { background: white; border-radius: 12px; box-shadow: 0 4px 20px rgba(0,0,0,0.04); border: 1px solid #f0f0f0; transition: transform 0.2s, box-shadow 0.2s; overflow: hidden; }
.data-card:hover { transform: translateY(-5px); box-shadow: 0 10px 30px rgba(0,0,0,0.08); }
.card-top { padding: 15px 20px; border-bottom: 1px solid #f9f9f9; display: flex; justify-content: space-between; align-items: center; background: #fafafa; }
.card-title { font-size: 16px; font-weight: 700; color: #333; margin: 0; display: flex; align-items: center; }
.venue-emoji { margin-right: 8px; font-size: 18px; }
.status-tag { font-size: 12px; padding: 3px 8px; border-radius: 4px; font-weight: 500; }
.status-tag.success { background: #e6fffa; color: #00b894; }
.status-tag.warning { background: #fffbe6; color: #f1c40f; }
.status-tag.danger { background: #fff0f0; color: #e74c3c; }
.status-tag.gray { background: #f0f0f0; color: #999; }
.card-body { padding: 20px; }
.info-row { display: flex; align-items: center; font-size: 14px; color: #555; margin-bottom: 8px; }
.info-row:last-child { margin-bottom: 0; }
.info-row .icon { margin-right: 10px; width: 20px; text-align: center; font-size: 16px; }
.card-action { padding: 15px 20px; border-top: 1px solid #f9f9f9; text-align: right; display: flex; justify-content: flex-end; align-items: center; gap: 10px; }
.btn-outline { background: white; border: 1px solid #ddd; padding: 6px 16px; border-radius: 20px; font-size: 13px; cursor: pointer; transition: all 0.2s; }
.btn-outline:hover { background: #f5f5f5; }
.btn-outline.danger { color: #e74c3c; border-color: #e74c3c; }
.btn-outline.danger:hover { background: #fff0f0; }
.btn-outline.gray { color: #666; border-color: #ccc; }
.audit-text { font-size: 13px; color: #f1c40f; font-weight: 500; }
.expired-text { font-size: 13px; color: #999; font-weight: 500; font-style: italic; }
.delete-btn { font-size: 13px; color: #e74c3c; cursor: pointer; border: none; background: none; display: flex; align-items: center; gap: 4px; padding: 4px 8px; border-radius: 4px; transition: background 0.2s; }
.delete-btn:hover { background: #fff5f5; }
.loading-state, .empty-state { text-align: center; padding: 60px 0; color: #999; }
.spinner { display: inline-block; width: 30px; height: 30px; border: 3px solid #eee; border-top-color: #667eea; border-radius: 50%; animation: spin 1s infinite linear; vertical-align: middle; margin-right: 10px; }
@keyframes spin { 100% { transform: rotate(360deg); } }
.empty-icon { font-size: 48px; margin-bottom: 15px; display: block; }
.btn-go { margin-top: 15px; padding: 8px 20px; background: #667eea; color: white; border: none; border-radius: 20px; cursor: pointer; }
.modal-overlay { position: fixed; top: 0; left: 0; width: 100%; height: 100%; background: rgba(0,0,0,0.5); z-index: 1000; display: flex; justify-content: center; align-items: center; backdrop-filter: blur(4px); }
.modal-card { background: white; width: 420px; border-radius: 16px; padding: 25px; box-shadow: 0 15px 40px rgba(0,0,0,0.2); animation: popIn 0.3s cubic-bezier(0.18, 0.89, 0.32, 1.28); }
.modal-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.modal-header h3 { margin: 0; font-size: 20px; color: #333; }
.close-btn { background: none; border: none; font-size: 24px; color: #999; cursor: pointer; }
.modal-body { padding: 10px 0; }
.form-item { margin-bottom: 20px; }
.form-item label { display: block; margin-bottom: 8px; font-weight: 600; font-size: 14px; color: #555; }
.form-item input { width: 100%; padding: 10px 12px; border: 1px solid #ddd; border-radius: 8px; box-sizing: border-box; font-size: 14px; }
.form-item input:focus { outline: none; border-color: #667eea; box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1); }
.modal-footer { display: flex; justify-content: flex-end; gap: 10px; margin-top: 20px; }
.btn-cancel { padding: 10px 20px; border: none; background: #f5f5f5; color: #666; border-radius: 8px; cursor: pointer; font-weight: 600; }
.btn-confirm { padding: 10px 20px; border: none; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; border-radius: 8px; cursor: pointer; font-weight: 600; box-shadow: 0 4px 10px rgba(102, 126, 234, 0.3); }
.btn-confirm:hover { filter: brightness(1.1); }
.btn-confirm:disabled { background: #ccc; cursor: not-allowed; box-shadow: none; }
.btn-confirm.danger { background: #e74c3c; box-shadow: 0 4px 10px rgba(231, 76, 60, 0.3); }
.balance-display { background: #f8f9fa; padding: 15px; border-radius: 8px; text-align: center; margin-bottom: 20px; }
.balance-display .label { font-size: 13px; color: #666; display: block; margin-bottom: 5px; }
.balance-display .amount { font-size: 28px; color: #e74c3c; font-weight: 800; }
.amount-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 10px; margin-bottom: 20px; }
.amount-item { border: 1px solid #eee; text-align: center; padding: 10px 0; border-radius: 8px; cursor: pointer; font-weight: bold; color: #555; transition: all 0.2s; }
.amount-item:hover, .amount-item.active { border-color: #667eea; color: #667eea; background: #f0f4ff; }
.recharge-btn { background: #e74c3c; }
.input-area { width: 100%; padding: 10px; border: 1px solid #ddd; border-radius: 6px; box-sizing: border-box; resize: none; }
.tip-text { font-size: 13px; color: #666; margin-bottom: 10px; }
.tip-text.red { color: #e74c3c; }
.success-card { background: white; width: 320px; border-radius: 20px; text-align: center; position: relative; overflow: hidden; box-shadow: 0 20px 60px rgba(0,0,0,0.2); padding-bottom: 25px; animation: slideUp 0.4s ease; }
.card-top-line { height: 6px; background: linear-gradient(90deg, #667eea, #764ba2); width: 100%; }
.success-icon-box { margin: 30px auto 15px; width: 70px; height: 70px; background: #f0f7ff; border-radius: 50%; display: flex; align-items: center; justify-content: center; font-size: 32px; }
.success-title { font-size: 20px; margin: 0 0 10px; }
.success-subtitle { color: #666; margin: 0 20px 25px; font-size: 14px; }
.btn-done { width: 80%; padding: 10px; background: #667eea; color: white; border: none; border-radius: 20px; cursor: pointer; font-weight: bold; }
@keyframes popIn { from { opacity: 0; transform: scale(0.9); } to { opacity: 1; transform: scale(1); } }
.fade-enter-active, .fade-leave-active { transition: opacity 0.2s; }
.fade-enter-from, .fade-leave-to { opacity: 0; }
.pop-up-enter-active, .pop-up-leave-active { transition: opacity 0.3s; }
.pop-up-enter-from, .pop-up-leave-to { opacity: 0; }
</style>
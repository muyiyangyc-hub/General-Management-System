<template>
  <div class="booking-wrapper">
    <!-- 加载状态 -->
    <div v-if="loading" class="loading-mask">
      <div class="spinner"></div>
    </div>

    <div v-else-if="venue" class="main-container">
      <!-- 1. 顶部区域 -->
      <div class="top-header">
        <div class="nav-row">
          <button class="icon-btn" @click="$router.back()">←</button>
          <h1 class="venue-title">
            {{ venue.name }}
            <span v-if="venue.status === 0" class="closed-tag">(维护中)</span>
          </h1>
          <button class="icon-btn share-btn">🔗</button>
        </div>

        <!-- 如果场地维护中，显示警告，隐藏预约功能 -->
        <div v-if="venue.status === 0" class="maintenance-warning">
          <div class="warning-box">
            <h3>🚧 场馆维护通知</h3>
            <p>该场馆当前处于全面维护状态，暂停对外开放。请留意后续通知，给您带来的不便敬请谅解。</p>
            <button class="btn-back" @click="$router.back()">返回列表</button>
          </div>
        </div>

        <!-- 只有场地正常(status=1)时才显示预约功能 -->
        <template v-else>
          <!-- 日期选择栏 -->
          <div class="date-bar-wrapper">
            <div class="date-scroll">
              <div 
                v-for="(day, index) in next7Days" 
                :key="index"
                class="date-item"
                :class="{ active: selectedDate === day.fullDate }"
                @click="selectDate(day.fullDate)"
              >
                <span class="day-week">{{ day.week }}</span>
                <span class="day-num">{{ day.dateStr }}</span>
              </div>
            </div>
            <div class="more-date-btn"><span>📅</span></div>
          </div>

          <!-- 场地类型切换 -->
          <div v-if="venue.type === 'basketball'" class="type-switch-bar">
            <div 
              class="switch-item" 
              :class="{ active: courtType === 'half' }"
              @click="courtType = 'half'"
            >
              半场 (散客)
            </div>
            <div 
              class="switch-item" 
              :class="{ active: courtType === 'full' }"
              @click="courtType = 'full'"
            >
              包场 (全场)
            </div>
          </div>
        </template>
      </div>

      <!-- 2. 中间区域 (仅正常状态显示) -->
      <div v-if="venue.status === 1" class="courts-scroll-area">
        <div class="courts-grid" :class="venue.type">
          <div v-for="court in subCourts" :key="court.id" class="court-block">
            <div class="court-header">
              <span class="court-name">{{ court.name }}</span>
              <span v-if="court.isRepairing" class="court-repair-tag">维修中</span>
            </div>
            
            <div class="time-slots-matrix">
              <div 
                v-for="slot in court.timeSlots" 
                :key="slot.start"
                class="time-chip"
                :class="{ 
                  selected: isSelected(court.id, slot.start),
                  disabled: slot.isOccupied || slot.isExpired || slot.isRepairing 
                }"
                @click="toggleSelection(court, slot)"
              >
                <span class="t-text">{{ slot.label }}</span>
                <span class="t-price" v-if="!isSelected(court.id, slot.start) && !slot.isOccupied && !slot.isExpired && !slot.isRepairing">￥{{ getCurrentPrice }}</span>
                <span class="t-check" v-else-if="isSelected(court.id, slot.start)">已选</span>
                <span class="t-expire" v-else-if="slot.isRepairing" style="color:#ff4d4f;">维修中</span>
                <span class="t-expire" v-else-if="slot.isExpired">已结束</span>
                <span class="t-expire" v-else-if="slot.isOccupied">已约</span>
              </div>
            </div>
          </div>
        </div>
        <div class="spacer-bottom"></div>
      </div>

      <!-- 3. 底部固定栏 -->
      <div v-if="venue.status === 1" class="bottom-action-panel">
        <div class="booking-summary-form">
          <div class="form-row">
            <span class="label">场地名称：</span>
            <span class="value">{{ venue.name }} - {{ selectionSummary.courtNames || '未选择' }}</span>
          </div>
          <div class="form-row">
            <span class="label">预约时间：</span>
            <span class="value highlight">{{ selectedDate }} {{ selectionSummary.timeRange }}</span>
          </div>
          <div class="form-row">
            <span class="label">支付金额：</span>
            <span class="value price-color">￥{{ calculateTotal }}</span>
          </div>
        </div>

        <div class="action-row">
          <div class="price-box">
            <span class="total-label">合计:</span>
            <span class="total-amount">￥{{ calculateTotal }}</span>
          </div>
          <button 
            class="pay-btn" 
            :disabled="submitting"
            @click="submitBooking"
          >
            {{ submitting ? '提交中...' : '立即预约' }}
          </button>
        </div>
      </div>
    </div>

    <!-- 成功预约弹窗 -->
    <Transition name="fade">
      <div v-if="successModalVisible" class="modal-overlay">
        <div class="success-card">
          <div class="success-icon">🎉</div>
          <h2 class="modal-title">预约成功！</h2>
          <div class="modal-details">
            <div class="detail-item">
              <span class="detail-label">场馆名称</span>
              <span class="detail-value text-bold">{{ venue.name }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">预约场地</span>
              <span class="detail-value">{{ bookedInfo.courtNames }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">预约日期</span>
              <span class="detail-value">{{ selectedDate }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">预约时段</span>
              <span class="detail-value text-green">{{ bookedInfo.timeRange }}</span>
            </div>
          </div>
          <p class="modal-tips">预约成功！请凭个人中心记录前往场地。</p>
          <button class="modal-confirm-btn" @click="closeSuccessModal">我知道了</button>
        </div>
      </div>
    </Transition>

    <!-- 失败/提示弹窗 -->
    <Transition name="fade">
      <div v-if="errorModal.visible" class="modal-overlay" @click="closeErrorModal">
        <div class="error-card" :class="errorModal.type" @click.stop>
          <div class="error-icon-wrapper">
            <span class="error-icon">{{ errorModal.icon }}</span>
          </div>
          <h2 class="modal-title error-title">{{ errorModal.title }}</h2>
          <p class="modal-message">{{ errorModal.message }}</p>
          <button class="modal-confirm-btn error-btn" @click="handleErrorBtnClick">
             {{ errorBtnText }}
          </button>
        </div>
      </div>
    </Transition>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch, reactive } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import axios from 'axios';

const route = useRoute();
const router = useRouter();

const venue = ref(null);
const loading = ref(true);
const submitting = ref(false);
const successModalVisible = ref(false);

const errorModal = reactive({
  visible: false,
  title: '',
  message: '',
  icon: '',
  type: 'default' 
});

const selectedDate = ref('');
const next7Days = ref([]);
const courtType = ref('half');
const subCourts = ref([]);
const currentSelection = ref([]);
const existingBookings = ref([]);
const pendingRepairs = ref([]); // 存放待处理的报修

const bookedInfo = reactive({
  courtNames: '',
  timeRange: ''
});

const errorBtnText = computed(() => {
  if (errorModal.type === 'balance') return '去充值';
  if (errorModal.type === 'conflict') return '去调整时间';
  return '我知道了';
});

const initCalendar = () => {
  const days = [];
  const weeks = ['周日', '周一', '周二', '周三', '周四', '周五', '周六'];
  const today = new Date();
  for (let i = 0; i < 7; i++) {
    const d = new Date();
    d.setDate(today.getDate() + i);
    const m = (d.getMonth() + 1).toString().padStart(2, '0');
    const day = d.getDate().toString().padStart(2, '0');
    days.push({
      fullDate: `${d.getFullYear()}-${m}-${day}`,
      dateStr: `${m}-${day}`,
      week: i === 0 ? '今天' : weeks[d.getDay()]
    });
  }
  next7Days.value = days;
  selectedDate.value = days[0].fullDate;
};

const selectDate = async (date) => {
  selectedDate.value = date;
  currentSelection.value = [];
  await fetchOccupiedBookings();
  generateSubCourts();
};

const fetchOccupiedBookings = async () => {
  if (!venue.value) return;
  try {
    const res = await axios.get(`http://localhost:8080/api/booking/listByDate`, {
      params: { venueId: venue.value.id, date: selectedDate.value }
    });
    if (res.data.code === '200' || res.data.code == 200) {
      existingBookings.value = res.data.data;
    }
  } catch (e) {
    console.error("获取占用数据失败", e);
  }
};

// 【核心修复：更强大的报修数据拉取与兜底匹配】
const fetchPendingRepairs = async () => {
  if (!venue.value) return;
  try {
    const res = await axios.get('http://localhost:8080/api/repair/list?status=0');
    if (res.data.code === '200' || res.data.code == 200) {
      const allRepairs = res.data.data || [];
      
      pendingRepairs.value = allRepairs.filter(r => {
        // 1. 使用 == 代替 ===，避免字符串 '1' 和数字 1 不匹配的问题
        const isIdMatch = r.venueId == venue.value.id;
        
        // 2. 强大的兜底逻辑：即使用户没有绑定 venueId，只要标题或内容里包含了当前大场馆的名字（如“A区篮球场”），就把它抓取过来！
        const titleContent = (r.title || '') + (r.content || '');
        const isNameMatch = titleContent.includes(venue.value.name);
        
        return isIdMatch || isNameMatch;
      });
    }
  } catch (e) {
    console.error("获取报修数据失败", e);
  }
};

const getCurrentPrice = computed(() => {
  if (!venue.value) return 0;
  if (venue.value.type === 'basketball' && courtType.value === 'half') {
    return venue.value.price / 2;
  }
  return venue.value.price;
});

const generateSubCourts = () => {
  if (!venue.value) return;
  
  const timeRanges = [
    { label: '08:00-09:30', start: '08:00', end: '09:30' },
    { label: '09:30-11:00', start: '09:30', end: '11:00' },
    { label: '11:00-12:30', start: '11:00', end: '12:30' },
    { label: '12:30-14:00', start: '12:30', end: '14:00' },
    { label: '14:00-15:30', start: '14:00', end: '15:30' },
    { label: '15:30-17:00', start: '15:30', end: '17:00' },
    { label: '17:00-18:30', start: '17:00', end: '18:30' },
    { label: '18:30-20:00', start: '18:30', end: '20:00' },
    { label: '20:00-21:30', start: '20:00', end: '21:30' }
  ];

  const checkIsOccupied = (courtName, slotLabel) => {
    const target = `${courtName}(${slotLabel})`;
    return existingBookings.value.some(b => b.remark && b.remark.includes(target));
  };

  // 【核心修复：更智能的子场地报修字符串匹配】
  const checkIsUnderRepair = (courtName) => {
    // keyword 例如 "篮球半场1"
    const keyword = courtName.replace(/\s+/g, '');
    // shortKeyword 例如 "半场1" （防止用户没写全名）
    const shortKeyword = keyword.replace('篮球', '').replace('羽毛球', '').replace('网球', '').replace('乒乓球桌', '桌');

    return pendingRepairs.value.some(r => {
      const titleContent = ((r.title || '') + (r.content || '')).replace(/\s+/g, '');
      // 只要用户的报修标题或内容中，包含了 "篮球半场1" 或者 "半场1"，立刻判定该场地报修中！
      return titleContent.includes(keyword) || titleContent.includes(shortKeyword);
    });
  };

  const now = new Date();
  const year = now.getFullYear();
  const month = String(now.getMonth() + 1).padStart(2, '0');
  const day = String(now.getDate()).padStart(2, '0');
  const todayStr = `${year}-${month}-${day}`;
  
  const currentHour = String(now.getHours()).padStart(2, '0');
  const currentMinute = String(now.getMinutes()).padStart(2, '0');
  const currentTimeStr = `${currentHour}:${currentMinute}`;
  
  const isToday = selectedDate.value === todayStr;

  const type = venue.value.type;
  let courtsData = [];

  if (type === 'basketball') {
    const prefix = courtType.value === 'half' ? '篮球半场' : '篮球全场';
    courtsData = Array.from({ length: 8 }, (_, i) => ({ name: `${prefix} ${i + 1}` }));
  } 
  else if (type === 'badminton') {
    courtsData = Array.from({ length: 8 }, (_, i) => ({ name: `羽毛球场 ${i + 1}` }));
  } 
  else if (type === 'tennis') {
    courtsData = Array.from({ length: 8 }, (_, i) => ({ name: `网球场 ${i + 1}` }));
  } 
  else if (type === 'pingpong') {
    courtsData = Array.from({ length: 10 }, (_, i) => ({ name: `乒乓球桌 ${i + 1}` }));
  }
  else {
    courtsData = Array.from({ length: 4 }, (_, i) => ({ name: `场地 ${i + 1}` }));
  }

  subCourts.value = courtsData.map((c, i) => {
    const isRepairing = checkIsUnderRepair(c.name); // 检查是否在维修

    return {
      id: i + 1,
      name: c.name,
      isRepairing: isRepairing,
      timeSlots: timeRanges.map(range => {
        const isExpired = isToday && (range.end <= currentTimeStr);
        return {
          ...range,
          isOccupied: checkIsOccupied(c.name, range.label),
          isExpired: isExpired,
          isRepairing: isRepairing
        };
      })
    };
  });
};

watch(courtType, () => {
  currentSelection.value = [];
  generateSubCourts();
});

watch(
  () => route.params.id,
  (newId) => {
    if (newId) {
      loading.value = true;
      venue.value = null;
      currentSelection.value = [];
      fetchVenueDetail();
    }
  }
);

const isSelected = (courtId, start) => {
  return currentSelection.value.some(s => s.courtId === courtId && s.start === start);
};

const toggleSelection = (court, slot) => {
  if (slot.isOccupied || slot.isExpired || slot.isRepairing) return;

  const existsIdx = currentSelection.value.findIndex(s => s.courtId === court.id && s.start === slot.start);
  if (existsIdx > -1) {
    currentSelection.value.splice(existsIdx, 1);
  } else {
    currentSelection.value.push({
      courtId: court.id,
      courtName: court.name,
      start: slot.start,
      end: slot.end,
      label: slot.label,
      price: getCurrentPrice.value
    });
  }
};

const calculateTotal = computed(() => {
  return currentSelection.value.reduce((sum, item) => sum + item.price, 0);
});

const selectionSummary = computed(() => {
  if (currentSelection.value.length === 0) return { courtNames: '', timeRange: '' };
  const names = [...new Set(currentSelection.value.map(s => s.courtName))].join(', ');
  const times = currentSelection.value.map(s => s.label).join(', ');
  return { courtNames: names, timeRange: times };
});

const fetchVenueDetail = async () => {
  const id = route.params.id;
  try {
    const res = await axios.get('http://localhost:8080/api/venue/list');
    if (res.data.code === '200' || res.data.code == 200) {
      const list = res.data.data;
      venue.value = list.find(v => v.id == id);
      if (!venue.value) {
        alert('未找到该场地');
        router.back();
      } else {
        if (venue.value.type === 'basketball') {
          courtType.value = 'half';
        } else {
          courtType.value = 'standard';
        }
        await fetchOccupiedBookings();
        await fetchPendingRepairs(); // 确保加载完报修记录
        generateSubCourts();         // 然后再生成格子，防止时序错误
      }
    }
  } catch (error) {
    console.error('加载失败', error);
  } finally {
    loading.value = false;
  }
};

const closeSuccessModal = () => {
  successModalVisible.value = false;
  router.push('/student/booking');
};

const closeErrorModal = () => {
  errorModal.visible = false;
};

const handleErrorBtnClick = () => {
  errorModal.visible = false;
  if (errorModal.type === 'balance') {
    router.push('/student/personal');
  }
};

const showErrorModal = (title, message, icon, type = 'default') => {
  errorModal.title = title;
  errorModal.message = message;
  errorModal.icon = icon;
  errorModal.type = type;
  errorModal.visible = true;
};

const submitBooking = async () => {
  if (currentSelection.value.length === 0) {
    showErrorModal('温馨提示', '请先点击上方时间块选择您要预约的时间段', '👆', 'default');
    return;
  }

  const userStr = localStorage.getItem('user');
  if (!userStr) {
    router.push('/login');
    return;
  }
  const user = JSON.parse(userStr);

  submitting.value = true;
  bookedInfo.courtNames = selectionSummary.value.courtNames;
  bookedInfo.timeRange = selectionSummary.value.timeRange;

  const remark = currentSelection.value.map(s => `${s.courtName}(${s.label})`).join('; ');
  const firstSlot = currentSelection.value[0];
  
  const payload = {
    userId: user.id,
    venueId: venue.value.id,
    bookingDate: selectedDate.value,
    startTime: firstSlot.start + ':00', 
    endTime: firstSlot.end + ':00',
    remark: remark
  };

  try {
    const res = await axios.post('http://localhost:8080/api/booking/add', payload);
    if (res.data.code === '200' || res.data.code == 200) {
      currentSelection.value = [];
      successModalVisible.value = true;
      await fetchOccupiedBookings();
      generateSubCourts();
    } else {
      const msg = res.data.msg || '预约失败';
      let icon = '⚠️';
      let title = '预约失败';
      let type = 'default';

      if (msg.includes('冲突') || msg.includes('行程')) {
        icon = '📅';
        title = '预约冲突';
        type = 'conflict';
      } else if (msg.includes('场地已满') || msg.includes('抢占') || msg.includes('抢订')) {
        icon = '🚫';
        title = '手慢了';
        type = 'default';
      } else if (msg.includes('余额不足')) {
        icon = '💳';
        title = '余额不足';
        type = 'balance';
      }

      showErrorModal(title, msg, icon, type);
    }
  } catch (e) {
    console.error(e);
    showErrorModal('网络错误', '提交过程中出现网络错误，请检查网络连接', '📡');
  } finally {
    submitting.value = false;
  }
};

onMounted(() => {
  initCalendar();
  fetchVenueDetail();
});
</script>

<style scoped>
.booking-wrapper { background-color: #f7f8fa; min-height: 100vh; position: relative; font-family: -apple-system, BlinkMacSystemFont, "PingFang SC", "Helvetica Neue", Arial, sans-serif; }
.top-header { background: white; position: sticky; top: 0; z-index: 100; box-shadow: 0 2px 10px rgba(0,0,0,0.05); }
.nav-row { display: flex; align-items: center; justify-content: space-between; padding: 8px 15px; height: 40px; }
.icon-btn { background: none; border: none; font-size: 18px; cursor: pointer; padding: 5px; }
.venue-title { font-size: 16px; font-weight: bold; margin: 0; color: #333; }
.closed-tag { font-size: 12px; color: #ff4d4f; margin-left: 5px; background: #fff1f0; padding: 2px 6px; border-radius: 4px; }

.date-bar-wrapper { display: flex; align-items: center; border-bottom: 1px solid #f5f5f5; padding: 5px 0; }
.date-scroll { flex: 1; display: flex; overflow-x: auto; scrollbar-width: none; padding-left: 10px; }
.date-scroll::-webkit-scrollbar { display: none; }
.date-item { display: flex; flex-direction: column; align-items: center; min-width: 60px; padding: 6px 0; border-radius: 4px; margin-right: 5px; cursor: pointer; }
.date-item.active { background-color: #e6fffa; }
.day-week { font-size: 12px; color: #999; margin-bottom: 2px; }
.day-num { font-size: 14px; font-weight: bold; color: #333; }
.active .day-week, .active .day-num { color: #42b983; }
.more-date-btn { padding: 0 15px; border-left: 1px solid #eee; color: #666; font-size: 18px; }

.type-switch-bar { display: flex; padding: 8px 15px; gap: 15px; }
.switch-item { flex: 1; text-align: center; padding: 6px 0; background: #f5f5f5; color: #666; border-radius: 6px; font-size: 13px; cursor: pointer; transition: all 0.2s; }
.switch-item.active { background: #42b983; color: white; font-weight: bold; }

.courts-scroll-area { padding: 10px; }
.courts-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 15px; }
.courts-grid.pingpong { grid-template-columns: repeat(5, 1fr); }

.court-block { background: #e3f2fd; border-radius: 8px; padding: 10px; box-shadow: 0 2px 4px rgba(0,0,0,0.03); border: 1px solid #d1e9fc; }
.court-header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 8px; font-size: 14px; font-weight: bold; color: #0d47a1; padding-left: 4px; }

.court-repair-tag { font-size: 11px; background-color: #ff4d4f; color: white; padding: 2px 6px; border-radius: 4px; font-weight: normal; }

.time-slots-matrix { display: grid; grid-template-columns: repeat(3, 1fr); gap: 6px; }
.time-chip { background: white; border: 1px solid #fff; border-radius: 6px; text-align: center; padding: 8px 2px; cursor: pointer; display: flex; flex-direction: column; align-items: center; justify-content: center; min-height: 42px; box-shadow: 0 1px 3px rgba(0,0,0,0.05); transition: all 0.2s; }
.t-text { font-size: 12px; font-weight: bold; color: #333; margin-bottom: 2px; }
.t-price { font-size: 11px; color: #666; }
.t-check { font-size: 12px; font-weight: bold; color: white; }
.t-expire { font-size: 11px; color: #ccc; }

.time-chip.selected { background-color: #6f42c1; border-color: #6f42c1; color: white; box-shadow: 0 2px 6px rgba(111, 66, 193, 0.3); }
.time-chip.selected .t-text { color: white; }
.time-chip.disabled { background-color: rgba(255, 255, 255, 0.5); color: #ccc; cursor: not-allowed; box-shadow: none; border-color: #eee; }
.time-chip.disabled .t-text { color: #ccc; }
.time-chip.disabled .t-price { display: none; }

.bottom-action-panel { position: fixed; bottom: 0; left: 0; right: 0; background: white; box-shadow: 0 -2px 10px rgba(0,0,0,0.05); z-index: 200; border-top-left-radius: 16px; border-top-right-radius: 16px; }
.booking-summary-form { padding: 10px 20px 5px; border-bottom: 1px solid #f5f5f5; }
.form-row { display: flex; margin-bottom: 6px; font-size: 13px; }
.form-row .label { color: #999; width: 70px; }
.form-row .value { color: #333; font-weight: 500; flex: 1; text-align: right; }
.form-row .highlight { color: #42b983; }
.form-row .price-color { color: #ff6600; font-weight: bold; }
.action-row { display: flex; justify-content: space-between; align-items: center; padding: 10px 20px 20px; }
.price-box { display: flex; align-items: baseline; }
.total-label { font-size: 14px; color: #333; margin-right: 5px; }
.total-amount { font-size: 24px; color: #ff6600; font-weight: bold; }

.pay-btn { 
  background: linear-gradient(90deg, #42b983, #3aa876); 
  color: white; 
  border: none; 
  padding: 10px 25px; 
  border-radius: 25px; 
  font-size: 15px; 
  font-weight: bold; 
  box-shadow: 0 4px 10px rgba(66, 185, 131, 0.3); 
  cursor: pointer !important; 
  transition: all 0.3s ease; 
}
.pay-btn:hover {
  transform: translateY(-2px); 
  box-shadow: 0 6px 15px rgba(66, 185, 131, 0.4); 
}
.pay-btn:disabled { 
  background: #ccc; 
  box-shadow: none; 
  cursor: not-allowed !important; 
  transform: none; 
}

.spacer-bottom { height: 140px; }
.loading-mask { text-align: center; padding-top: 100px; color: #999; }

.maintenance-warning { padding: 40px 20px; display: flex; justify-content: center; }
.warning-box { background: #fff1f0; border: 1px solid #ffa39e; padding: 30px; border-radius: 12px; text-align: center; max-width: 400px; }
.warning-box h3 { color: #cf1322; margin-bottom: 15px; }
.warning-box p { color: #555; margin-bottom: 20px; line-height: 1.6; }
.btn-back { background: white; border: 1px solid #d9d9d9; padding: 8px 20px; border-radius: 6px; cursor: pointer; color: #666; transition: all 0.2s; }
.btn-back:hover { color: #42b983; border-color: #42b983; }

.modal-overlay { position: fixed; top: 0; left: 0; right: 0; bottom: 0; background: rgba(0, 0, 0, 0.6); display: flex; align-items: center; justify-content: center; z-index: 1000; padding: 20px; backdrop-filter: blur(2px); }

.success-card { background: white; width: 100%; max-width: 320px; border-radius: 20px; padding: 30px 20px; text-align: center; box-shadow: 0 10px 30px rgba(0,0,0,0.2); }
.success-icon { font-size: 60px; margin-bottom: 15px; }
.modal-title { color: #2c3e50; font-size: 22px; margin-bottom: 20px; font-weight: 700; }
.modal-details { background: #f8f9fa; border-radius: 12px; padding: 15px; margin-bottom: 20px; text-align: left; }
.detail-item { display: flex; justify-content: space-between; margin-bottom: 8px; font-size: 14px; }
.detail-item:last-child { margin-bottom: 0; }
.detail-label { color: #7f8c8d; }
.detail-value { color: #2c3e50; text-align: right; flex: 1; margin-left: 10px; }
.text-bold { font-weight: bold; }
.text-green { color: #42b983; font-weight: 500; }
.modal-tips { font-size: 13px; color: #95a5a6; margin-bottom: 25px; }
.modal-confirm-btn { width: 100%; background: #42b983; color: white; border: none; padding: 12px; border-radius: 12px; font-size: 16px; font-weight: bold; cursor: pointer; transition: opacity 0.2s; }
.modal-confirm-btn:active { opacity: 0.8; }

.error-card {
  background: white;
  width: 100%;
  max-width: 320px;
  border-radius: 20px;
  padding: 30px 25px;
  text-align: center;
  box-shadow: 0 10px 30px rgba(0,0,0,0.2);
  animation: popIn 0.3s cubic-bezier(0.175, 0.885, 0.32, 1.275);
}
.error-icon-wrapper {
  width: 70px;
  height: 70px;
  background-color: #fdedec;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 20px;
}
.error-icon { font-size: 36px; }
.error-title { color: #e74c3c; margin-bottom: 10px; }
.modal-message { font-size: 15px; color: #7f8c8d; line-height: 1.6; margin-bottom: 25px; }
.error-btn { background-color: #e74c3c; }
.error-btn:hover { background-color: #c0392b; }

.error-card.balance {
  border-top: 4px solid #ffc107;
}
.error-card.balance .error-icon-wrapper {
  background: linear-gradient(135deg, #fff8e1 0%, #ffecb3 100%);
  color: #ffc107;
  animation: bounce 2s infinite;
}
.error-card.balance .error-title {
  color: #d48806;
}
.error-card.balance .error-btn {
  background: linear-gradient(to right, #ffc107, #ff9800);
  box-shadow: 0 4px 15px rgba(255, 193, 7, 0.4);
  color: white;
}
.error-card.balance .error-btn:hover {
  background: linear-gradient(to right, #ffca28, #ffa726);
  transform: translateY(-1px);
}

@keyframes bounce {
  0%, 20%, 50%, 80%, 100% {transform: translateY(0);}
  40% {transform: translateY(-6px);}
  60% {transform: translateY(-3px);}
}

@keyframes popIn {
  0% { opacity: 0; transform: scale(0.9); }
  100% { opacity: 1; transform: scale(1); }
}

.fade-enter-active, .fade-leave-active { transition: opacity 0.3s ease; }
.fade-enter-from, .fade-leave-to { opacity: 0; }
</style>
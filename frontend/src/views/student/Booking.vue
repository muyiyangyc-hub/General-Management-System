<template>
  <div class="booking-container">
    <div class="page-header">
      <h2>📅 场地预约</h2>
      <p>选择您心仪的场地开始运动吧！</p>
    </div>

    <!-- 加载状态 -->
    <div v-if="loading" class="loading-box">
      <div class="spinner"></div>
      <p>正在加载场地数据...</p>
    </div>

    <div v-else>
      <!-- 场地列表网格 -->
      <div class="venue-grid">
        <div 
          v-for="venue in venueList" 
          :key="venue.id" 
          class="venue-card"
          :class="{ 'is-closed': venue.status === 0 }"
        >
          <!-- 1. 图片/图标区域 -->
          <div class="card-image" :class="venue.type">
            <span v-if="venue.type === 'basketball'" class="emoji">🏀</span>
            <span v-else-if="venue.type === 'badminton'" class="emoji">🏸</span>
            <span v-else-if="venue.type === 'tennis'" class="emoji">🎾</span>
            <span v-else-if="venue.type === 'pingpong'" class="emoji">🏓</span>
            <span v-else-if="venue.type === 'volleyball'" class="emoji">🏐</span>
            <span v-else-if="venue.type === 'studio'" class="emoji">🧘‍♀️</span>
            <span v-else-if="venue.type === 'gym'" class="emoji">🏋️‍♂️</span>
            <span v-else class="emoji">🏟️</span>
            <!-- 维护中遮罩 -->
            <div v-if="venue.status === 0" class="maintenance-mask">
              <span>🚧 维护中</span>
            </div>
          </div>

          <!-- 2. 内容区域 -->
          <div class="card-content">
            <div class="card-title">
              <h3>{{ venue.name }}</h3>
              <!-- 状态标签动态变化 -->
              <span class="status-badge" :class="venue.status === 1 ? 'open' : 'closed'">
                {{ venue.status === 1 ? '可预约' : '维护中' }}
              </span>
            </div>
            
            <div class="card-info">
              <span class="info-item">类型: {{ formatType(venue.type) }}</span>
              <span class="info-item">容量: {{ venue.capacity }}人</span>
            </div>

            <p class="desc">{{ venue.description || '暂无详细描述' }}</p>
          </div>

          <!-- 3. 底部价格与按钮 -->
          <div class="card-footer">
            <div class="price-box">
              <span class="currency">￥</span>
              <span class="amount">{{ venue.price }}</span>
              <span class="unit">/小时</span>
            </div>
            <!-- 按钮逻辑：如果是维护中(status=0)，禁用按钮 -->
            <button 
              @click="goToDetail(venue)" 
              class="book-btn"
              :disabled="venue.status === 0"
              :class="{ 'btn-disabled': venue.status === 0 }"
            >
              {{ venue.status === 1 ? '立即预约' : '暂停开放' }}
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import axios from 'axios';

const router = useRouter();
const venueList = ref([]);
const loading = ref(true);

const formatType = (type) => {
  const map = { 
    'basketball': '篮球', 
    'badminton': '羽毛球', 
    'tennis': '网球', 
    'gym': '健身房',
    'pingpong': '乒乓球',
    'volleyball': '排球',
    'studio': '多功能操房'
  };
  return map[type] || ''; 
};

const fetchVenues = async () => {
  try {
    const res = await axios.get('http://localhost:8080/api/venue/list');
    if (res.data.code === '200') {
      venueList.value = res.data.data;
    }
  } catch (error) {
    console.error('请求出错:', error);
  } finally {
    loading.value = false;
  }
};

const goToDetail = (venue) => {
  if (venue.status === 0) return; // 双重保险
  router.push(`/student/booking/${venue.id}`);
};

onMounted(() => {
  fetchVenues();
});
</script>

<style scoped>
.booking-container { padding: 10px; }
.page-header { margin-bottom: 20px; }
.page-header h2 { color: #2c3e50; margin-bottom: 5px; }
.page-header p { color: #7f8c8d; font-size: 14px; }

.venue-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(280px, 1fr)); gap: 25px; margin-top: 20px; }

.venue-card { 
  background: white; border-radius: 12px; overflow: hidden; 
  box-shadow: 0 4px 15px rgba(0,0,0,0.05); transition: transform 0.3s; 
  display: flex; flex-direction: column; 
}
.venue-card:hover { transform: translateY(-5px); box-shadow: 0 8px 25px rgba(0,0,0,0.1); }

/* 维护状态卡片样式 */
.venue-card.is-closed { opacity: 0.8; filter: grayscale(80%); cursor: not-allowed; }
.venue-card.is-closed:hover { transform: none; }

.card-image { 
  height: 140px; display: flex; justify-content: center; align-items: center; 
  background-color: #f0f2f5; font-size: 4rem; position: relative;
}
.card-image.basketball { background: linear-gradient(135deg, #fff3e0, #ffe0b2); }
.card-image.badminton { background: linear-gradient(135deg, #e8f5e9, #c8e6c9); }
.card-image.tennis { background: linear-gradient(135deg, #e3f2fd, #bbdefb); }
.card-image.pingpong { background: linear-gradient(135deg, #fce4ec, #f8bbd0); }
.card-image.volleyball { background: linear-gradient(135deg, #fff9c4, #fff59d); } 
.card-image.studio { background: linear-gradient(135deg, #e1bee7, #d1c4e9); } 
.card-image.gym { background: linear-gradient(135deg, #cfd8dc, #b0bec5); } 

.maintenance-mask {
  position: absolute; top: 0; left: 0; width: 100%; height: 100%;
  background: rgba(0,0,0,0.5); display: flex; align-items: center; justify-content: center;
  color: white; font-size: 1.2rem; font-weight: bold; letter-spacing: 2px;
}

.card-content { padding: 20px; flex: 1; }
.card-title { display: flex; justify-content: space-between; align-items: center; margin-bottom: 10px; }
.card-title h3 { margin: 0; font-size: 1.1rem; color: #2c3e50; }

.status-badge { font-size: 12px; padding: 2px 8px; border-radius: 10px; }
.status-badge.open { background-color: #e6fffa; color: #38b2ac; }
.status-badge.closed { background-color: #f5f5f5; color: #999; }

.card-info { font-size: 13px; color: #7f8c8d; margin-bottom: 12px; }
.info-item { margin-right: 15px; }
.desc { font-size: 13px; color: #95a5a6; line-height: 1.5; margin: 0; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; }
.card-footer { padding: 15px 20px; border-top: 1px solid #f0f0f0; display: flex; justify-content: space-between; align-items: center; background-color: #fff; }
.price-box { color: #e74c3c; font-weight: bold; }
.amount { font-size: 1.4rem; }
.unit { font-size: 0.8rem; color: #95a5a6; font-weight: normal; }

.book-btn { background-color: #42b983; color: white; border: none; padding: 8px 16px; border-radius: 6px; cursor: pointer; transition: background 0.2s; }
.book-btn:hover { background-color: #3aa876; }
.btn-disabled { background-color: #ccc; cursor: not-allowed; }
.btn-disabled:hover { background-color: #ccc; }

.loading-box { text-align: center; padding: 50px; color: #95a5a6; }
</style>
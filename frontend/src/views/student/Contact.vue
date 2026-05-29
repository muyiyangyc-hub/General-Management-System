<template>
  <div class="contact-container">
    <!-- 顶部 Banner -->
    <div class="header-section">
      <h1 class="page-title">联系我们</h1>
      <p class="page-subtitle">各场馆服务热线，随时为您提供帮助</p>
    </div>

    <div class="content-wrapper">
      <!-- 场馆电话卡片网格 -->
      <div class="venue-cards">
        <div v-for="(venue, index) in venueContacts" :key="index" class="venue-card">
          <div class="emoji-icon">{{ venue.emoji }}</div>
          <h3 class="venue-name">{{ venue.name }}</h3>
          <p class="venue-phone">{{ venue.phone }}</p>
        </div>
      </div>

      <!-- 底部信息 -->
      <div class="info-section">
        <div class="info-text">
          <h2>关于我们</h2>
          <p>
            高校体育馆管理系统致力于为全校师生提供优质的体育锻炼环境和专业的赛事服务。
            如果您在使用过程中遇到任何问题，欢迎随时拨打上方各场馆电话联系我们。
          </p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive } from 'vue';

// 定义各场馆信息 (已更新为指定的6个场馆)
const venueContacts = reactive([
  { name: '篮球馆', phone: '(010)62798601', emoji: '🏀' },
  { name: '羽毛球馆', phone: '(010)62798602', emoji: '🏸' },
  { name: '网球馆', phone: '(010)62798603', emoji: '🎾' },
  { name: '乒乓球馆', phone: '(010)62798604', emoji: '🏓' },
  { name: '排球馆', phone: '(010)62798605', emoji: '🏐' },
  { name: '多功能操房', phone: '(010)62798606', emoji: '🧘' }
]);
</script>

<style scoped>
.contact-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
  font-family: -apple-system, BlinkMacSystemFont, "PingFang SC", sans-serif;
}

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

/* 卡片网格布局 */
.venue-cards {
  display: grid;
  /* 强制一行显示3个 */
  grid-template-columns: repeat(3, 1fr); 
  gap: 30px;
  margin-bottom: 50px;
}

/* 响应式调整：屏幕变窄时改为 2 列或 1 列 */
@media (max-width: 900px) {
  .venue-cards {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 600px) {
  .venue-cards {
    grid-template-columns: 1fr;
  }
}

.venue-card {
  background: white;
  padding: 30px;
  border-radius: 16px;
  text-align: center;
  box-shadow: 0 4px 15px rgba(0,0,0,0.05);
  transition: transform 0.3s ease, box-shadow 0.3s ease;
  border: 1px solid #f0f0f0;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

.venue-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 15px 30px rgba(0,0,0,0.1);
  border-color: #764ba2;
}

.emoji-icon {
  font-size: 48px;
  margin-bottom: 15px;
  background: #f8f9fa;
  width: 80px;
  height: 80px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
}

.venue-name {
  font-size: 18px;
  color: #2c3e50;
  margin-bottom: 10px;
  font-weight: 600;
}

.venue-phone {
  color: #3498db;
  font-size: 16px;
  font-weight: 500;
  letter-spacing: 0.5px;
}

.info-section {
  background: white;
  padding: 40px;
  border-radius: 16px;
  box-shadow: 0 4px 15px rgba(0,0,0,0.05);
  text-align: center;
}

.info-text h2 {
  color: #2c3e50;
  margin-bottom: 20px;
}

.info-text p {
  color: #555;
  line-height: 1.8;
  max-width: 800px;
  margin: 0 auto;
}
</style>
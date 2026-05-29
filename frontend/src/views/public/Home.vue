<template>
  <div class="home-carousel">
    <!-- 轮播背景层 -->
    <div 
      v-for="(slide, index) in slides" 
      :key="index"
      class="slide-bg"
      :class="{ active: currentSlide === index }"
      :style="{ backgroundImage: `url(${slide.image})` }"
    ></div>

    <!-- 遮罩层 -->
    <div class="overlay"></div>

    <!-- 中心内容区 -->
    <div class="center-content">
      <h1 class="main-slogan" :key="currentSlide">
        {{ slides[currentSlide].title }}
      </h1>
      
      <p class="sub-slogan" :key="currentSlide + 'sub'">
        {{ slides[currentSlide].subtitle }}
      </p>
      
      <button class="enter-btn" @click="handleStart">
        <span>立即开始</span>
        <span class="btn-icon">→</span>
      </button>
    </div>

    <!-- 底部指示器 -->
    <div class="indicators">
      <span 
        v-for="(slide, index) in slides" 
        :key="index" 
        class="dot"
        :class="{ active: currentSlide === index }"
        @click="setSlide(index)"
      ></span>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue';
import { useRouter } from 'vue-router';

// 🟢 关键步骤：导入本地图片
// 请确保您已将 D:\Graduation-project\project\pacture 下的图片复制到 src/assets/ 目录
// 并重命名为 slide1.jpg, slide2.jpg, slide3.jpg
// 如果您的图片是 png 格式，请修改后缀为 .png
import img1 from '@/assets/slide1.jpg';
import img2 from '@/assets/slide2.jpg';
import img3 from '@/assets/slide3.jpg';

const router = useRouter();

// 使用导入的本地图片变量
const slides = ref([
  {
    image: img1, 
    title: '智慧场馆，触手可及',
    subtitle: '现代化体育中心，为您打造极致运动体验'
  },
  {
    image: img2,
    title: '挥洒汗水，热血赛场',
    subtitle: '专业级室内场地，随时开启您的比赛'
  },
  {
    image: img3,
    title: '科学训练，强健体魄',
    subtitle: '高端健身设施，专业课程辅导，助力健康生活'
  }
]);

const currentSlide = ref(0);
let timer = null;

// --- 轮播逻辑 ---
const startTimer = () => {
  if (timer) clearInterval(timer);
  timer = setInterval(() => {
    currentSlide.value = (currentSlide.value + 1) % slides.value.length;
  }, 6000); // 6秒切换
};

const stopTimer = () => {
  if (timer) clearInterval(timer);
};

const setSlide = (index) => {
  currentSlide.value = index;
  stopTimer();
  startTimer();
};

const handleStart = () => {
  const user = localStorage.getItem('user');
  if (user) {
    router.push('/student/booking');
  } else {
    router.push('/login');
  }
};

onMounted(() => {
  startTimer();
});

onUnmounted(() => {
  stopTimer();
});
</script>

<style scoped>
/* 全屏容器 */
.home-carousel {
  position: relative;
  width: 100%;
  /* 减去顶部导航高度，避免出现滚动条 */
  height: calc(100vh - 110px);
  border-radius: 16px; 
  overflow: hidden;
  background-color: #1a1a1a;
  font-family: -apple-system, BlinkMacSystemFont, "PingFang SC", "Helvetica Neue", Arial, sans-serif;
  box-shadow: 0 10px 30px rgba(0,0,0,0.1);
}

/* 背景图片动画 */
.slide-bg {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-size: cover;
  background-position: center;
  opacity: 0;
  transition: opacity 1.5s ease-in-out, transform 8s linear;
  transform: scale(1);
  z-index: 0;
}

.slide-bg.active {
  opacity: 1;
  transform: scale(1.1);
  z-index: 1;
}

.overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: radial-gradient(circle, rgba(0,0,0,0.2) 0%, rgba(0,0,0,0.6) 100%);
  z-index: 2;
}

/* 中心内容 */
.center-content {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  z-index: 3;
  text-align: center;
  color: white;
  width: 80%;
  max-width: 800px;
}

.main-slogan {
  font-size: 3.5rem;
  font-weight: 800;
  margin-bottom: 20px;
  letter-spacing: 2px;
  text-shadow: 0 4px 20px rgba(0,0,0,0.5);
  animation: slideUpFade 1s ease-out both;
}

.sub-slogan {
  font-size: 1.2rem;
  font-weight: 300;
  margin-bottom: 50px;
  opacity: 0.9;
  letter-spacing: 1px;
  text-shadow: 0 2px 10px rgba(0,0,0,0.5);
  animation: slideUpFade 1s ease-out 0.2s both;
}

/* 按钮样式 */
.enter-btn {
  padding: 16px 48px;
  font-size: 18px;
  font-weight: 600;
  color: white;
  background: rgba(255, 255, 255, 0.15);
  border: 1px solid rgba(255, 255, 255, 0.6);
  border-radius: 50px;
  cursor: pointer;
  transition: all 0.3s ease;
  backdrop-filter: blur(4px);
  display: inline-flex;
  align-items: center;
  gap: 10px;
  animation: slideUpFade 1s ease-out 0.4s both;
}

.enter-btn:hover {
  background: white;
  color: #333;
  border-color: white;
  transform: translateY(-3px);
  box-shadow: 0 10px 30px rgba(0,0,0,0.3);
}

.btn-icon {
  font-size: 20px;
  transition: transform 0.3s ease;
}

.enter-btn:hover .btn-icon {
  transform: translateX(5px);
}

/* 底部指示器 */
.indicators {
  position: absolute;
  bottom: 50px;
  left: 50%;
  transform: translateX(-50%);
  z-index: 3;
  display: flex;
  gap: 15px;
}

.dot {
  width: 50px;
  height: 4px;
  background: rgba(255,255,255,0.3);
  border-radius: 2px;
  cursor: pointer;
  transition: all 0.3s;
}

.dot.active {
  background: white;
  width: 70px;
}

@keyframes slideUpFade {
  from { opacity: 0; transform: translateY(30px); }
  to { opacity: 1; transform: translateY(0); }
}

@media (max-width: 768px) {
  .main-slogan { font-size: 2.5rem; }
  .sub-slogan { font-size: 1rem; }
  .enter-btn { padding: 12px 32px; font-size: 16px; }
}
</style>
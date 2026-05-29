<template>
  <div class="app-container">
    <header class="top-nav">
      <div class="logo">高校体育馆管理系统</div>
      <nav class="nav-links">
        <router-link to="/home">首页</router-link>
        <!-- 管理员不显示普通的帮助和反馈 -->
        <router-link v-if="user.roleKey === 'student'" to="/help">使用帮助</router-link>
        <router-link v-if="user.roleKey === 'student'" to="/contact">联系我们</router-link>
        <router-link v-if="user.roleKey === 'student'" to="/feedback">问题反馈</router-link>
        
        <!-- 个人中心按钮 -->
        <div class="user-profile">
          <span class="user-name-label">
            {{ user.name || '用户' }} 
            <span class="role-badge">({{ formatRole(user.roleKey) }})</span>
          </span>
          <button @click="handleLogout" class="logout-btn">退出登录</button>
        </div>
      </nav>
    </header>

    <div class="main-body">
      <!-- 2. 左侧侧边栏 -->
      <aside class="sidebar">
        <div class="sidebar-menu">
          
          <!-- ================= 情况 A: 学生 ================= -->
          <template v-if="user.roleKey === 'student'">
            <div class="sidebar-group">
              <router-link to="/student/booking" class="sidebar-item">
                <span class="icon">📅</span>
                <span class="text">场地预约</span>
                <span class="arrow">›</span>
              </router-link>

              <!-- 悬停展开的二级菜单 -->
              <div class="sidebar-popup">
                <div 
                  v-for="group in venueGroups" 
                  :key="group.type" 
                  class="popup-item"
                >
                  <div class="popup-label">
                    {{ group.label }}
                    <span class="sub-arrow">›</span>
                  </div>
                  
                  <div class="sub-popup">
                    <div class="sub-title">{{ group.label }}列表</div>
                    <div 
                      v-for="venue in group.venues" 
                      :key="venue.id" 
                      class="sub-link"
                      @click="handleVenueClick(venue)"
                    >
                      {{ venue.name }}
                    </div>
                  </div>
                </div>
              </div>
            </div>

            <!-- 【新增】训练与辅导入口 -->
            <router-link to="/student/courses" class="sidebar-item">
              <span class="icon">🔥</span>
              <span class="text">训练与辅导</span>
            </router-link>

            <router-link to="/student/repair" class="sidebar-item">
              <span class="icon">🛠️</span>
              <span class="text">器材报修</span>
            </router-link>

            <router-link to="/student/personal" class="sidebar-item">
              <span class="icon">👤</span>
              <span class="text">个人中心</span>
            </router-link>
          </template>

          <!-- ================= 情况 B: 管理员 ================= -->
          <template v-else-if="user.roleKey === 'admin'">
            <div class="menu-label">管理工作台</div>
            <router-link to="/admin/dashboard" class="sidebar-item">
              <span class="icon">📊</span>
              <span class="text">预约审核台</span>
            </router-link>
            <!-- 添加数据分析链接 -->
            <router-link to="/admin/stats" class="sidebar-item">
              <span class="icon">📈</span>
              <span class="text">数据分析</span>
            </router-link>
            <router-link to="/admin/venues" class="sidebar-item">
              <span class="icon">🏟️</span>
              <span class="text">场地管理</span>
            </router-link>
            <router-link to="/admin/users" class="sidebar-item">
              <span class="icon">👥</span>
              <span class="text">用户管理</span>
            </router-link>
            <router-link to="/admin/feedback" class="sidebar-item">
              <span class="icon">🔔</span>
              <span class="text">反馈管理</span>
            </router-link>
            <router-link to="/admin/pwd-reset" class="sidebar-item">
              <span class="icon">🔑</span>
              <span class="text">密码重置审核</span>
            </router-link>
          </template>

          <!-- ================= 情况 C: 维修人员 ================= -->
          <template v-else-if="user.roleKey === 'maintenance'">
            <div class="menu-label">维修工作台</div>
            <router-link to="/maintenance/work" class="sidebar-item">
              <span class="icon">🔧</span>
              <span class="text">工单中心</span>
            </router-link>
          </template>

          <!-- ================= 情况 D: 教练 ================= -->
          <template v-else-if="user.roleKey === 'coach'">
            <div class="menu-label">教学管理</div>
            <router-link to="/coach/courses" class="sidebar-item">
              <span class="icon">🧘</span>
              <span class="text">我的课程</span>
            </router-link>
            <!-- ✨ 新增：学员管理入口 ✨ -->
            <router-link to="/coach/students" class="sidebar-item">
              <span class="icon">🎓</span>
              <span class="text">学员管理</span>
            </router-link>
          </template>

        </div>
      </aside>

      <!-- 3. 内容显示区域 -->
      <main class="content-area">
        <router-view></router-view>
      </main>
    </div>
    
    <!-- 退出登录确认弹窗 -->
    <Transition name="fade">
      <div v-if="showLogoutModal" class="modal-overlay" @click.self="showLogoutModal = false">
        <div class="logout-card">
          <div class="icon-wrapper">
            👋
          </div>
          <h3 class="modal-title">准备离开了吗？</h3>
          <p class="modal-desc">退出登录后，您需要重新验证身份才能访问系统。</p>
          <div class="modal-actions">
            <button class="btn-cancel" @click="showLogoutModal = false">取消</button>
            <button class="btn-confirm-logout" @click="confirmLogout">确认退出</button>
          </div>
        </div>
      </div>
    </Transition>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import axios from 'axios';

const router = useRouter();
const user = ref(JSON.parse(localStorage.getItem('user') || '{}'));
const venueList = ref([]);
const showLogoutModal = ref(false);

const formatRole = (role) => {
  const map = { 'student': '学生', 'admin': '管理员', 'coach': '教练', 'maintenance': '维修工' };
  return map[role] || role;
};

// 格式化场地类型
const formatVenueType = (type) => {
  const map = { 
    'basketball': '篮球', 'badminton': '羽毛球', 'tennis': '网球',
    'pingpong':'乒乓球', 'volleyball':'排球', 'studio':'操房', 'gym': '健身房'
  };
  return map[type] || '乒乓球';
};

// 侧边栏子菜单的分组逻辑 (仅学生端需要)
const venueGroups = computed(() => {
  const groups = {};
  venueList.value.forEach(venue => {
    if (!groups[venue.type]) {
      groups[venue.type] = { 
        type: venue.type, 
        label: formatVenueType(venue.type), 
        venues: [] 
      };
    }
    groups[venue.type].venues.push(venue);
  });
  return Object.values(groups);
});

const handleVenueClick = (venue) => {
  router.push(`/student/booking/${venue.id}`);
};

const handleLogout = () => {
    // 改为打开弹窗
    showLogoutModal.value = true;
};

const confirmLogout = () => {
    showLogoutModal.value = false;
    localStorage.removeItem('user');
    router.push('/login');
};

const fetchVenues = async () => {
  if (user.value.roleKey !== 'student') return;
  try {
    const res = await axios.get('http://localhost:8080/api/venue/list');
    if (res.data.code === '200') {
      venueList.value = res.data.data;
    }
  } catch (error) {
    console.error('侧边栏加载场地失败:', error);
  }
};

// 添加当前路由名称映射
const route = useRouter().currentRoute;
const currentRouteName = computed(() => {
  const map = {
    'AdminDashboard': '仪表盘',
    'UserManage': '用户管理',
    'VenueManage': '场馆管理',
    'CoachCourses': '我的课程',
    'CoachStudents': '学员管理', // 新增映射
    'CourseMarket': '选课中心',
    'VenueBooking': '场地预约',
    'StudentPersonal': '个人中心',
    'RepairApply': '报修申请',
    'MaintenanceOrders': '维修工单',
    'AdminStats': '数据分析' // 新增数据分析
  };
  return map[route.value.name] || route.value.meta.title || '当前页面';
});

onMounted(() => {
  if (!user.value.id) {
    router.push('/login');
    return;
  }
  fetchVenues();
});
</script>

<style scoped>
.app-container { display: flex; flex-direction: column; height: 100vh; }

/* 顶部导航 */
.top-nav {
  height: 60px; background-color: #2c3e50; color: white;
  display: flex; justify-content: space-between; align-items: center;
  padding: 0 20px; box-shadow: 0 2px 5px rgba(0,0,0,0.1); z-index: 1000;
}
.nav-links { display: flex; align-items: center; }
.nav-links a { color: #ecf0f1; text-decoration: none; margin-left: 20px; font-size: 14px; transition: color 0.3s; }
.nav-links a:hover { color: #42b983; }

.user-profile { margin-left: 30px; display: flex; align-items: center; gap: 15px; }
.user-name-label { font-size: 14px; font-weight: 500; }
.role-badge { font-size: 12px; opacity: 0.8; margin-left: 4px; background: rgba(255,255,255,0.2); padding: 2px 6px; border-radius: 4px; }
.logout-btn {
  background: rgba(255,255,255,0.1); border: 1px solid rgba(255,255,255,0.2);
  color: #fff; padding: 4px 12px; border-radius: 4px; cursor: pointer; font-size: 12px; transition: all 0.3s;
}
.logout-btn:hover { background: #e74c3c; border-color: #e74c3c; }

.main-body { display: flex; flex: 1; overflow: hidden; position: relative; }

/* 侧边栏 */
.sidebar { width: 220px; background-color: #34495e; display: flex; flex-direction: column; z-index: 900; }
.sidebar-menu { padding-top: 10px; }
.menu-label { padding: 15px 20px 5px; font-size: 12px; color: #7f8c8d; text-transform: uppercase; letter-spacing: 1px; }

.sidebar-item {
  display: flex; align-items: center; padding: 18px 20px; color: #bdc3c7;
  text-decoration: none; transition: all 0.3s ease; border-left: 4px solid transparent;
  position: relative;
}
.sidebar-item .icon { margin-right: 12px; font-size: 1.2rem; }
.sidebar-item:hover, .router-link-active { background-color: #2c3e50; color: #fff; border-left: 4px solid #42b983; }

/* 侧边栏二级弹出层 */
.sidebar-group { position: relative; }
.sidebar-popup {
  display: none; position: absolute; left: 100%; top: 0; width: 180px;
  background-color: #ffffff; box-shadow: 4px 0 15px rgba(0,0,0,0.1); border-left: 1px solid #eee; z-index: 950;
}
.sidebar-group:hover .sidebar-popup { display: block; }

.popup-item { position: relative; border-bottom: 1px solid #f9f9f9; }
.popup-label {
  padding: 14px 20px; color: #333; cursor: pointer; font-size: 14px;
  display: flex; justify-content: space-between; align-items: center;
}
.popup-label:hover { background-color: #f0fdf4; color: #42b983; }

.sub-popup {
  display: none; position: absolute; left: 100%; top: 0; width: 200px;
  min-height: 100%; background-color: #ffffff; box-shadow: 4px 0 15px rgba(0,0,0,0.1);
  border-left: 1px solid #eee; padding: 10px; z-index: 960;
}
.popup-item:hover .sub-popup { display: block; }

.sub-title { font-weight: bold; color: #42b983; padding-bottom: 8px; border-bottom: 2px solid #f0fdf4; margin-bottom: 8px; font-size: 14px; }
.sub-link { padding: 8px 10px; color: #666; cursor: pointer; border-radius: 4px; font-size: 13px; transition: all 0.2s; }
.sub-link:hover { background-color: #42b983; color: white; }

.content-area { flex: 1; padding: 20px; background-color: #f5f7fa; overflow-y: auto; }

/* 退出登录弹窗样式 */
.modal-overlay {
  position: fixed; top: 0; left: 0; width: 100%; height: 100%;
  background: rgba(0,0,0,0.5); backdrop-filter: blur(4px);
  display: flex; justify-content: center; align-items: center; z-index: 2000;
}
.logout-card {
  background: white; width: 320px; padding: 30px; border-radius: 16px;
  text-align: center; box-shadow: 0 15px 40px rgba(0,0,0,0.2);
  animation: pop-up 0.3s ease-out;
}
.icon-wrapper { font-size: 48px; margin-bottom: 15px; animation: wave 1s infinite; display: inline-block; transform-origin: 70% 70%; }
.modal-title { margin: 0 0 10px; color: #333; font-size: 20px; }
.modal-desc { color: #666; font-size: 14px; margin-bottom: 25px; line-height: 1.5; }

.modal-actions { display: flex; gap: 15px; }
.btn-cancel {
  flex: 1; padding: 10px; border: 1px solid #eee; background: #f9f9f9;
  border-radius: 8px; cursor: pointer; color: #666; font-weight: bold;
}
.btn-cancel:hover { background: #f0f0f0; }
.btn-confirm-logout {
  flex: 1; padding: 10px; border: none; background: #e74c3c;
  border-radius: 8px; cursor: pointer; color: white; font-weight: bold;
  box-shadow: 0 4px 10px rgba(231, 76, 60, 0.3);
}
.btn-confirm-logout:hover { background: #c0392b; }

@keyframes pop-up { from { opacity: 0; transform: scale(0.9); } to { opacity: 1; transform: scale(1); } }
@keyframes wave { 0%, 100% { transform: rotate(0deg); } 25% { transform: rotate(-10deg); } 75% { transform: rotate(10deg); } }

.fade-enter-active, .fade-leave-active { transition: opacity 0.2s; }
.fade-enter-from, .fade-leave-to { opacity: 0; }
</style>
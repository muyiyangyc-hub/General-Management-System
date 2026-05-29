    <template>
    <div class="help-container">
        <!-- 顶部 Banner -->
        <div class="help-header">
        <h1 class="page-title">帮助中心</h1>
        <p class="page-subtitle">遇到问题？这里有您需要的答案</p>
        <div class="search-box">
            <input 
            v-model="searchText" 
            type="text" 
            placeholder="输入关键词搜索，如：预约、退款..." 
            />
            <span class="search-icon">🔍</span>
        </div>
        </div>

        <div class="help-content">
        <!-- 左侧分类导航 -->
        <aside class="sidebar-nav">
            <ul>
            <li 
                v-for="(category, index) in categories" 
                :key="index"
                :class="{ active: activeCategory === category.id }"
                @click="activeCategory = category.id"
            >
                {{ category.name }}
            </li>
            </ul>
            <!-- 联系卡片已删除 -->
        </aside>

        <!-- 右侧问答列表 -->
        <main class="faq-list">
            <h2 class="category-title">{{ currentCategoryName }}</h2>
            
            <div v-if="filteredFaqs.length === 0" class="empty-state">
            未找到相关问题，请尝试其他关键词
            </div>

            <div 
            v-for="(faq, index) in filteredFaqs" 
            :key="index" 
            class="faq-item"
            :class="{ open: faq.isOpen }"
            >
            <div class="faq-question" @click="toggleFaq(index)">
                <span class="q-text">{{ faq.question }}</span>
                <span class="toggle-icon">{{ faq.isOpen ? '−' : '+' }}</span>
            </div>
            <div class="faq-answer" v-show="faq.isOpen">
                <p v-html="faq.answer"></p>
            </div>
            </div>
        </main>
        </div>
    </div>
    </template>

    <script setup>
    import { ref, computed, reactive } from 'vue';

    const searchText = ref('');
    const activeCategory = ref('booking');

    const categories = [
    { id: 'booking', name: '场地预约' },
    { id: 'course', name: '课程报名' },
    { id: 'account', name: '账号与充值' },
    { id: 'repair', name: '设施报修' },
    { id: 'other', name: '其他问题' }
    ];

    // 模拟 FAQ 数据
    const allFaqs = reactive([
    // --- 场地预约 ---
    {
        categoryId: 'booking',
        question: '如何预约体育馆场地？',
        answer: '登录系统后，点击左侧菜单栏的“场地预约”，选择您想去的场馆（如篮球馆），点击卡片进入详情页。选择日期和时间段，点击“立即预约”并支付即可。',
        isOpen: true
    },
    {
        categoryId: 'booking',
        question: '预约成功后可以取消吗？',
        answer: '可以。请前往“个人中心”->“场地预约”列表，找到对应的订单点击“取消预约”。<br>注意：开场前 <strong>2小时</strong> 内取消可能会扣除部分手续费或无法取消，具体规则请参考场馆公告。',
        isOpen: false
    },
    {
        categoryId: 'booking',
        question: '我想包全场打比赛，怎么操作？',
        answer: '在篮球馆预约页面，顶部有“半场”和“全场”的切换按钮。选择“全场”模式后，您将预约整个篮球场的使用权。',
        isOpen: false
    },
    
    // --- 课程报名 ---
    {
        categoryId: 'course',
        question: '如何报名教练课程？',
        answer: '点击左侧菜单“训练与辅导”，浏览感兴趣的课程。点击“立即报名”并确认支付费用。报名成功后，您可以在“个人中心”查看课程安排。',
        isOpen: false
    },
    {
        categoryId: 'course',
        question: '如果我有事去不了，能退课吗？',
        answer: '可以。在“个人中心”->“我的课程”中，找到对应课程点击“申请退课”，填写理由后提交。教练审核通过后，费用将自动退回您的账户余额。',
        isOpen: false
    },

    // --- 账号与充值 ---
    {
        categoryId: 'account',
        question: '如何给账户充值？',
        answer: '目前系统支持线下充值或联系管理员充值。线上充值功能正在开发中，敬请期待。',
        isOpen: false
    },
    {
        categoryId: 'account',
        question: '忘记密码怎么办？',
        answer: '请联系系统管理员重置密码，或者在登录页点击“忘记密码”尝试找回（需绑定邮箱）。',
        isOpen: false
    },

    // --- 设施报修 ---
    {
        categoryId: 'repair',
        question: '发现器材坏了怎么报修？',
        answer: '点击左侧菜单“器材报修”，填写设备名称、故障描述并上传照片（可选），提交后维修人员会尽快处理。',
        isOpen: false
    },
    {
        categoryId: 'repair',
        question: '报修后多久能修好？',
        answer: '通常维修人员会在 24 小时内接单处理。您可以在报修列表中查看工单的实时进度。',
        isOpen: false
    }
    ]);

    const currentCategoryName = computed(() => {
    const cat = categories.find(c => c.id === activeCategory.value);
    return cat ? cat.name : '搜索结果';
    });

    const filteredFaqs = computed(() => {
    // 如果有搜索词，全局搜索
    if (searchText.value.trim()) {
        const key = searchText.value.toLowerCase();
        return allFaqs.filter(faq => 
        faq.question.toLowerCase().includes(key) || 
        faq.answer.toLowerCase().includes(key)
        );
    }
    // 否则按分类筛选
    return allFaqs.filter(faq => faq.categoryId === activeCategory.value);
    });

    const toggleFaq = (index) => {
    filteredFaqs.value[index].isOpen = !filteredFaqs.value[index].isOpen;
    };
    </script>

    <style scoped>
    .help-container {
    max-width: 1000px;
    margin: 0 auto;
    padding: 20px;
    font-family: -apple-system, BlinkMacSystemFont, "PingFang SC", "Helvetica Neue", Arial, sans-serif;
    min-height: 80vh;
    }

    /* Header */
    .help-header {
    text-align: center;
    padding: 40px 0 60px;
    background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
    border-radius: 20px;
    margin-bottom: 30px;
    }
    .page-title {
    font-size: 32px;
    color: #2c3e50;
    margin-bottom: 10px;
    }
    .page-subtitle {
    color: #7f8c8d;
    margin-bottom: 30px;
    }
    .search-box {
    position: relative;
    width: 500px;
    margin: 0 auto;
    }
    .search-box input {
    width: 100%;
    padding: 15px 20px 15px 50px;
    border: none;
    border-radius: 30px;
    font-size: 16px;
    box-shadow: 0 4px 15px rgba(0,0,0,0.1);
    transition: all 0.3s;
    }
    .search-box input:focus {
    outline: none;
    box-shadow: 0 6px 20px rgba(52, 152, 219, 0.2);
    }
    .search-icon {
    position: absolute;
    left: 20px;
    top: 50%;
    transform: translateY(-50%);
    font-size: 18px;
    color: #95a5a6;
    }

    /* Content Layout */
    .help-content {
    display: flex;
    gap: 40px;
    }

    /* Sidebar */
    .sidebar-nav {
    width: 220px;
    flex-shrink: 0;
    }
    .sidebar-nav ul {
    list-style: none;
    padding: 0;
    margin: 0;
    background: white;
    border-radius: 12px;
    overflow: hidden;
    box-shadow: 0 2px 10px rgba(0,0,0,0.05);
    }
    .sidebar-nav li {
    padding: 15px 20px;
    cursor: pointer;
    color: #555;
    border-left: 4px solid transparent;
    transition: all 0.2s;
    font-weight: 500;
    }
    .sidebar-nav li:hover {
    background-color: #f9f9f9;
    color: #3498db;
    }
    .sidebar-nav li.active {
    background-color: #f0f7ff;
    color: #3498db;
    border-left-color: #3498db;
    }

    /* FAQ List */
    .faq-list {
    flex: 1;
    }
    .category-title {
    font-size: 24px;
    color: #2c3e50;
    margin-bottom: 25px;
    padding-bottom: 10px;
    border-bottom: 1px solid #eee;
    }

    .faq-item {
    background: white;
    border-radius: 10px;
    margin-bottom: 15px;
    border: 1px solid #eee;
    overflow: hidden;
    transition: all 0.3s ease;
    }
    .faq-item:hover {
    box-shadow: 0 4px 12px rgba(0,0,0,0.05);
    border-color: #e0e0e0;
    }
    .faq-item.open {
    border-color: #3498db;
    }

    .faq-question {
    padding: 20px;
    cursor: pointer;
    display: flex;
    justify-content: space-between;
    align-items: center;
    font-weight: 600;
    color: #333;
    }
    .toggle-icon {
    font-size: 20px;
    color: #3498db;
    font-weight: bold;
    }

    .faq-answer {
    padding: 0 20px 20px;
    color: #666;
    font-size: 14px;
    line-height: 1.6;
    border-top: 1px solid #f5f5f5;
    margin-top: -5px;
    padding-top: 15px;
    background-color: #fcfcfc;
    }

    .empty-state {
    text-align: center;
    padding: 40px;
    color: #999;
    }

    @media (max-width: 768px) {
    .help-content { flex-direction: column; }
    .sidebar-nav { width: 100%; }
    .search-box { width: 90%; }
    }
    </style>
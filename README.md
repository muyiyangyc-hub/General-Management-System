# General-Management-System
告别繁琐的线下登记，为全校师生提供即时、透明的在线场地与器材预约服务，显著提升场馆利用率。
# 🚀 高校体育馆管理系统 (Vue3 + Spring Boot)

这是一个基于Spring Boot+Vue的高校体育馆管理系统/针对高校体育场馆资源紧张、人工调度易出错的问题，设计了可视化的场地实时状态看板。重点攻克了在特定时间段内（如开放抢场时）多人并发预定同一场地的数据一致性与并发冲突问题。

## 🌟 项目亮点
- 实现多角色业务流转的全链路闭环设计。
- 基于防冲突机制的高并发场地预约算法。
- 成ECharts的实时运营数据可视化看板。

## 🛠️ 技术栈
- **前端:** Vue 3, Element Plus,Vue Router, Axios,Apache ECharts
- **后端:** Java 17, Spring Boot 3, MyBatis, MySQL,Spring MVC

## 📸 效果展示
*(注意：在这里放上你系统的截图！你可以把截图直接拖拽到 GitHub 的编辑框里，它会自动生成链接)*
- 登录页展示：<img width="1900" height="822" alt="image" src="https://github.com/user-attachments/assets/753ade3a-7364-4b40-a0e0-9a3bedb929e4" />
- 首页展示：<img width="1907" height="884" alt="image" src="https://github.com/user-attachments/assets/ac0bf2f7-3bd8-4316-9220-a91bf34566ad" />
- 用户端场地预约展示：<img width="1911" height="932" alt="image" src="https://github.com/user-attachments/assets/32189632-e504-418c-9601-14a2931bac06" />
- 用户端训练与辅导展示：<img width="1903" height="830" alt="image" src="https://github.com/user-attachments/assets/3eacdfda-6d38-4add-b01b-47b61b4bc8aa" />
- 用户端器材报修展示：<img width="1903" height="854" alt="image" src="https://github.com/user-attachments/assets/e9181a8d-d6db-4b7f-bb49-535e9b7dafb0" />
- 用户端个人中心展示： <img width="1871" height="903" alt="image" src="https://github.com/user-attachments/assets/9e438ff4-e145-433f-bbaa-7d9b11faf0ec" />
- 用户端使用帮助展示： <img width="1884" height="830" alt="image" src="https://github.com/user-attachments/assets/db0f4ace-3676-4819-a706-6df79de48810" />
- 用户端联系我们展示： <img width="1911" height="848" alt="image" src="https://github.com/user-attachments/assets/4df04d9a-615e-478f-b098-6c72986a37e1" />
- 用户端问题反馈展示： <img width="1871" height="812" alt="image" src="https://github.com/user-attachments/assets/e7cf3cb7-27ff-4e53-8d2c-f217e5b13eea" />
- 管理员端预约审核台： <img width="1900" height="731" alt="image" src="https://github.com/user-attachments/assets/24e9f83c-2150-4b3c-875c-66052ceb5a29" />
- 管理员端数据分析： <img width="1900" height="810" alt="image" src="https://github.com/user-attachments/assets/24f1a93d-595f-4663-abf0-dd18d403df91" />
- 管理员端场地管理： <img width="1887" height="869" alt="image" src="https://github.com/user-attachments/assets/b5db2549-929e-4be4-921e-42de28fdf436" />
- 管理员端用户管理： <img width="1904" height="841" alt="image" src="https://github.com/user-attachments/assets/de3f2fe9-aeab-4256-be16-b32be8bd42bf" />
- 管理员端反馈管理： <img width="1875" height="876" alt="image" src="https://github.com/user-attachments/assets/b27696ee-cb09-401c-9768-84c5c33b6e8e" />
- 管理员端反馈管理： <img width="1871" height="758" alt="image" src="https://github.com/user-attachments/assets/886a9815-ed0b-432e-9322-cb00528de80a" />
- 管理员端密码重置审核： <img width="1894" height="744" alt="image" src="https://github.com/user-attachments/assets/34c5a46e-385e-488d-b8d1-911c57f53357" />
- 教练端我的课程管理： <img width="1892" height="678" alt="image" src="https://github.com/user-attachments/assets/82d82744-81ed-4fed-a14d-cc8811a46359" />
- 教练端学员管理： <img width="1905" height="697" alt="image" src="https://github.com/user-attachments/assets/84b68c40-1de9-4c81-9dc0-684073a9386a" />
- 维修人员端工单中心管理： <img width="1893" height="605" alt="image" src="https://github.com/user-attachments/assets/79aeeb2a-381a-4dc9-a3fb-524879f5d067" />

## 🚀 如何在本地运行？

### 1. 数据库准备
- 在本地 MySQL 中创建一个名为 `portfolio_db` 的数据库。
- 运行根目录下的 `gym_management.sql` 脚本导入表结构和测试数据。

### 2. 启动后端 (Spring Boot)
- 使用 IDEA 打开 `backend` 文件夹。
- 修改 `src/main/resources/application.yml` 中的 MySQL 用户名和密码。
- 运行 `BackendApplication.java`。后端将启动在 `8080` 端口。

### 3. 启动前端 (Vue)
- 进入 `frontend` 文件夹，打开终端。
- 运行命令安装依赖：`npm install`
- 运行命令启动项目：`npm run dev`
- 访问终端提供的本地链接（如 `http://localhost:5173/`）。

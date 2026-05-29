<template>
  <div class="pwd-reset-manage">
    <!-- 顶部操作栏 -->
    <div class="header-action">
      <el-radio-group v-model="filterStatus" @change="fetchData">
        <el-radio-button :label="null">全部记录</el-radio-button>
        <el-radio-button :label="0">待处理</el-radio-button>
        <el-radio-button :label="1">已重置</el-radio-button>
        <el-radio-button :label="2">已拒绝</el-radio-button>
      </el-radio-group>
      <el-button type="primary" @click="fetchData">刷 新</el-button>
    </div>

    <!-- 数据表格 -->
    <el-table :data="tableData" v-loading="loading" border stripe style="width: 100%; margin-top: 20px;">
      <el-table-column prop="id" label="申请ID" width="80" align="center" />
      <el-table-column prop="account" label="申请找回的账号/手机号" min-width="180" />
      <el-table-column prop="createTime" label="申请时间" width="180" align="center" />
      <el-table-column prop="updateTime" label="处理时间" width="180" align="center">
        <template #default="scope">
          {{ scope.row.status === 0 ? '-' : scope.row.updateTime }}
        </template>
      </el-table-column>
      
      <el-table-column prop="status" label="状态" width="120" align="center">
        <template #default="scope">
          <el-tag v-if="scope.row.status === 0" type="warning" effect="dark">待处理</el-tag>
          <el-tag v-else-if="scope.row.status === 1" type="success" effect="dark">已重置</el-tag>
          <el-tag v-else-if="scope.row.status === 2" type="danger" effect="dark">已拒绝</el-tag>
        </template>
      </el-table-column>

      <el-table-column label="操作" width="200" align="center" fixed="right">
        <template #default="scope">
          <template v-if="scope.row.status === 0">
            <el-button type="success" size="small" @click="handleApply(scope.row, 1)">同意重置</el-button>
            <el-button type="danger" size="small" @click="handleApply(scope.row, 2)">驳 回</el-button>
          </template>
          <span v-else class="text-gray">处理完毕</span>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import request from '@/utils/request';

const tableData = ref([]);
const loading = ref(false);
const filterStatus = ref(null); // null表示查询全部

// 获取表格数据
const fetchData = async () => {
  loading.value = true;
  try {
    const res = await request.get('/admin/pwd-reset/list', {
      params: { status: filterStatus.value }
    });
    if (res.code === '200' || res.code === 200) {
      tableData.value = res.data;
    }
  } catch (error) {
    ElMessage.error('获取申请列表失败');
  } finally {
    loading.value = false;
  }
};

// 点击处理按钮 (重置或拒绝)
const handleApply = (row, targetStatus) => {
  const isReset = targetStatus === 1;
  const actionText = isReset ? '将该用户的密码重置为 【123456】' : '拒绝该找回密码申请';
  
  ElMessageBox.confirm(`确定要${actionText}吗？`, '操作确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: isReset ? 'warning' : 'info',
  }).then(async () => {
    try {
      const res = await request.post('/admin/pwd-reset/handle', {
        id: row.id,
        account: row.account,
        status: targetStatus
      });
      if (res.code === '200' || res.code === 200) {
        ElMessage.success(isReset ? '密码重置成功' : '已拒绝该申请');
        fetchData(); // 刷新表格
      } else {
        ElMessage.error(res.msg || '操作失败');
      }
    } catch (error) {
      ElMessage.error('网络错误');
    }
  }).catch(() => {});
};

onMounted(() => {
  fetchData();
});
</script>

<style scoped>
.pwd-reset-manage {
  padding: 20px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0,0,0,0.05);
}
.header-action {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.text-gray {
  color: #909399;
  font-size: 13px;
}
</style>
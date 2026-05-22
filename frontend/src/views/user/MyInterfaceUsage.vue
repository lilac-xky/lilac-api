<template>
  <div class="usage-page">
    <div class="panel">
      <div class="panel-header">
        <div>
          <div class="panel-title">我的调用统计</div>
          <div class="panel-sub">展示你在每个已上线接口上的累计调用、剩余次数及状态。如需更多额度，请联系管理员。</div>
        </div>
        <a-button :loading="loading" @click="fetchMine">
          <template #icon>
            <ReloadOutlined />
          </template>
          刷新
        </a-button>
      </div>

      <a-alert v-if="!loading && rows.length === 0" type="info" show-icon
        message="暂无接口配额" description="生成一对 API 密钥即可自动获得已上线接口的免费调用额度。" class="empty-alert" />

      <a-table v-else :columns="columns" :data-source="rows" :loading="loading" :pagination="false" row-key="id"
        size="middle" class="usage-table" :scroll="{ x: 900 }">
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'interfaceMethod'">
            <a-tag :color="getMethodColor(record.interfaceMethod)" class="method-tag">
              {{ record.interfaceMethod || '-' }}
            </a-tag>
          </template>

          <template v-else-if="column.key === 'leftNum'">
            <span :class="leftNumClass(record.leftNum)">{{ record.leftNum ?? 0 }}</span>
          </template>

          <template v-else-if="column.key === 'status'">
            <a-tag :color="record.status === 0 ? 'green' : 'red'">
              {{ record.status === 0 ? '正常' : '禁用' }}
            </a-tag>
          </template>

          <template v-else-if="column.key === 'interfaceStatus'">
            <a-tag :color="record.interfaceStatus === 1 ? 'blue' : 'default'">
              {{ record.interfaceStatus === 1 ? '上线' : '下线' }}
            </a-tag>
          </template>
        </template>
      </a-table>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue';
import { ReloadOutlined } from '@ant-design/icons-vue';
import { listMyUserInterfaceInfo } from '@/api/userInterfaceInfoController';

const loading = ref(false);
const rows = ref<API.UserInterfaceInfoVO[]>([]);

async function fetchMine() {
  loading.value = true;
  try {
    const res = await listMyUserInterfaceInfo();
    rows.value = res.data?.data ?? [];
  } finally {
    loading.value = false;
  }
}

function getMethodColor(method?: string): string {
  switch (method) {
    case 'GET': return 'green';
    case 'POST': return 'blue';
    case 'PUT': return 'orange';
    case 'DELETE': return 'red';
    default: return 'default';
  }
}

function leftNumClass(n?: number) {
  if (n == null) return '';
  if (n <= 0) return 'left-zero';
  if (n <= 10) return 'left-low';
  return '';
}

const columns = computed(() => [
  { title: '接口名称', dataIndex: 'interfaceName', key: 'interfaceName', width: 180, ellipsis: true },
  { title: '请求方式', key: 'interfaceMethod', width: 90, align: 'center' as const },
  { title: '接口地址', dataIndex: 'interfaceUrl', key: 'interfaceUrl', width: 220, ellipsis: true },
  { title: '累计调用', dataIndex: 'totalNum', key: 'totalNum', width: 100, align: 'center' as const },
  { title: '剩余次数', key: 'leftNum', width: 100, align: 'center' as const },
  { title: '配额状态', key: 'status', width: 100, align: 'center' as const },
  { title: '接口状态', key: 'interfaceStatus', width: 100, align: 'center' as const },
]);

onMounted(fetchMine);
</script>

<style scoped>
.usage-page {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.panel {
  background: var(--bg-card);
  border: 1px solid var(--border);
  border-radius: 12px;
  padding: 20px 24px;
  box-shadow: var(--shadow-card);
}

.panel-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
  gap: 16px;
}

.panel-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
}

.panel-sub {
  margin-top: 4px;
  font-size: 12px;
  color: var(--text-secondary);
  max-width: 720px;
}

.empty-alert {
  margin-top: 8px;
}

.method-tag {
  border-radius: var(--radius-pill) !important;
  border: none !important;
  font-size: 12px;
}

.left-low {
  color: #fa8c16;
  font-weight: 600;
}

.left-zero {
  color: #f5222d;
  font-weight: 600;
}

:deep(.ant-table-thead > tr > th) {
  background: var(--bg-page) !important;
  color: var(--text-secondary);
  font-weight: 600;
  font-size: 13px;
  border-bottom: 1px solid var(--border-soft) !important;
}

:deep(.ant-table-tbody > tr > td) {
  border-bottom: 1px solid var(--border-soft) !important;
  font-size: 13px;
}

:deep(.ant-table-tbody > tr:hover > td) {
  background: var(--bg-page) !important;
}

:deep(.ant-table) {
  background: transparent !important;
}
</style>

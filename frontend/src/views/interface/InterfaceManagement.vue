<template>
  <div class="interface-manage">
    <!-- 搜索面板 -->
    <div class="panel search-panel">
      <div class="panel-header tight">
        <div class="panel-title small">条件筛选</div>
      </div>
      <a-form layout="inline" :model="queryForm" class="search-form">
        <a-form-item label="名称">
          <a-input v-model:value="queryForm.name" placeholder="接口名称" allow-clear style="width: 140px" />
        </a-form-item>
        <a-form-item label="路径">
          <a-input v-model:value="queryForm.url" placeholder="接口路径" allow-clear style="width: 160px" />
        </a-form-item>
        <a-form-item label="请求方式">
          <a-select v-model:value="queryForm.method" placeholder="全部" allow-clear style="width: 120px">
            <a-select-option value="GET">GET</a-select-option>
            <a-select-option value="POST">POST</a-select-option>
            <a-select-option value="PUT">PUT</a-select-option>
            <a-select-option value="DELETE">DELETE</a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item label="状态">
          <a-select v-model:value="queryForm.status" placeholder="全部" allow-clear style="width: 100px">
            <a-select-option :value="1">上线</a-select-option>
            <a-select-option :value="0">下线</a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item>
          <a-button type="primary" :loading="loading" @click="handleSearch">
            <template #icon>
              <SearchOutlined />
            </template>
            搜索
          </a-button>
          <a-button style="margin-left: 8px" @click="handleReset">重置</a-button>
        </a-form-item>
      </a-form>
    </div>

    <!-- 表格面板 -->
    <div class="panel table-panel">
      <div class="panel-header tight">
        <div class="panel-title small">
          接口列表
          <span class="total-badge">共 {{ total }} 个接口</span>
        </div>
        <a-button type="primary" size="small" @click="openAddModal">
          <template #icon>
            <PlusOutlined />
          </template>
          新增
        </a-button>
      </div>

      <a-table :columns="columns" :data-source="tableData" :loading="loading" :pagination="false" row-key="id"
        size="middle" class="interface-table" :scroll="{ x: 1000 }" :show-sorter-tooltip="false"
        @change="handleTableChange">
        <template #bodyCell="{ column, record }">
          <!-- 请求方式列 -->
          <template v-if="column.key === 'method'">
            <a-tag :color="getMethodColor(record.method)" class="method-tag">
              {{ record.method }}
            </a-tag>
          </template>

          <!-- 状态列 -->
          <template v-else-if="column.key === 'status'">
            <a-switch :checked="record.status === 1" :loading="statusLoadingId === record.id" checked-children="上线"
              un-checked-children="下线" @change="(val: boolean) => handleStatusChange(record, val)" />
          </template>

          <!-- 创建时间列 -->
          <template v-else-if="column.key === 'createTime'">
            {{ formatTime(record.createTime) }}
          </template>

          <!-- 操作列 -->
          <template v-else-if="column.key === 'action'">
            <a-space>
              <a-button type="link" size="small" class="action-view" @click="openDetailDrawer(record)">
                <template #icon>
                  <EyeOutlined />
                </template>
                详情
              </a-button>
              <a-divider type="vertical" />
              <a-button type="link" size="small" class="action-edit" @click="openEditModal(record)">
                <template #icon>
                  <EditOutlined />
                </template>
                编辑
              </a-button>
              <a-divider type="vertical" />
              <a-button type="link" size="small" danger @click="confirmDelete(record)">
                <template #icon>
                  <DeleteOutlined />
                </template>
                删除
              </a-button>
            </a-space>
          </template>
        </template>
      </a-table>

      <!-- 分页 -->
      <div class="pagination-wrap">
        <a-pagination v-model:current="queryForm.current" v-model:page-size="queryForm.pageSize" :total="total"
          :page-size-options="['10', '20', '50']" show-quick-jumper show-size-changer
          :show-total="(total: number) => `共 ${total} 条`" @change="fetchInterfaces"
          @show-size-change="fetchInterfaces" />
      </div>
    </div>

    <!-- 新增/编辑弹窗 -->
    <a-modal v-model:open="editVisible" :title="isAdd ? '新增接口' : '编辑接口'" :confirm-loading="editLoading" ok-text="保存"
      cancel-text="取消" :width="600" @ok="handleEditOk" @cancel="handleEditCancel">
      <a-form ref="editFormRef" :model="editForm" :rules="editRules" layout="vertical" class="edit-form">

        <!-- 基本信息 -->
        <div class="form-section">
          <div class="form-section-label">基本信息</div>
          <div class="form-row-2">
            <a-form-item label="名称" name="name">
              <a-input v-model:value="editForm.name" placeholder="接口名称" allow-clear />
            </a-form-item>
            <a-form-item label="请求方式" name="method">
              <a-select v-model:value="editForm.method" style="width: 100%">
                <a-select-option value="GET">GET</a-select-option>
                <a-select-option value="POST">POST</a-select-option>
                <a-select-option value="PUT">PUT</a-select-option>
                <a-select-option value="DELETE">DELETE</a-select-option>
              </a-select>
            </a-form-item>
          </div>
          <a-form-item label="接口地址" name="url">
            <a-input v-model:value="editForm.url" placeholder="接口地址" allow-clear />
          </a-form-item>
          <a-form-item label="描述" name="description">
            <a-textarea v-model:value="editForm.description" placeholder="描述" :rows="2" allow-clear />
          </a-form-item>
        </div>

        <a-divider class="edit-divider" />

        <!-- 请求参数 -->
        <div class="form-section">
          <div class="form-section-label">请求参数</div>
          <a-form-item label="请求参数" name="requestParams" style="margin-bottom: 0">
            <a-textarea v-model:value="editForm.requestParams" placeholder="JSON 格式" :rows="3" allow-clear />
          </a-form-item>
        </div>

        <a-divider class="edit-divider" />

        <!-- 请求/响应头 -->
        <div class="form-section">
          <div class="form-section-label">请求与响应头</div>
          <a-form-item label="请求头" name="requestHeader">
            <a-textarea v-model:value="editForm.requestHeader" placeholder="JSON 格式" :rows="3" allow-clear />
          </a-form-item>
          <a-form-item label="响应头" name="responseHeader" style="margin-bottom: 0">
            <a-textarea v-model:value="editForm.responseHeader" placeholder="JSON 格式" :rows="3" allow-clear />
          </a-form-item>
        </div>

        <a-divider class="edit-divider" />

        <!-- 状态设置 -->
        <div class="form-section">
          <div class="form-section-label">状态设置</div>
          <a-form-item label="接口状态" name="status" style="margin-bottom: 0">
            <a-radio-group v-model:value="editForm.status">
              <a-radio :value="1">上线</a-radio>
              <a-radio :value="0">下线</a-radio>
            </a-radio-group>
          </a-form-item>
        </div>

      </a-form>
    </a-modal>

    <!-- 详情抽屉 -->
    <a-drawer v-model:open="detailVisible" title="接口详情" placement="right" :width="640" class="detail-drawer">
      <template v-if="detailRecord">
        <!-- 头部信息 -->
        <div class="detail-head">
          <a-tag :color="getMethodColor(detailRecord.method)" class="method-tag detail-method">
            {{ detailRecord.method }}
          </a-tag>
          <span class="detail-name">{{ detailRecord.name }}</span>
          <a-tag :color="detailRecord.status === 1 ? 'green' : 'default'" class="detail-status-tag">
            {{ detailRecord.status === 1 ? '已上线' : '已下线' }}
          </a-tag>
        </div>
        <div class="detail-url">{{ detailRecord.url || '-' }}</div>

        <!-- 基本信息 -->
        <div class="detail-section">
          <div class="detail-section-label">基本信息</div>
          <a-descriptions :column="2" size="small" bordered>
            <a-descriptions-item label="接口 ID">{{ detailRecord.id }}</a-descriptions-item>
            <a-descriptions-item label="请求方式">{{ detailRecord.method || '-' }}</a-descriptions-item>
            <a-descriptions-item label="创建人">{{ detailRecord.userId ?? '-' }}</a-descriptions-item>
            <a-descriptions-item label="状态">
              {{ detailRecord.status === 1 ? '上线' : '下线' }}
            </a-descriptions-item>
            <a-descriptions-item label="创建时间" :span="2">
              {{ formatTime(detailRecord.createTime) }}
            </a-descriptions-item>
            <a-descriptions-item label="更新时间" :span="2">
              {{ formatTime(detailRecord.updateTime) }}
            </a-descriptions-item>
            <a-descriptions-item label="接口描述" :span="2">
              {{ detailRecord.description || '暂无描述' }}
            </a-descriptions-item>
          </a-descriptions>
        </div>

        <!-- 请求参数 -->
        <div class="detail-section">
          <div class="detail-section-label">请求参数</div>
          <pre class="code-block">{{ formatJson(detailRecord.requestParams) }}</pre>
        </div>

        <!-- 请求头 -->
        <div class="detail-section">
          <div class="detail-section-label">请求头</div>
          <pre class="code-block">{{ formatJson(detailRecord.requestHeader) }}</pre>
        </div>

        <!-- 响应头 -->
        <div class="detail-section">
          <div class="detail-section-label">响应头</div>
          <pre class="code-block">{{ formatJson(detailRecord.responseHeader) }}</pre>
        </div>
      </template>
    </a-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue';
import { message, Modal } from 'ant-design-vue';
import type { FormInstance } from 'ant-design-vue';
import type { Rule } from 'ant-design-vue/es/form';
import {
  SearchOutlined,
  EditOutlined,
  DeleteOutlined,
  PlusOutlined,
  EyeOutlined,
} from '@ant-design/icons-vue';
import {
  listInterfaceInfoByPage,
  addInterfaceInfo,
  updateInterfaceInfo,
  deleteInterfaceInfo,
  onlineInterfaceInfo,
  offlineInterfaceInfo,
} from '@/api/interfaceInfoController';

// ---------- 查询 ----------
const loading = ref(false);
const total = ref(0);
const tableData = ref<API.InterfaceInfo[]>([]);

const queryForm = reactive<API.listInterfaceInfoByPageParams>({
  current: 1,
  pageSize: 10,
  name: undefined,
  url: undefined,
  method: undefined,
  status: undefined,
  sortOrder: 'descend',
});

// 创建时间排序方向（默认降序）
const sortCreateOrder = ref<'descend' | 'ascend'>('descend');

async function fetchInterfaces() {
  loading.value = true;
  try {
    const res = await listInterfaceInfoByPage({ ...queryForm });
    if (res.data?.data) {
      tableData.value = res.data.data.records ?? [];
      total.value = Number(res.data.data.total ?? 0);
    }
  } catch {
    // 错误由 request 拦截器统一弹出提示
  } finally {
    loading.value = false;
  }
}

function formatTime(t?: string) {
  if (!t) return '-';
  const d = new Date(t);
  if (Number.isNaN(d.getTime())) return t;
  const pad = (n: number) => String(n).padStart(2, '0');
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}:${pad(d.getSeconds())}`;
}

function handleSearch() {
  queryForm.current = 1;
  fetchInterfaces();
}

function handleReset() {
  queryForm.name = undefined;
  queryForm.url = undefined;
  queryForm.method = undefined;
  queryForm.status = undefined;
  queryForm.current = 1;
  sortCreateOrder.value = 'descend';
  queryForm.sortOrder = 'descend';
  fetchInterfaces();
}

// 表格变化（仅用于切换创建时间排序方向）
function handleTableChange(_pagination: unknown, _filters: unknown, sorter: { columnKey?: string; field?: string } | undefined) {
  if (!sorter) return;
  const key = sorter.columnKey ?? sorter.field;
  if (key !== 'createTime') return;
  sortCreateOrder.value = sortCreateOrder.value === 'descend' ? 'ascend' : 'descend';
  queryForm.sortOrder = sortCreateOrder.value;
  queryForm.current = 1;
  fetchInterfaces();
}

// ---------- 请求方式颜色 ----------
function getMethodColor(method?: string): string {
  switch (method) {
    case 'GET': return 'green';
    case 'POST': return 'blue';
    case 'PUT': return 'orange';
    case 'DELETE': return 'red';
    default: return 'default';
  }
}

// ---------- 状态切换 ----------
const statusLoadingId = ref<number | undefined>(undefined);

async function handleStatusChange(record: API.InterfaceInfo, val: boolean) {
  statusLoadingId.value = record.id as number;
  try {
    const res = val
      ? await onlineInterfaceInfo({ id: record.id as number })
      : await offlineInterfaceInfo({ id: record.id as number });
    if (res.data?.data) {
      record.status = val ? 1 : 0;
      message.success(val ? '已上线' : '已下线');
    }
  } finally {
    statusLoadingId.value = undefined;
  }
}

// ---------- 删除 ----------
function confirmDelete(record: API.InterfaceInfo) {
  const modal = Modal.confirm({
    title: '确认删除该接口吗？',
    okText: '确认',
    okType: 'danger',
    cancelText: '取消',
    async onOk() {
      try {
        const res = await deleteInterfaceInfo({ id: record.id });
        if (res.data?.data) {
          message.success('删除成功');
          fetchInterfaces();
        }
      } catch {
        modal.destroy();
      }
    },
  });
}

// ---------- 详情 ----------
const detailVisible = ref(false);
const detailRecord = ref<API.InterfaceInfo | null>(null);

function openDetailDrawer(record: API.InterfaceInfo) {
  detailRecord.value = record;
  detailVisible.value = true;
}

function formatJson(raw?: string): string {
  if (!raw || !String(raw).trim()) return '暂无';
  try {
    return JSON.stringify(JSON.parse(raw), null, 2);
  } catch {
    return raw;
  }
}

// ---------- 新增/编辑 ----------
const editVisible = ref(false);
const editLoading = ref(false);
const isAdd = ref(false);
const editFormRef = ref<FormInstance>();
const editForm = reactive<API.InterfaceInfoUpdateRequest & API.InterfaceInfoAddRequest>({
  name: undefined,
  description: undefined,
  url: undefined,
  requestParams: undefined,
  requestHeader: undefined,
  responseHeader: undefined,
  method: undefined,
  status: 1,
});

const editRules: Record<string, Rule[]> = {
  name: [{ required: true, message: '请输入接口名称', trigger: 'blur' }],
  url: [{ required: true, message: '请输入接口地址', trigger: 'blur' }],
  method: [{ required: true, message: '请选择请求方式', trigger: 'change' }],
};

function openAddModal() {
  Object.assign(editForm, {
    id: undefined,
    name: undefined,
    description: undefined,
    url: undefined,
    requestParams: undefined,
    requestHeader: undefined,
    responseHeader: undefined,
    method: undefined,
    status: 1,
  });
  isAdd.value = true;
  editVisible.value = true;
}

function openEditModal(record: API.InterfaceInfo) {
  Object.assign(editForm, {
    id: record.id,
    name: record.name,
    description: record.description,
    url: record.url,
    requestParams: record.requestParams,
    requestHeader: record.requestHeader,
    responseHeader: record.responseHeader,
    method: record.method,
    status: record.status,
  });
  isAdd.value = false;
  editVisible.value = true;
}

async function handleEditOk() {
  try {
    await editFormRef.value?.validate();
  } catch {
    return;
  }
  editLoading.value = true;
  try {
    let res;
    if (isAdd.value) {
      res = await addInterfaceInfo({
        name: editForm.name,
        description: editForm.description,
        url: editForm.url,
        requestParams: editForm.requestParams,
        requestHeader: editForm.requestHeader,
        responseHeader: editForm.responseHeader,
        method: editForm.method,
      });
    } else {
      res = await updateInterfaceInfo({ ...editForm });
    }
    if (res.data?.data !== undefined) {
      message.success(isAdd.value ? '新增成功' : '更新成功');
      editVisible.value = false;
      fetchInterfaces();
    }
  } finally {
    editLoading.value = false;
  }
}

function handleEditCancel() {
  editFormRef.value?.resetFields();
}

// ---------- 表格列定义 ----------
const columns = computed(() => [
  { title: 'ID', dataIndex: 'id', key: 'id', width: 80, ellipsis: true },
  { title: '名称', dataIndex: 'name', key: 'name', width: 140, ellipsis: true },
  { title: '描述', dataIndex: 'description', key: 'description', width: 180, ellipsis: true },
  { title: '接口地址', dataIndex: 'url', key: 'url', width: 180, ellipsis: true },
  { title: '请求方式', key: 'method', width: 90, align: 'center' as const },
  { title: '状态', key: 'status', width: 100, align: 'center' as const },
  {
    title: '创建时间',
    key: 'createTime',
    width: 160,
    sorter: true,
    sortOrder: sortCreateOrder.value,
    sortDirections: ['descend', 'ascend'] as const,
  },
  { title: '操作', key: 'action', width: 200, align: 'center' as const, fixed: 'right' as const },
]);

onMounted(fetchInterfaces);
</script>

<style scoped>
.interface-manage {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.panel {
  background: var(--bg-card);
  border-radius: var(--radius-card);
  padding: 16px 20px;
  box-shadow: var(--shadow-card);
}

.panel-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 14px;
}

.panel-header.tight {
  margin-bottom: 12px;
}

.panel-title {
  font-size: 16px;
  font-weight: 700;
  color: var(--text-primary);
  display: flex;
  align-items: center;
  gap: 10px;
}

.panel-title.small {
  font-size: 14px;
}

.total-badge {
  font-size: 12px;
  color: var(--text-secondary);
  background: var(--bg-page);
  padding: 2px 10px;
  border-radius: var(--radius-pill);
  font-weight: 400;
}

/* 搜索区 */
.search-panel {
  flex-shrink: 0;
}

.search-form {
  flex-wrap: wrap;
  gap: 8px 0;
}

:deep(.ant-form-inline .ant-form-item) {
  margin-right: 12px;
  margin-bottom: 0;
}

:deep(.ant-form-inline .ant-form-item-label) {
  padding-right: 4px;
}

:deep(.ant-form-inline .ant-form-item-label > label) {
  font-size: 13px;
}

:deep(.search-form .ant-input-affix-wrapper) {
  padding: 4px 8px;
}

/* 表格区 */
.table-panel {
  flex-shrink: 0;
}

.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  padding-top: 16px;
  border-top: 1px solid var(--border-soft);
  margin-top: 16px;
}

/* 请求方式标签 */
.method-tag {
  border-radius: var(--radius-pill) !important;
  border: none !important;
  font-size: 12px;
}

/* 操作按钮 */
.action-edit {
  color: var(--primary) !important;
}

.action-edit:hover {
  color: var(--primary-hover) !important;
}

.action-view {
  color: var(--text-secondary) !important;
}

.action-view:hover {
  color: var(--primary) !important;
}

/* 详情抽屉 */
.detail-head {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
  margin-bottom: 6px;
}

.detail-method {
  font-weight: 600;
  margin: 0;
}

.detail-name {
  font-size: 18px;
  font-weight: 700;
  color: var(--text-primary);
}

.detail-status-tag {
  margin-left: auto;
}

.detail-url {
  font-family: 'JetBrains Mono', 'Courier New', monospace;
  font-size: 13px;
  color: var(--text-secondary);
  word-break: break-all;
  background: var(--bg-page);
  padding: 8px 12px;
  border-radius: 6px;
  margin-bottom: 18px;
}

.detail-section {
  margin-bottom: 18px;
}

.detail-section-label {
  font-size: 11px;
  font-weight: 600;
  color: var(--text-secondary);
  letter-spacing: 0.08em;
  text-transform: uppercase;
  margin-bottom: 8px;
}

.code-block {
  margin: 0;
  padding: 12px 14px;
  background: #f6f8fa;
  border: 1px solid var(--border-soft);
  border-radius: 6px;
  font-family: 'JetBrains Mono', 'Courier New', monospace;
  font-size: 12.5px;
  line-height: 1.6;
  color: #1f2933;
  white-space: pre-wrap;
  word-break: break-all;
  max-height: 280px;
  overflow: auto;
}

/* 编辑表单 */
.edit-form {
  padding: 8px 0 0;
}

.edit-divider {
  margin: 8px 0 16px !important;
  border-color: var(--border-soft) !important;
}

.form-section {
  margin-bottom: 4px;
}

.form-section-label {
  font-size: 11px;
  font-weight: 600;
  color: var(--text-secondary);
  letter-spacing: 0.08em;
  text-transform: uppercase;
  margin-bottom: 12px;
}

.form-row-2 {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0 16px;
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

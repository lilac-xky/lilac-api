<template>
  <div class="quota-manage">
    <!-- 搜索面板 -->
    <div class="panel search-panel">
      <div class="panel-header tight">
        <div class="panel-title small">条件筛选</div>
      </div>
      <a-form layout="inline" :model="queryForm" class="search-form">
        <a-form-item label="用户">
          <a-input v-model:value="queryForm.userKeyword" placeholder="账号 / 昵称" allow-clear style="width: 160px" />
        </a-form-item>
        <a-form-item label="接口">
          <a-input v-model:value="queryForm.interfaceKeyword" placeholder="名称 / 路径" allow-clear style="width: 180px" />
        </a-form-item>
        <a-form-item label="状态">
          <a-select v-model:value="queryForm.status" placeholder="全部" allow-clear style="width: 110px">
            <a-select-option :value="0">正常</a-select-option>
            <a-select-option :value="1">禁用</a-select-option>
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
          配额列表
          <span class="total-badge">共 {{ total }} 条记录</span>
        </div>
        <a-button type="primary" size="small" @click="openAddModal">
          <template #icon>
            <PlusOutlined />
          </template>
          新增
        </a-button>
      </div>

      <a-table :columns="columns" :data-source="tableData" :loading="loading" :pagination="false" row-key="id"
        size="middle" class="quota-table" :scroll="{ x: 1200 }" :show-sorter-tooltip="false">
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
            <a-switch :checked="record.status === 0" :loading="statusLoadingId === record.id"
              checked-children="正常" un-checked-children="禁用"
              @change="(val: boolean) => handleStatusChange(record, val)" />
          </template>

          <template v-else-if="column.key === 'createTime'">
            {{ formatTime(record.createTime) }}
          </template>

          <template v-else-if="column.key === 'action'">
            <a-space>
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

      <div class="pagination-wrap">
        <a-pagination v-model:current="queryForm.current" v-model:page-size="queryForm.pageSize" :total="total"
          :page-size-options="['10', '20', '50']" show-quick-jumper show-size-changer
          :show-total="(t: number) => `共 ${t} 条`" @change="fetchData" @show-size-change="fetchData" />
      </div>
    </div>

    <!-- 新增/编辑弹窗 -->
    <a-modal v-model:open="editVisible" :title="isAdd ? '新增配额' : '编辑配额'" :confirm-loading="editLoading"
      ok-text="保存" cancel-text="取消" :width="520" @ok="handleEditOk" @cancel="handleEditCancel">
      <a-form ref="editFormRef" :model="editForm" :rules="editRules" layout="vertical" class="edit-form">
        <a-form-item label="用户 ID" name="userId">
          <a-input-number v-model:value="editForm.userId" :min="1" :disabled="!isAdd" placeholder="目标用户的 ID"
            style="width: 100%" />
        </a-form-item>
        <a-form-item label="接口 ID" name="interfaceInfoId">
          <a-input-number v-model:value="editForm.interfaceInfoId" :min="1" :disabled="!isAdd" placeholder="接口的 ID"
            style="width: 100%" />
        </a-form-item>
        <div class="form-row-2">
          <a-form-item label="累计调用" name="totalNum">
            <a-input-number v-model:value="editForm.totalNum" :min="0" style="width: 100%" />
          </a-form-item>
          <a-form-item label="剩余次数" name="leftNum">
            <a-input-number v-model:value="editForm.leftNum" :min="0" style="width: 100%" />
          </a-form-item>
        </div>
        <a-form-item v-if="!isAdd" label="状态" name="status">
          <a-radio-group v-model:value="editForm.status">
            <a-radio :value="0">正常</a-radio>
            <a-radio :value="1">禁用</a-radio>
          </a-radio-group>
        </a-form-item>
      </a-form>
    </a-modal>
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
} from '@ant-design/icons-vue';
import {
  listUserInterfaceInfoVOByPage,
  addUserInterfaceInfo,
  updateUserInterfaceInfo,
  deleteUserInterfaceInfo,
} from '@/api/userInterfaceInfoController';

const loading = ref(false);
const total = ref(0);
const tableData = ref<API.UserInterfaceInfoVO[]>([]);

const queryForm = reactive<API.UserInterfaceInfoQueryRequest>({
  current: 1,
  pageSize: 10,
  sortOrder: 'descend',
  userKeyword: undefined,
  interfaceKeyword: undefined,
  status: undefined,
});

async function fetchData() {
  loading.value = true;
  try {
    const res = await listUserInterfaceInfoVOByPage({ ...queryForm });
    tableData.value = res.data?.data?.records ?? [];
    total.value = Number(res.data?.data?.total ?? 0);
  } catch {
    // 错误由 request 拦截器统一弹出
  } finally {
    loading.value = false;
  }
}

function handleSearch() {
  queryForm.current = 1;
  fetchData();
}

function handleReset() {
  queryForm.userKeyword = undefined;
  queryForm.interfaceKeyword = undefined;
  queryForm.status = undefined;
  queryForm.current = 1;
  fetchData();
}

function formatTime(t?: string) {
  if (!t) return '-';
  const d = new Date(t);
  if (Number.isNaN(d.getTime())) return t;
  const pad = (n: number) => String(n).padStart(2, '0');
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}:${pad(d.getSeconds())}`;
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

// 状态切换
const statusLoadingId = ref<number | undefined>(undefined);
async function handleStatusChange(record: API.UserInterfaceInfoVO, val: boolean) {
  if (!record.id) return;
  statusLoadingId.value = record.id;
  try {
    const target = val ? 0 : 1;
    const res = await updateUserInterfaceInfo({ id: record.id, status: target });
    if (res.data?.data) {
      record.status = target;
      message.success('已更新');
    }
  } finally {
    statusLoadingId.value = undefined;
  }
}

// 删除
function confirmDelete(record: API.UserInterfaceInfoVO) {
  if (!record.id) return;
  Modal.confirm({
    title: '确认删除该配额记录吗？',
    okText: '确认',
    okType: 'danger',
    cancelText: '取消',
    async onOk() {
      const res = await deleteUserInterfaceInfo({ id: record.id });
      if (res.data?.data) {
        message.success('删除成功');
        fetchData();
      }
    },
  });
}

// 新增 / 编辑
const editVisible = ref(false);
const editLoading = ref(false);
const isAdd = ref(false);
const editFormRef = ref<FormInstance>();
const editForm = reactive<{
  id?: number;
  userId?: number;
  interfaceInfoId?: number;
  totalNum?: number;
  leftNum?: number;
  status?: number;
}>({
  id: undefined,
  userId: undefined,
  interfaceInfoId: undefined,
  totalNum: 0,
  leftNum: 100,
  status: 0,
});

const editRules: Record<string, Rule[]> = {
  userId: [{ required: true, type: 'number', message: '请输入用户 ID', trigger: 'blur' }],
  interfaceInfoId: [{ required: true, type: 'number', message: '请输入接口 ID', trigger: 'blur' }],
  leftNum: [{ required: true, type: 'number', message: '请输入剩余次数', trigger: 'blur' }],
};

function openAddModal() {
  Object.assign(editForm, {
    id: undefined,
    userId: undefined,
    interfaceInfoId: undefined,
    totalNum: 0,
    leftNum: 100,
    status: 0,
  });
  isAdd.value = true;
  editVisible.value = true;
}

function openEditModal(record: API.UserInterfaceInfoVO) {
  Object.assign(editForm, {
    id: record.id,
    userId: record.userId,
    interfaceInfoId: record.interfaceInfoId,
    totalNum: record.totalNum ?? 0,
    leftNum: record.leftNum ?? 0,
    status: record.status ?? 0,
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
      res = await addUserInterfaceInfo({
        userId: editForm.userId,
        interfaceInfoId: editForm.interfaceInfoId,
        totalNum: editForm.totalNum,
        leftNum: editForm.leftNum,
      });
    } else {
      res = await updateUserInterfaceInfo({
        id: editForm.id,
        totalNum: editForm.totalNum,
        leftNum: editForm.leftNum,
        status: editForm.status,
      });
    }
    if (res.data?.data !== undefined) {
      message.success(isAdd.value ? '新增成功' : '更新成功');
      editVisible.value = false;
      fetchData();
    }
  } finally {
    editLoading.value = false;
  }
}

function handleEditCancel() {
  editFormRef.value?.resetFields();
}

const columns = computed(() => [
  { title: 'ID', dataIndex: 'id', key: 'id', width: 80, ellipsis: true },
  { title: '用户账号', dataIndex: 'userAccount', key: 'userAccount', width: 140, ellipsis: true },
  { title: '昵称', dataIndex: 'username', key: 'username', width: 120, ellipsis: true },
  { title: '接口名称', dataIndex: 'interfaceName', key: 'interfaceName', width: 160, ellipsis: true },
  { title: '请求方式', key: 'interfaceMethod', width: 90, align: 'center' as const },
  { title: '接口地址', dataIndex: 'interfaceUrl', key: 'interfaceUrl', width: 200, ellipsis: true },
  { title: '累计调用', dataIndex: 'totalNum', key: 'totalNum', width: 100, align: 'center' as const },
  { title: '剩余次数', key: 'leftNum', width: 100, align: 'center' as const },
  { title: '状态', key: 'status', width: 100, align: 'center' as const },
  { title: '创建时间', key: 'createTime', width: 160 },
  { title: '操作', key: 'action', width: 180, align: 'center' as const, fixed: 'right' as const },
]);

onMounted(fetchData);
</script>

<style scoped>
.quota-manage {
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

.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  padding-top: 16px;
  border-top: 1px solid var(--border-soft);
  margin-top: 16px;
}

.method-tag {
  border-radius: var(--radius-pill) !important;
  border: none !important;
  font-size: 12px;
}

.action-edit {
  color: var(--primary) !important;
}

.action-edit:hover {
  color: var(--primary-hover) !important;
}

.left-low {
  color: #fa8c16;
  font-weight: 600;
}

.left-zero {
  color: #f5222d;
  font-weight: 600;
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

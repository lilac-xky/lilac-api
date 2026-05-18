<template>
    <div class="apikey-page">
        <div class="panel">
            <div class="panel-header">
                <div>
                    <div class="panel-title">我的密钥</div>
                    <div class="panel-sub">用于通过 SDK 调用平台接口的凭证。请妥善保管 secretKey，泄漏可能导致接口被盗用。</div>
                </div>
                <a-button type="primary" :loading="creating" @click="handleCreate">
                    <template #icon>
                        <PlusOutlined />
                    </template>
                    生成新密钥
                </a-button>
            </div>

            <a-table :columns="columns" :data-source="rows" :loading="loading" :pagination="false" row-key="id"
                size="middle">
                <template #bodyCell="{ column, record }">
                    <template v-if="column.key === 'accessKey'">
                        <code class="key-text">{{ record.accessKey }}</code>
                        <a-button type="link" size="small" @click="copy(record.accessKey)">
                            <template #icon>
                                <CopyOutlined />
                            </template>
                        </a-button>
                    </template>
                    <template v-else-if="column.key === 'secreKey'">
                        <code class="key-text">{{ record.secreKey }}</code>
                    </template>
                    <template v-else-if="column.key === 'createTime'">
                        {{ formatTime(record.createTime) }}
                    </template>
                    <template v-else-if="column.key === 'action'">
                        <a-popconfirm title="确定删除这对密钥？删除后立刻失效，且无法恢复。" ok-text="删除" cancel-text="取消"
                            @confirm="handleDelete(record)">
                            <a-button type="link" size="small" danger>
                                <template #icon>
                                    <DeleteOutlined />
                                </template>
                                删除
                            </a-button>
                        </a-popconfirm>
                    </template>
                </template>
            </a-table>
        </div>

        <!-- 显示明文 secretKey 的弹窗 -->
        <a-modal v-model:open="revealVisible" title="密钥已生成" :closable="false" :mask-closable="false" :width="560">
            <a-alert type="warning" show-icon class="reveal-alert" message="secretKey 仅本次显示，请立即复制保存。关闭弹窗后将无法再查看完整密钥。" />
            <div class="reveal-row">
                <div class="reveal-label">accessKey</div>
                <div class="reveal-value">
                    <code class="key-text">{{ revealed?.accessKey }}</code>
                    <a-button size="small" @click="copy(revealed?.accessKey)">
                        <template #icon>
                            <CopyOutlined />
                        </template>
                        复制
                    </a-button>
                </div>
            </div>
            <div class="reveal-row">
                <div class="reveal-label">secretKey</div>
                <div class="reveal-value">
                    <code class="key-text">{{ revealed?.secreKey }}</code>
                    <a-button size="small" @click="copy(revealed?.secreKey)">
                        <template #icon>
                            <CopyOutlined />
                        </template>
                        复制
                    </a-button>
                </div>
            </div>
            <a-checkbox v-model:checked="acknowledged">我已保存密钥</a-checkbox>
            <template #footer>
                <a-button type="primary" :disabled="!acknowledged" @click="closeReveal">关闭</a-button>
            </template>
        </a-modal>
    </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { message } from 'ant-design-vue';
import { PlusOutlined, CopyOutlined, DeleteOutlined } from '@ant-design/icons-vue';
import {
    deleteApiKey,
    generateApiKey,
    listApiKeys,
} from '@/api/apiKeyController';

const loading = ref(false);
const rows = ref<API.ApiKeyVO[]>([]);

const creating = ref(false);
const revealVisible = ref(false);
const revealed = ref<API.ApiKeyVO | null>(null);
const acknowledged = ref(false);

const columns = [
    { title: 'accessKey', key: 'accessKey', dataIndex: 'accessKey', width: 280 },
    { title: 'secretKey', key: 'secreKey', dataIndex: 'secreKey', width: 220 },
    { title: '创建时间', key: 'createTime', dataIndex: 'createTime', width: 180 },
    { title: '操作', key: 'action', width: 100 },
];

function formatTime(t?: string) {
    if (!t) return '-';
    const d = new Date(t);
    if (Number.isNaN(d.getTime())) return t;
    const pad = (n: number) => String(n).padStart(2, '0');
    return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}:${pad(d.getSeconds())}`;
}

async function fetchList() {
    loading.value = true;
    try {
        const res = await listApiKeys();
        rows.value = res.data?.data ?? [];
    } finally {
        loading.value = false;
    }
}

async function handleCreate() {
    creating.value = true;
    try {
        const res = await generateApiKey();
        if (res.data?.data) {
            revealed.value = res.data.data;
            acknowledged.value = false;
            revealVisible.value = true;
            await fetchList();
        }
    } finally {
        creating.value = false;
    }
}

function closeReveal() {
    revealed.value = null;
    revealVisible.value = false;
}

async function handleDelete(record: API.ApiKeyVO) {
    if (!record.id) return;
    await deleteApiKey({ id: record.id });
    message.success('已删除');
    await fetchList();
}

async function copy(text?: string) {
    if (!text) return;
    try {
        await navigator.clipboard.writeText(text);
        message.success('已复制');
    } catch {
        message.error('复制失败，请手动选择文本复制');
    }
}

onMounted(fetchList);
</script>

<style scoped>
.apikey-page {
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

.key-text {
    font-family: 'JetBrains Mono', 'Courier New', monospace;
    font-size: 12px;
    background: var(--bg-page);
    padding: 2px 6px;
    border-radius: 4px;
    word-break: break-all;
}

.reveal-alert {
    margin-bottom: 16px;
}

.reveal-row {
    margin-bottom: 12px;
}

.reveal-label {
    font-size: 12px;
    color: var(--text-secondary);
    margin-bottom: 4px;
}

.reveal-value {
    display: flex;
    align-items: center;
    gap: 10px;
}

.reveal-value .key-text {
    flex: 1;
    font-size: 13px;
}
</style>

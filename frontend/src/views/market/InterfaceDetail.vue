<template>
    <div class="interface-detail">
        <a-spin :spinning="loading">
            <div class="back-bar">
                <a-button type="link" @click="$router.back()">
                    <template #icon>
                        <ArrowLeftOutlined />
                    </template>
                    返回列表
                </a-button>
            </div>

            <div v-if="detail" class="panel detail-card">
                <div class="detail-head">
                    <a-tag :color="getMethodColor(detail.method)" class="method-tag">{{ detail.method }}</a-tag>
                    <h2 class="detail-name">{{ detail.name }}</h2>
                </div>
                <div class="detail-url">{{ detail.url }}</div>

                <a-descriptions :column="1" bordered size="middle" class="detail-table">
                    <a-descriptions-item label="接口名称">{{ detail.name }}</a-descriptions-item>
                    <a-descriptions-item label="请求方法">{{ detail.method }}</a-descriptions-item>
                    <a-descriptions-item label="接口地址">
                        <code>{{ detail.url }}</code>
                    </a-descriptions-item>
                    <a-descriptions-item label="接口描述">
                        {{ detail.description || '暂无描述' }}
                    </a-descriptions-item>
                </a-descriptions>

                <!-- 请求参数 -->
                <div class="doc-section">
                    <div class="doc-section-label">请求参数</div>
                    <pre class="code-block">{{ formatJson(detail.requestParams) }}</pre>
                </div>

                <!-- 请求头 -->
                <div class="doc-section">
                    <div class="doc-section-label">请求头</div>
                    <pre class="code-block">{{ formatJson(detail.requestHeader) }}</pre>
                </div>

                <!-- 响应头 -->
                <div class="doc-section">
                    <div class="doc-section-label">响应头</div>
                    <pre class="code-block">{{ formatJson(detail.responseHeader) }}</pre>
                </div>

                <!-- 在线调用测试 -->
                <div class="doc-section invoke-section">
                    <div class="invoke-header">
                        <div class="doc-section-label">在线调用测试</div>
                        <a-button type="primary" :loading="invoking" @click="handleInvoke">
                            <template #icon>
                                <ThunderboltOutlined />
                            </template>
                            发起调用
                        </a-button>
                    </div>
                    <a-textarea
                        v-model:value="invokeParams"
                        :rows="6"
                        placeholder='请输入 JSON 格式的请求参数，例如：{"username": "MARS"}'
                        class="invoke-input"
                    />
                    <div class="invoke-result">
                        <div class="doc-section-label">响应结果</div>
                        <pre v-if="invokeError" class="code-block result-error">{{ invokeError }}</pre>
                        <pre v-else class="code-block">{{ invokeResult || '尚未发起调用' }}</pre>
                    </div>
                </div>
            </div>
            <a-empty v-else-if="!loading" description="接口不存在或已下线" />
        </a-spin>
    </div>
</template>

<script setup lang="ts">
import { onMounted, ref, watch } from 'vue';
import { useRoute } from 'vue-router';
import { ArrowLeftOutlined, ThunderboltOutlined } from '@ant-design/icons-vue';
import { message } from 'ant-design-vue';
import { getMarketDetail, invokeInterface } from '@/api/interfaceInfoController';

const route = useRoute();
const loading = ref(false);
const detail = ref<API.InterfaceMarketVO | null>(null);

const invokeParams = ref('');
const invokeResult = ref('');
const invokeError = ref('');
const invoking = ref(false);

const methodColors: Record<string, string> = {
    GET: 'green',
    POST: 'blue',
    PUT: 'orange',
    DELETE: 'red',
};
function getMethodColor(method?: string) {
    return method ? methodColors[method.toUpperCase()] ?? 'default' : 'default';
}

function formatJson(raw?: string): string {
    if (!raw || !String(raw).trim()) return '暂无';
    try {
        return JSON.stringify(JSON.parse(raw), null, 2);
    } catch {
        return raw;
    }
}

async function fetchDetail() {
    const id = Array.isArray(route.params.id) ? route.params.id[0] : route.params.id;
    if (!id) {
        detail.value = null;
        return;
    }
    loading.value = true;
    try {
        const res = await getMarketDetail({ id: id as unknown as number }, { silentError: true });
        detail.value = res.data?.data ?? null;
        invokeParams.value = detail.value?.requestParams && String(detail.value.requestParams).trim()
            ? formatJson(detail.value.requestParams)
            : '';
        invokeResult.value = '';
        invokeError.value = '';
    } catch {
        detail.value = null;
    } finally {
        loading.value = false;
    }
}

async function handleInvoke() {
    if (!detail.value?.id) return;
    const raw = invokeParams.value?.trim() ?? '';
    if (raw) {
        try {
            JSON.parse(raw);
        } catch {
            message.error('请求参数必须是合法的 JSON 格式');
            return;
        }
    }
    invoking.value = true;
    invokeError.value = '';
    invokeResult.value = '';
    try {
        const res = await invokeInterface({
            id: detail.value.id,
            requestParams: raw,
        });
        const data = res.data?.data;
        if (data === undefined || data === null) {
            invokeResult.value = '调用成功，无返回内容';
        } else if (typeof data === 'string') {
            invokeResult.value = data;
        } else {
            invokeResult.value = JSON.stringify(data, null, 2);
        }
        message.success('调用成功');
    } catch (e: unknown) {
        const err = e as { message?: string; response?: { data?: { msg?: string } } };
        invokeError.value = err?.response?.data?.msg ?? err?.message ?? '调用失败';
    } finally {
        invoking.value = false;
    }
}

onMounted(fetchDetail);
watch(() => route.params.id, fetchDetail);
</script>

<style scoped>
.interface-detail {
    display: flex;
    flex-direction: column;
    gap: 12px;
}

.back-bar {
    margin-bottom: 4px;
}

.panel {
    background: var(--bg-card);
    border: 1px solid var(--border);
    border-radius: 12px;
    padding: 24px 28px;
    box-shadow: var(--shadow-card);
}

.detail-head {
    display: flex;
    align-items: center;
    gap: 12px;
    margin-bottom: 8px;
}

.method-tag {
    font-weight: 600;
    margin: 0;
}

.detail-name {
    margin: 0;
    font-size: 22px;
    font-weight: 700;
    color: var(--text-primary);
}

.detail-url {
    font-family: 'JetBrains Mono', 'Courier New', monospace;
    font-size: 13px;
    color: var(--text-secondary);
    margin-bottom: 20px;
    word-break: break-all;
}

.detail-table code {
    font-family: 'JetBrains Mono', 'Courier New', monospace;
    background: var(--bg-page);
    padding: 2px 6px;
    border-radius: 4px;
    font-size: 13px;
}

.doc-section {
    margin-top: 20px;
}

.doc-section-label {
    font-size: 12px;
    font-weight: 600;
    color: var(--text-secondary);
    letter-spacing: 0.08em;
    text-transform: uppercase;
    margin-bottom: 8px;
}

.code-block {
    margin: 0;
    padding: 14px 16px;
    background: #f6f8fa;
    border: 1px solid var(--border-soft);
    border-radius: 8px;
    font-family: 'JetBrains Mono', 'Courier New', monospace;
    font-size: 13px;
    line-height: 1.7;
    color: #1f2933;
    white-space: pre-wrap;
    word-break: break-all;
    max-height: 320px;
    overflow: auto;
}

.invoke-section {
    border-top: 1px dashed var(--border-soft);
    padding-top: 20px;
}

.invoke-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 10px;
}

.invoke-header .doc-section-label {
    margin-bottom: 0;
}

.invoke-input {
    font-family: 'JetBrains Mono', 'Courier New', monospace;
    font-size: 13px;
}

.invoke-result {
    margin-top: 16px;
}

.result-error {
    color: #c0392b;
    background: #fdecea;
    border-color: #f5c6cb;
}
</style>

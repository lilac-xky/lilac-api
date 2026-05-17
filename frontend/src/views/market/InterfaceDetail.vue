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
                    <a-descriptions-item label="接口 ID">{{ detail.id }}</a-descriptions-item>
                    <a-descriptions-item label="接口名称">{{ detail.name }}</a-descriptions-item>
                    <a-descriptions-item label="请求方法">{{ detail.method }}</a-descriptions-item>
                    <a-descriptions-item label="接口地址">
                        <code>{{ detail.url }}</code>
                    </a-descriptions-item>
                    <a-descriptions-item label="接口描述">
                        {{ detail.description || '暂无描述' }}
                    </a-descriptions-item>
                </a-descriptions>
            </div>
            <a-empty v-else-if="!loading" description="接口不存在或已下线" />
        </a-spin>
    </div>
</template>

<script setup lang="ts">
import { onMounted, ref, watch } from 'vue';
import { useRoute } from 'vue-router';
import { ArrowLeftOutlined } from '@ant-design/icons-vue';
import { getMarketDetail } from '@/api/interfaceInfoController';

const route = useRoute();
const loading = ref(false);
const detail = ref<API.InterfaceMarketVO | null>(null);

const methodColors: Record<string, string> = {
    GET: 'green',
    POST: 'blue',
    PUT: 'orange',
    DELETE: 'red',
};
function getMethodColor(method?: string) {
    return method ? methodColors[method.toUpperCase()] ?? 'default' : 'default';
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
    } catch {
        detail.value = null;
    } finally {
        loading.value = false;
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
</style>

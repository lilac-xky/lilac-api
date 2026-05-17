<template>
    <div class="interface-market">
        <div class="panel search-panel">
            <a-form layout="inline" :model="queryForm" class="search-form">
                <a-form-item label="名称">
                    <a-input v-model:value="queryForm.name" placeholder="接口名称" allow-clear style="width: 200px"
                        @press-enter="handleSearch" />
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

        <div class="panel list-panel">
            <div class="panel-header">
                <div class="panel-title">
                    接口市场
                    <span class="total-badge">共 {{ total }} 个上线接口</span>
                </div>
            </div>

            <a-spin :spinning="loading">
                <a-empty v-if="!loading && records.length === 0" description="暂无上线接口" />
                <div v-else class="card-grid">
                    <div v-for="item in records" :key="item.id" class="market-card" @click="goDetail(item.id!)">
                        <div class="card-head">
                            <a-tag :color="getMethodColor(item.method)" class="method-tag">{{ item.method }}</a-tag>
                            <h3 class="card-name">{{ item.name }}</h3>
                        </div>
                        <div class="card-url">{{ item.url || '-' }}</div>
                        <div class="card-desc">{{ item.description || '暂无描述' }}</div>
                        <a-button type="link" class="card-action">
                            查看详情
                            <template #icon>
                                <ArrowRightOutlined />
                            </template>
                        </a-button>
                    </div>
                </div>
            </a-spin>

            <div class="pagination-wrap">
                <a-pagination v-model:current="queryForm.current" v-model:page-size="queryForm.pageSize" :total="total"
                    :page-size-options="['12', '24', '48']" show-quick-jumper show-size-changer
                    :show-total="(t: number) => `共 ${t} 条`" @change="fetchList" @show-size-change="fetchList" />
            </div>
        </div>
    </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue';
import { useRouter } from 'vue-router';
import { SearchOutlined, ArrowRightOutlined } from '@ant-design/icons-vue';
import { marketList } from '@/api/interfaceInfoController';

const router = useRouter();
const loading = ref(false);
const records = ref<API.InterfaceMarketVO[]>([]);
const total = ref(0);

const queryForm = reactive({
    current: 1,
    pageSize: 12,
    name: '',
});

const methodColors: Record<string, string> = {
    GET: 'green',
    POST: 'blue',
    PUT: 'orange',
    DELETE: 'red',
};
function getMethodColor(method?: string) {
    return method ? methodColors[method.toUpperCase()] ?? 'default' : 'default';
}

async function fetchList() {
    loading.value = true;
    try {
        const res = await marketList({
            current: queryForm.current,
            pageSize: queryForm.pageSize,
            name: queryForm.name || undefined,
        });
        const page = res.data?.data;
        records.value = page?.records ?? [];
        total.value = page?.total ?? 0;
    } finally {
        loading.value = false;
    }
}

function handleSearch() {
    queryForm.current = 1;
    fetchList();
}

function handleReset() {
    queryForm.name = '';
    queryForm.current = 1;
    fetchList();
}

function goDetail(id: number) {
    router.push(`/market/${id}`);
}

onMounted(fetchList);
</script>

<style scoped>
.interface-market {
    display: flex;
    flex-direction: column;
    gap: 16px;
}

.panel {
    background: var(--bg-card);
    border: 1px solid var(--border);
    border-radius: 12px;
    padding: 16px 20px;
    box-shadow: var(--shadow-card);
}

.panel-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 16px;
}

.panel-title {
    font-size: 16px;
    font-weight: 600;
    color: var(--text-primary);
}

.total-badge {
    margin-left: 10px;
    font-size: 12px;
    font-weight: 400;
    color: var(--text-secondary);
    padding: 2px 10px;
    background: var(--bg-page);
    border-radius: 12px;
}

.card-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
    gap: 14px;
}

.market-card {
    border: 1px solid var(--border-soft);
    border-radius: 10px;
    padding: 14px 16px;
    background: #fff;
    cursor: pointer;
    transition: all 0.2s ease;
    display: flex;
    flex-direction: column;
    gap: 8px;
    min-height: 150px;
}

.market-card:hover {
    border-color: var(--primary-soft);
    box-shadow: 0 8px 24px rgba(26, 35, 50, 0.06);
    transform: translateY(-2px);
}

.card-head {
    display: flex;
    align-items: center;
    gap: 8px;
    min-width: 0;
}

.method-tag {
    margin: 0;
    font-weight: 600;
    flex-shrink: 0;
}

.card-name {
    margin: 0;
    font-size: 15px;
    font-weight: 600;
    color: var(--text-primary);
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
}

.card-url {
    font-family: 'JetBrains Mono', 'Courier New', monospace;
    font-size: 12px;
    color: var(--text-secondary);
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
}

.card-desc {
    font-size: 13px;
    color: var(--text-secondary);
    line-height: 1.6;
    flex: 1;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
    overflow: hidden;
}

.card-action {
    align-self: flex-end;
    padding: 0;
    height: auto;
}

.pagination-wrap {
    margin-top: 16px;
    text-align: right;
}
</style>

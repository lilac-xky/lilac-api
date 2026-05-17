<template>
    <div class="global-header">
        <div class="header-left">
            <h1 class="page-title">{{ pageTitle }}</h1>
            <p class="page-subtitle">{{ pageSubtitle }}</p>
        </div>
        <div class="header-right">
            <a-badge :count="0" :dot="true">
                <a-button shape="circle" class="icon-btn">
                    <template #icon>
                        <BellOutlined />
                    </template>
                </a-button>
            </a-badge>
            <a-dropdown placement="bottomRight">
                <div class="user-chip">
                    <a-avatar :size="32" :src="getAvatarSrc(userStore.loginUser?.avatar)" class="user-avatar">
                        <template #icon>
                            <UserOutlined />
                        </template>
                    </a-avatar>
                    <span class="user-name">{{ userStore.loginUser?.username || 'Admin' }}</span>
                </div>
                <template #overlay>
                    <a-menu @click="handleMenuClick">
                        <a-menu-item key="profile">
                            <UserOutlined /> 个人中心
                        </a-menu-item>
                        <a-menu-item key="settings">
                            <SettingOutlined /> 设置
                        </a-menu-item>
                        <a-menu-divider />
                        <a-menu-item key="logout">
                            <LogoutOutlined /> 退出登录
                        </a-menu-item>
                    </a-menu>
                </template>
            </a-dropdown>
        </div>
    </div>
</template>

<script setup lang="ts">
import { computed } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { message, Modal } from 'ant-design-vue';
import {
    BellOutlined,
    UserOutlined,
    SettingOutlined,
    LogoutOutlined,
} from '@ant-design/icons-vue';
import { logout as adminLogout } from '@/api/adminController';
import { logout as userLogout } from '@/api/userController';
import { useUserStore } from '@/stores/user';

const route = useRoute();
const router = useRouter();
const userStore = useUserStore();

function getAvatarSrc(url?: string | null): string | undefined {
    if (!url) return undefined;
    if (!url.includes('.aliyuncs.com')) return url;
    if (url.includes('x-oss-process')) return url;
    return url + '?x-oss-process=image/resize,w_200/format,webp';
}

// 页面标题和副标题映射
const titleMap: Record<string, { title: string; subtitle: string }> = {
    '/': { title: '仪表盘', subtitle: '欢迎回到后台管理系统' },
    '/user/manage': { title: '用户管理', subtitle: '管理所有用户' },
    '/interface/manage': { title: '接口管理', subtitle: '维护平台开放接口' },
    '/market': { title: '接口市场', subtitle: '浏览平台开放接口' },
    '/user/apikey': { title: '我的密钥', subtitle: '管理 SDK 调用密钥' },
};

function lookupTitle(path: string) {
    if (titleMap[path]) return titleMap[path];
    if (path.startsWith('/market/')) return { title: '接口详情', subtitle: '查看接口元数据' };
    return { title: '仪表盘', subtitle: '' };
}

const pageTitle = computed(() => lookupTitle(route.path).title);
const pageSubtitle = computed(() => lookupTitle(route.path).subtitle);

// 处理菜单点击事件
async function handleMenuClick({ key }: { key: string }) {
    if (key === 'logout') {
        Modal.confirm({
            title: '确认退出登录？',
            okText: '退出',
            cancelText: '取消',
            onOk: async () => {
                const isUser = userStore.loginType === 'user';
                try {
                    if (isUser) {
                        await userLogout({ silentError: true });
                    } else {
                        await adminLogout({ silentError: true });
                    }
                } catch {
                    // ignore, still clear local state
                } finally {
                    userStore.clearLoginUser();
                    message.success('已退出登录');
                    router.push('/login');
                }
            },
        });
    }
}
</script>

<style scoped>
.global-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 16px;
}

.header-left {
    display: flex;
    flex-direction: column;
    gap: 2px;
    min-width: 0;
}

.page-title {
    font-size: 24px;
    font-weight: 700;
    color: var(--text-primary);
    line-height: 1.2;
    margin: 0;
}

.page-subtitle {
    font-size: 13px;
    color: var(--text-secondary);
    margin: 0;
    line-height: 1.2;
}

.header-right {
    display: flex;
    align-items: center;
    gap: 12px;
}

.icon-btn {
    background: #fff !important;
    border: 1px solid var(--border) !important;
    box-shadow: var(--shadow-card);
    color: var(--text-secondary) !important;
}

.icon-btn:hover {
    color: var(--primary) !important;
    border-color: var(--primary-soft) !important;
    transform: translateY(-1px);
}

.user-chip {
    display: flex;
    align-items: center;
    gap: 8px;
    padding: 4px 12px 4px 4px;
    background: #fff;
    border-radius: var(--radius-pill);
    cursor: pointer;
    box-shadow: var(--shadow-card);
    transition: all 0.2s ease;
}

.user-chip:hover {
    transform: translateY(-1px);
    box-shadow: var(--shadow-hover);
}

.user-name {
    font-size: 13px;
    font-weight: 500;
    color: var(--text-primary);
}
</style>

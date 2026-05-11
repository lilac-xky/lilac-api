<template>
  <div class="home">
    <!-- 顶部：欢迎卡片 -->
    <div class="panel greet-panel">
      <div class="greet-text">
        <div class="greet-hello">{{ greeting }}, Admin 👋</div>
        <div class="greet-sub">{{ today }}</div>
      </div>
      <a-avatar :size="56" class="greet-avatar">
        <template #icon>
          <UserOutlined />
        </template>
      </a-avatar>
    </div>

    <!-- 快捷操作 -->
    <div class="panel quick-panel">
      <div class="panel-header">
        <div>
          <div class="panel-title">快捷操作</div>
          <div class="panel-desc">一键进入常用功能</div>
        </div>
      </div>
      <div class="quick-grid">
        <div v-for="(q, i) in quickActions" :key="i" class="quick-item" :style="{ '--c': q.color } as any"
          @click="q.onClick">
          <div class="quick-icon">
            <component :is="q.icon" />
          </div>
          <div class="quick-label">{{ q.label }}</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, h } from 'vue';
import { useRouter } from 'vue-router';
import {
  UserOutlined,
  TeamOutlined,
  ApiOutlined,
  SettingOutlined,
} from '@ant-design/icons-vue';

const router = useRouter();

// 问候语
const greeting = computed(() => {
  const hour = new Date().getHours();
  if (hour < 6) return '夜深了';
  if (hour < 9) return '早上好';
  if (hour < 12) return '上午好';
  if (hour < 14) return '中午好';
  if (hour < 18) return '下午好';
  return '晚上好';
});

// 今天日期
const today = computed(() => {
  const d = new Date();
  const weekDays = ['日', '一', '二', '三', '四', '五', '六'];
  return `${d.getMonth() + 1}月${d.getDate()}日 星期${weekDays[d.getDay()] ?? ''}`;
});

// 快捷操作
const quickActions = [
  { label: '用户管理', icon: h(TeamOutlined), color: '#1890ff', onClick: () => router.push('/user/manage') },
  { label: '接口管理', icon: h(ApiOutlined), color: '#722ed1', onClick: () => router.push('/interface/manage') },
  { label: '设置', icon: h(SettingOutlined), color: '#13c2c2', onClick: () => { } },
];
</script>

<style scoped>
.home {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.panel {
  background: var(--bg-card);
  border-radius: var(--radius-card);
  padding: 18px 20px;
  box-shadow: var(--shadow-card);
  display: flex;
  flex-direction: column;
}

.panel-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  margin-bottom: 14px;
}

.panel-title {
  font-size: 16px;
  font-weight: 700;
  color: var(--text-primary);
}

.panel-desc {
  font-size: 12px;
  color: var(--text-secondary);
  margin-top: 2px;
}

/* 快捷操作 */
.quick-panel {
  overflow: hidden;
}

.quick-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(120px, 1fr));
  gap: 10px;
}

.quick-item {
  --c: transparent;
  background: var(--bg-page);
  border-radius: 12px;
  padding: 14px 8px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  transition: all 0.25s ease;
  border: 1px solid transparent;
}

.quick-item:hover {
  transform: translateY(-2px);
  background: #fff;
  border-color: var(--c);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.06);
}

.quick-icon {
  width: 36px;
  height: 36px;
  border-radius: 10px;
  background: var(--c);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
  opacity: 0.9;
  transition: all 0.25s ease;
}

.quick-item:hover .quick-icon {
  transform: scale(1.08);
  opacity: 1;
}

.quick-label {
  font-size: 12px;
  color: var(--text-primary);
  font-weight: 500;
}

/* 欢迎面板 */
.greet-panel {
  flex-direction: row;
  align-items: center;
  justify-content: space-between;
  background: linear-gradient(135deg, var(--bg-sider) 0%, var(--bg-sider-light) 100%);
  color: #fff;
  padding: 16px 20px;
  position: relative;
  overflow: hidden;
}

.greet-panel::before {
  content: '';
  position: absolute;
  width: 200px;
  height: 200px;
  border-radius: 50%;
  background: radial-gradient(circle, var(--primary), transparent 70%);
  opacity: 0.22;
  top: -60px;
  right: -60px;
  pointer-events: none;
}

.greet-text {
  min-width: 0;
  position: relative;
  z-index: 1;
}

.greet-hello {
  font-size: 16px;
  font-weight: 700;
  color: #fff;
}

.greet-sub {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.7);
  margin-top: 4px;
}

.greet-avatar {
  background: rgba(196, 160, 98, 0.22) !important;
  position: relative;
  z-index: 1;
}
</style>

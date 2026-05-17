<template>
    <div class="register-stage">
        <div class="register-card">
            <div class="register-head">
                <div class="brand-mark">L</div>
                <h2>开发者注册</h2>
                <p class="sub">注册后即可登录开发者门户，浏览接口并管理调用密钥</p>
            </div>

            <a-form :model="formState" :rules="rules" layout="vertical" @finish="handleRegister">
                <a-form-item label="账号" name="userAccount">
                    <a-input v-model:value="formState.userAccount" placeholder="请输入账号" size="large" allow-clear>
                        <template #prefix>
                            <UserOutlined />
                        </template>
                    </a-input>
                </a-form-item>

                <a-form-item label="邮箱" name="email">
                    <a-input v-model:value="formState.email" placeholder="请输入邮箱" size="large" allow-clear>
                        <template #prefix>
                            <MailOutlined />
                        </template>
                    </a-input>
                </a-form-item>

                <a-form-item label="验证码" name="code">
                    <div class="code-row">
                        <a-input v-model:value="formState.code" placeholder="邮箱验证码" size="large" allow-clear />
                        <a-button :disabled="codeCountdown > 0" :loading="codeSending" @click="handleSendCode">
                            {{ codeCountdown > 0 ? `${codeCountdown}s` : '获取验证码' }}
                        </a-button>
                    </div>
                </a-form-item>

                <a-form-item label="密码" name="password">
                    <a-input-password v-model:value="formState.password" placeholder="6-20 位密码" size="large" allow-clear>
                        <template #prefix>
                            <LockOutlined />
                        </template>
                    </a-input-password>
                </a-form-item>

                <a-form-item label="确认密码" name="checkPassword">
                    <a-input-password v-model:value="formState.checkPassword" placeholder="再次输入密码" size="large"
                        allow-clear>
                        <template #prefix>
                            <LockOutlined />
                        </template>
                    </a-input-password>
                </a-form-item>

                <a-form-item>
                    <a-button type="primary" html-type="submit" size="large" block :loading="loading"
                        class="submit-btn">
                        注 册
                    </a-button>
                </a-form-item>
            </a-form>

            <div class="register-foot">
                已有账号？<router-link to="/login" class="link-back">立即登录</router-link>
            </div>
        </div>
    </div>
</template>

<script setup lang="ts">
import { onUnmounted, reactive, ref } from 'vue';
import { useRouter } from 'vue-router';
import { message } from 'ant-design-vue';
import { UserOutlined, LockOutlined, MailOutlined } from '@ant-design/icons-vue';
import type { Rule } from 'ant-design-vue/es/form';
import { register, sendRegisterCode } from '@/api/userController';

const router = useRouter();
const loading = ref(false);
const codeSending = ref(false);
const codeCountdown = ref(0);
let timer: ReturnType<typeof setInterval> | null = null;

const formState = reactive<API.UserRegisterRequest>({
    userAccount: '',
    email: '',
    password: '',
    checkPassword: '',
    code: '',
});

const rules: Record<string, Rule[]> = {
    userAccount: [
        { required: true, message: '请输入账号', trigger: 'blur' },
        { max: 50, message: '账号过长', trigger: 'blur' },
    ],
    email: [
        { required: true, message: '请输入邮箱', trigger: 'blur' },
        { type: 'email', message: '邮箱格式不正确', trigger: 'blur' },
    ],
    code: [{ required: true, message: '请输入验证码', trigger: 'blur' }],
    password: [
        { required: true, message: '请输入密码', trigger: 'blur' },
        { min: 6, max: 20, message: '密码长度 6-20 位', trigger: 'blur' },
    ],
    checkPassword: [
        { required: true, message: '请再次输入密码', trigger: 'blur' },
        {
            validator: (_rule, value) => {
                if (value && value !== formState.password) {
                    return Promise.reject('两次密码不一致');
                }
                return Promise.resolve();
            },
            trigger: 'blur',
        },
    ],
};

function startCountdown() {
    codeCountdown.value = 60;
    timer = setInterval(() => {
        codeCountdown.value -= 1;
        if (codeCountdown.value <= 0 && timer) {
            clearInterval(timer);
            timer = null;
        }
    }, 1000);
}

async function handleSendCode() {
    if (!formState.email) {
        message.warning('请先输入邮箱');
        return;
    }
    codeSending.value = true;
    try {
        await sendRegisterCode({ email: formState.email });
        message.success('验证码已发送，请查收邮箱');
        startCountdown();
    } catch {
        // 拦截器统一弹错
    } finally {
        codeSending.value = false;
    }
}

async function handleRegister() {
    loading.value = true;
    try {
        await register(formState);
        message.success('注册成功，请登录');
        router.push('/login');
    } catch {
        // 拦截器统一弹错
    } finally {
        loading.value = false;
    }
}

onUnmounted(() => {
    if (timer) clearInterval(timer);
});
</script>

<style scoped>
.register-stage {
    min-height: 100vh;
    width: 100vw;
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 40px 20px;
    background:
        radial-gradient(circle at 20% 30%, rgba(196, 160, 98, 0.08), transparent 45%),
        radial-gradient(circle at 80% 70%, rgba(26, 35, 50, 0.06), transparent 45%),
        var(--bg-page);
}

.register-card {
    width: 100%;
    max-width: 440px;
    background: var(--bg-card);
    border: 1px solid var(--border);
    border-radius: 20px;
    box-shadow: 0 24px 60px rgba(26, 35, 50, 0.16), 0 8px 20px rgba(26, 35, 50, 0.06);
    padding: 40px 36px;
}

.register-head {
    text-align: center;
    margin-bottom: 24px;
}

.brand-mark {
    width: 44px;
    height: 44px;
    border-radius: 10px;
    background: var(--primary);
    color: #fff;
    display: flex;
    align-items: center;
    justify-content: center;
    font-weight: 800;
    font-size: 20px;
    margin: 0 auto 12px;
    box-shadow: 0 4px 12px rgba(196, 160, 98, 0.3);
}

.register-head h2 {
    margin: 0 0 6px;
    font-size: 22px;
    font-weight: 700;
    color: var(--text-primary);
}

.register-head .sub {
    margin: 0;
    color: var(--text-secondary);
    font-size: 13px;
}

.code-row {
    display: flex;
    gap: 8px;
}

.code-row :first-child {
    flex: 1;
}

.submit-btn {
    height: 46px !important;
    border-radius: var(--radius-sm) !important;
    font-size: 15px;
    font-weight: 600;
    letter-spacing: 2px;
}

.register-foot {
    margin-top: 16px;
    padding-top: 16px;
    border-top: 1px solid var(--border-soft);
    text-align: center;
    font-size: 13px;
    color: var(--text-muted);
}

.link-back {
    color: var(--primary-hover);
    font-weight: 500;
}

.link-back:hover {
    color: var(--primary);
}
</style>

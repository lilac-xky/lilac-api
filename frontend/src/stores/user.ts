import { defineStore } from 'pinia';
import { computed, ref } from 'vue';

const STORAGE_KEY = 'lilac-blog-admin';

// 读取本地存储的用户信息
function readStorage(): API.LoginUserVO | null {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    return raw ? (JSON.parse(raw) as API.LoginUserVO) : null;
  } catch {
    return null;
  }
}

// 用户信息存储
export const useUserStore = defineStore('user', () => {
  const loginUser = ref<API.LoginUserVO | null>(readStorage());

  function setLoginUser(user: API.LoginUserVO, loginType: 'admin' | 'user') {
    const merged = { ...user, loginType } as API.LoginUserVO;
    loginUser.value = merged;
    localStorage.setItem(STORAGE_KEY, JSON.stringify(merged));
  }

  function clearLoginUser() {
    loginUser.value = null;
    localStorage.removeItem(STORAGE_KEY);
  }

  const loginType = computed<'admin' | 'user' | null>(
    () => loginUser.value?.loginType ?? null,
  );

  return { loginUser, loginType, setLoginUser, clearLoginUser };
});

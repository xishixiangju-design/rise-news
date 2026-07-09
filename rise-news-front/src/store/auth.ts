import { defineStore } from 'pinia';
import { ref } from 'vue';
import request from '../utils/request';

export interface UserInfo {
    id: number;
    email: string;
    nickname: string;
    isPaid: number;
    role: string;
    createdAt: string;
}

/**
 * 認証ストア (Auth Store)
 * - ユーザーのログイン状態、トークン、および権限（課金状態など）を管理する
 */
export const useAuthStore = defineStore('auth', () => {
    // ローカルストレージからトークンを初期化
    const token = ref<string | null>(localStorage.getItem('token'));
    
    // 有料会員（プレミアムユーザー）かどうかのフラグ
    const isPaid = ref<boolean>(false);

    // ユーザー情報
    const userInfo = ref<UserInfo | null>(null);

    // 未読通知数
    const unreadCount = ref<number>(0);

    /**
     * トークンをセットし、ローカルストレージに永続化する
     * @param newToken サーバーから取得したJWTトークン
     */
    const setToken = (newToken: string) => {
        token.value = newToken;
        localStorage.setItem('token', newToken);
    };

    /**
     * 未読通知数を取得する
     */
    const fetchUnreadCount = async () => {
        if (!token.value) return;
        try {
            const count: any = await request.get('/notifications/unread-count');
            unreadCount.value = count;
        } catch (error) {
            console.error('Failed to fetch unread count:', error);
        }
    };

    /**
     * ユーザー情報を取得する
     */
    const fetchUserInfo = async () => {
        if (!token.value) return null;
        try {
            const data: any = await request.get('/users/me');
            userInfo.value = data;
            isPaid.value = data.isPaid === 1;
            fetchUnreadCount(); // Fetch unread count after user info is loaded
            return data;
        } catch (error) {
            console.error('Failed to fetch user info:', error);
            clearAuth();
            return null;
        }
    };

    /**
     * ログアウト処理：認証情報をクリアする
     */
    const clearAuth = () => {
        token.value = null;
        isPaid.value = false;
        userInfo.value = null;
        unreadCount.value = 0;
        localStorage.removeItem('token');
    };

    return {
        token,
        isPaid,
        userInfo,
        unreadCount,
        setToken,
        fetchUserInfo,
        fetchUnreadCount,
        clearAuth
    };
});

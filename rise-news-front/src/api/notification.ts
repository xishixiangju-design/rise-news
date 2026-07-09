import request from '../utils/request';

export interface NotificationVO {
    id: number;
    userId: number;
    senderId: number;
    senderName: string;
    type: string;
    sourceId: number;
    content: string;
    isRead: boolean;
    createdAt: string;
}

export interface PageResult<T> {
    records: T[];
    total: number;
    size: number;
    current: number;
}

export const getUnreadCount = () => {
    return request.get<any, number>('/notifications/unread-count');
};

export const getNotificationList = (page = 1, size = 20) => {
    return request.get<any, PageResult<NotificationVO>>('/notifications/list', { params: { page, size } });
};

export const markAsRead = (id: number) => {
    return request.put<any, boolean>(`/notifications/read/${id}`);
};

export const markAllAsRead = () => {
    return request.put<any, boolean>('/notifications/read-all');
};

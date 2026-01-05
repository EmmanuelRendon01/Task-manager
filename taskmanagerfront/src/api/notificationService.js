import api from './axios';

export const notificationService = {
  async getNotifications() {
    const response = await api.get('/notifications');
    return response.data;
  },

  async getUnreadNotifications() {
    const response = await api.get('/notifications/unread');
    return response.data;
  },

  async getUnreadCount() {
    const response = await api.get('/notifications/unread/count');
    return response.data.count;
  },

  async markAsRead(notificationId) {
    await api.patch(`/notifications/${notificationId}/read`);
  },

  async markAllAsRead() {
    await api.patch('/notifications/read-all');
  },
};

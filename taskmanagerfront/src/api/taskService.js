import api from './axios';

export const taskService = {
  async createTask(projectId, title) {
    const response = await api.post(`/projects/${projectId}/tasks`, { title });
    return response.data;
  },

  async completeTask(taskId) {
    const response = await api.patch(`/tasks/${taskId}/complete`);
    return response.data;
  },
};

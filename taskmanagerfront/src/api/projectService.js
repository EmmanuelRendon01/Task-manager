import api from './axios';

export const projectService = {
  async getProjects() {
    const response = await api.get('/projects');
    return response.data;
  },

  async createProject(name) {
    const response = await api.post('/projects', { name });
    return response.data;
  },

  async activateProject(projectId) {
    const response = await api.patch(`/projects/${projectId}/activate`);
    return response.data;
  },

  async getProjectTasks(projectId) {
    const response = await api.get(`/projects/${projectId}/tasks`);
    return response.data;
  },

  // Obtener proyectos con sus tareas incluidas
  async getProjectsWithTasks() {
    const projectsResponse = await api.get('/projects');
    const projects = projectsResponse.data;
    
    // Para cada proyecto, obtener sus tareas
    const projectsWithTasks = await Promise.all(
      projects.map(async (project) => {
        try {
          const tasksResponse = await api.get(`/projects/${project.id}/tasks`);
          return { ...project, tasks: tasksResponse.data };
        } catch {
          return { ...project, tasks: [] };
        }
      })
    );
    
    return projectsWithTasks;
  },
};

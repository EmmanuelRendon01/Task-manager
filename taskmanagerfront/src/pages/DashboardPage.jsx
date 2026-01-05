import { useState, useEffect } from 'react';
import { projectService } from '../api/projectService';
import { taskService } from '../api/taskService';
import Navbar from '../components/Navbar';
import { useAlert, useConfirm } from '../components/Alert';

export default function DashboardPage() {
  const [projects, setProjects] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showNewProjectModal, setShowNewProjectModal] = useState(false);
  const [showNewTaskModal, setShowNewTaskModal] = useState(false);
  const [selectedProject, setSelectedProject] = useState(null);
  const [newProjectName, setNewProjectName] = useState('');
  const [newTaskTitle, setNewTaskTitle] = useState('');
  const [actionLoading, setActionLoading] = useState(false);
  // Estado local para las tareas creadas en cada proyecto
  const [projectTasks, setProjectTasks] = useState({});
  
  const { showAlert, AlertModal } = useAlert();
  const { showConfirm, ConfirmModal } = useConfirm();

  useEffect(() => {
    loadProjects();
  }, []);

  const loadProjects = async () => {
    try {
      setLoading(true);
      const data = await projectService.getProjects();
      setProjects(data);
      
      // Cargar las tareas de cada proyecto desde el backend
      const tasksMap = {};
      await Promise.all(
        data.map(async (project) => {
          try {
            const tasks = await projectService.getProjectTasks(project.id);
            tasksMap[project.id] = tasks;
          } catch (err) {
            console.error(`Error cargando tareas del proyecto ${project.id}:`, err);
            tasksMap[project.id] = [];
          }
        })
      );
      setProjectTasks(tasksMap);
    } catch (err) {
      showAlert('Error al cargar los proyectos', 'error');
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  const handleCreateProject = async (e) => {
    e.preventDefault();
    if (!newProjectName.trim()) return;

    const projectName = newProjectName;
    // Cerrar el modal primero
    setShowNewProjectModal(false);
    setNewProjectName('');
    
    showConfirm(`¿Deseas crear el proyecto "${projectName}"?`, async () => {
      setActionLoading(true);
      try {
        await projectService.createProject(projectName);
        showAlert('¡Proyecto creado exitosamente!', 'success');
        await loadProjects();
      } catch (err) {
        console.error('Error al crear proyecto:', err);
        showAlert(err.response?.data?.message || 'Error al crear el proyecto', 'error');
      } finally {
        setActionLoading(false);
      }
    });
  };

  const handleActivateProject = async (projectId) => {
    showConfirm('¿Deseas activar este proyecto?', async () => {
      setActionLoading(true);
      try {
        await projectService.activateProject(projectId);
        showAlert('¡Proyecto activado exitosamente!', 'success');
        loadProjects();
      } catch (err) {
        showAlert(err.response?.data?.message || 'Error al activar. Necesitas al menos una tarea activa.', 'error');
      } finally {
        setActionLoading(false);
      }
    });
  };

  const handleCreateTask = async (e) => {
    e.preventDefault();
    if (!newTaskTitle.trim() || !selectedProject) return;

    const taskTitle = newTaskTitle;
    const project = selectedProject;
    
    // Cerrar el modal primero
    setShowNewTaskModal(false);
    setNewTaskTitle('');
    setSelectedProject(null);
    
    showConfirm(`¿Deseas crear la tarea "${taskTitle}"?`, async () => {
      setActionLoading(true);
      try {
        const newTask = await taskService.createTask(project.id, taskTitle);
        // Agregar la tarea al estado local
        setProjectTasks((prev) => ({
          ...prev,
          [project.id]: [...(prev[project.id] || []), newTask],
        }));
        showAlert('¡Tarea creada exitosamente!', 'success');
      } catch (err) {
        showAlert(err.response?.data?.message || 'Error al crear la tarea', 'error');
      } finally {
        setActionLoading(false);
      }
    });
  };

  const handleCompleteTask = async (taskId, projectId) => {
    showConfirm('¿Deseas marcar esta tarea como completada?', async () => {
      setActionLoading(true);
      try {
        const completedTask = await taskService.completeTask(taskId);
        // Actualizar el estado local de las tareas
        setProjectTasks((prev) => ({
          ...prev,
          [projectId]: (prev[projectId] || []).map((task) =>
            task.id === taskId ? completedTask : task
          ),
        }));
        showAlert('¡Tarea completada!', 'success');
      } catch (err) {
        showAlert(err.response?.data?.message || 'Error al completar la tarea', 'error');
      } finally {
        setActionLoading(false);
      }
    });
  };

  const openNewTaskModal = (project) => {
    setSelectedProject(project);
    setShowNewTaskModal(true);
  };

  const getStatusBadge = (status) => {
    const styles = {
      DRAFT: 'bg-yellow-100 text-yellow-800',
      ACTIVE: 'bg-green-100 text-green-800',
    };
    const labels = {
      DRAFT: 'Borrador',
      ACTIVE: 'Activo',
    };
    return (
      <span className={`px-2 py-1 text-xs font-medium rounded-full ${styles[status] || 'bg-gray-100 text-gray-800'}`}>
        {labels[status] || status}
      </span>
    );
  };

  if (loading) {
    return (
      <div className="min-h-screen bg-gray-100">
        <Navbar />
        <div className="flex items-center justify-center h-96">
          <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600"></div>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-gray-100">
      <AlertModal />
      <ConfirmModal />
      <Navbar />
      
      <main className="max-w-7xl mx-auto py-6 sm:px-6 lg:px-8">
        {/* Header */}
        <div className="px-4 py-4 sm:px-0">
          <div className="flex justify-between items-center">
            <h1 className="text-2xl font-bold text-gray-900">Mis Proyectos</h1>
            <button
              onClick={() => setShowNewProjectModal(true)}
              className="inline-flex items-center px-4 py-2 border border-transparent text-sm font-medium rounded-md shadow-sm text-white bg-blue-600 hover:bg-blue-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500"
            >
              <svg className="h-5 w-5 mr-2" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 4v16m8-8H4" />
              </svg>
              Nuevo Proyecto
            </button>
          </div>
        </div>

        {/* Projects Grid */}
        <div className="px-4 sm:px-0">
          {projects.length === 0 ? (
            <div className="text-center py-12">
              <svg
                className="mx-auto h-12 w-12 text-gray-400"
                fill="none"
                viewBox="0 0 24 24"
                stroke="currentColor"
              >
                <path
                  strokeLinecap="round"
                  strokeLinejoin="round"
                  strokeWidth={2}
                  d="M9 5H7a2 2 0 00-2 2v12a2 2 0 002 2h10a2 2 0 002-2V7a2 2 0 00-2-2h-2M9 5a2 2 0 002 2h2a2 2 0 002-2M9 5a2 2 0 012-2h2a2 2 0 012 2"
                />
              </svg>
              <h3 className="mt-2 text-sm font-medium text-gray-900">No hay proyectos</h3>
              <p className="mt-1 text-sm text-gray-500">
                Empieza creando tu primer proyecto.
              </p>
              <div className="mt-6">
                <button
                  onClick={() => setShowNewProjectModal(true)}
                  className="inline-flex items-center px-4 py-2 border border-transparent shadow-sm text-sm font-medium rounded-md text-white bg-blue-600 hover:bg-blue-700"
                >
                  <svg className="h-5 w-5 mr-2" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 4v16m8-8H4" />
                  </svg>
                  Nuevo Proyecto
                </button>
              </div>
            </div>
          ) : (
            <div className="grid grid-cols-1 gap-6 sm:grid-cols-2 lg:grid-cols-3">
              {projects.map((project) => (
                <ProjectCard
                  key={project.id}
                  project={project}
                  tasks={projectTasks[project.id] || []}
                  onActivate={handleActivateProject}
                  onAddTask={openNewTaskModal}
                  onCompleteTask={handleCompleteTask}
                  getStatusBadge={getStatusBadge}
                />
              ))}
            </div>
          )}
        </div>
      </main>

      {/* Modal Nuevo Proyecto */}
      {showNewProjectModal && (
        <div className="fixed inset-0 z-50 flex items-center justify-center">
          <div className="fixed inset-0 bg-black/50" onClick={() => setShowNewProjectModal(false)}></div>
          <div className="relative z-10 w-full max-w-md p-6 mx-4 bg-white rounded-lg shadow-xl">
              <h3 className="text-lg font-medium leading-6 text-gray-900 mb-4">
                Crear Nuevo Proyecto
              </h3>
              <form onSubmit={handleCreateProject}>
                <div className="mb-4">
                  <label htmlFor="projectName" className="block text-sm font-medium text-gray-700">
                    Nombre del Proyecto
                  </label>
                  <input
                    type="text"
                    id="projectName"
                    value={newProjectName}
                    onChange={(e) => setNewProjectName(e.target.value)}
                    className="mt-1 block w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-blue-500 focus:border-blue-500 sm:text-sm"
                    placeholder="Mi nuevo proyecto"
                    required
                    maxLength={100}
                  />
                </div>
                <div className="flex justify-end space-x-3">
                  <button
                    type="button"
                    onClick={() => setShowNewProjectModal(false)}
                    className="px-4 py-2 text-sm font-medium text-gray-700 bg-white border border-gray-300 rounded-md hover:bg-gray-50"
                  >
                    Cancelar
                  </button>
                  <button
                    type="submit"
                    disabled={actionLoading}
                    className="px-4 py-2 text-sm font-medium text-white bg-blue-600 border border-transparent rounded-md hover:bg-blue-700 disabled:opacity-50"
                  >
                    {actionLoading ? 'Creando...' : 'Crear'}
                  </button>
                </div>
              </form>
            </div>
        </div>
      )}

      {/* Modal Nueva Tarea */}
      {showNewTaskModal && selectedProject && (
        <div className="fixed inset-0 z-50 flex items-center justify-center">
          <div className="fixed inset-0 bg-black/50" onClick={() => setShowNewTaskModal(false)}></div>
          <div className="relative z-10 w-full max-w-md p-6 mx-4 bg-white rounded-lg shadow-xl">
              <h3 className="text-lg font-medium leading-6 text-gray-900 mb-4">
                Nueva Tarea en &quot;{selectedProject.name}&quot;
              </h3>
              <form onSubmit={handleCreateTask}>
                <div className="mb-4">
                  <label htmlFor="taskTitle" className="block text-sm font-medium text-gray-700">
                    Título de la Tarea
                  </label>
                  <input
                    type="text"
                    id="taskTitle"
                    value={newTaskTitle}
                    onChange={(e) => setNewTaskTitle(e.target.value)}
                    className="mt-1 block w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-blue-500 focus:border-blue-500 sm:text-sm"
                    placeholder="Descripción de la tarea"
                    required
                    maxLength={200}
                  />
                </div>
                <div className="flex justify-end space-x-3">
                  <button
                    type="button"
                    onClick={() => setShowNewTaskModal(false)}
                    className="px-4 py-2 text-sm font-medium text-gray-700 bg-white border border-gray-300 rounded-md hover:bg-gray-50"
                  >
                    Cancelar
                  </button>
                  <button
                    type="submit"
                    disabled={actionLoading}
                    className="px-4 py-2 text-sm font-medium text-white bg-blue-600 border border-transparent rounded-md hover:bg-blue-700 disabled:opacity-50"
                  >
                    {actionLoading ? 'Creando...' : 'Crear Tarea'}
                  </button>
                </div>
              </form>
            </div>
        </div>
      )}
    </div>
  );
}

function ProjectCard({ project, tasks, onActivate, onAddTask, onCompleteTask, getStatusBadge }) {
  const [expanded, setExpanded] = useState(false);
  const activeTasks = tasks.filter((t) => !t.completed);
  const completedTasks = tasks.filter((t) => t.completed);

  return (
    <div className="bg-white overflow-hidden shadow rounded-lg">
      <div className="px-4 py-5 sm:p-6">
        <div className="flex items-center justify-between">
          <h3 className="text-lg font-medium text-gray-900 truncate">{project.name}</h3>
          {getStatusBadge(project.status)}
        </div>

        <div className="mt-4">
          <div className="flex items-center justify-between mb-2">
            <span className="text-sm text-gray-500">
              {tasks.length} {tasks.length === 1 ? 'tarea' : 'tareas'}
              {completedTasks.length > 0 && ` (${completedTasks.length} completadas)`}
            </span>
            <button
              onClick={() => onAddTask(project)}
              className="text-sm text-blue-600 hover:text-blue-800 flex items-center"
            >
              <svg className="h-4 w-4 mr-1" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 4v16m8-8H4" />
              </svg>
              Agregar
            </button>
          </div>

          {/* Tasks list */}
          {tasks.length > 0 && (
            <div className="space-y-2">
              {(expanded ? tasks : tasks.slice(0, 3)).map((task) => (
                <div
                  key={task.id}
                  className={`flex items-center justify-between p-2 rounded ${
                    task.completed ? 'bg-gray-50' : 'bg-blue-50'
                  }`}
                >
                  <span
                    className={`text-sm truncate flex-1 ${
                      task.completed ? 'line-through text-gray-400' : 'text-gray-700'
                    }`}
                  >
                    {task.title}
                  </span>
                  {!task.completed && (
                    <button
                      onClick={() => onCompleteTask(task.id, project.id)}
                      className="ml-2 text-green-600 hover:text-green-800"
                      title="Marcar como completada"
                    >
                      <svg className="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                        <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M5 13l4 4L19 7" />
                      </svg>
                    </button>
                  )}
                </div>
              ))}
              {tasks.length > 3 && (
                <button
                  onClick={() => setExpanded(!expanded)}
                  className="text-sm text-blue-600 hover:text-blue-800"
                >
                  {expanded ? 'Ver menos' : `Ver ${tasks.length - 3} más`}
                </button>
              )}
            </div>
          )}

          {tasks.length === 0 && (
            <p className="text-sm text-gray-400 italic">Sin tareas aún</p>
          )}
        </div>

        {/* Activate button */}
        {project.status === 'DRAFT' && (
          <div className="mt-4 pt-4 border-t border-gray-200">
            <button
              onClick={() => onActivate(project.id)}
              disabled={activeTasks.length === 0}
              className="w-full inline-flex justify-center items-center px-4 py-2 border border-transparent text-sm font-medium rounded-md text-white bg-green-600 hover:bg-green-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-green-500 disabled:opacity-50 disabled:cursor-not-allowed"
            >
              <svg className="h-5 w-5 mr-2" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z" />
              </svg>
              Activar Proyecto
            </button>
            <p className="mt-2 text-xs text-gray-500 text-center">
              {activeTasks.length === 0 
                ? 'Agrega al menos una tarea para poder activar'
                : `${activeTasks.length} tarea(s) activa(s)`}
            </p>
          </div>
        )}
      </div>
    </div>
  );
}

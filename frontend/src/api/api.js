import client from './client'

export const employeeApi = {
  list: () => client.get('/employees'),
  options: () => client.get('/employees/options'),
  create: (data) => client.post('/employees', data),
  update: (id, data) => client.put(`/employees/${id}`, data),
  remove: (id) => client.delete(`/employees/${id}`)
}
export const skillApi = {
  list: () => client.get('/skills'),
  create: (data) => client.post('/skills', data),
  update: (id, data) => client.put(`/skills/${id}`, data),
  remove: (id) => client.delete(`/skills/${id}`)
}
export const employeeSkillApi = {
  list: (employeeId) => client.get(`/employees/${employeeId}/skills`),
  assign: (employeeId, data) => client.post(`/employees/${employeeId}/skills`, data),
  update: (employeeId, skillId, data) => client.put(`/employees/${employeeId}/skills/${skillId}`, data),
  remove: (employeeId, skillId) => client.delete(`/employees/${employeeId}/skills/${skillId}`)
}
export const roleApi = {
  list: () => client.get('/target-roles'),
  create: (data) => client.post('/target-roles', data),
  update: (id, data) => client.put(`/target-roles/${id}`, data),
  remove: (id) => client.delete(`/target-roles/${id}`),
  requiredSkills: (roleId) => client.get(`/target-roles/${roleId}/required-skills`),
  addRequiredSkill: (roleId, data) => client.post(`/target-roles/${roleId}/required-skills`, data),
  updateRequiredSkill: (roleId, skillId, data) => client.put(`/target-roles/${roleId}/required-skills/${skillId}`, data),
  removeRequiredSkill: (roleId, skillId) => client.delete(`/target-roles/${roleId}/required-skills/${skillId}`)
}
export const gapApi = {
  analyze: (employeeId, roleId) => client.get(`/employees/${employeeId}/gap-analysis`, { params: roleId ? { roleId } : {} })
}
export const learningApi = {
  resources: () => client.get('/learning-resources'),
  getResource: (id) => client.get(`/learning-resources/${id}`),
  createResource: (data) => client.post('/learning-resources', data),
  updateResource: (id, data) => client.put(`/learning-resources/${id}`, data),
  deleteResource: (id) => client.delete(`/learning-resources/${id}`),
  recommendations: (employeeId) => client.get(`/employees/${employeeId}/learning-recommendations`),
  progress: (employeeId) => client.get(`/employees/${employeeId}/learning-progress`),
  progressSummary: (employeeId) => client.get(`/employees/${employeeId}/learning-progress/summary`),
  createProgress: (employeeId, resourceId) => client.post(`/employees/${employeeId}/learning-progress`, { resourceId }),
  updateProgress: (employeeId, resourceId, status) => client.put(`/employees/${employeeId}/learning-progress/${resourceId}`, { status }),
  start: (employeeId, resourceId) => client.post(`/employees/${employeeId}/learning-progress/${resourceId}/start`),
  complete: (employeeId, resourceId) => client.post(`/employees/${employeeId}/learning-progress/${resourceId}/complete`)
}
export const dashboardApi = {
  rows: (params = {}) => client.get('/dashboard/readiness', { params })
}

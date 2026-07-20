import request from '../utils/request'

// 认证
export const authApi = {
  login: (data: { username: string; password: string }) => request.post('/auth/login', data),
  register: (data: any) => request.post('/auth/register', data),
  info: () => request.get('/auth/info'),
  logout: () => request.post('/auth/logout'),
}

// 班级
export const classApi = {
  list: () => request.get('/class/list'),
  get: (id: number) => request.get(`/class/${id}`),
  create: (data: any) => request.post('/class', data),
  update: (id: number, data: any) => request.put(`/class/${id}`, data),
  delete: (id: number) => request.delete(`/class/${id}`),
  students: (classId: number) => request.get(`/class/${classId}/students`),
}

// 积分
export const scoreApi = {
  add: (data: { studentId: number; ruleId?: number; reason?: string; value?: number }) => request.post('/score/add', data),
  batchAdd: (data: { studentIds: number[]; ruleId?: number; reason?: string; value?: number }) => request.post('/score/batch-add', data),
  groupAdd: (data: { groupId: number; ruleId?: number; reason?: string; value?: number }) => request.post('/score/group-add', data),
  trend: (studentId: number, days?: number) => request.get(`/score/trend/${studentId}`, { params: { days } }),
  overview: (classId: number) => request.get(`/score/overview/${classId}`),
  rules: (classId: number) => request.get(`/score-rule/list/${classId}`),
  createRule: (data: any) => request.post('/score-rule', data),
  updateRule: (id: number, data: any) => request.put(`/score-rule/${id}`, data),
  deleteRule: (id: number) => request.delete(`/score-rule/${id}`),
}

// 小组
export const groupApi = {
  list: (classId: number) => request.get(`/group/list/${classId}`),
  create: (data: any) => request.post('/group', data),
  update: (id: number, data: any) => request.put(`/group/${id}`, data),
  delete: (id: number) => request.delete(`/group/${id}`),
  members: (groupId: number) => request.get(`/group/${groupId}/members`),
  addMember: (groupId: number, studentId: number) => request.post(`/group/${groupId}/member`, { studentId }),
  removeMember: (groupId: number, memberId: number) => request.delete(`/group/${groupId}/member/${memberId}`),
}

// 学生
export const studentApi = {
  list: (classId: number) => request.get(`/student/list/${classId}`),
  bindCode: (studentId: number) => request.post(`/student/bind-code/${studentId}`),
}

// 小卖部
export const shopApi = {
  items: (classId: number) => request.get(`/shop/item/list/${classId}`),
  createItem: (data: any) => request.post('/shop/item', data),
  updateItem: (id: number, data: any) => request.put(`/shop/item/${id}`, data),
  deleteItem: (id: number) => request.delete(`/shop/item/${id}`),
  buy: (data: { itemId: number; studentId: number; quantity?: number }) => request.post('/shop/buy', data),
}

// 抽奖
export const lotteryApi = {
  configs: (classId: number) => request.get(`/lottery/config/list/${classId}`),
  createConfig: (data: any) => request.post('/lottery/config', data),
  updateConfig: (id: number, data: any) => request.put(`/lottery/config/${id}`, data),
  deleteConfig: (id: number) => request.delete(`/lottery/config/${id}`),
  draw: (data: { configId: number; studentId: number }) => request.post('/lottery/draw', data),
}

// 神兽
export const beastApi = {
  my: (studentId: number) => request.get(`/beast/my/${studentId}`),
  feed: (beastId: number) => request.post(`/beast/${beastId}/feed`),
  collection: (classId: number) => request.get(`/beast/collection/${classId}`),
  group: (groupId: number) => request.get(`/beast/group/${groupId}`),
}

// 任务
export const taskApi = {
  list: (classId: number) => request.get(`/task/list/${classId}`),
  create: (data: any) => request.post('/task', data),
  update: (id: number, data: any) => request.put(`/task/${id}`, data),
  delete: (id: number) => request.delete(`/task/${id}`),
  submit: (taskId: number) => request.post(`/task/${taskId}/submit`),
  myTasks: (studentId: number) => request.get(`/task/my/${studentId}`),
}

// 成长报告
export const reportApi = {
  trend: (studentId: number, days?: number) => request.get(`/report/trend/${studentId}`, { params: { days } }),
  classOverview: (classId: number) => request.get(`/report/overview/${classId}`),
  export: (classId: number) => request.get(`/report/export/${classId}`, { responseType: 'blob' }),
}

// 家长
export const parentApi = {
  bind: (bindCode: string) => request.post('/parent/bind', { bindCode }),
  children: () => request.get('/parent/children'),
  childDetail: (studentId: number) => request.get(`/parent/child/${studentId}`),
  childBeast: (studentId: number) => request.get(`/parent/child/${studentId}/beast`),
  childGrowth: (studentId: number) => request.get(`/parent/child/${studentId}/growth`),
}

// 课堂工具
export const toolApi = {
  rollcall: (classId: number) => request.get(`/tool/rollcall/${classId}`),
  students: (classId: number) => request.get(`/tool/students/${classId}`),
}

import axios from 'axios'
import { ElMessage } from 'element-plus'

const api = axios.create({
  baseURL: '/api',
  timeout: 10000
})

// 响应拦截
api.interceptors.response.use(
  res => {
    const data = res.data
    if (data.code !== 200) {
      ElMessage.error(data.message || '请求失败')
      return Promise.reject(data)
    }
    return data
  },
  err => {
    ElMessage.error('网络异常，请稍后重试')
    return Promise.reject(err)
  }
)

// ---- 用户档案 ----
export const getProfile = () => api.get('/profile')
export const updateProfile = (data) => api.put('/profile', data)
export const calcTDEE = (data) => api.post('/profile/calc-tdee', data)

// ---- 食材库 ----
export const listIngredients = () => api.get('/ingredients')
export const listIngredientsByCategory = (cat) => api.get(`/ingredients/category/${cat}`)
export const listForbiddenIngredients = () => api.get('/ingredients/forbidden')

// ---- 配餐模板 ----
export const listLunchTemplates = () => api.get('/templates/lunch')
export const getDinnerTemplate = () => api.get('/templates/dinner')
export const getTemplateById = (id) => api.get(`/templates/${id}`)
export const listTemplatesByStaple = (staple) => api.get(`/templates/staple/${staple}`)
export const recalcTemplates = () => api.post('/templates/recalc')

// ---- 配餐计划 ----
export const getWeeklyPlan = (weekStart) => api.get('/plans/weekly', { params: { weekStart } })
export const generateWeeklyPlan = (weekStart) => api.post('/plans/weekly/generate', null, { params: { weekStart } })
export const replaceMeal = (planId, newTemplateId) => api.put(`/plans/${planId}/replace`, null, { params: { newTemplateId } })
export const toggleLock = (planId, locked) => api.put(`/plans/${planId}/lock`, null, { params: { locked } })

// ---- 饮食记录 ----
export const recordMeal = (planId) => api.post(`/records/${planId}/consume`)
export const getDailyDashboard = (date) => api.get('/records/dashboard', { params: { date } })

export default api

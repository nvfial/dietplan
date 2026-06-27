<template>
  <div class="page-container">
    <div class="page-header">
      <h2><el-icon><Calendar /></el-icon> 配餐日历</h2>
      <div class="calendar-controls">
        <el-date-picker v-model="weekPicker" type="week" placeholder="选择周" @change="loadWeek"
          :clearable="false" format="MM月dd日(第WW周)" class="week-picker" />
        <el-button type="primary" @click="generatePlan" class="generate-btn">
          <el-icon><MagicStick /></el-icon> 一键生成本周菜单
        </el-button>
      </div>
    </div>

    <el-row :gutter="16" v-loading="loading" element-loading-text="正在加载本周配餐...">
      <el-col :span="24" v-if="!plan?.days?.length">
        <div class="empty-state">
          <div class="empty-icon"><el-icon :size="48"><DishDot /></el-icon></div>
          <p class="empty-title">暂无配餐计划</p>
          <p class="empty-desc">选择一周，点击"一键生成本周菜单"开始</p>
          <el-button type="primary" @click="generatePlan" style="margin-top:16px">生成菜单</el-button>
        </div>
      </el-col>

      <el-col :xs="24" :sm="12" :md="8" :lg="8" v-for="(day, idx) in plan?.days" :key="day.dayOfWeek"
        style="margin-bottom:16px" :style="{ animationDelay: idx * 0.05 + 's' }" class="day-col">
        <el-card class="day-card" shadow="hover" :body-style="{ padding: 0 }">
          <div class="day-header" :class="[stapleClass(day), { weekend: day.dayOfWeek >= 6 }]">
            <span class="day-name">周{{ weekLabels[day.dayOfWeek] }}</span>
            <span class="day-date">{{ day.dateStr }}</span>
            <div class="day-staple-icon" v-if="day.lunch">
              {{ stapleIcon(day.lunch.stapleCategory) }}
            </div>
          </div>

          <!-- 午餐 -->
          <div class="meal-section lunch-section" v-if="day.lunch">
            <div class="meal-label">
              <span class="meal-badge lunch-badge">午餐</span>
              <span class="meal-name">{{ day.lunch.templateName }}</span>
            </div>
            <div class="meal-nutri">
              <span class="nutri-item"><strong>{{ day.lunch.totalCalories ?? '--' }}</strong> kcal</span>
              <span class="nutri-divider">|</span>
              <span class="nutri-item"><strong>{{ day.lunch.totalProtein ?? '--' }}</strong>g 蛋白</span>
              <span class="nutri-divider">|</span>
              <span class="nutri-item sodium"><strong>{{ day.lunch.totalSodium ?? '--' }}</strong>mg 钠</span>
            </div>
            <div class="meal-actions">
              <el-button size="small" plain type="success" round
                :disabled="day.lunch.consumed"
                @click="recordConsume(day.lunch.planId)">
                <el-icon v-if="day.lunch.consumed"><Check /></el-icon>
                {{ day.lunch.consumed ? '已食用' : '标记已食' }}
              </el-button>
              <el-popover placement="bottom" :width="420" trigger="click">
                <template #reference>
                  <el-button size="small" plain round>查看详情</el-button>
                </template>
                <div class="detail-pop">
                  <h4 class="detail-title">{{ day.lunch.templateName }}</h4>
                  <div class="detail-items">
                    <div v-for="item in day.lunch.items" :key="item.ingredientId" class="detail-item">
                      <span class="detail-ing">{{ item.ingredientName }} <small>{{ item.portionGrams }}g</small></span>
                      <span class="detail-nutri">{{ item.calories }}kcal · {{ item.protein }}g 蛋白 · {{ item.sodiumCorrected }}mg 钠</span>
                    </div>
                  </div>
                  <el-divider />
                  <div class="detail-guide">
                    <div class="guide-item"><span class="guide-label">预处理</span>{{ day.lunch.prepInstructions }}</div>
                    <div class="guide-item"><span class="guide-label">保存</span>{{ day.lunch.storageMethod }}</div>
                    <div class="guide-item"><span class="guide-label">分装</span>{{ day.lunch.packMethod }}</div>
                  </div>
                </div>
              </el-popover>
            </div>
          </div>

          <!-- 晚餐 -->
          <div class="meal-section dinner-section" v-if="day.dinner">
            <div class="meal-label">
              <span class="meal-badge dinner-badge">晚餐</span>
              <span class="meal-name dinner-name">{{ day.dinner.templateName }}</span>
            </div>
            <div class="meal-nutri">
              <span class="nutri-item"><strong>{{ day.dinner.totalCalories ?? '--' }}</strong> kcal</span>
              <span class="nutri-divider">|</span>
              <span class="nutri-item"><strong>{{ day.dinner.totalProtein ?? '--' }}</strong>g 蛋白</span>
            </div>
            <div class="meal-actions">
              <el-button size="small" plain type="info" round
                :disabled="day.dinner.consumed"
                @click="recordConsume(day.dinner.planId)">
                <el-icon v-if="day.dinner.consumed"><Check /></el-icon>
                {{ day.dinner.consumed ? '已食用' : '标记已食' }}
              </el-button>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getWeeklyPlan, generateWeeklyPlan, recordMeal } from '@/api'
import { ElMessage } from 'element-plus'

const weekLabels = ['','一','二','三','四','五','六','日']
const weekPicker = ref('')
const plan = ref(null)
const loading = ref(false)

const getMonday = (date) => {
  const d = new Date(date)
  const day = d.getDay()
  const diff = d.getDate() - day + (day === 0 ? -6 : 1)
  d.setDate(diff)
  return d.toISOString().split('T')[0]
}

const stapleClass = (day) => {
  if (!day.lunch) return ''
  return 'staple-' + (day.lunch.stapleCategory || 'NONE').toLowerCase()
}

const stapleIcon = (s) => ({ RICE: '🍚', BREAD: '🍞', CHICKPEA: '🫘' }[s] || '🥗')

const loadWeek = async (val) => {
  if (!val) return
  loading.value = true
  try {
    const monday = getMonday(val)
    weekPicker.value = val
    const res = await getWeeklyPlan(monday)
    plan.value = res.data
  } catch (e) {
    plan.value = null
  } finally {
    loading.value = false
  }
}

const generatePlan = async () => {
  if (!weekPicker.value) weekPicker.value = new Date()
  loading.value = true
  try {
    const monday = getMonday(weekPicker.value)
    const res = await generateWeeklyPlan(monday)
    plan.value = res.data
    ElMessage.success('菜单生成成功！')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  const today = new Date()
  weekPicker.value = today
  loadWeek(today)
})

const recordConsume = async (planId) => {
  await recordMeal(planId)
  ElMessage.success('已记录！')
  await loadWeek(weekPicker.value)
}
</script>

<style scoped>
.calendar-controls {
  display: flex;
  gap: 12px;
  align-items: center;
}

.week-picker { width: 240px; }

.generate-btn {
  font-weight: 500;
  padding: 8px 20px;
}

.day-col {
  animation: cardIn 0.5s var(--ease-out) backwards;
}

@keyframes cardIn {
  from { opacity: 0; transform: translateY(20px) scale(0.96); }
  to   { opacity: 1; transform: translateY(0) scale(1); }
}

.day-card {
  border-radius: var(--radius-lg);
  overflow: hidden;
  transition: all 0.3s var(--ease-out);
}

.day-card:hover {
  transform: translateY(-3px);
  box-shadow: var(--shadow-lg);
}

.day-header {
  padding: 14px 18px;
  display: flex;
  align-items: center;
  gap: 10px;
  position: relative;
  overflow: hidden;
}

.day-header.staple-rice     { background: linear-gradient(135deg, #fef9f0, #fdf3e4); }
.day-header.staple-bread    { background: linear-gradient(135deg, #f5f3f0, #efe8dd); }
.day-header.staple-chickpea { background: linear-gradient(135deg, #eef7ee, #dcefe0); }
.day-header.weekend         { opacity: 0.85; }

.day-name {
  font-weight: 700;
  font-size: 16px;
  color: var(--c-text);
}

.day-date {
  font-size: 13px;
  color: var(--c-text-secondary);
}

.day-staple-icon {
  margin-left: auto;
  font-size: 22px;
  opacity: 0.8;
}

.meal-section {
  padding: 14px 18px;
  border-bottom: 1px solid var(--c-border-light);
}

.meal-section:last-child { border-bottom: none; }

.dinner-section {
  background: linear-gradient(180deg, #fafbf9 0%, #f5f6f4 100%);
}

.meal-label {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 6px;
}

.meal-badge {
  font-size: 11px;
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  padding: 3px 10px;
  border-radius: 6px;
  flex-shrink: 0;
}

.lunch-badge  { background: var(--c-primary-pale); color: var(--c-primary); }
.dinner-badge { background: var(--c-info-pale); color: var(--c-info); }

.meal-name {
  font-size: 14px;
  font-weight: 500;
  color: var(--c-text);
  line-height: 1.3;
}

.meal-nutri {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: var(--c-text-secondary);
  margin-bottom: 10px;
  flex-wrap: wrap;
}

.nutri-item strong {
  font-weight: 600;
  color: var(--c-text);
  font-family: var(--font-mono);
}

.nutri-item.sodium strong { color: var(--c-warning); }

.nutri-divider { color: var(--c-border); }

.meal-actions {
  display: flex;
  gap: 8px;
}

/* Detail Popover */
.detail-pop { font-size: 13px; }

.detail-title {
  font-weight: 600;
  margin-bottom: 12px;
  color: var(--c-text);
}

.detail-items { margin-bottom: 8px; }

.detail-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 6px 0;
  border-bottom: 1px solid var(--c-border-light);
}

.detail-item:last-child { border-bottom: none; }

.detail-ing { font-weight: 500; }

.detail-ing small { color: var(--c-text-muted); font-weight: 400; }

.detail-nutri { color: var(--c-text-secondary); font-size: 12px; }

.detail-guide { display: flex; flex-direction: column; gap: 6px; }

.guide-item {
  font-size: 12px;
  color: var(--c-text-secondary);
  line-height: 1.5;
}

.guide-label {
  display: inline-block;
  font-weight: 600;
  color: var(--c-primary);
  min-width: 42px;
}

.empty-state {
  text-align: center;
  padding: var(--space-2xl);
  background: var(--c-surface);
  border-radius: var(--radius-lg);
  border: 1px solid var(--c-border-light);
}

.empty-icon { margin-bottom: var(--space-md); }
.empty-title { font-weight: 600; font-size: 16px; margin-bottom: var(--space-xs); }
.empty-desc { color: var(--c-text-secondary); font-size: 14px; }
</style>

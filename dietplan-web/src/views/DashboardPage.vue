<template>
  <div class="page-container">
    <div class="page-header">
      <h2><el-icon><DataAnalysis /></el-icon> 每日看板</h2>
      <el-date-picker v-model="selectedDate" type="date" placeholder="选择日期" @change="loadDashboard"
        class="dashboard-picker" />
    </div>

    <!-- 统计卡片 -->
    <div class="card-row" v-if="dashboard">
      <div class="stat-card calorie-card">
        <div class="label">热量缺口</div>
        <div class="value" :class="dashboard.calorieGap > 0 ? 'text-success' : 'text-danger'">
          {{ dashboard.calorieGap > 0 ? '+' : '' }}{{ dashboard.calorieGap }} <small>kcal</small>
        </div>
        <div class="rate">
          完成率 {{ dashboard.calorieRate }}%
          <div class="rate-bar">
            <div class="rate-bar-fill" :style="{ width: dashboard.calorieRate + '%', background: 'var(--c-primary)' }" />
          </div>
        </div>
      </div>
      <div class="stat-card protein-card">
        <div class="label">蛋白质摄入</div>
        <div class="value" :class="dashboard.proteinRate >= 80 ? 'text-success' : 'text-danger'">
          {{ dashboard.actualProtein }}<small>g</small>
        </div>
        <div class="rate">
          完成率 {{ dashboard.proteinRate }}% / 目标 {{ dashboard.targetProtein }}g
          <div class="rate-bar">
            <div class="rate-bar-fill" :style="{ width: Math.min(dashboard.proteinRate, 100) + '%', background: dashboard.proteinRate >= 80 ? 'var(--c-primary)' : 'var(--c-danger)' }" />
          </div>
        </div>
      </div>
      <div class="stat-card sodium-card">
        <div class="label">钠摄入</div>
        <div class="value" :class="dashboard.sodiumRate <= 100 ? 'text-success' : 'text-danger'">
          {{ dashboard.actualSodium }}<small>mg</small>
        </div>
        <div class="rate">
          已用 {{ dashboard.sodiumRate }}% / 上限 {{ dashboard.maxSodium }}mg
          <div class="rate-bar">
            <div class="rate-bar-fill" :style="{ width: Math.min(dashboard.sodiumRate, 100) + '%', background: dashboard.sodiumRate <= 100 ? 'var(--c-primary)' : 'var(--c-danger)' }" />
          </div>
        </div>
      </div>
    </div>

    <!-- 预警 -->
    <transition-group name="alert-list" tag="div">
      <el-alert v-for="a in dashboard?.alerts" :key="a.message"
        :title="a.message" :type="a.level === 'CRITICAL' ? 'error' : 'warning'"
        show-icon closable class="alert-item" />
    </transition-group>

    <!-- 餐次明细 -->
    <el-card v-if="dashboard?.meals?.length" class="meal-table-card">
      <template #header>
        <div class="card-header-row">
          <span>今日餐次</span>
          <span class="header-badge">{{ dashboard.meals.length }} 餐</span>
        </div>
      </template>
      <el-table :data="dashboard.meals" stripe>
        <el-table-column prop="mealType" label="餐次" width="90">
          <template #default="{ row }">
            <span class="meal-type-badge" :class="row.mealType === 'LUNCH' ? 'lunch' : 'dinner'">
              <span class="dot" />
              {{ row.mealType === 'LUNCH' ? '午餐' : '晚餐' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="templateName" label="配餐方案" min-width="200" />
        <el-table-column prop="calories" label="热量" width="100" sortable>
          <template #default="{ row }">
            <span class="font-mono">{{ row.calories }}</span> kcal
          </template>
        </el-table-column>
        <el-table-column prop="protein" label="蛋白" width="90" sortable>
          <template #default="{ row }">
            <span class="font-mono">{{ row.protein }}</span>g
          </template>
        </el-table-column>
        <el-table-column prop="sodium" label="钠" width="100" sortable>
          <template #default="{ row }">
            <span class="font-mono text-warning">{{ row.sodium }}</span> mg
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <div v-else-if="dashboard" class="empty-state">
      <div class="empty-icon">
        <el-icon :size="48" color="#d1d5db"><DishDot /></el-icon>
      </div>
      <p class="empty-title">今日暂无饮食记录</p>
      <p class="empty-desc">去配餐页面标记已食用餐次</p>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getDailyDashboard } from '@/api'

const selectedDate = ref(new Date())
const dashboard = ref(null)

const loadDashboard = async () => {
  const dateStr = selectedDate.value.toISOString().split('T')[0]
  const res = await getDailyDashboard(dateStr)
  dashboard.value = res.data
}

onMounted(loadDashboard)
</script>

<style scoped>
.dashboard-picker {
  width: 200px;
}

.calorie-card::before { background: var(--c-primary); }
.protein-card::before  { background: var(--c-info); }
.sodium-card::before   { background: var(--c-warning); }

.alert-item {
  margin-bottom: 10px;
}

.alert-list-enter-active { transition: all 0.3s var(--ease-out); }
.alert-list-leave-active { transition: all 0.2s ease; }
.alert-list-enter-from   { opacity: 0; transform: translateX(-16px); }
.alert-list-leave-to     { opacity: 0; transform: translateX(16px); }

.meal-table-card {
  max-width: 900px;
}

.card-header-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.header-badge {
  font-size: 12px;
  font-weight: 500;
  background: var(--c-primary-pale);
  color: var(--c-primary);
  padding: 2px 10px;
  border-radius: 100px;
}

.meal-type-badge {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-weight: 500;
  font-size: 13px;
}

.meal-type-badge .dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
}

.meal-type-badge.lunch .dot { background: var(--c-primary); }
.meal-type-badge.lunch       { color: var(--c-primary); }
.meal-type-badge.dinner .dot { background: var(--c-info); }
.meal-type-badge.dinner      { color: var(--c-info); }

.empty-state {
  text-align: center;
  padding: var(--space-2xl);
  background: var(--c-surface);
  border-radius: var(--radius-lg);
  border: 1px solid var(--c-border-light);
}

.empty-icon {
  margin-bottom: var(--space-md);
}

.empty-title {
  font-weight: 600;
  font-size: 16px;
  color: var(--c-text);
  margin-bottom: var(--space-xs);
}

.empty-desc {
  color: var(--c-text-secondary);
  font-size: 14px;
}
</style>

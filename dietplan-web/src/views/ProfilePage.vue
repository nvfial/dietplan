<template>
  <div class="page-container">
    <div class="page-header">
      <h2><el-icon><User /></el-icon> 个人档案与营养目标</h2>
    </div>

    <div class="profile-layout">
      <!-- 主体参数 -->
      <el-card class="profile-card">
        <template #header>
          <div class="card-header-row">
            <span>身体参数</span>
            <span class="header-badge">65kg 减脂标准</span>
          </div>
        </template>
        <el-form :model="form" label-width="120px" v-loading="loading" class="profile-form">
          <div class="form-section">
            <div class="section-title">基础数据</div>
            <el-form-item label="身高">
              <el-input-number v-model="form.heightCm" :precision="1" :min="100" :max="250" controls-position="right" />
              <span class="unit-label">cm</span>
            </el-form-item>
            <el-form-item label="体重">
              <el-input-number v-model="form.weightKg" :precision="1" :min="30" :max="200" controls-position="right" />
              <span class="unit-label">kg</span>
            </el-form-item>
            <el-form-item label="年龄">
              <el-input-number v-model="form.age" :min="15" :max="80" controls-position="right" />
              <span class="unit-label">岁</span>
            </el-form-item>
            <el-form-item label="性别">
              <el-radio-group v-model="form.gender" class="gender-group">
                <el-radio-button value="MALE">♂ 男</el-radio-button>
                <el-radio-button value="FEMALE">♀ 女</el-radio-button>
              </el-radio-group>
            </el-form-item>
            <el-form-item label="运动频率">
              <el-select v-model="form.activityLevel" class="activity-select">
                <el-option label="🪑 久坐不动" value="SEDENTARY" />
                <el-option label="🚶 轻度运动 (1-2次/周)" value="LIGHT" />
                <el-option label="🏃 中度运动 (3-4次/周)" value="MODERATE" />
                <el-option label="💪 活跃运动 (5+次/周)" value="ACTIVE" />
              </el-select>
            </el-form-item>
          </div>

          <el-divider />

          <!-- TDEE 预览 -->
          <div class="tdee-section">
            <div class="tdee-display">
              <div class="tdee-label">每日消耗 (TDEE)</div>
              <div class="tdee-value">
                <span class="tdee-number">{{ calculatedTdee }}</span>
                <span class="tdee-unit">kcal / 日</span>
              </div>
            </div>
            <el-button link type="primary" @click="previewTDEE" class="recalc-btn">
              <el-icon><Refresh /></el-icon> 重新计算
            </el-button>
          </div>

          <el-divider />

          <!-- 营养目标 -->
          <div class="form-section">
            <div class="section-title">营养目标</div>
            <el-form-item label="热量缺口">
              <el-input-number v-model="form.targetCalDeficit" :min="100" :max="800" :step="50" controls-position="right" />
              <span class="unit-label">kcal</span>
            </el-form-item>
            <el-form-item label="目标热量">
              <el-input-number v-model="form.targetCalories" :min="1000" :max="3000" :step="50" controls-position="right" />
              <span class="unit-label">kcal/日</span>
            </el-form-item>
            <el-form-item label="目标蛋白">
              <el-input-number v-model="form.targetProteinG" :precision="1" :min="60" :max="200" controls-position="right" />
              <span class="unit-label">g/日</span>
            </el-form-item>
            <el-form-item label="钠上限">
              <el-input-number v-model="form.maxSodiumMg" :min="1000" :max="3000" :step="100" controls-position="right" />
              <span class="unit-label">mg/日</span>
            </el-form-item>
          </div>

          <el-form-item class="save-row">
            <el-button type="primary" @click="saveProfile" size="large" round>
              保存配置
            </el-button>
          </el-form-item>
        </el-form>
      </el-card>

      <!-- 右侧信息卡 -->
      <div class="side-cards">
        <div class="info-card">
          <div class="info-icon">🎯</div>
          <div class="info-body">
            <div class="info-title">蛋白分配</div>
            <div class="info-text">午餐承担 ~60% ({{ Math.round((form.targetProteinG || 110) * 0.6) }}g) · 晚餐 ~30% ({{ Math.round((form.targetProteinG || 110) * 0.3) }}g)</div>
          </div>
        </div>
        <div class="info-card">
          <div class="info-icon">🔒</div>
          <div class="info-body">
            <div class="info-title">晚餐锁定</div>
            <div class="info-text">{{ form.dinnerModeLocked ? '已锁定极简模式：少量粗粮 + 蛋白粉 + 黄瓜/小番茄' : '未锁定' }}</div>
          </div>
        </div>
        <div class="info-card">
          <div class="info-icon">🧂</div>
          <div class="info-body">
            <div class="info-title">罐头降钠</div>
            <div class="info-text">系统内置 45% 冲洗浸泡校正系数，罐头真实钠 = 包装钠 × 0.45</div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getProfile, updateProfile, calcTDEE } from '@/api'
import { ElMessage } from 'element-plus'

const loading = ref(true)
const calculatedTdee = ref(0)
const form = ref({
  nickname: '默认用户',
  heightCm: 172,
  weightKg: 65,
  age: 25,
  gender: 'MALE',
  activityLevel: 'LIGHT',
  targetCalDeficit: 350,
  targetCalories: 1750,
  targetProteinG: 110,
  maxSodiumMg: 2000,
  dinnerModeLocked: 1
})

const loadProfile = async () => {
  loading.value = true
  try {
    const res = await getProfile()
    if (res.data && res.data.id) {
      form.value = { ...form.value, ...res.data }
      calculatedTdee.value = res.data.dailyTdee || 0
    }
  } finally {
    loading.value = false
  }
}

const previewTDEE = async () => {
  const res = await calcTDEE(form.value)
  calculatedTdee.value = res.data
  form.value.targetCalories = res.data - form.value.targetCalDeficit
}

const saveProfile = async () => {
  await updateProfile(form.value)
  ElMessage.success('保存配置成功')
  loadProfile()
}

onMounted(loadProfile)
</script>

<style scoped>
.profile-layout {
  display: grid;
  grid-template-columns: 1fr 340px;
  gap: var(--space-lg);
  align-items: start;
}

@media (max-width: 900px) {
  .profile-layout { grid-template-columns: 1fr; }
}

.profile-card { max-width: 700px; }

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
  padding: 2px 12px;
  border-radius: 100px;
}

.form-section { margin-bottom: var(--space-xs); }

.section-title {
  font-size: 12px;
  font-weight: 600;
  color: var(--c-text-secondary);
  text-transform: uppercase;
  letter-spacing: 0.8px;
  margin-bottom: var(--space-md);
  padding-left: 120px;
}

.unit-label {
  font-size: 13px;
  color: var(--c-text-muted);
  margin-left: 8px;
}

.gender-group { width: 100%; }

.activity-select { width: 260px; }

.tdee-section {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: var(--space-md) var(--space-lg);
  background: linear-gradient(135deg, var(--c-primary-pale), #dcf0e4);
  border-radius: var(--radius-md);
}

.tdee-display {
  display: flex;
  flex-direction: column;
}

.tdee-label {
  font-size: 12px;
  color: var(--c-primary);
  font-weight: 500;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.tdee-value {
  display: flex;
  align-items: baseline;
  gap: 6px;
}

.tdee-number {
  font-family: var(--font-display);
  font-size: 36px;
  font-weight: 400;
  color: var(--c-primary);
  line-height: 1;
}

.tdee-unit {
  font-size: 14px;
  color: var(--c-primary);
  opacity: 0.7;
}

.recalc-btn {
  font-weight: 500;
}

.save-row {
  margin-top: var(--space-lg);
  margin-bottom: 0;
}

/* Side cards */
.side-cards {
  display: flex;
  flex-direction: column;
  gap: var(--space-md);
}

.info-card {
  background: var(--c-surface);
  border-radius: var(--radius-lg);
  padding: var(--space-lg);
  border: 1px solid var(--c-border-light);
  box-shadow: var(--shadow-sm);
  display: flex;
  gap: 14px;
  align-items: flex-start;
  transition: all 0.2s var(--ease-out);
}

.info-card:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-md);
}

.info-icon { font-size: 24px; flex-shrink: 0; }

.info-title {
  font-weight: 600;
  font-size: 14px;
  color: var(--c-text);
  margin-bottom: 4px;
}

.info-text {
  font-size: 13px;
  color: var(--c-text-secondary);
  line-height: 1.6;
}
</style>

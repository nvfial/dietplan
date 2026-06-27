<template>
  <div class="page-container">
    <div class="page-header">
      <h2><el-icon><Collection /></el-icon> 食材库</h2>
      <el-radio-group v-model="filterCat" @change="loadIngredients" size="default">
        <el-radio-button value="">全部</el-radio-button>
        <el-radio-button value="STAPLE">🥖 主食</el-radio-button>
        <el-radio-button value="PROTEIN">🥩 蛋白</el-radio-button>
        <el-radio-button value="VEGETABLE">🥬 蔬菜</el-radio-button>
        <el-radio-button value="SIDE">🧂 辅餐</el-radio-button>
        <el-radio-button value="FORBIDDEN">🚫 禁用</el-radio-button>
      </el-radio-group>
    </div>

    <div class="ingredient-grid">
      <div class="ingredient-card" v-for="(ing, idx) in list" :key="ing.id"
        :class="{ forbidden: ing.isForbidden }"
        :style="{ animationDelay: idx * 0.03 + 's' }">
        <div class="ing-top">
          <span class="ing-category-icon">{{ categoryIcon(ing.category) }}</span>
          <el-tag size="small" :type="ing.isForbidden ? 'danger' : 'info'" effect="plain">
            {{ catLabel(ing.category) }}
          </el-tag>
          <el-tag size="small" type="danger" effect="dark" v-if="ing.isForbidden" class="forbid-tag">禁用</el-tag>
        </div>
        <h4 class="ing-name">{{ ing.name }}</h4>
        <div class="ing-meta">
          <span v-if="ing.giValue">GI {{ ing.giValue }}</span>
          <span>{{ ing.applicableMeal === 'BOTH' ? '午/晚可用' : ing.applicableMeal === 'LUNCH' ? '仅午餐' : '仅晚餐' }}</span>
        </div>
        <el-divider style="margin:10px 0" />
        <div class="ing-nutrition">
          <div class="nutri-row">
            <span class="nutri-label">热量</span>
            <span class="font-mono nutri-val">{{ ing.calories }} <small>kcal/100g</small></span>
          </div>
          <div class="nutri-row">
            <span class="nutri-label">蛋白质</span>
            <span class="font-mono nutri-val">{{ ing.protein }}<small>g</small></span>
            <span class="nutri-sep">·</span>
            <span class="nutri-label">脂肪</span>
            <span class="font-mono nutri-val">{{ ing.fat }}<small>g</small></span>
            <span class="nutri-sep">·</span>
            <span class="nutri-label">碳水</span>
            <span class="font-mono nutri-val">{{ ing.carbs }}<small>g</small></span>
          </div>
          <div class="nutri-row sodium-row">
            <span class="nutri-label">钠</span>
            <span class="font-mono nutri-val muted">{{ ing.sodiumRaw }}mg</span>
            <span class="sodium-arrow">→</span>
            <span class="font-mono nutri-val corrected">{{ ing.sodiumCorrected }}mg 校正后</span>
          </div>
        </div>
        <div v-if="ing.processingNote" class="ing-note">
          <span class="note-icon">💡</span> {{ ing.processingNote }}
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { listIngredients, listIngredientsByCategory, listForbiddenIngredients } from '@/api'

const filterCat = ref('')
const list = ref([])

const catLabel = (c) => ({ STAPLE: '主食', PROTEIN: '蛋白', VEGETABLE: '蔬菜', SIDE: '辅餐' }[c] || c)
const categoryIcon = (c) => ({ STAPLE: '🥖', PROTEIN: '🥩', VEGETABLE: '🥬', SIDE: '🧂' }[c] || '📦')

const loadIngredients = async () => {
  let res
  if (filterCat.value === 'FORBIDDEN') {
    res = await listForbiddenIngredients()
  } else if (filterCat.value) {
    res = await listIngredientsByCategory(filterCat.value)
  } else {
    res = await listIngredients()
  }
  list.value = res.data
}

onMounted(loadIngredients)
</script>

<style scoped>
.ingredient-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(360px, 1fr));
  gap: 16px;
}

@media (max-width: 768px) {
  .ingredient-grid { grid-template-columns: 1fr; }
}

.ingredient-card {
  background: var(--c-surface);
  border-radius: var(--radius-lg);
  padding: 20px;
  border: 1px solid var(--c-border-light);
  box-shadow: var(--shadow-sm);
  transition: all 0.3s var(--ease-out);
  position: relative;
  animation: cardIn 0.4s var(--ease-out) backwards;
}

@keyframes cardIn {
  from { opacity: 0; transform: translateY(12px); }
  to   { opacity: 1; transform: translateY(0); }
}

.ingredient-card:hover {
  transform: translateY(-3px);
  box-shadow: var(--shadow-lg);
  border-color: var(--c-primary);
}

.ingredient-card.forbidden {
  border-left: 4px solid var(--c-danger);
  background: linear-gradient(135deg, #fff, #fef8f8);
}

.ingredient-card.forbidden:hover { border-color: var(--c-danger); }

.ing-top {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
}

.ing-category-icon {
  font-size: 20px;
}

.forbid-tag {
  margin-left: auto;
}

.ing-name {
  font-size: 16px;
  font-weight: 600;
  color: var(--c-text);
  margin-bottom: 4px;
}

.ing-meta {
  display: flex;
  gap: 12px;
  font-size: 12px;
  color: var(--c-text-muted);
}

.nutri-row {
  display: flex;
  align-items: center;
  gap: 4px;
  margin-bottom: 3px;
  font-size: 13px;
}

.nutri-label {
  color: var(--c-text-secondary);
  font-size: 12px;
  min-width: 36px;
}

.nutri-val {
  color: var(--c-text);
  font-weight: 500;
}

.nutri-val small { font-weight: 400; color: var(--c-text-muted); }

.nutri-val.muted { color: var(--c-text-muted); text-decoration: line-through; }

.nutri-val.corrected { color: var(--c-accent); font-weight: 600; }

.nutri-sep { color: var(--c-border); margin: 0 2px; }

.sodium-arrow { color: var(--c-text-muted); margin: 0 4px; }

.ing-note {
  margin-top: 10px;
  font-size: 12px;
  color: var(--c-text-secondary);
  line-height: 1.6;
  padding: 10px;
  background: var(--c-bg);
  border-radius: var(--radius-sm);
}

.note-icon { margin-right: 4px; }
</style>

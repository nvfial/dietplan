<template>
  <div class="page-container">
    <div class="page-header">
      <h2><el-icon><Document /></el-icon> 配餐模板</h2>
      <div class="template-controls">
        <el-radio-group v-model="stapleFilter" @change="loadTemplates" size="default">
          <el-radio-button value="">全部</el-radio-button>
          <el-radio-button value="RICE">🍚 白米饭</el-radio-button>
          <el-radio-button value="BREAD">🍞 全麦面包</el-radio-button>
          <el-radio-button value="CHICKPEA">🫘 鹰嘴豆</el-radio-button>
        </el-radio-group>
        <span class="template-count">共 {{ templates.length }} 套</span>
      </div>
    </div>

    <el-collapse v-model="activeNames" accordion class="template-list">
      <el-collapse-item v-for="t in templates" :key="t.id" :name="t.name">
        <template #title>
          <div class="collapse-title">
            <span class="meal-badge" :class="t.mealType === 'DINNER' ? 'dinner' : 'lunch'">
              {{ t.mealType === 'DINNER' ? '晚餐' : '午餐' }}
            </span>
            <span class="template-name">{{ t.name }}</span>
            <div class="template-tags">
              <span class="mini-tag kcal">{{ t.totalCalories?.toFixed(0) || 0 }}<small>kcal</small></span>
              <span class="mini-tag protein">{{ t.totalProtein?.toFixed(1) || 0 }}<small>g 蛋白</small></span>
              <span class="mini-tag sodium">{{ t.totalSodium?.toFixed(0) || 0 }}<small>mg 钠</small></span>
            </div>
          </div>
        </template>

        <div class="collapse-body">
          <!-- 食材清单 -->
          <el-table :data="t.items" size="small" border class="ingredient-table">
            <el-table-column label="食材" min-width="130">
              <template #default="{ row }">
                <span class="ing-name">{{ row.ingredientName }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="portionGrams" label="分量" width="80" align="center">
              <template #default="{ row }"><span class="font-mono">{{ row.portionGrams }}</span>g</template>
            </el-table-column>
            <el-table-column label="热量" width="90" align="center" sortable>
              <template #default="{ row }"><span class="font-mono">{{ row.calories }}</span></template>
            </el-table-column>
            <el-table-column label="蛋白" width="80" align="center" sortable>
              <template #default="{ row }"><span class="font-mono">{{ row.protein }}</span>g</template>
            </el-table-column>
            <el-table-column label="脂肪" width="80" align="center">
              <template #default="{ row }"><span class="font-mono">{{ row.fat }}</span>g</template>
            </el-table-column>
            <el-table-column label="碳水" width="80" align="center">
              <template #default="{ row }"><span class="font-mono">{{ row.carbs }}</span>g</template>
            </el-table-column>
            <el-table-column label="钠" width="90" align="center" sortable>
              <template #default="{ row }">
                <span class="font-mono sodium-val">{{ row.sodiumCorrected }}</span>mg
              </template>
            </el-table-column>
            <el-table-column prop="processingNote" label="处理方式" min-width="200" show-overflow-tooltip />
          </el-table>

          <!-- 操作指南 -->
          <div class="guide-section" v-if="t.prepInstructions">
            <div class="guide-card prep">
              <div class="guide-icon"><el-icon><InfoFilled /></el-icon></div>
              <div class="guide-content">
                <div class="guide-title">预处理</div>
                <div class="guide-text">{{ t.prepInstructions }}</div>
              </div>
            </div>
            <div class="guide-card storage">
              <div class="guide-icon"><el-icon><Box /></el-icon></div>
              <div class="guide-content">
                <div class="guide-title">保存方式</div>
                <div class="guide-text">{{ t.storageMethod }}</div>
              </div>
            </div>
            <div class="guide-card heat">
              <div class="guide-icon"><el-icon><Sunny /></el-icon></div>
              <div class="guide-content">
                <div class="guide-title">加热规则</div>
                <div class="guide-text">{{ t.heatingRule }}</div>
              </div>
            </div>
            <div class="guide-card pack">
              <div class="guide-icon"><el-icon><TakeawayBox /></el-icon></div>
              <div class="guide-content">
                <div class="guide-title">分装方案</div>
                <div class="guide-text">{{ t.packMethod }}</div>
              </div>
            </div>
          </div>
        </div>
      </el-collapse-item>
    </el-collapse>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { listLunchTemplates, getDinnerTemplate, listTemplatesByStaple } from '@/api'

const stapleFilter = ref('')
const templates = ref([])
const activeNames = ref('')

const loadTemplates = async () => {
  let res
  if (stapleFilter.value) {
    res = await listTemplatesByStaple(stapleFilter.value)
  } else {
    res = await listLunchTemplates()
  }
  const lunches = res.data || []
  try {
    const dinnerRes = await getDinnerTemplate()
    if (dinnerRes.data) lunches.push(dinnerRes.data)
  } catch (e) { /* ignore */ }
  templates.value = lunches
}

onMounted(loadTemplates)
</script>

<style scoped>
.template-controls {
  display: flex;
  align-items: center;
  gap: 16px;
}

.template-count {
  font-size: 13px;
  color: var(--c-text-secondary);
  font-weight: 500;
}

.template-list { max-width: 1100px; }

.collapse-title {
  display: flex;
  align-items: center;
  gap: 14px;
  width: 100%;
  overflow: hidden;
}

.meal-badge {
  font-size: 11px;
  font-weight: 700;
  padding: 3px 10px;
  border-radius: 6px;
  flex-shrink: 0;
}

.meal-badge.lunch  { background: var(--c-primary-pale); color: var(--c-primary); }
.meal-badge.dinner { background: var(--c-info-pale); color: var(--c-info); }

.template-name {
  font-weight: 500;
  font-size: 15px;
  color: var(--c-text);
  flex: 1;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.template-tags {
  display: flex;
  gap: 6px;
  flex-shrink: 0;
}

.mini-tag {
  font-size: 12px;
  font-weight: 600;
  padding: 2px 10px;
  border-radius: 20px;
  font-family: var(--font-mono);
}

.mini-tag small {
  font-weight: 400;
  opacity: 0.7;
  margin-left: 2px;
}

.mini-tag.kcal    { background: #fef3e6; color: var(--c-warning); }
.mini-tag.protein { background: var(--c-primary-pale); color: var(--c-primary); }
.mini-tag.sodium  { background: var(--c-accent-light); color: var(--c-accent); }

.collapse-body {
  max-width: 100%;
  overflow-x: auto;
}

.ingredient-table { margin-bottom: var(--space-md); }

.ing-name {
  font-weight: 500;
  font-size: 13px;
}

.sodium-val { color: var(--c-warning); }

/* Guide section */
.guide-section {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px;
  margin-top: var(--space-md);
}

@media (max-width: 768px) {
  .guide-section { grid-template-columns: 1fr; }
}

.guide-card {
  display: flex;
  gap: 12px;
  padding: 14px;
  border-radius: var(--radius-md);
  border: 1px solid var(--c-border-light);
  transition: all 0.2s var(--ease-out);
}

.guide-card:hover {
  border-color: var(--c-primary);
  background: var(--c-primary-pale);
}

.guide-card.prep   { border-left: 3px solid var(--c-info); }
.guide-card.storage{ border-left: 3px solid var(--c-primary); }
.guide-card.heat   { border-left: 3px solid var(--c-warning); }
.guide-card.pack   { border-left: 3px solid var(--c-accent); }

.guide-icon {
  display: flex;
  align-items: flex-start;
  padding-top: 2px;
  font-size: 16px;
  color: var(--c-text-secondary);
  flex-shrink: 0;
}

.guide-title {
  font-weight: 600;
  font-size: 13px;
  color: var(--c-text);
  margin-bottom: 4px;
}

.guide-text {
  font-size: 12px;
  color: var(--c-text-secondary);
  line-height: 1.6;
}
</style>

<template>
  <div id="app-root">
    <el-container>
      <el-header class="app-header glass">
        <div class="header-left">
          <div class="logo-icon">
            <svg width="32" height="32" viewBox="0 0 32 32" fill="none">
              <rect width="32" height="32" rx="10" fill="url(#logoGrad)"/>
              <path d="M11 19c1.5-2 4-3 6-3s4.5 1 6 3M16 8l-2 6h4l-2-6z" stroke="#fff" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
              <path d="M9 13h14M9 17h14" stroke="#fff" stroke-width="1.5" stroke-linecap="round" opacity="0.5"/>
              <defs><linearGradient id="logoGrad" x1="0" y1="0" x2="32" y2="32"><stop stop-color="#1a6b4a"/><stop offset="1" stop-color="#2d8a5e"/></linearGradient></defs>
            </svg>
          </div>
          <span class="header-title">速食减脂饮食规划</span>
        </div>
        <div class="header-nav">
          <router-link to="/dashboard" class="nav-item">
            <el-icon><DataAnalysis /></el-icon>
            <span class="nav-text">看板</span>
          </router-link>
          <router-link to="/calendar" class="nav-item">
            <el-icon><Calendar /></el-icon>
            <span class="nav-text">配餐</span>
          </router-link>
          <router-link to="/templates" class="nav-item">
            <el-icon><Document /></el-icon>
            <span class="nav-text">模板</span>
          </router-link>
          <router-link to="/ingredients" class="nav-item">
            <el-icon><Collection /></el-icon>
            <span class="nav-text">食材库</span>
          </router-link>
          <router-link to="/profile" class="nav-item">
            <el-icon><User /></el-icon>
            <span class="nav-text">档案</span>
          </router-link>
        </div>
      </el-header>
      <el-main class="app-main">
        <router-view v-slot="{ Component }">
          <transition name="page-fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </div>
</template>

<script setup>
</script>

<style scoped>
.app-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 28px;
  height: 60px;
  position: sticky;
  top: 0;
  z-index: 100;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 14px;
}

.logo-icon {
  display: flex;
  align-items: center;
}

.header-title {
  font-family: var(--font-display);
  font-size: 20px;
  font-weight: 400;
  color: var(--c-text);
  letter-spacing: -0.3px;
}

.header-nav {
  display: flex;
  gap: 2px;
  background: rgba(0,0,0,0.03);
  border-radius: 12px;
  padding: 3px;
}

.nav-item {
  color: var(--c-text-secondary);
  text-decoration: none;
  font-size: 14px;
  font-weight: 500;
  padding: 8px 16px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  gap: 6px;
  transition: all 0.25s var(--ease-out);
  position: relative;
}

.nav-item:hover {
  color: var(--c-primary);
  background: rgba(26,107,74,0.06);
}

.nav-item.router-link-active {
  color: var(--c-primary);
  background: var(--c-surface);
  box-shadow: 0 1px 3px rgba(0,0,0,0.08);
}

.nav-text {
  font-size: 13px;
}

.app-main {
  background: transparent;
  min-height: calc(100vh - 60px);
  padding: 0;
}

/* Page transition */
.page-fade-enter-active { transition: opacity 0.25s ease, transform 0.25s var(--ease-out); }
.page-fade-leave-active { transition: opacity 0.15s ease, transform 0.15s var(--ease-out); }
.page-fade-enter-from   { opacity: 0; transform: translateY(8px); }
.page-fade-leave-to     { opacity: 0; transform: translateY(-8px); }
</style>

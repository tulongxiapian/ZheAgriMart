<template>
  <section class="page-shell">
    <div class="page-heading">
      <div>
        <p class="eyebrow">基础设施</p>
        <h1>中间件控制台</h1>
      </div>
      <div class="heading-actions">
        <el-button :icon="Refresh" @click="refreshSnapshot">刷新状态</el-button>
      </div>
    </div>

    <div class="middleware-grid">
      <el-card v-for="item in consoles" :key="item.key" class="middleware-card" shadow="never">
        <div class="middleware-top">
          <div class="middleware-icon" :class="'middleware-icon--' + item.theme">
            <el-icon><component :is="item.icon" /></el-icon>
          </div>
          <div>
            <strong>{{ item.name }}</strong>
            <span>{{ item.role }}</span>
          </div>
          <el-tag :type="item.statusType" effect="light">{{ item.status }}</el-tag>
        </div>

        <dl class="middleware-meta">
          <div>
            <dt>服务地址</dt>
            <dd>{{ item.endpoint }}</dd>
          </div>
          <div>
            <dt>控制台</dt>
            <dd>{{ item.consoleUrl }}</dd>
          </div>
        </dl>

        <div class="middleware-actions">
          <el-button type="primary" :icon="Link" @click="openConsole(item.consoleUrl)">进入控制台</el-button>
          <el-button :icon="CopyDocument" @click="copyConsole(item.consoleUrl)">复制地址</el-button>
        </div>
      </el-card>
    </div>

    <el-card class="panel-card middleware-table" shadow="never">
      <template #header>
        <div class="panel-title">
          <el-icon><Operation /></el-icon>
          <span>控制台清单</span>
        </div>
      </template>
      <el-table :data="consoles" row-key="key">
        <el-table-column prop="name" label="服务" width="150" />
        <el-table-column prop="role" label="用途" width="180" />
        <el-table-column prop="endpoint" label="服务地址" width="220" />
        <el-table-column prop="consoleUrl" label="控制台地址" min-width="280" show-overflow-tooltip />
        <el-table-column label="操作" width="170" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" :icon="Link" @click="openConsole(row.consoleUrl)">打开</el-button>
            <el-button link :icon="CopyDocument" @click="copyConsole(row.consoleUrl)">复制</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </section>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { CopyDocument, Link, Operation, Refresh } from '@element-plus/icons-vue'

const consoles = ref([
  {
    key: 'nacos',
    name: 'Nacos',
    role: '注册配置中心',
    endpoint: import.meta.env.VITE_NACOS_ENDPOINT || '127.0.0.1:8848',
    consoleUrl: import.meta.env.VITE_NACOS_CONSOLE || 'http://127.0.0.1:8848/nacos/',
    icon: 'Connection',
    theme: 'green',
    status: '已配置',
    statusType: 'success'
  },
  {
    key: 'sentinel',
    name: 'Sentinel',
    role: '流量熔断监控',
    endpoint: import.meta.env.VITE_SENTINEL_ENDPOINT || '127.0.0.1:8080',
    consoleUrl: import.meta.env.VITE_SENTINEL_CONSOLE || 'http://127.0.0.1:8080/',
    icon: 'DataLine',
    theme: 'blue',
    status: '已配置',
    statusType: 'success'
  },
  {
    key: 'rabbitmq',
    name: 'RabbitMQ',
    role: '消息队列管理',
    endpoint: import.meta.env.VITE_RABBITMQ_ENDPOINT || '127.0.0.1:5672',
    consoleUrl: import.meta.env.VITE_RABBITMQ_CONSOLE || 'http://127.0.0.1:15672/',
    icon: 'MessageBox',
    theme: 'orange',
    status: '已配置',
    statusType: 'success'
  }
])

function openConsole(url) {
  window.open(url, '_blank', 'noopener,noreferrer')
}

async function copyConsole(url) {
  try {
    await navigator.clipboard.writeText(url)
    ElMessage.success('控制台地址已复制')
  } catch {
    ElMessage.warning(url)
  }
}

function refreshSnapshot() {
  ElMessage.success('控制台地址已刷新')
}
</script>

<style scoped>
.middleware-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 16px;
  margin-bottom: 16px;
}

.middleware-card {
  border-radius: 8px;
  border: 1px solid var(--z-border);
}

.middleware-top {
  display: grid;
  grid-template-columns: 48px 1fr auto;
  align-items: center;
  gap: 14px;
}

.middleware-top strong,
.middleware-top span {
  display: block;
}

.middleware-top strong {
  font-size: 18px;
}

.middleware-top span {
  margin-top: 4px;
  color: var(--z-muted);
  font-size: 13px;
}

.middleware-icon {
  width: 48px;
  height: 48px;
  border-radius: 8px;
  display: grid;
  place-items: center;
}

.middleware-icon .el-icon {
  font-size: 24px;
}

.middleware-icon--green {
  color: var(--z-green);
  background: var(--z-green-soft);
}

.middleware-icon--blue {
  color: var(--z-blue);
  background: #eaf2fc;
}

.middleware-icon--orange {
  color: var(--z-orange);
  background: #fff4e4;
}

.middleware-meta {
  display: grid;
  gap: 12px;
  margin: 18px 0;
}

.middleware-meta div {
  padding: 12px;
  border-radius: 8px;
  background: #f8fafc;
}

.middleware-meta dt {
  margin-bottom: 6px;
  color: var(--z-muted);
  font-size: 12px;
}

.middleware-meta dd {
  margin: 0;
  color: var(--z-text);
  font-family: Consolas, Monaco, monospace;
  font-size: 13px;
  word-break: break-all;
}

.middleware-actions {
  display: flex;
  gap: 10px;
}

.middleware-table {
  border: 1px solid var(--z-border);
}

@media (max-width: 1280px) {
  .middleware-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}
</style>

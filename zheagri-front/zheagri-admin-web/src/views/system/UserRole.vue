
<template>
  <section class="page-shell">
    <div class="page-heading">
      <div>
        <p class="eyebrow">系统权限</p>
        <h1>用户与角色</h1>
      </div>
      <el-button type="primary" :icon="Plus" @click="openCreate">新增用户</el-button>
    </div>

    <div class="role-grid">
      <el-card v-for="role in roles" :key="role.name" shadow="never" class="role-card">
        <div class="role-icon">
          <el-icon><component :is="role.icon" /></el-icon>
        </div>
        <div>
          <strong>{{ role.name }}</strong>
          <span>{{ role.count }} 人</span>
        </div>
      </el-card>
    </div>

    <el-card class="table-panel" shadow="never">
      <div class="filter-bar">
        <el-input v-model="keyword" :prefix-icon="Search" placeholder="姓名 / 账号 / 部门" clearable @keyup.enter="loadUsers" />
        <el-select v-model="roleFilter" placeholder="角色" clearable>
          <el-option v-for="role in roles" :key="role.name" :label="role.name" :value="role.name" />
        </el-select>
        <el-button type="primary" :icon="Search" :loading="loading" @click="loadUsers">查询</el-button>
      </div>
      <el-table v-loading="loading" :data="filteredUsers" height="520">
        <el-table-column prop="name" label="姓名" min-width="120" />
        <el-table-column prop="username" label="账号" min-width="140" />
        <el-table-column prop="role" label="角色" width="120">
          <template #default="{ row }"><el-tag>{{ row.role }}</el-tag></template>
        </el-table-column>
        <el-table-column prop="dept" label="部门" min-width="160" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }"><el-tag :type="row.status === '正常' ? 'success' : 'info'">{{ row.status }}</el-tag></template>
        </el-table-column>
        <el-table-column label="操作" width="170" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" :icon="Edit" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" :icon="Delete" @click="disableUser(row)">停用</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑用户' : '新增用户'" width="520px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="姓名"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="账号"><el-input v-model="form.username" /></el-form-item>
        <el-form-item label="角色">
          <el-select v-model="form.role">
            <el-option v-for="role in roles" :key="role.name" :label="role.name" :value="role.name" />
          </el-select>
        </el-form-item>
        <el-form-item label="部门"><el-input v-model="form.dept" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveUser">保存</el-button>
      </template>
    </el-dialog>
  </section>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { Delete, Edit, Plus, Search } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { createAdminUser, dataOf, getRoles, listAdminUsers, rowsOf, updateAdminUser } from '@/api/agri'

const users = ref([])
const keyword = ref('')
const roleFilter = ref('')
const dialogVisible = ref(false)
const loading = ref(false)
const saving = ref(false)
const editingId = ref(null)
const form = reactive({ name: '', username: '', role: '', dept: '' })
const roles = ref([])

const filteredUsers = computed(() => {
  const text = keyword.value.trim().toLowerCase()
  return users.value.filter((user) => {
    const matchedText = !text || Object.values(user).some((value) => String(value).toLowerCase().includes(text))
    const matchedRole = !roleFilter.value || user.role === roleFilter.value
    return matchedText && matchedRole
  })
})

function roleIcon(name) {
  if (String(name).includes('管理')) return 'UserFilled'
  if (String(name).includes('财务')) return 'Wallet'
  if (String(name).includes('卖家') || String(name).includes('农户')) return 'Shop'
  return 'Promotion'
}

async function loadRoles() {
  try {
    const result = await getRoles()
    roles.value = rowsOf(result).map((item) => ({ ...item, count: Number(item.count || 0), icon: item.icon || roleIcon(item.name) }))
  } catch (error) {
    roles.value = []
    ElMessage.error(error?.msg || '角色数据加载失败，请检查 admin-bff /roles 接口')
  }
}

async function loadUsers() {
  loading.value = true
  try {
    const result = await listAdminUsers({ keyword: keyword.value, role: roleFilter.value })
    users.value = rowsOf(result)
  } catch (error) {
    users.value = []
    ElMessage.error(error?.msg || '用户数据加载失败，请检查 admin-bff /users/list 接口')
  } finally {
    loading.value = false
  }
}

function openCreate() {
  editingId.value = null
  Object.assign(form, { name: '', username: '', role: roles.value[0]?.name || '', dept: '' })
  dialogVisible.value = true
}

function openEdit(row) {
  editingId.value = row.id
  Object.assign(form, { name: row.name, username: row.username, role: row.role, dept: row.dept })
  dialogVisible.value = true
}

async function saveUser() {
  saving.value = true
  try {
    const result = editingId.value
      ? await updateAdminUser(editingId.value, { ...form })
      : await createAdminUser({ ...form })
    const saved = dataOf(result, { id: editingId.value || Date.now(), ...form, status: '正常' })
    if (editingId.value) {
      users.value = users.value.map((item) => (item.id === editingId.value ? { ...item, ...saved } : item))
    } else {
      users.value.unshift(saved)
    }
    dialogVisible.value = false
    ElMessage.success('已保存')
    await loadRoles()
    await loadUsers()
  } finally {
    saving.value = false
  }
}

async function disableUser(row) {
  await updateAdminUser(row.id, { ...row, status: '停用' })
  row.status = '停用'
  ElMessage.success('已停用')
  await loadRoles()
}

onMounted(async () => {
  await loadRoles()
  await loadUsers()
})
</script>

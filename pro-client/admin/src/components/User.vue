<template>
  <div class="user-management">
    <el-card class="box-card">
      <template #header>
        <div class="card-header">
          <span>用户管理系统</span>
        </div>
      </template>

      <!-- 添加用户表单 -->
      <el-form :model="userForm" label-width="100px" class="form-section">
        <el-form-item label="用户名">
          <el-input v-model="userForm.uname" placeholder="请输入用户名" clearable />
        </el-form-item>
        <el-form-item label="密码">
          <el-input
            v-model="userForm.password"
            type="password"
            placeholder="请输入密码"
            show-password
            clearable
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleAdd" :icon="Plus">添加用户</el-button>
          <el-button @click="resetForm">重置</el-button>
        </el-form-item>
      </el-form>

      <el-divider />

      <!-- 查询用户 -->
      <div class="search-section">
        <el-input
          v-model="searchUname"
          placeholder="请输入要查询的用户名"
          style="width: 300px; margin-right: 10px"
          clearable
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <el-button type="primary" @click="handleSearch" :icon="Search">查询</el-button>
      </div>

      <!-- 用户列表 -->
      <el-table
        :data="userList"
        style="width: 100%; margin-top: 20px"
        border
        stripe
        v-loading="loading"
      >
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="uname" label="用户名" />
        <el-table-column label="操作" width="200" align="center">
          <template #default="{ row }">
            <el-button
              type="primary"
              size="small"
              @click="handleUpdate(row)"
              :icon="Edit"
            >
              更新
            </el-button>
            <el-button
              type="danger"
              size="small"
              @click="handleDelete(row)"
              :icon="Delete"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 更新用户对话框 -->
    <el-dialog
      v-model="updateDialogVisible"
      title="更新用户密码"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form :model="updateForm" label-width="100px">
        <el-form-item label="用户名">
          <el-input v-model="updateForm.uname" disabled />
        </el-form-item>
        <el-form-item label="新密码">
          <el-input
            v-model="updateForm.password"
            type="password"
            placeholder="请输入新密码"
            show-password
            clearable
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="updateDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="confirmUpdate" :loading="loading">
            确定
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Edit, Delete } from '@element-plus/icons-vue'
import { addUser, deleteUser, updateUser, findUser } from '../api/user'

// 表单数据
const userForm = reactive({
  uname: '',
  password: ''
})

// 查询用户名
const searchUname = ref('')

// 用户列表
const userList = ref([])

// 加载状态
const loading = ref(false)

// 更新对话框显示状态
const updateDialogVisible = ref(false)

// 更新表单数据
const updateForm = reactive({
  uname: '',
  password: ''
})

// 添加用户
const handleAdd = async () => {
  if (!userForm.uname || !userForm.password) {
    ElMessage.warning('请填写完整信息')
    return
  }

  try {
    loading.value = true
    const response = await addUser({
      uname: userForm.uname,
      password: userForm.password
    })
    console.log('添加响应：', response)

    if (response.code === 200) {
      ElMessage.success(response.msg || '添加用户成功')
      resetForm()
      // 刷新列表
      if (searchUname.value) {
        handleSearch()
      }
    } else {
      ElMessage.error(response.msg || '添加失败')
    }
  } catch (error) {
    console.error('添加错误：', error)
    ElMessage.error('添加用户失败')
  } finally {
    loading.value = false
  }
}

// 删除用户
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除用户 "${row.uname}" 吗？`,
      '警告',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      }
    )

    loading.value = true
    const response = await deleteUser(row.uname)
    console.log('删除响应：', response)

    if (response.code === 200) {
      ElMessage.success(response.msg || '删除用户成功')
      // 刷新列表
      handleSearch()
    } else {
      ElMessage.error(response.msg || '删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除错误：', error)
      ElMessage.error('删除用户失败')
    }
  } finally {
    loading.value = false
  }
}

// 更新用户
const handleUpdate = async (row) => {
  // 打开更新对话框
  updateForm.uname = row.uname
  updateForm.password = ''
  updateDialogVisible.value = true
}

// 确认更新
const confirmUpdate = async () => {
  if (!updateForm.password) {
    ElMessage.warning('请输入新密码')
    return
  }

  try {
    loading.value = true
    const response = await updateUser({
      uname: updateForm.uname,
      password: updateForm.password
    })
    console.log('更新响应：', response)

    if (response.code === 200) {
      ElMessage.success(response.msg || '更新用户成功')
      updateDialogVisible.value = false
      // 刷新列表
      handleSearch()
    } else {
      ElMessage.error(response.msg || '更新失败')
    }
  } catch (error) {
    console.error('更新错误：', error)
    ElMessage.error('更新用户失败')
  } finally {
    loading.value = false
  }
}

// 查询用户
const handleSearch = async () => {
  if (!searchUname.value) {
    ElMessage.warning('请输入用户名')
    return
  }

  try {
    loading.value = true
    const response = await findUser(searchUname.value)
    console.log('查询响应：', response)

    // 处理不同的响应码
    if (response.code === 200 && response.data) {
      userList.value = Array.isArray(response.data) ? response.data : [response.data]
      ElMessage.success(response.msg || '查询成功')
    } else if (response.code === 404) {
      userList.value = []
      ElMessage.info(response.msg || '未找到用户')
    } else {
      userList.value = []
      ElMessage.warning(response.msg || '查询失败')
    }
  } catch (error) {
    console.error('查询错误：', error)
    ElMessage.error('查询用户失败')
    userList.value = []
  } finally {
    loading.value = false
  }
}

// 重置表单
const resetForm = () => {
  userForm.uname = ''
  userForm.password = ''
}
</script>

<style scoped>
.user-management {
  padding: 20px;
}

.box-card {
  max-width: 1000px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 18px;
  font-weight: bold;
}

.form-section {
  margin-bottom: 20px;
}

.search-section {
  margin: 20px 0;
}
</style>

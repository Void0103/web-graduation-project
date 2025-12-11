<template>
  <div class="user-management">
    <div class="header">
      <h2>用户管理</h2>
      <el-button type="primary" @click="handleCreate">添加用户</el-button>
    </div>
    
    <el-table :data="users" style="width: 100%" v-loading="loading" empty-text="暂无用户数据">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="username" label="用户名" width="150" />
      <el-table-column prop="realName" label="真实姓名" width="120" />
      <el-table-column prop="email" label="邮箱" width="200" />
      <el-table-column prop="phone" label="手机号" width="120" />
      <el-table-column prop="role" label="角色" width="100">
        <template #default="{ row }">
          <el-tag :type="row.role === 'ADMIN' ? 'danger' : 'primary'">
            {{ row.role === 'ADMIN' ? '管理员' : '用户' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.status)">
            {{ getStatusText(row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="lastLoginTime" label="最后登录" width="180">
        <template #default="{ row }">
          {{ formatDateTime(row.lastLoginTime) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="250" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="handleViewRecords(row)">查看记录</el-button>
          <el-button size="small" @click="handleEdit(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <!-- 分页 -->
    <div class="pagination">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50, 100]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>
    
    <!-- 用户编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <el-form :model="form" label-width="100px" :rules="rules" ref="formRef">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" />
        </el-form-item>
        <el-form-item label="密码" :prop="form.id ? '' : 'password'">
          <el-input v-model="form.password" type="password" :placeholder="form.id ? '留空则不修改密码' : '请输入密码'" />
        </el-form-item>
        <el-form-item label="真实姓名">
          <el-input v-model="form.realName" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="form.phone" />
        </el-form-item>
        <el-form-item label="角色">
          <el-radio-group v-model="form.role">
            <el-radio label="USER">用户</el-radio>
            <el-radio label="ADMIN">管理员</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model.number="form.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
    
    <!-- 用户考试记录对话框 -->
    <el-dialog v-model="recordsDialogVisible" title="用户考试记录" width="900px">
      <el-table :data="userRecords" style="width: 100%" v-loading="recordsLoading" empty-text="该用户暂无考试记录">
        <el-table-column prop="id" label="记录ID" width="80" />
        <el-table-column prop="paperTitle" label="试卷名称" />
        <el-table-column prop="totalScore" label="得分" width="100">
          <template #default="{ row }">
            <span v-if="row.totalScore !== null && row.totalScore !== undefined" 
                  :style="{ color: (row.totalScore >= (row.passScore || 60)) ? '#67C23A' : '#F56C6C', fontWeight: 'bold' }">
              {{ row.totalScore }}
            </span>
            <span v-else style="color: #909399;">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="passScore" label="及格分" width="80">
          <template #default="{ row }">
            {{ row.passScore || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'warning'">
              {{ row.status === 1 ? '已完成' : '进行中' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="startTime" label="开始时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.startTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="submitTime" label="提交时间" width="180">
          <template #default="{ row }">
            {{ row.submitTime ? formatDateTime(row.submitTime) : '-' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button 
              size="small" 
              type="danger"
              @click="handleDeleteRecord(row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <template #footer>
        <el-button @click="recordsDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getUsers, createUser, updateUser, deleteUser, getUserRecords } from '@/api/user'
import { deleteRecord } from '@/api/record'

const users = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const dialogVisible = ref(false)
const dialogTitle = ref('添加用户')
const formRef = ref(null)
const form = ref({
  id: null,
  username: '',
  password: '',
  realName: '',
  email: '',
  phone: '',
  role: 'USER',
  status: 1
})

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ]
}

const recordsDialogVisible = ref(false)
const userRecords = ref([])
const recordsLoading = ref(false)
const currentUserId = ref(null)

onMounted(() => {
  fetchUsers()
})

const fetchUsers = async () => {
  loading.value = true
  try {
    const response = await getUsers(currentPage.value - 1, pageSize.value)
    console.log('获取用户列表完整响应:', response)
    console.log('响应数据:', response.data)
    console.log('响应总数:', response.total)
    
    if (response && response.data) {
      users.value = Array.isArray(response.data) ? response.data : []
      total.value = response.total || 0
      console.log('设置用户列表，数量:', users.value.length)
    } else {
      users.value = []
      total.value = 0
      console.warn('响应数据格式异常:', response)
    }
  } catch (error) {
    console.error('获取用户列表失败:', error)
    console.error('错误详情:', error.response)
    ElMessage.error('获取用户列表失败：' + (error.response?.data?.message || error.message || '未知错误'))
    users.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

const handleSizeChange = (size) => {
  pageSize.value = size
  currentPage.value = 1
  fetchUsers()
}

const handleCurrentChange = (page) => {
  currentPage.value = page
  fetchUsers()
}

const handleCreate = () => {
  form.value = {
    id: null,
    username: '',
    password: '',
    realName: '',
    email: '',
    phone: '',
    role: 'USER',
    status: 1
  }
  dialogTitle.value = '添加用户'
  dialogVisible.value = true
}

const handleEdit = (row) => {
  form.value = {
    id: row.id,
    username: row.username,
    password: '',
    realName: row.realName || '',
    email: row.email || '',
    phone: row.phone || '',
    role: row.role || 'USER',
    status: row.status !== undefined ? row.status : 1
  }
  dialogTitle.value = '编辑用户'
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  try {
    await formRef.value.validate()
    
    const submitData = { ...form.value }
    // 如果是编辑且密码为空，则不发送密码字段
    if (submitData.id && !submitData.password) {
      delete submitData.password
    }
    
    if (submitData.id) {
      await updateUser(submitData.id, submitData)
      ElMessage.success('更新成功')
    } else {
      await createUser(submitData)
      ElMessage.success('创建成功')
    }
    
    dialogVisible.value = false
    fetchUsers()
  } catch (error) {
    if (error.message) {
      ElMessage.error(error.message)
    }
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除此用户吗？', '警告', {
      type: 'warning'
    })
    await deleteUser(row.id)
    ElMessage.success('删除成功')
    fetchUsers()
  } catch {
    // 用户取消
  }
}

const handleViewRecords = async (row) => {
  recordsDialogVisible.value = true
  currentUserId.value = row.id
  await fetchUserRecords(row.id)
}

const fetchUserRecords = async (userId) => {
  recordsLoading.value = true
  try {
    const response = await getUserRecords(userId)
    console.log('获取用户考试记录完整响应:', response)
    console.log('记录数据:', response.data)
    
    if (response && response.data) {
      userRecords.value = Array.isArray(response.data) ? response.data : []
      console.log('设置考试记录，数量:', userRecords.value.length)
      // 调试：打印每条记录
      userRecords.value.forEach((record, index) => {
        console.log(`记录${index + 1}:`, {
          id: record.id,
          paperTitle: record.paperTitle,
          totalScore: record.totalScore,
          status: record.status,
          startTime: record.startTime,
          submitTime: record.submitTime
        })
      })
    } else {
      userRecords.value = []
      console.warn('响应数据格式异常:', response)
    }
  } catch (error) {
    console.error('获取考试记录失败:', error)
    console.error('错误详情:', error.response)
    ElMessage.error('获取考试记录失败：' + (error.response?.data?.message || error.message || '未知错误'))
    userRecords.value = []
  } finally {
    recordsLoading.value = false
  }
}

const getStatusType = (status) => {
  return status === 1 ? 'success' : 'info'
}

const getStatusText = (status) => {
  return status === 1 ? '启用' : '禁用'
}

const handleDeleteRecord = async (record) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除这条考试记录吗？删除后将无法恢复。`,
      '确认删除',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    await deleteRecord(record.id)
    ElMessage.success('删除成功')
    // 重新获取该用户的考试记录
    if (currentUserId.value) {
      await fetchUserRecords(currentUserId.value)
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
      ElMessage.error(error.response?.data?.message || '删除失败')
    }
  }
}

const formatDateTime = (dateTime) => {
  if (!dateTime) return '-'
  const date = new Date(dateTime)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit'
  })
}
</script>

<style scoped>
.user-management {
  padding: 20px;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>


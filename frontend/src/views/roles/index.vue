<template>
  <div class="page-container">
    <el-card shadow="never">
      <div class="search-bar">
        <el-form :inline="true" :model="searchForm">
          <el-form-item label="角色名称">
            <el-input v-model="searchForm.roleName" placeholder="请输入角色名称" clearable />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">查询</el-button>
          </el-form-item>
        </el-form>
        <el-button type="success" @click="handleAdd">新增角色</el-button>
      </div>

      <el-table :data="roleList" border stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="roleCode" label="角色编码" width="150" />
        <el-table-column prop="roleName" label="角色名称" width="150" />
        <el-table-column prop="description" label="描述" min-width="200" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'info'">
              {{ scope.row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" min-width="160" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button type="primary" link @click="handleEdit(scope.row)">编辑</el-button>
            <el-button type="warning" link @click="handleAssign(scope.row)">分配权限</el-button>
            <el-button type="danger" link @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination">
        <el-pagination
          v-model:current-page="searchForm.current"
          v-model:page-size="searchForm.size"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="450px">
      <el-form :model="roleForm" :rules="rules" ref="roleRef" label-width="80px">
        <el-form-item label="角色编码" prop="roleCode">
          <el-input v-model="roleForm.roleCode" placeholder="请输入角色编码" :disabled="!!roleForm.id" />
        </el-form-item>
        <el-form-item label="角色名称" prop="roleName">
          <el-input v-model="roleForm.roleName" placeholder="请输入角色名称" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="roleForm.description" type="textarea" placeholder="请输入描述" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="roleForm.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="submitForm">确 定</el-button>
      </template>
    </el-dialog>

    <el-dialog title="分配权限" v-model="assignVisible" width="500px">
      <el-tree
        ref="permTreeRef"
        :data="permissionTree"
        show-checkbox
        node-key="id"
        :default-checked-keys="checkedKeys"
        :props="{ label: 'permissionName', children: 'children' }"
      />
      <template #footer>
        <el-button @click="assignVisible = false">取 消</el-button>
        <el-button type="primary" @click="submitAssign">确 定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../../utils/request'

const loading = ref(false)
const roleList = ref([])
const total = ref(0)

const searchForm = reactive({
  roleName: '',
  current: 1,
  size: 10
})

const fetchRoles = async () => {
  loading.value = true
  try {
    const res = await request.get('/roles/page', { params: searchForm })
    roleList.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  searchForm.current = 1
  fetchRoles()
}

const handleSizeChange = (val) => {
  searchForm.size = val
  fetchRoles()
}

const handleCurrentChange = (val) => {
  searchForm.current = val
  fetchRoles()
}

const dialogVisible = ref(false)
const dialogTitle = ref('新增角色')
const roleRef = ref(null)
const roleForm = reactive({
  id: null,
  roleCode: '',
  roleName: '',
  description: '',
  status: 1
})

const rules = {
  roleCode: [{ required: true, message: '请输入角色编码', trigger: 'blur' }],
  roleName: [{ required: true, message: '请输入角色名称', trigger: 'blur' }]
}

const handleAdd = () => {
  dialogTitle.value = '新增角色'
  Object.assign(roleForm, { id: null, roleCode: '', roleName: '', description: '', status: 1 })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑角色'
  Object.assign(roleForm, { ...row })
  dialogVisible.value = true
}

const submitForm = async () => {
  if (!roleRef.value) return
  await roleRef.value.validate(async (valid) => {
    if (valid) {
      if (roleForm.id) {
        await request.put('/roles', roleForm)
        ElMessage.success('更新成功')
      } else {
        await request.post('/roles', roleForm)
        ElMessage.success('添加成功')
      }
      dialogVisible.value = false
      fetchRoles()
    }
  })
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除角色 ${row.roleName} 吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    await request.delete(`/roles/${row.id}`)
    ElMessage.success('删除成功')
    fetchRoles()
  }).catch(() => {})
}

const assignVisible = ref(false)
const permissionTree = ref([])
const checkedKeys = ref([])
const currentRoleId = ref(null)
const permTreeRef = ref(null)

const buildTree = (list) => {
  const map = {}
  const tree = []
  list.forEach(item => {
    map[item.id] = { ...item, children: [] }
  })
  list.forEach(item => {
    if (item.parentId && map[item.parentId]) {
      map[item.parentId].children.push(map[item.id])
    } else {
      tree.push(map[item.id])
    }
  })
  return tree
}

const getLeafKeys = (list) => {
  const parentIds = new Set(list.filter(i => i.parentId).map(i => i.parentId))
  return list.filter(i => !parentIds.has(i.id)).map(i => i.id)
}

const handleAssign = async (row) => {
  currentRoleId.value = row.id
  const permRes = await request.get('/permissions/list')
  permissionTree.value = buildTree(permRes.data)
  const rolePermRes = await request.get(`/roles/${row.id}/permissions`)
  const allIds = rolePermRes.data || []
  const allPerms = permRes.data || []
  const assigned = allPerms.filter(p => allIds.includes(p.id))
  checkedKeys.value = getLeafKeys(assigned)
  assignVisible.value = true
}

const submitAssign = async () => {
  const checkedNodes = permTreeRef.value.getCheckedNodes(false, true)
  const ids = checkedNodes.map(n => n.id)
  await request.post(`/roles/${currentRoleId.value}/permissions`, ids)
  ElMessage.success('权限分配成功')
  assignVisible.value = false
}

onMounted(() => {
  fetchRoles()
})
</script>

<style scoped>
.search-bar {
  display: flex;
  justify-content: space-between;
  margin-bottom: 20px;
}
.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>

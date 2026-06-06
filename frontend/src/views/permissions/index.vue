<template>
  <div class="page-container">
    <el-card shadow="never">
      <div class="search-bar">
        <el-form :inline="true" :model="searchForm">
          <el-form-item label="权限名称">
            <el-input v-model="searchForm.permissionName" placeholder="请输入权限名称" clearable />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">查询</el-button>
          </el-form-item>
        </el-form>
        <el-button type="success" @click="handleAdd">新增权限</el-button>
      </div>

      <el-table :data="permList" border stripe v-loading="loading" row-key="id" :tree-props="{ children: 'children', hasChildren: 'hasChildren' }">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="permissionCode" label="权限编码" width="180" />
        <el-table-column prop="permissionName" label="权限名称" width="150" />
        <el-table-column prop="resourceType" label="资源类型" width="120">
          <template #default="scope">
            <el-tag :type="scope.row.resourceType === 'MENU' ? '' : scope.row.resourceType === 'BUTTON' ? 'warning' : 'success'">
              {{ scope.row.resourceType === 'MENU' ? '菜单' : scope.row.resourceType === 'BUTTON' ? '按钮' : '接口' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="sortOrder" label="排序" width="80" />
        <el-table-column prop="description" label="描述" min-width="200" />
        <el-table-column prop="createTime" label="创建时间" min-width="160" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="scope">
            <el-button type="primary" link @click="handleEdit(scope.row)">编辑</el-button>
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

    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="500px">
      <el-form :model="permForm" :rules="rules" ref="permRef" label-width="80px">
        <el-form-item label="权限编码" prop="permissionCode">
          <el-input v-model="permForm.permissionCode" placeholder="如 book:add" :disabled="!!permForm.id" />
        </el-form-item>
        <el-form-item label="权限名称" prop="permissionName">
          <el-input v-model="permForm.permissionName" placeholder="请输入权限名称" />
        </el-form-item>
        <el-form-item label="资源类型" prop="resourceType">
          <el-select v-model="permForm.resourceType" style="width: 100%">
            <el-option label="菜单" value="MENU" />
            <el-option label="按钮" value="BUTTON" />
            <el-option label="接口" value="API" />
          </el-select>
        </el-form-item>
        <el-form-item label="父权限" prop="parentId">
          <el-tree-select
            v-model="permForm.parentId"
            :data="parentPermTree"
            :props="{ label: 'permissionName', value: 'id', children: 'children' }"
            placeholder="无（顶级权限）"
            clearable
            check-strictly
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="排序" prop="sortOrder">
          <el-input-number v-model="permForm.sortOrder" :min="0" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="permForm.description" type="textarea" placeholder="请输入描述" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="submitForm">确 定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../../utils/request'

const loading = ref(false)
const permList = ref([])
const total = ref(0)
const allPerms = ref([])

const searchForm = reactive({
  permissionName: '',
  current: 1,
  size: 10
})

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

const fetchPerms = async () => {
  loading.value = true
  try {
    const res = await request.get('/permissions/page', { params: searchForm })
    permList.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

const fetchAllPerms = async () => {
  const res = await request.get('/permissions/list')
  allPerms.value = res.data
}

const handleSearch = () => {
  searchForm.current = 1
  fetchPerms()
}

const handleSizeChange = (val) => {
  searchForm.size = val
  fetchPerms()
}

const handleCurrentChange = (val) => {
  searchForm.current = val
  fetchPerms()
}

const dialogVisible = ref(false)
const dialogTitle = ref('新增权限')
const permRef = ref(null)
const permForm = reactive({
  id: null,
  permissionCode: '',
  permissionName: '',
  resourceType: 'MENU',
  parentId: null,
  sortOrder: 0,
  description: ''
})

const rules = {
  permissionCode: [{ required: true, message: '请输入权限编码', trigger: 'blur' }],
  permissionName: [{ required: true, message: '请输入权限名称', trigger: 'blur' }],
  resourceType: [{ required: true, message: '请选择资源类型', trigger: 'change' }]
}

const parentPermTree = ref([])

const handleAdd = async () => {
  dialogTitle.value = '新增权限'
  Object.assign(permForm, { id: null, permissionCode: '', permissionName: '', resourceType: 'MENU', parentId: null, sortOrder: 0, description: '' })
  await fetchAllPerms()
  parentPermTree.value = buildTree(allPerms.value)
  dialogVisible.value = true
}

const handleEdit = async (row) => {
  dialogTitle.value = '编辑权限'
  Object.assign(permForm, { ...row })
  await fetchAllPerms()
  parentPermTree.value = buildTree(allPerms.value)
  dialogVisible.value = true
}

const submitForm = async () => {
  if (!permRef.value) return
  await permRef.value.validate(async (valid) => {
    if (valid) {
      if (permForm.id) {
        await request.put('/permissions', permForm)
        ElMessage.success('更新成功')
      } else {
        await request.post('/permissions', permForm)
        ElMessage.success('添加成功')
      }
      dialogVisible.value = false
      fetchPerms()
    }
  })
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除权限 ${row.permissionName} 吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    await request.delete(`/permissions/${row.id}`)
    ElMessage.success('删除成功')
    fetchPerms()
  }).catch(() => {})
}

onMounted(() => {
  fetchPerms()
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

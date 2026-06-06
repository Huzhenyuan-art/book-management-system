<template>
  <div class="page-container">
    <el-card shadow="never">
      <div class="search-bar">
        <el-form :inline="true" :model="searchForm">
          <el-form-item label="分类名称">
            <el-input v-model="searchForm.name" placeholder="请输入分类名称" clearable />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">查询</el-button>
          </el-form-item>
        </el-form>
        <el-button type="success" @click="handleAdd">新增分类</el-button>
      </div>

      <el-table
        :data="categoryTree"
        border
        stripe
        v-loading="loading"
        row-key="id"
        :tree-props="{ children: 'children' }"
        default-expand-all
      >
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="分类名称" min-width="150" />
        <el-table-column prop="sortOrder" label="排序" width="80" />
        <el-table-column prop="description" label="描述" min-width="200" />
        <el-table-column prop="createTime" label="创建时间" min-width="160">
          <template #default="scope">
            {{ formatDateTime(scope.row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button type="primary" link @click="handleAddChild(scope.row)">新增子分类</el-button>
            <el-button type="warning" link @click="handleEdit(scope.row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="500px">
      <el-form :model="categoryForm" :rules="rules" ref="categoryRef" label-width="80px">
        <el-form-item label="分类名称" prop="name">
          <el-input v-model="categoryForm.name" placeholder="请输入分类名称" />
        </el-form-item>
        <el-form-item label="父分类" prop="parentId">
          <el-tree-select
            v-model="categoryForm.parentId"
            :data="parentCategoryTree"
            :props="{ label: 'name', value: 'id', children: 'children' }"
            placeholder="无（顶级分类）"
            clearable
            check-strictly
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="排序" prop="sortOrder">
          <el-input-number v-model="categoryForm.sortOrder" :min="0" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="categoryForm.description" type="textarea" placeholder="请输入描述" />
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
const categoryTree = ref([])
const allCategories = ref([])

const searchForm = reactive({
  name: ''
})

const fetchCategoryTree = async () => {
  loading.value = true
  try {
    const res = await request.get('/categories/tree')
    categoryTree.value = res.data
    if (searchForm.name) {
      categoryTree.value = filterByName(categoryTree.value, searchForm.name)
    }
  } finally {
    loading.value = false
  }
}

const filterByName = (tree, name) => {
  return tree.filter(item => {
    if (item.name.includes(name)) {
      return true
    }
    if (item.children && item.children.length > 0) {
      item.children = filterByName(item.children, name)
      return item.children.length > 0
    }
    return false
  })
}

const formatDateTime = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  if (isNaN(date.getTime())) return dateStr
  const pad = (n) => n.toString().padStart(2, '0')
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())} ${pad(date.getHours())}:${pad(date.getMinutes())}:${pad(date.getSeconds())}`
}

const fetchAllCategories = async () => {
  const res = await request.get('/categories/list')
  allCategories.value = res.data
}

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

const handleSearch = () => {
  fetchCategoryTree()
}

const dialogVisible = ref(false)
const dialogTitle = ref('新增分类')
const categoryRef = ref(null)
const categoryForm = reactive({
  id: null,
  name: '',
  parentId: null,
  sortOrder: 0,
  description: ''
})

const rules = {
  name: [{ required: true, message: '请输入分类名称', trigger: 'blur' }]
}

const parentCategoryTree = ref([])

const handleAdd = async () => {
  dialogTitle.value = '新增分类'
  Object.assign(categoryForm, { id: null, name: '', parentId: null, sortOrder: 0, description: '' })
  await fetchAllCategories()
  parentCategoryTree.value = buildTree(allCategories.value)
  dialogVisible.value = true
}

const handleAddChild = async (row) => {
  dialogTitle.value = '新增子分类'
  Object.assign(categoryForm, { id: null, name: '', parentId: row.id, sortOrder: 0, description: '' })
  await fetchAllCategories()
  parentCategoryTree.value = buildTree(allCategories.value)
  dialogVisible.value = true
}

const handleEdit = async (row) => {
  dialogTitle.value = '编辑分类'
  Object.assign(categoryForm, { ...row })
  await fetchAllCategories()
  parentCategoryTree.value = buildTree(allCategories.value)
  dialogVisible.value = true
}

const submitForm = async () => {
  if (!categoryRef.value) return
  await categoryRef.value.validate(async (valid) => {
    if (valid) {
      if (categoryForm.id) {
        await request.put('/categories', categoryForm)
        ElMessage.success('更新成功')
      } else {
        await request.post('/categories', categoryForm)
        ElMessage.success('添加成功')
      }
      dialogVisible.value = false
      fetchCategoryTree()
    }
  })
}

const handleDelete = (row) => {
  const hasChildren = row.children && row.children.length > 0
  const message = hasChildren
    ? `确定要删除分类 ${row.name} 及其所有子分类吗？`
    : `确定要删除分类 ${row.name} 吗？`

  ElMessageBox.confirm(message, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    await request.delete(`/categories/${row.id}`)
    ElMessage.success('删除成功')
    fetchCategoryTree()
  }).catch(() => {})
}

onMounted(() => {
  fetchCategoryTree()
})
</script>

<style scoped>
.search-bar {
  display: flex;
  justify-content: space-between;
  margin-bottom: 20px;
}
</style>

<template>
  <div class="page-container">
    <el-card shadow="never">
      <div class="search-bar">
        <el-form :inline="true" :model="searchForm">
          <el-form-item label="关键字">
            <el-input v-model="searchForm.keyword" placeholder="书名/作者/出版社/ISBN" clearable style="width: 220px" @keyup.enter="handleSearch" />
          </el-form-item>
          <el-form-item label="分类">
            <el-tree-select
              style="width: 200px;"
              v-model="searchForm.categoryId"
              :data="categoryTree"
              :props="{ label: 'name', value: 'id', children: 'children' }"
              placeholder="请选择分类"
              clearable
              check-strictly
            />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">查询</el-button>
            <el-button @click="resetSearch">重置</el-button>
            <el-button type="info" link @click="showAdvanced = !showAdvanced">
              {{ showAdvanced ? '收起筛选' : '高级筛选' }}
              <el-icon style="margin-left: 4px"><component :is="showAdvanced ? 'ArrowUp' : 'ArrowDown'" /></el-icon>
            </el-button>
          </el-form-item>
        </el-form>
        <div class="action-buttons">
          <el-button v-if="isAdmin" type="success" @click="handleAdd">新增图书</el-button>
          <el-button v-if="isAdmin" type="warning" @click="handleImport">批量导入</el-button>
          <el-button type="primary" :icon="Download" @click="handleExport">导出Excel</el-button>
        </div>
      </div>

      <el-collapse-transition>
        <div v-show="showAdvanced" class="advanced-filter">
          <el-form :inline="true" :model="searchForm" label-width="80px">
            <el-form-item label="书名">
              <el-input v-model="searchForm.title" placeholder="模糊匹配书名" clearable />
            </el-form-item>
            <el-form-item label="作者">
              <el-input v-model="searchForm.author" placeholder="模糊匹配作者" clearable />
            </el-form-item>
            <el-form-item label="出版社">
              <el-input v-model="searchForm.publisher" placeholder="模糊匹配出版社" clearable />
            </el-form-item>
            <el-form-item label="ISBN">
              <el-input v-model="searchForm.isbn" placeholder="模糊匹配ISBN" clearable />
            </el-form-item>
            <el-form-item label="库存范围">
              <div style="display: flex; align-items: center; gap: 8px;">
                <el-input-number v-model="searchForm.stockMin" :min="0" :controls="false" placeholder="最小" style="width: 90px" />
                <span>-</span>
                <el-input-number v-model="searchForm.stockMax" :min="0" :controls="false" placeholder="最大" style="width: 90px" />
              </div>
            </el-form-item>
            <el-form-item label="出版日期">
              <el-date-picker
                v-model="publishDateRange"
                type="daterange"
                range-separator="至"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
                value-format="YYYY-MM-DD"
                style="width: 260px"
              />
            </el-form-item>
          </el-form>
        </div>
      </el-collapse-transition>

      <div v-if="sortItems.length > 0" class="sort-tags">
        <span class="sort-label">排序：</span>
        <el-tag
          v-for="(item, index) in sortItems"
          :key="index"
          closable
          @close="removeSort(index)"
          style="margin-right: 8px;"
        >
          {{ getSortFieldLabel(item.field) }} {{ item.order === 'asc' ? '↑ 升序' : '↓ 降序' }}
        </el-tag>
        <el-button type="primary" link size="small" @click="clearSort" v-if="sortItems.length > 0">清除全部</el-button>
      </div>

      <el-table :data="bookList" border stripe v-loading="loading" @sort-change="handleSortChange">
        <el-table-column prop="isbn" label="ISBN" width="140" sortable="custom" />
        <el-table-column prop="barcode" label="图书条码" width="160" />
        <el-table-column prop="title" label="书名" min-width="150" show-overflow-tooltip sortable="custom">
          <template #default="scope">
            <el-link type="primary" @click="goToDetail(scope.row)">{{ scope.row.title }}</el-link>
          </template>
        </el-table-column>
        <el-table-column prop="author" label="作者" width="120" sortable="custom" />
        <el-table-column prop="categoryId" label="分类" width="120">
          <template #default="scope">
            {{ getCategoryName(scope.row.categoryId) }}
          </template>
        </el-table-column>
        <el-table-column prop="publisher" label="出版社" min-width="120" sortable="custom" />
        <el-table-column prop="publishDate" label="出版日期" width="120" sortable="custom">
          <template #default="scope">
            {{ scope.row.publishDate || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="stock" label="库存" width="80" align="center" sortable="custom" />
        <el-table-column label="操作" width="320" fixed="right">
          <template #default="scope">
            <el-button type="primary" link @click="goToDetail(scope.row)">详情</el-button>
            <el-button type="primary" link @click="handleBorrow(scope.row)" :disabled="scope.row.stock <= 0">借阅</el-button>
            <el-button type="warning" link @click="handleReserve(scope.row)">预约</el-button>
            <template v-if="isAdmin">
              <el-button type="primary" link @click="handleEdit(scope.row)">编辑</el-button>
              <el-button type="danger" link @click="handleDelete(scope.row)">删除</el-button>
            </template>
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

    <!-- Add/Edit Dialog -->
    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="500px">
      <el-form :model="bookForm" :rules="rules" ref="bookRef" label-width="100px">
        <el-form-item label="ISBN" prop="isbn">
          <el-input v-model="bookForm.isbn" placeholder="请输入ISBN（10或13位数字" @blur="handleIsbnBlur" />
          <div v-if="isbnValidationMessage" :class="isbnValid ? 'validation-success' : 'validation-error'">
            {{ isbnValidationMessage }}
          </div>
        </el-form-item>
        <el-form-item label="图书条码" prop="barcode">
          <el-input v-model="bookForm.barcode" placeholder="请输入或点击右侧按钮自动生成">
            <template #append>
              <el-button @click="generateBarcode">自动生成</el-button>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item label="书名" prop="title">
          <el-input v-model="bookForm.title" placeholder="请输入书名" />
        </el-form-item>
        <el-form-item label="作者" prop="author">
          <el-input v-model="bookForm.author" placeholder="请输入作者" />
        </el-form-item>
        <el-form-item label="分类" prop="categoryId">
          <el-tree-select
            v-model="bookForm.categoryId"
            :data="categoryTree"
            :props="{ label: 'name', value: 'id', children: 'children' }"
            placeholder="请选择分类"
            check-strictly
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="出版社" prop="publisher">
          <el-input v-model="bookForm.publisher" placeholder="请输入出版社" />
        </el-form-item>
        <el-form-item label="库存" prop="stock">
          <el-input-number v-model="bookForm.stock" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="简介" prop="description">
          <el-input v-model="bookForm.description" type="textarea" rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="submitForm">确 定</el-button>
      </template>
    </el-dialog>

    <!-- Import Dialog -->
    <el-dialog title="批量导入图书" v-model="importDialogVisible" width="500px">
      <div class="import-tips">
        <el-alert
          title="导入说明"
          type="info"
          :closable="false"
          show-icon
        >
          <template #default>
            <p>1. 请上传Excel格式文件（.xlsx或.xls）</p>
            <p>2. Excel列：ISBN、图书条码、书名、作者、分类、出版社、出版日期、库存、简介</p>
            <p>3. 必填项：ISBN、书名、作者、分类、库存</p>
            <p>4. 出版日期格式：yyyy-MM-dd</p>
            <p>5. 已存在的ISBN会被自动跳过</p>
          </template>
        </el-alert>
      </div>
      <div class="upload-area">
        <el-upload
          ref="uploadRef"
          :action="uploadUrl"
          :headers="uploadHeaders"
          :before-upload="beforeUpload"
          :on-success="onUploadSuccess"
          :on-error="onUploadError"
          :show-file-list="false"
          :limit="1"
          accept=".xlsx,.xls"
          drag
        >
          <el-icon class="el-icon--upload"><upload-filled /></el-icon>
          <div class="el-upload__text">
            将Excel文件拖到此处，或<em>点击上传</em>
          </div>
          <template #tip>
            <div class="el-upload__tip">
              只能上传 .xlsx 或 .xls 文件
            </div>
          </template>
        </el-upload>
      </div>
      <div v-if="importResult" class="import-result">
        <el-descriptions :column="1" border size="small">
          <el-descriptions-item label="导入成功">
            <span style="color: #67c23a; font-weight: bold;">{{ importResult.successCount }}</span> 条
          </el-descriptions-item>
          <el-descriptions-item label="跳过（已存在）">
            <span style="color: #e6a23c;">{{ importResult.skipCount }}</span> 条
          </el-descriptions-item>
          <el-descriptions-item label="导入失败">
            <span style="color: #f56c6c;">{{ importResult.errorCount }}</span> 条
          </el-descriptions-item>
        </el-descriptions>
        <div v-if="importResult.errors && importResult.errors.length > 0" class="error-list">
          <el-alert title="错误详情" type="error" :closable="false" show-icon>
            <div v-for="(error, index) in importResult.errors" :key="index" class="error-item">
              {{ error }}
            </div>
          </el-alert>
        </div>
      </div>
      <template #footer>
        <el-button @click="importDialogVisible = false">关 闭</el-button>
        <el-button type="primary" @click="downloadTemplate">下载模板</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowUp, ArrowDown, Download, UploadFilled } from '@element-plus/icons-vue'
import axios from 'axios'
import { useRouter } from 'vue-router'
import request from '../../utils/request'

const router = useRouter()

const isAdmin = computed(() => localStorage.getItem('role') === 'ADMIN')
const loading = ref(false)
const bookList = ref([])
const total = ref(0)
const categoryTree = ref([])
const allCategories = ref([])

const importDialogVisible = ref(false)
const uploadRef = ref(null)
const importResult = ref(null)
const uploadUrl = computed(() => {
  const baseURL = request.defaults.baseURL || '/api'
  return baseURL + '/books/import'
})
const uploadHeaders = computed(() => ({
  'Authorization': 'Bearer ' + localStorage.getItem('token')
}))

const isbnValidationMessage = ref('')
const isbnValid = ref(true)

const searchForm = reactive({
  keyword: '',
  title: '',
  author: '',
  publisher: '',
  isbn: '',
  categoryId: null,
  stockMin: null,
  stockMax: null,
  publishDateStart: '',
  publishDateEnd: '',
  current: 1,
  size: 10
})

const showAdvanced = ref(false)
const publishDateRange = ref(null)
const sortItems = ref([])

const propToSortField = {
  isbn: 'isbn',
  title: 'title',
  author: 'author',
  publisher: 'publisher',
  publishDate: 'publishDate',
  stock: 'stock'
}

const sortFieldLabels = {
  isbn: 'ISBN',
  title: '书名',
  author: '作者',
  publisher: '出版社',
  publishDate: '出版日期',
  stock: '库存',
  createTime: '创建时间'
}

const getSortFieldLabel = (field) => sortFieldLabels[field] || field

watch(publishDateRange, (val) => {
  if (val && val.length === 2) {
    searchForm.publishDateStart = val[0]
    searchForm.publishDateEnd = val[1]
  } else {
    searchForm.publishDateStart = ''
    searchForm.publishDateEnd = ''
  }
})

const fetchCategories = async () => {
  const [treeRes, listRes] = await Promise.all([
    request.get('/categories/tree'),
    request.get('/categories/list')
  ])
  categoryTree.value = treeRes.data
  allCategories.value = listRes.data
}

const fetchBooks = async () => {
  loading.value = true
  try {
    const params = { ...searchForm }
    if (sortItems.value.length > 0) {
      params.sortField = sortItems.value.map(s => s.field).join(',')
      params.sortOrder = sortItems.value.map(s => s.order).join(',')
    }
    if (!params.publishDateStart) delete params.publishDateStart
    if (!params.publishDateEnd) delete params.publishDateEnd
    const res = await request.get('/books/page', { params })
    bookList.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

const getCategoryName = (id) => {
  const cat = allCategories.value.find(c => c.id === id)
  return cat ? cat.name : '未知'
}

const handleSearch = () => {
  searchForm.current = 1
  fetchBooks()
}

const resetSearch = () => {
  searchForm.keyword = ''
  searchForm.title = ''
  searchForm.author = ''
  searchForm.publisher = ''
  searchForm.isbn = ''
  searchForm.categoryId = null
  searchForm.stockMin = null
  searchForm.stockMax = null
  searchForm.publishDateStart = ''
  searchForm.publishDateEnd = ''
  publishDateRange.value = null
  sortItems.value = []
  handleSearch()
}

const handleSortChange = ({ prop, order }) => {
  if (!prop || !order) return
  const field = propToSortField[prop]
  if (!field) return
  const sortOrder = order === 'ascending' ? 'asc' : 'desc'
  const existing = sortItems.value.findIndex(s => s.field === field)
  if (existing >= 0) {
    sortItems.value[existing].order = sortOrder
  } else {
    sortItems.value.push({ field, order: sortOrder })
  }
  handleSearch()
}

const removeSort = (index) => {
  sortItems.value.splice(index, 1)
  handleSearch()
}

const clearSort = () => {
  sortItems.value = []
  handleSearch()
}

const handleSizeChange = (val) => {
  searchForm.size = val
  fetchBooks()
}

const handleCurrentChange = (val) => {
  searchForm.current = val
  fetchBooks()
}

// Add/Edit
const dialogVisible = ref(false)
const dialogTitle = ref('新增图书')
const bookRef = ref(null)
const bookForm = reactive({
  id: null,
  isbn: '',
  barcode: '',
  title: '',
  author: '',
  categoryId: null,
  publisher: '',
  stock: 0,
  description: ''
})

const rules = {
  isbn: [
    { required: true, message: '请输入ISBN', trigger: 'blur' },
    { pattern: /^(\d{10}|\d{13})$/, message: 'ISBN格式不正确，请输入10位或13位数字', trigger: 'blur' }
  ],
  title: [{ required: true, message: '请输入书名', trigger: 'blur' }],
  author: [{ required: true, message: '请输入作者', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  stock: [{ required: true, message: '请输入库存', trigger: 'blur' }]
}

const handleIsbnBlur = async () => {
  if (!bookForm.isbn) {
    isbnValidationMessage.value = ''
    return
  }
  if (!/^(\d{10}|\d{13})$/.test(bookForm.isbn)) {
    isbnValid.value = false
    isbnValidationMessage.value = 'ISBN格式不正确，请输入10位或13位数字'
    return
  }
  try {
    const res = await request.get('/books/validate-isbn', { params: { isbn: bookForm.isbn } })
    if (res.data.valid) {
      isbnValid.value = true
      isbnValidationMessage.value = '✓ ISBN格式正确'
    } else {
      isbnValid.value = false
      isbnValidationMessage.value = res.data.message || 'ISBN校验位不正确'
    }
  } catch (e) {
    isbnValidationMessage.value = ''
  }
}

const generateBarcode = async () => {
  try {
    const res = await request.get('/books/generate-barcode')
    bookForm.barcode = res.data.barcode
    ElMessage.success('条码生成成功')
  } catch (e) {
    ElMessage.error('条码生成失败')
  }
}

const handleAdd = () => {
  dialogTitle.value = '新增图书'
  Object.assign(bookForm, { id: null, isbn: '', barcode: '', title: '', author: '', categoryId: null, publisher: '', stock: 0, description: '' })
  isbnValidationMessage.value = ''
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑图书'
  Object.assign(bookForm, row)
  isbnValidationMessage.value = ''
  dialogVisible.value = true
}

const submitForm = async () => {
  if (!bookRef.value) return
  await bookRef.value.validate(async (valid) => {
    if (valid) {
      try {
        if (bookForm.id) {
          await request.put('/books', bookForm)
          ElMessage.success('更新成功')
        } else {
          await request.post('/books', bookForm)
          ElMessage.success('添加成功')
        }
        dialogVisible.value = false
        fetchBooks()
      } catch (e) {
        // 错误信息由后端返回
      }
    }
  })
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除《${row.title}》吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    await request.delete(`/books/${row.id}`)
    ElMessage.success('删除成功')
    fetchBooks()
  }).catch(() => {})
}

const handleBorrow = (row) => {
  ElMessageBox.confirm(`确定要借阅《${row.title}》吗？`, '借阅确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'info'
  }).then(async () => {
    await request.post(`/borrow/checkout/${row.id}`)
    ElMessage.success('借阅成功')
    fetchBooks()
  }).catch(() => {})
}

const handleReserve = (row) => {
  ElMessageBox.confirm(`确定要预约《${row.title}》吗？预约成功后请及时办理借阅手续。`, '预约确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await request.post(`/reservation/${row.id}`)
      ElMessage.success('预约成功')
      fetchBooks()
    } catch (error) {
      // 错误信息由后端返回
    }
  }).catch(() => {})
}

const goToDetail = (row) => {
  router.push(`/books/${row.id}`)
}

const handleImport = () => {
  importDialogVisible.value = true
  importResult.value = null
}

const handleExport = async () => {
  try {
    const params = { ...searchForm }
    if (sortItems.value.length > 0) {
      params.sortField = sortItems.value.map(s => s.field).join(',')
      params.sortOrder = sortItems.value.map(s => s.order).join(',')
    }
    if (!params.publishDateStart) delete params.publishDateStart
    if (!params.publishDateEnd) delete params.publishDateEnd

    const token = localStorage.getItem('token')
    const response = await axios.get('/api/books/export', {
      params,
      responseType: 'blob',
      headers: {
        'Authorization': token ? 'Bearer ' + token : ''
      }
    })

    if (response.data.type === 'application/json') {
      const reader = new FileReader()
      reader.onload = (e) => {
        try {
          const data = JSON.parse(e.target.result)
          ElMessage.error(data.message || '导出失败')
        } catch {
          ElMessage.error('导出失败')
        }
      }
      reader.readAsText(response.data)
      return
    }

    const url = window.URL.createObjectURL(new Blob([response.data]))
    const link = document.createElement('a')
    link.href = url
    const date = new Date().toISOString().split('T')[0]
    link.setAttribute('download', `图书数据_${date}.xlsx`)
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  } catch (e) {
    ElMessage.error('导出失败')
  }
}

const beforeUpload = (file) => {
  const isExcel = file.name.endsWith('.xlsx') || file.name.endsWith('.xls')
  if (!isExcel) {
    ElMessage.error('只能上传Excel文件！')
    return false
  }
  const isLt10M = file.size / 1024 / 1024 < 10
  if (!isLt10M) {
    ElMessage.error('文件大小不能超过10MB！')
    return false
  }
  return true
}

const onUploadSuccess = (response) => {
  if (response.code === 200) {
    importResult.value = response.data
    ElMessage.success(`导入完成，成功${response.data.successCount}条，跳过${response.data.skipCount}条`)
    fetchBooks()
  } else {
    ElMessage.error(response.message || '导入失败')
    if (response.data && response.data.errors) {
      importResult.value = response.data
    }
  }
}

const onUploadError = (error) => {
  let errorMsg = '导入失败'
  try {
    if (error.message) {
      errorMsg = error.message
    } else if (error.response && error.response.data) {
      const reader = new FileReader()
      reader.onload = (e) => {
        try {
          const data = JSON.parse(e.target.result)
          importResult.value = data.data
          ElMessage.error(data.message || errorMsg)
        } catch {
          ElMessage.error(errorMsg)
        }
      }
      reader.readAsText(error.response.data)
      return
    }
  } catch (e) {
    console.error(e)
  }
  ElMessage.error(errorMsg)
}

const downloadTemplate = () => {
  const templateData = [
    ['ISBN', '图书条码', '书名', '作者', '分类', '出版社', '出版日期', '库存', '简介'],
    ['9787111213826', 'B0000001', 'Java编程思想', 'Bruce Eckel', '计算机', '机械工业出版社', '2007-06-01', '50', 'Java经典入门书籍'],
    ['9787020002207', 'B0000002', '红楼梦', '曹雪芹', '文学', '人民文学出版社', '1996-04-01', '30', '中国古典四大名著之一']
  ]

  const csvContent = templateData.map(row => row.join(',')).join('\n')
  const BOM = '\uFEFF'
  const blob = new Blob([BOM + csvContent], { type: 'text/csv;charset=utf-8;' })
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = '图书导入模板.csv'
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
  URL.revokeObjectURL(url)
  ElMessage.info('模板下载完成。注意：请将CSV文件另存为Excel(.xlsx)格式后再导入')
}

onMounted(() => {
  fetchCategories()
  fetchBooks()
})
</script>

<style scoped>
.search-bar {
  display: flex;
  justify-content: space-between;
  margin-bottom: 20px;
}

.action-buttons {
  display: flex;
  gap: 8px;
}

.import-tips {
  margin-bottom: 20px;
}

.import-tips p {
  margin: 4px 0;
  font-size: 13px;
  color: #606266;
}

.upload-area {
  margin-bottom: 20px;
}

.import-result {
  margin-top: 20px;
}

.error-list {
  margin-top: 12px;
}

.error-item {
  font-size: 12px;
  line-height: 1.8;
  color: #f56c6c;
}

.advanced-filter {
  margin-bottom: 16px;
  padding: 16px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.sort-tags {
  margin-bottom: 12px;
  display: flex;
  align-items: center;
  flex-wrap: wrap;
}

.sort-label {
  font-size: 14px;
  color: #606266;
  margin-right: 8px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.validation-success {
  color: #67c23a;
  font-size: 12px;
  margin-top: 4px;
}

.validation-error {
  color: #f56c6c;
  font-size: 12px;
  margin-top: 4px;
}
</style>
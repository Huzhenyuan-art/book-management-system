<template>
  <div class="page-container">
    <el-card shadow="never">
      <div class="search-bar">
        <el-form :inline="true" :model="searchForm">
          <el-form-item label="图书">
            <el-select
              v-model="searchForm.bookId"
              placeholder="请选择图书"
              clearable
              filterable
              style="width: 240px"
            >
              <el-option v-for="item in books" :key="item.id" :label="item.title" :value="item.id" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">查询</el-button>
            <el-button @click="resetSearch">重置</el-button>
          </el-form-item>
        </el-form>
        <el-button type="success" @click="handleAdd">发表评论</el-button>
      </div>

      <el-table :data="commentList" border stripe v-loading="loading">
        <el-table-column prop="bookTitle" label="图书" min-width="150" show-overflow-tooltip />
        <el-table-column prop="nickname" label="评论人" width="120">
          <template #default="scope">
            {{ scope.row.nickname || scope.row.username || '未知' }}
          </template>
        </el-table-column>
        <el-table-column prop="content" label="评论内容" min-width="200" show-overflow-tooltip />
        <el-table-column prop="rating" label="评分" width="160" align="center">
          <template #default="scope">
            <el-rate v-model="scope.row.rating" disabled v-if="scope.row.rating" />
            <span v-else style="color: #c0c4cc">未评分</span>
          </template>
        </el-table-column>
        <el-table-column prop="likeCount" label="点赞" width="100" align="center">
          <template #default="scope">
            <el-button
              :type="scope.row.liked ? 'primary' : 'default'"
              link
              @click="handleLike(scope.row)"
            >
              <el-icon><Star /></el-icon>
              {{ scope.row.likeCount }}
            </el-button>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="评论时间" width="180" />
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="scope">
            <el-button
              v-if="isAdmin || scope.row.userId === currentUserId"
              type="danger"
              link
              @click="handleDelete(scope.row)"
            >删除</el-button>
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

    <el-dialog title="发表评论" v-model="dialogVisible" width="500px">
      <el-form :model="commentForm" :rules="rules" ref="commentRef" label-width="80px">
        <el-form-item label="图书" prop="bookId">
          <el-select
            v-model="commentForm.bookId"
            placeholder="请选择图书"
            filterable
            style="width: 100%"
          >
            <el-option v-for="item in books" :key="item.id" :label="item.title" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="评分" prop="rating">
          <el-rate v-model="commentForm.rating" show-text :texts="['很差','较差','一般','较好','很好']" />
        </el-form-item>
        <el-form-item label="评论内容" prop="content">
          <el-input
            v-model="commentForm.content"
            type="textarea"
            rows="4"
            placeholder="请输入评论内容"
            maxlength="1000"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="submitForm">发 布</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Star } from '@element-plus/icons-vue'
import request from '../../utils/request'

const isAdmin = computed(() => localStorage.getItem('role') === 'ADMIN')
const currentUserId = computed(() => {
  const id = localStorage.getItem('userId')
  return id ? Number(id) : null
})

const loading = ref(false)
const commentList = ref([])
const total = ref(0)
const books = ref([])

const searchForm = reactive({
  bookId: null,
  current: 1,
  size: 10
})

const fetchBooks = async () => {
  const res = await request.get('/books/page', { params: { current: 1, size: 1000 } })
  books.value = res.data.records
}

const fetchComments = async () => {
  loading.value = true
  try {
    const params = { current: searchForm.current, size: searchForm.size }
    if (searchForm.bookId) params.bookId = searchForm.bookId
    const res = await request.get('/comments/page', { params })
    commentList.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  searchForm.current = 1
  fetchComments()
}

const resetSearch = () => {
  searchForm.bookId = null
  handleSearch()
}

const handleSizeChange = (val) => {
  searchForm.size = val
  fetchComments()
}

const handleCurrentChange = (val) => {
  searchForm.current = val
  fetchComments()
}

const dialogVisible = ref(false)
const commentRef = ref(null)
const commentForm = reactive({
  bookId: null,
  content: '',
  rating: 0
})

const rules = {
  bookId: [{ required: true, message: '请选择图书', trigger: 'change' }],
  content: [{ required: true, message: '请输入评论内容', trigger: 'blur' }]
}

const handleAdd = () => {
  Object.assign(commentForm, { bookId: null, content: '', rating: 0 })
  dialogVisible.value = true
}

const submitForm = async () => {
  if (!commentRef.value) return
  await commentRef.value.validate(async (valid) => {
    if (valid) {
      const payload = {
        bookId: commentForm.bookId,
        content: commentForm.content,
        rating: commentForm.rating || null
      }
      await request.post('/comments', payload)
      ElMessage.success('评论发布成功')
      dialogVisible.value = false
      fetchComments()
    }
  })
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该评论吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    await request.delete(`/comments/${row.id}`)
    ElMessage.success('删除成功')
    fetchComments()
  }).catch(() => {})
}

const handleLike = async (row) => {
  try {
    await request.post(`/comments/like/${row.id}`)
    fetchComments()
  } catch (e) {
    // error handled by interceptor
  }
}

onMounted(() => {
  fetchBooks()
  fetchComments()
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

<script setup lang="ts">
import { computed, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, Calendar, Check, Location, Picture, Plus, Upload } from '@element-plus/icons-vue'
import { createTrip, getTrips } from '../utils/tripStorage'
import { destinationCovers, destinationCategories } from '../utils/destinationCovers'

const router = useRouter()
const selectedCategory = ref<string>('domestic')
const fileInput = ref<HTMLInputElement | null>(null)
const uploading = ref(false)
const submitting = ref(false)

const form = reactive({
  name: '', destination: '', startDate: '', endDate: '', people: 1,
  description: '', budget: undefined as number | undefined, coverImage: ''
})

const coverOptions = computed(() => selectedCategory.value === 'all'
  ? destinationCovers
  : destinationCovers.filter(item => item.category === selectedCategory.value)
)
const selectedCover = computed(() => destinationCovers.find(item => item.image === form.coverImage))

function selectCover(image: string) { form.coverImage = image }
function openFilePicker() { fileInput.value?.click() }

function compressImage(file: File): Promise<string> {
  return new Promise((resolve, reject) => {
    const objectUrl = URL.createObjectURL(file)
    const image = new Image()
    image.onload = () => {
      const scale = Math.min(1, 1400 / image.width, 900 / image.height)
      const canvas = document.createElement('canvas')
      canvas.width = Math.round(image.width * scale)
      canvas.height = Math.round(image.height * scale)
      const context = canvas.getContext('2d')
      if (!context) { URL.revokeObjectURL(objectUrl); reject(new Error('无法处理图片')); return }
      context.drawImage(image, 0, 0, canvas.width, canvas.height)
      canvas.toBlob(blob => {
        URL.revokeObjectURL(objectUrl)
        if (!blob) { reject(new Error('图片压缩失败')); return }
        if (blob.size > 700 * 1024) { reject(new Error('压缩后图片仍超过 700KB，请换一张图片')); return }
        const reader = new FileReader()
        reader.onload = () => typeof reader.result === 'string' ? resolve(reader.result) : reject(new Error('图片读取失败'))
        reader.onerror = () => reject(new Error('图片读取失败'))
        reader.readAsDataURL(blob)
      }, 'image/webp', 0.8)
    }
    image.onerror = () => { URL.revokeObjectURL(objectUrl); reject(new Error('无法读取图片')) }
    image.src = objectUrl
  })
}

async function handleFileChange(event: Event) {
  const input = event.target as HTMLInputElement
  const file = input.files?.[0]
  if (!file) return
  if (!['image/jpeg', 'image/png', 'image/webp'].includes(file.type)) {
    ElMessage.warning('请选择 JPG、PNG 或 WebP 格式的图片'); input.value = ''; return
  }
  if (file.size > 8 * 1024 * 1024) {
    ElMessage.warning('原始图片不能超过 8MB'); input.value = ''; return
  }
  uploading.value = true
  try {
    form.coverImage = await compressImage(file)
    ElMessage.success('自定义封面已设置')
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '图片处理失败')
  } finally { uploading.value = false; input.value = '' }
}

function clearCover() { form.coverImage = '' }

function handleSubmit() {
  if (submitting.value || uploading.value) return
  if (!form.name.trim()) { ElMessage.warning('请输入旅行名称'); return }
  if (!form.destination.trim()) { ElMessage.warning('请输入旅行目的地'); return }
  if (!form.startDate || !form.endDate) { ElMessage.warning('请选择旅行开始和结束日期'); return }
  if (form.startDate > form.endDate) { ElMessage.warning('结束日期不能早于开始日期'); return }
  if (!Number.isInteger(form.people) || form.people < 1 || form.people > 50) { ElMessage.warning('旅行人数需为 1 至 50 的整数'); return }
  if (form.budget !== undefined && (!Number.isFinite(form.budget) || form.budget < 0)) { ElMessage.warning('请输入有效预算'); return }

  submitting.value = true
  try {
    const trips = getTrips()
    const defaultCover = destinationCovers[trips.length % destinationCovers.length]!.image
    const trip = createTrip({
      name: form.name.trim(), destination: form.destination.trim(),
      startDate: form.startDate, endDate: form.endDate, people: form.people,
      description: form.description.trim(), budget: form.budget,
      coverImage: form.coverImage || defaultCover, role: 'owner'
    })
    ElMessage.success('旅行创建成功')
    router.push(`/trips/${trip.id}`)
  } catch {
    ElMessage.error('保存失败，可能是浏览器存储空间不足，请换一张较小的图片')
  } finally { submitting.value = false }
}
</script>

<template>
  <div class="create-page">
    <header class="page-heading">
      <div><div class="eyebrow">CREATE YOUR JOURNEY</div><h1>创建旅行</h1><p>填写旅行信息，选择专属封面，开启下一段旅程。</p></div>
      <el-button text @click="router.push('/trips')"><el-icon><ArrowLeft /></el-icon>返回我的旅行</el-button>
    </header>

    <div class="create-layout">
      <el-card class="form-card" shadow="never">
        <div class="section-title"><h2>基本信息</h2><span>完善旅行项目资料</span></div>
        <el-form :model="form" label-position="top">
          <el-form-item label="旅行名称" required><el-input v-model="form.name" placeholder="例如：北京五日游" maxlength="50" show-word-limit /></el-form-item>
          <el-form-item label="旅行目的地" required><el-input v-model="form.destination" placeholder="例如：北京、上海、成都"><template #prefix><el-icon><Location /></el-icon></template></el-input></el-form-item>
          <div class="date-row">
            <el-form-item label="开始日期" required><el-date-picker v-model="form.startDate" type="date" value-format="YYYY-MM-DD" placeholder="选择开始日期" style="width:100%" /></el-form-item>
            <el-form-item label="结束日期" required><el-date-picker v-model="form.endDate" type="date" value-format="YYYY-MM-DD" :min-date="form.startDate ? new Date(`${form.startDate}T00:00:00`) : undefined" placeholder="选择结束日期" style="width:100%" /></el-form-item>
          </div>
          <div class="date-row">
            <el-form-item label="旅行人数"><el-input-number v-model="form.people" :min="1" :max="50" controls-position="right" style="width:100%" /></el-form-item>
            <el-form-item label="旅行预算（人民币）"><el-input-number v-model="form.budget" :min="0" :precision="2" :step="500" :controls="false" placeholder="选填" style="width:100%"><template #prefix>¥</template></el-input-number></el-form-item>
          </div>
          <el-form-item label="旅行说明"><el-input v-model="form.description" type="textarea" :rows="4" maxlength="300" show-word-limit placeholder="记录这次旅行的计划、期待或其他说明..." /></el-form-item>
        </el-form>
      </el-card>

      <el-card class="cover-card" shadow="never">
        <div class="section-title"><h2>旅行封面</h2><span>从目的地图库选择，或上传自己的照片</span></div>
        <div class="cover-preview">
          <img v-if="form.coverImage" :src="form.coverImage" alt="旅行封面预览" />
          <div v-else class="preview-placeholder"><el-icon :size="42"><Picture /></el-icon><strong>尚未选择封面</strong><span>选择下方图片或上传自己的照片</span></div>
          <div v-if="form.coverImage" class="preview-overlay"><el-tag type="success" effect="dark">{{ selectedCover?.name || '自定义照片' }}</el-tag><el-button circle size="small" type="danger" @click="clearCover">×</el-button></div>
        </div>
        <div class="cover-heading"><h3>选择目的地封面</h3><span>{{ coverOptions.length }} 张图片</span></div>
        <div class="cover-categories" role="tablist" aria-label="目的地分类">
          <button
            v-for="category in destinationCategories"
            :key="category.value"
            type="button"
            role="tab"
            :aria-selected="selectedCategory === category.value"
            :class="{ active: selectedCategory === category.value }"
            @click="selectedCategory = category.value"
          >
            {{ category.label }}
            <span v-if="selectedCategory === category.value" class="category-dot"></span>
          </button>
        </div>
        <div class="cover-grid">
          <button v-for="cover in coverOptions" :key="cover.id" type="button" class="cover-option" :class="{ selected: form.coverImage === cover.image }" @click="selectCover(cover.image)">
            <img :src="cover.image" :alt="cover.name" />
            <span class="cover-option-name">{{ cover.name }}</span>
            <span v-if="form.coverImage === cover.image" class="selected-icon"><el-icon><Check /></el-icon></span>
          </button>
        </div>
        <div class="upload-section">
          <input ref="fileInput" type="file" accept="image/jpeg,image/png,image/webp" hidden @change="handleFileChange" />
          <el-button class="upload-button" :loading="uploading" @click="openFilePicker"><el-icon><Upload /></el-icon>上传自己的旅行照片</el-button>
          <p>支持 JPG、PNG、WebP，原图不超过 8MB，系统会自动压缩。</p>
        </div>
        <div class="default-tip"><el-icon><Picture /></el-icon>不选择封面时，系统会自动分配默认图片。</div>
      </el-card>
    </div>
    <div class="form-actions"><el-button size="large" @click="router.push('/trips')">取消</el-button><el-button type="primary" size="large" :loading="submitting" :disabled="uploading" @click="handleSubmit"><el-icon><Plus /></el-icon>创建旅行项目</el-button></div>
  </div>
</template>

<style scoped>
.create-page{width:100%;max-width:1450px;margin:0 auto;padding:28px;color:#263b59}.page-heading{display:flex;align-items:center;justify-content:space-between;gap:15px;margin-bottom:25px}.eyebrow{margin-bottom:7px;color:#438df5;font-size:10px;font-weight:800;letter-spacing:2px}.page-heading h1{margin:0 0 8px;font-size:26px}.page-heading p{margin:0;color:#91a0b5;font-size:13px}.create-layout{display:grid;grid-template-columns:minmax(0,1.1fr) minmax(350px,.9fr);gap:22px;align-items:start}.form-card,.cover-card{border:1px solid #e9eef5;border-radius:15px}.form-card :deep(.el-card__body),.cover-card :deep(.el-card__body){padding:25px}.section-title{margin-bottom:24px}.section-title h2{margin:0 0 7px;font-size:19px}.section-title span{color:#94a2b5;font-size:12px}.date-row{display:grid;grid-template-columns:1fr 1fr;gap:16px}.cover-preview{position:relative;height:205px;overflow:hidden;border-radius:12px;background:linear-gradient(135deg,#eaf2ff,#f3f7fc)}.cover-preview img{width:100%;height:100%;object-fit:cover}.preview-placeholder{display:flex;width:100%;height:100%;flex-direction:column;justify-content:center;align-items:center;gap:10px;color:#7fa4d6}.preview-placeholder strong{color:#526a88;font-size:14px}.preview-placeholder span{font-size:12px}.preview-overlay{position:absolute;inset:0;display:flex;justify-content:space-between;align-items:flex-start;padding:12px;background:linear-gradient(180deg,rgb(0 0 0 / 25%),transparent 35%)}.cover-heading{display:flex;justify-content:space-between;align-items:center;margin:24px 0 14px}.cover-heading h3{margin:0;font-size:14px}.cover-heading span{color:#9aa8b9;font-size:12px}.cover-categories{display:flex;flex-wrap:wrap;gap:9px;margin:0 0 17px;padding:5px 0}
.cover-categories button{appearance:none;-webkit-appearance:none;display:inline-flex;align-items:center;justify-content:center;gap:7px;min-height:36px;padding:0 15px;border:1px solid #e4eaf3;border-radius:999px;background:#fff;color:#71839b;font:600 12px/1.2 inherit;cursor:pointer;white-space:nowrap;box-shadow:0 2px 7px rgb(35 55 80 / 4%);transition:background .18s,border-color .18s,color .18s,box-shadow .18s,transform .18s}
.cover-categories button:hover{border-color:#a9caff;background:#f5f9ff;color:#347fe5;transform:translateY(-1px)}
.cover-categories button.active{border-color:#3988f5;background:linear-gradient(135deg,#4b9cff,#347fe5);color:#fff;box-shadow:0 5px 13px rgb(57 136 245 / 22%)}
.category-dot{width:6px;height:6px;border-radius:50%;background:#fff;box-shadow:0 0 0 3px rgb(255 255 255 / 20%)}.cover-grid{display:grid;grid-template-columns:repeat(3,minmax(0,1fr));gap:11px}.cover-option{position:relative;min-width:0;padding:0;overflow:hidden;border:2px solid transparent;border-radius:9px;background:#f5f7fa;cursor:pointer;text-align:left;transition:all .2s}.cover-option:hover{transform:translateY(-2px);border-color:#b8d5ff}.cover-option.selected{border-color:#409eff}.cover-option img{display:block;width:100%;height:82px;object-fit:cover}.cover-option-name{display:block;padding:7px 5px;color:#596e88;font-size:11px;text-align:center}.selected-icon{position:absolute;top:5px;right:5px;display:flex;width:21px;height:21px;justify-content:center;align-items:center;border-radius:50%;background:#409eff;color:white}.upload-section{margin-top:20px}.upload-button{width:100%;height:42px;border:1px dashed #a8c9f5;color:#438df5;background:#f5f9ff}.upload-section p{margin:9px 0 0;color:#9aa8b9;font-size:11px;line-height:1.6}.default-tip{display:flex;align-items:center;gap:7px;margin-top:18px;padding:12px;border-radius:8px;background:#f5f8fc;color:#8192a9;font-size:11px}.form-actions{display:flex;justify-content:flex-end;gap:12px;margin-top:24px}@media(max-width:900px){.create-layout{grid-template-columns:1fr}}@media(max-width:600px){.create-page{padding:18px 14px}.page-heading{align-items:flex-start;flex-direction:column}.date-row{grid-template-columns:1fr;gap:0}.form-card :deep(.el-card__body),.cover-card :deep(.el-card__body){padding:17px}.cover-option img{height:70px}}
</style>

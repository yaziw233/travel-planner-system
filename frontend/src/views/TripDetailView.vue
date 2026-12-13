<script setup lang="ts">
import { computed, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, ArrowRight, Calendar, Check, Clock, Edit, InfoFilled, Location, Share, Wallet, User } from '@element-plus/icons-vue'
import { getTripById, updateTrip, type Trip } from '../utils/tripStorage'
import { getDefaultDestinationCover } from '../utils/destinationCovers'

const route = useRoute()
const router = useRouter()
const trip = ref<Trip | undefined>()
const editDialogVisible = ref(false)
const saving = ref(false)
const coverFailed = ref(false)
const editForm = reactive({ name: '', destination: '', startDate: '', endDate: '', people: 1, description: '', budget: undefined as number | undefined })

function loadTrip() { trip.value = getTripById(String(route.params.id)); coverFailed.value = false }
watch(() => route.params.id, loadTrip, { immediate: true })
function getToday() { const d = new Date(); return `${d.getFullYear()}-${String(d.getMonth()+1).padStart(2,'0')}-${String(d.getDate()).padStart(2,'0')}` }
function parseDate(value: string) { if (!value) return null; const [y,m,d] = value.slice(0,10).split('-').map(Number); if (!y || !m || !d) return null; const date = new Date(y,m-1,d); return Number.isNaN(date.getTime()) ? null : date }
const tripDays = computed(() => { if (!trip.value?.startDate || !trip.value?.endDate) return 0; const a=parseDate(trip.value.startDate), b=parseDate(trip.value.endDate); return !a || !b || b<a ? 0 : Math.floor((b.getTime()-a.getTime())/86400000)+1 })
function formatDate(value: string) { const d=parseDate(value); return d ? new Intl.DateTimeFormat('zh-CN',{year:'numeric',month:'long',day:'numeric'}).format(d) : '待确定' }
const tripStatus = computed(() => { if (!trip.value?.startDate || !trip.value?.endDate) return {label:'日期待定',type:'info' as const}; const today=getToday(); if (trip.value.endDate<today) return {label:'已结束',type:'info' as const}; if (trip.value.startDate>today) return {label:'待出行',type:'warning' as const}; return {label:'旅行进行中',type:'success' as const} })
const coverImage = computed(() => trip.value?.coverImage || getDefaultDestinationCover(0))
function backToTrips() { router.push('/app/trips') }
function openEditDialog() { if (!trip.value) return; Object.assign(editForm,{name:trip.value.name,destination:trip.value.destination,startDate:trip.value.startDate,endDate:trip.value.endDate,people:trip.value.people,description:trip.value.description||'',budget:trip.value.budget}); editDialogVisible.value=true }
function saveTripChanges() {
  if (!trip.value || saving.value) return
  if (!editForm.name.trim()) { ElMessage.warning('请输入旅行名称'); return }
  if (!editForm.destination.trim()) { ElMessage.warning('请输入旅行目的地'); return }
  if (!editForm.startDate || !editForm.endDate) { ElMessage.warning('请选择旅行开始和结束日期'); return }
  if (editForm.startDate>editForm.endDate) { ElMessage.warning('结束日期不能早于开始日期'); return }
  if (!Number.isInteger(editForm.people) || editForm.people<1) { ElMessage.warning('旅行人数必须为正整数'); return }
  if (editForm.budget!==undefined && (!Number.isFinite(editForm.budget)||editForm.budget<0)) { ElMessage.warning('请输入有效的旅行预算'); return }
  saving.value=true
  try { const updated=updateTrip(trip.value.id,{name:editForm.name.trim(),destination:editForm.destination.trim(),startDate:editForm.startDate,endDate:editForm.endDate,people:editForm.people,description:editForm.description.trim(),budget:editForm.budget}); if (!updated) { ElMessage.error('旅行项目不存在或已被删除'); return }; trip.value=updated; editDialogVisible.value=false; ElMessage.success('旅行信息修改成功') }
  catch { ElMessage.error('保存失败，请检查浏览器存储空间') } finally { saving.value=false }
}
function showModuleMessage(name: string) { ElMessage.info(`${name}模块正在开发中，后续将接入对应功能。`) }
</script>

<template>
  <div class="detail-page">
    <el-empty v-if="!trip" description="没有找到这个旅行项目"><el-button type="primary" @click="backToTrips">返回我的旅行</el-button></el-empty>
    <template v-else>
      <div class="top-actions"><el-button text @click="backToTrips"><el-icon><ArrowLeft /></el-icon>返回我的旅行</el-button><el-button type="primary" @click="openEditDialog"><el-icon><Edit /></el-icon>编辑旅行</el-button></div>
      <section class="hero-card">
        <img v-if="!coverFailed" class="hero-image" :src="coverImage" :alt="trip.name" @error="coverFailed=true" />
        <div v-else class="hero-image-fallback"><el-icon :size="54"><Location /></el-icon><span>{{ trip.destination }}</span></div>
        <div class="hero-overlay"></div>
        <div class="hero-content"><el-tag :type="tripStatus.type">{{ tripStatus.label }}</el-tag><div class="hero-text"><span class="hero-eyebrow">MY TRAVEL PROJECT</span><h1>{{ trip.name }}</h1><p><el-icon><Location /></el-icon>{{ trip.destination }}</p></div><div class="hero-bottom"><span>让每一段旅程，都值得被记录。</span><span>项目编号：{{ trip.id.slice(0,8) }}</span></div></div>
      </section>
      <section class="overview-grid">
        <div class="overview-card overview-blue"><div class="overview-icon"><el-icon><Calendar /></el-icon></div><span>旅行天数</span><strong>{{ tripDays || '待定' }}</strong><small>{{ tripDays ? '天精彩旅程' : '等待设置日期' }}</small></div>
        <div class="overview-card overview-green"><div class="overview-icon"><el-icon><User /></el-icon></div><span>出行人数</span><strong>{{ trip.people || 0 }}</strong><small>位旅行参与者</small></div>
        <div class="overview-card overview-orange"><div class="overview-icon"><el-icon><Wallet /></el-icon></div><span>旅行预算</span><strong class="budget-number">{{ trip.budget != null ? `¥${Number(trip.budget).toLocaleString('zh-CN')}` : '待设置' }}</strong><small>项目预算</small></div>
        <div class="overview-card overview-purple"><div class="overview-icon"><el-icon><Calendar /></el-icon></div><span>项目状态</span><strong class="status-text">{{ tripStatus.label }}</strong><small>根据旅行日期自动判断</small></div>
      </section>
      <section class="content-section">
        <div class="section-heading"><div><span class="section-en">TRIP INFORMATION</span><h2>旅行基本信息</h2><p>查看当前旅行项目的详细资料</p></div><el-button text type="primary" @click="openEditDialog"><el-icon><Edit /></el-icon>编辑信息</el-button></div>
        <div class="information-grid">
          <div class="information-item"><div class="information-icon"><el-icon><Location /></el-icon></div><div><span>旅行目的地</span><strong>{{ trip.destination }}</strong></div></div>
          <div class="information-item"><div class="information-icon green-icon"><el-icon><Calendar /></el-icon></div><div><span>开始日期</span><strong>{{ formatDate(trip.startDate) }}</strong></div></div>
          <div class="information-item"><div class="information-icon orange-icon"><el-icon><Calendar /></el-icon></div><div><span>结束日期</span><strong>{{ formatDate(trip.endDate) }}</strong></div></div>
          <div class="information-item"><div class="information-icon purple-icon"><el-icon><Clock /></el-icon></div><div><span>创建时间</span><strong>{{ formatDate(trip.createdAt) }}</strong></div></div>
        </div>
        <div class="description-box"><div class="description-heading"><el-icon><InfoFilled /></el-icon>旅行说明</div><p>{{ trip.description || '暂时没有填写旅行说明，点击编辑可以补充旅行计划。' }}</p></div>
      </section>
      <section class="content-section">
        <div class="section-heading"><div><span class="section-en">TRAVEL TOOLS</span><h2>旅行功能</h2><p>围绕当前旅行，管理行程、成员和费用</p></div></div>
        <div class="function-grid">
          <button class="function-card function-blue" @click="showModuleMessage('每日行程')"><div class="function-top"><div class="function-icon"><el-icon><Calendar /></el-icon></div><el-tag effect="plain">待接入</el-tag></div><h3>每日行程</h3><p>规划每天的景点、交通、住宿和活动安排。</p><div class="function-bottom"><span>行程安排与管理</span><el-icon><ArrowRight /></el-icon></div></button>
          <button class="function-card function-green" @click="showModuleMessage('成员管理')"><div class="function-top"><div class="function-icon"><el-icon><User /></el-icon></div><el-tag effect="plain">待开发</el-tag></div><h3>成员管理</h3><p>邀请旅行伙伴，查看成员列表和管理成员权限。</p><div class="function-bottom"><span>多人协作与权限</span><el-icon><ArrowRight /></el-icon></div></button>
          <button class="function-card function-orange" @click="showModuleMessage('费用管理')"><div class="function-top"><div class="function-icon"><el-icon><Wallet /></el-icon></div><el-tag effect="plain">待开发</el-tag></div><h3>费用管理</h3><p>记录旅行开支，统计总费用和成员分摊情况。</p><div class="function-bottom"><span>旅行预算与费用统计</span><el-icon><ArrowRight /></el-icon></div></button>
          <button class="function-card function-purple" @click="showModuleMessage('旅行分享')"><div class="function-top"><div class="function-icon"><el-icon><Share /></el-icon></div><el-tag effect="plain">待接入</el-tag></div><h3>旅行分享</h3><p>生成旅行分享链接，让朋友查看你的旅行安排。</p><div class="function-bottom"><span>分享与行程导出</span><el-icon><ArrowRight /></el-icon></div></button>
        </div>
      </section>
      <div class="detail-footer"><div><el-icon><Check /></el-icon>旅行项目已保存在本地</div><span>项目创建于 {{ formatDate(trip.createdAt) }}</span></div>
    </template>
    <el-dialog v-model="editDialogVisible" title="编辑旅行信息" width="560px" destroy-on-close>
      <el-form :model="editForm" label-position="top">
        <el-form-item label="旅行名称" required><el-input v-model="editForm.name" maxlength="50" show-word-limit /></el-form-item>
        <el-form-item label="旅行目的地" required><el-input v-model="editForm.destination" /></el-form-item>
        <div class="edit-date-grid"><el-form-item label="开始日期" required><el-date-picker v-model="editForm.startDate" type="date" value-format="YYYY-MM-DD" style="width:100%" /></el-form-item><el-form-item label="结束日期" required><el-date-picker v-model="editForm.endDate" type="date" value-format="YYYY-MM-DD" style="width:100%" /></el-form-item></div>
        <el-form-item label="旅行人数"><el-input-number v-model="editForm.people" :min="1" :max="50" controls-position="right" /></el-form-item>
        <el-form-item label="旅行预算（人民币）"><el-input-number v-model="editForm.budget" :min="0" :precision="2" :controls="false" /></el-form-item>
        <el-form-item label="旅行说明"><el-input v-model="editForm.description" type="textarea" :rows="3" maxlength="300" show-word-limit /></el-form-item>
      </el-form>
      <template #footer><el-button @click="editDialogVisible=false">取消</el-button><el-button type="primary" :loading="saving" @click="saveTripChanges">保存修改</el-button></template>
    </el-dialog>
  </div>
</template>

<style scoped>
.detail-page{width:100%;max-width:1500px;margin:0 auto;padding:26px 28px 40px;color:#263b59}.top-actions{display:flex;justify-content:space-between;align-items:center;margin-bottom:18px}.hero-card{position:relative;height:310px;overflow:hidden;border-radius:20px;background:#dceaff;box-shadow:0 12px 30px rgb(35 55 80 / 8%)}.hero-image,.hero-image-fallback{position:absolute;inset:0;width:100%;height:100%}.hero-image{object-fit:cover}.hero-image-fallback{display:flex;flex-direction:column;align-items:center;justify-content:center;gap:12px;background:linear-gradient(135deg,#dceaff,#edf5ff);color:#438df5}.hero-overlay{position:absolute;inset:0;background:linear-gradient(90deg,rgb(13 31 51 / 76%),rgb(13 31 51 / 32%) 60%,rgb(13 31 51 / 8%)),linear-gradient(0deg,rgb(13 31 51 / 38%),transparent 65%)}.hero-content{position:absolute;inset:0;display:flex;flex-direction:column;justify-content:space-between;padding:25px 30px}.hero-text{color:white}.hero-eyebrow{font-size:10px;font-weight:800;letter-spacing:2px;color:rgb(255 255 255 / 75%)}.hero-text h1{margin:12px 0;font-size:clamp(27px,3vw,38px);font-weight:800}.hero-text p{display:flex;align-items:center;gap:7px;margin:0;font-size:14px;color:rgb(255 255 255 / 90%)}.hero-bottom{display:flex;justify-content:space-between;gap:10px;color:rgb(255 255 255 / 78%);font-size:11px}.overview-grid{display:grid;grid-template-columns:repeat(4,minmax(0,1fr));gap:15px;margin-top:21px}.overview-card{min-width:0;min-height:145px;padding:17px;border:1px solid transparent;border-radius:15px}.overview-blue{background:#edf4ff;border-color:#dfebff;--accent:#438df5}.overview-green{background:#edfaf4;border-color:#dcf2e7;--accent:#29ae83}.overview-orange{background:#fff6eb;border-color:#f8ead8;--accent:#e9a34b}.overview-purple{background:#f5f1ff;border-color:#eae2ff;--accent:#9476df}.overview-icon,.information-icon,.function-icon{display:grid;place-items:center;border-radius:11px;background:rgb(255 255 255 / 85%);color:var(--accent)}.overview-icon{width:35px;height:35px;margin-bottom:11px;font-size:18px}.overview-card>span{display:block;color:#71839b;font-size:11px}.overview-card>strong{display:block;margin-top:3px;color:#293e5c;font-size:25px;font-weight:800}.overview-card>.budget-number{font-size:20px}.overview-card>.status-text{font-size:17px}.overview-card>small{display:block;margin-top:4px;color:#94a3b8;font-size:10px}.content-section{margin-top:23px;padding:25px;border:1px solid #edf1f7;border-radius:17px;background:white;box-shadow:0 5px 20px rgb(40 70 110 / 3%)}.section-heading{display:flex;justify-content:space-between;align-items:center;gap:12px;margin-bottom:23px}.section-en{display:block;margin-bottom:7px;color:#438df5;font-size:9px;font-weight:800;letter-spacing:1.7px}.section-heading h2{margin:0;font-size:20px;font-weight:750}.section-heading p{margin:7px 0 0;color:#94a3b8;font-size:12px}.information-grid{display:grid;grid-template-columns:repeat(2,minmax(0,1fr));gap:18px}.information-item{display:flex;align-items:center;gap:12px;min-width:0;padding:15px;border:1px solid #edf1f6;border-radius:12px;background:#fbfcfe}.information-icon{width:39px;height:39px;flex:0 0 39px;background:#edf4ff;font-size:18px;--accent:#438df5}.green-icon{background:#eaf8f1;--accent:#29ae83}.orange-icon{background:#fff4e7;--accent:#e9a34b}.purple-icon{background:#f3efff;--accent:#9476df}.information-item>div:last-child{display:flex;min-width:0;flex-direction:column;gap:5px}.information-item span{color:#96a3b5;font-size:11px}.information-item strong{overflow-wrap:anywhere;color:#405673;font-size:13px}.description-box{margin-top:18px;padding:17px;border-radius:12px;background:#f7f9fc}.description-heading{display:flex;align-items:center;gap:7px;color:#4d6b91;font-size:12px;font-weight:700}.description-box p{margin:10px 0 0;color:#8292a7;font-size:12px;line-height:1.9;white-space:pre-wrap;overflow-wrap:anywhere}.function-grid{display:grid;grid-template-columns:repeat(2,minmax(0,1fr));gap:16px}.function-card{display:flex;min-width:0;min-height:190px;flex-direction:column;align-items:stretch;padding:19px;border:1px solid #e9eef5;border-radius:14px;background:white;text-align:left;cursor:pointer;transition:transform .2s,box-shadow .2s,border-color .2s}.function-card:hover{transform:translateY(-3px);box-shadow:0 10px 24px rgb(35 55 80 / 7%);border-color:var(--accent)}.function-blue{--accent:#438df5;--soft:#edf4ff}.function-green{--accent:#29ae83;--soft:#edfaf4}.function-orange{--accent:#e9a34b;--soft:#fff6eb}.function-purple{--accent:#9476df;--soft:#f5f1ff}.function-top{display:flex;justify-content:space-between;align-items:center}.function-icon{width:42px;height:42px;background:var(--soft);font-size:21px}.function-card h3{margin:17px 0 7px;color:#304866;font-size:16px;font-weight:750}.function-card>p{min-height:35px;margin:0;color:#8b9bb0;font-size:11px;line-height:1.8}.function-bottom{display:flex;justify-content:space-between;align-items:center;margin-top:auto;padding-top:15px;color:var(--accent);font-size:11px}.detail-footer{display:flex;justify-content:space-between;align-items:center;gap:10px;margin-top:18px;padding:15px 5px;color:#98a6b8;font-size:10px}.detail-footer>div{display:flex;align-items:center;gap:7px;color:#36a782}.edit-date-grid{display:grid;grid-template-columns:1fr 1fr;gap:12px}@media(max-width:1000px){.overview-grid{grid-template-columns:repeat(2,minmax(0,1fr))}}@media(max-width:650px){.detail-page{padding:18px 14px 30px}.hero-card{height:260px;border-radius:15px}.hero-content{padding:17px}.hero-bottom{flex-direction:column;gap:5px}.overview-grid{gap:10px}.overview-card{padding:13px}.content-section{padding:17px}.information-grid,.function-grid,.edit-date-grid{grid-template-columns:1fr}.detail-footer{align-items:flex-start;flex-direction:column}}
</style>

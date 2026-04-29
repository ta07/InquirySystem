<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>新建询价单</span>
        </div>
      </template>

      <el-form :model="form" label-width="120px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="询价标题">
              <el-input v-model="form.title" placeholder="请输入询价标题" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="询价方式">
              <el-select v-model="form.inquiryType">
                <el-option label="邀请询价" :value="1" />
                <el-option label="公开询价" :value="2" />
                <el-option label="竞价" :value="3" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="出发地">
              <el-input v-model="form.originCity" placeholder="出发城市" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="目的地">
              <el-input v-model="form.destCity" placeholder="目的城市" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="报价截止时间">
              <el-date-picker v-model="form.quoteDeadline" type="datetime" placeholder="选择截止时间" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="时效等级">
              <el-select v-model="form.deliveryType">
                <el-option label="经济型" :value="1" />
                <el-option label="标准型" :value="2" />
                <el-option label="特快型" :value="3" />
                <el-option label="冷链型" :value="4" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="货品明细">
          <el-table :data="form.detailList" border>
            <el-table-column label="货品">
              <template #default="{ $index }">
                <el-select v-model="form.detailList[$index].goodsId" @change="(val: any) => onGoodsChange(val, $index)">
                  <el-option v-for="item in goodsList" :key="item.id" :label="item.goodsName" :value="item.id" />
                </el-select>
              </template>
            </el-table-column>
            <el-table-column label="数量">
              <template #default="{ $index }">
                <el-input-number v-model="form.detailList[$index].quantity" :min="0" @change="calcTotal" />
              </template>
            </el-table-column>
            <el-table-column label="单位" prop="unit" />
            <el-table-column label="重量(kg)" prop="weight" />
            <el-table-column label="体积(m³)" prop="volume" />
            <el-table-column label="操作">
              <template #default="{ $index }">
                <el-button type="danger" link @click="removeDetail($index)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-button type="primary" link class="mt-2" @click="addDetail">+ 添加货品</el-button>
        </el-form-item>

        <el-form-item label="总重量">
          <el-input v-model="form.totalWeight" disabled />
        </el-form-item>
        <el-form-item label="总体积">
          <el-input v-model="form.totalVolume" disabled />
        </el-form-item>

        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="handleSave">保存</el-button>
          <el-button @click="$router.back()">返回</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { createSheet } from '@/api/inquirySheet'
import { getGoodsList, getGoodsCategoryList } from '@/api/goods'

const router = useRouter()
const goodsList = ref<any[]>([])

const form = ref<any>({
  title: '',
  inquiryType: 1,
  originCity: '',
  destCity: '',
  quoteDeadline: '',
  deliveryType: 2,
  detailList: [],
  totalWeight: 0,
  totalVolume: 0,
  remark: ''
})

async function loadGoods() {
  const res: any = await getGoodsList({ current: 1, size: 1000 })
  goodsList.value = res.records || []
}

function addDetail() {
  form.value.detailList.push({ goodsId: null, quantity: 1, unit: '', weight: 0, volume: 0 })
}

function removeDetail(index: number) {
  form.value.detailList.splice(index, 1)
  calcTotal()
}

function onGoodsChange(goodsId: number, index: number) {
  const goods = goodsList.value.find((g: any) => g.id === goodsId)
  if (goods) {
    form.value.detailList[index].unit = goods.unit
    form.value.detailList[index].weight = goods.weight
    form.value.detailList[index].volume = goods.volume
    calcTotal()
  }
}

function calcTotal() {
  let totalWeight = 0
  let totalVolume = 0
  for (const item of form.value.detailList) {
    const qty = item.quantity || 0
    const w = item.weight || 0
    const v = item.volume || 0
    totalWeight += qty * w
    totalVolume += qty * v
  }
  form.value.totalWeight = totalWeight.toFixed(3)
  form.value.totalVolume = totalVolume.toFixed(4)
}

async function handleSave() {
  await createSheet(form.value)
  ElMessage.success('创建成功')
  router.push('/inquiry/sheet')
}

onMounted(loadGoods)
</script>

<style scoped lang="scss">
.page-container {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
  .mt-2 {
    margin-top: 8px;
  }
}
</style>

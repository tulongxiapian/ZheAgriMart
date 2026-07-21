<template>
  <CrudTablePage
    service-name="product"
    title="商品管理"
    eyebrow="商品供应"
    keyword-placeholder="商品名称 / 产地 / 卖家"
    :filters="filters"
    :columns="columns"
    :form-fields="formFields"
  />
</template>

<script setup>
import CrudTablePage from '@/components/CrudTablePage.vue'

const categoryOptions = ["鲜果", "茶叶", "坚果", "粮油", "蔬菜"].map((value) => ({ label: value, value }))
const statusOptions = ["待审核", "上架", "下架"].map((value) => ({ label: value, value }))
const auditOptions = ["待审核", "已通过", "已拒绝"].map((value) => ({ label: value, value }))

const filters = [
  { prop: 'category', label: "品类", type: 'select', options: categoryOptions },
  { prop: 'status', label: "状态", type: 'select', options: statusOptions },
  { prop: 'auditStatus', label: "审核", type: 'select', options: auditOptions }
]

const columns = [
  { prop: 'image', label: "主图", type: 'image', width: 86 },
  { prop: 'productName', label: "商品名称", minWidth: 180 },
  { prop: 'origin', label: "产地", minWidth: 120 },
  { prop: 'sellerName', label: "卖家", minWidth: 140 },
  { prop: 'category', label: "品类", width: 100 },
  { prop: 'price', label: "售价", type: 'money', width: 120 },
  { prop: 'stock', label: "库存", width: 100 },
  { prop: 'status', label: "状态", type: 'tag', width: 100, tagMap: { "待审核": 'warning', "上架": 'success', "下架": 'info' } },
  { prop: 'auditStatus', label: "审核", type: 'tag', width: 100, tagMap: { "待审核": 'warning', "已通过": 'success', "已拒绝": 'danger' } }
]

const formFields = [
  { prop: 'productName', label: "商品名称" },
  { prop: 'image', label: "主图地址" },
  { prop: 'origin', label: "产地" },
  { prop: 'sellerName', label: "卖家" },
  { prop: 'category', label: "品类", type: 'select', options: categoryOptions },
  { prop: 'price', label: "售价", type: 'number' },
  { prop: 'stock', label: "库存", type: 'number' },
  { prop: 'status', label: "状态", type: 'select', options: statusOptions, defaultValue: "待审核" },
  { prop: 'auditStatus', label: "审核", type: 'select', options: auditOptions, defaultValue: "待审核" }
]
</script>

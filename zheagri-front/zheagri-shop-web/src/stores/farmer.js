import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import { ElMessage } from 'element-plus'
import {
  fetchFarmerProducts,
  publishFarmerProduct,
  readLocalFarmerProfile,
  registerFarmer,
  saveLocalFarmerProfile
} from '@/api/shop'

export const useFarmerStore = defineStore('farmer', () => {
  const profile = ref(readLocalFarmerProfile())
  const products = ref([])
  const isFarmer = computed(() => Boolean(profile.value?.id))

  async function register(form) {
    const result = await registerFarmer(form)
    const data = result?.data || result
    profile.value = data
    saveLocalFarmerProfile(data)
    ElMessage.success('农户注册成功')
    return data
  }

  async function loadProducts() {
    if (!profile.value?.id) {
      products.value = []
      return []
    }
    products.value = await fetchFarmerProducts(profile.value.id)
    return products.value
  }

  async function publish(form) {
    if (!profile.value?.id) {
      throw new Error('请先注册农户')
    }
    const result = await publishFarmerProduct({
      ...form,
      farmerId: profile.value.id,
      sellerName: profile.value.supplierName,
      origin: form.origin || [profile.value.city, profile.value.district].filter(Boolean).join(''),
      contact: profile.value.contact || profile.value.farmerName,
      phone: profile.value.phone
    })
    const data = result?.data || result
    products.value = [data, ...products.value.filter((item) => String(item.id) !== String(data.id))]
    ElMessage.success('农产品发布成功')
    return data
  }

  function signOut() {
    localStorage.removeItem('zheagri-farmer-profile')
    profile.value = null
    products.value = []
  }

  return {
    profile,
    products,
    isFarmer,
    register,
    loadProducts,
    publish,
    signOut
  }
})

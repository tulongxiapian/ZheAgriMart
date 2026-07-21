import { computed, ref, watch } from 'vue'
import { defineStore } from 'pinia'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'

const storageKey = 'zheagri-shop-cart'

function readCart() {
  try {
    return JSON.parse(localStorage.getItem(storageKey) || '[]')
  } catch {
    return []
  }
}

export const useCartStore = defineStore('cart', () => {
  const items = ref(readCart())

  const count = computed(() => items.value.reduce((sum, item) => sum + item.quantity, 0))
  const total = computed(() => items.value.reduce((sum, item) => sum + item.price * item.quantity, 0))
  const checkedItems = computed(() => items.value.filter((item) => item.checked !== false))
  const checkedTotal = computed(() => checkedItems.value.reduce((sum, item) => sum + item.price * item.quantity, 0))

  watch(items, (value) => {
    localStorage.setItem(storageKey, JSON.stringify(value))
  }, { deep: true })

  function add(product, quantity = 1) {
    const user = useUserStore()
    if (!user.requireLogin('请先登录后再购买农产品', () => add(product, quantity))) {
      return false
    }
    if (!product) {
      return false
    }

    const current = items.value.find((item) => String(item.id) === String(product.id))
    if (current) {
      current.quantity += quantity
    } else {
      items.value.push({
        id: product.id,
        productName: product.productName,
        origin: product.origin,
        sellerName: product.sellerName,
        price: product.price,
        unit: product.unit,
        image: product.image,
        quantity,
        checked: true
      })
    }
    ElMessage.success('已加入购物车')
    return true
  }

  function setQuantity(id, quantity) {
    const current = items.value.find((item) => String(item.id) === String(id))
    if (current) {
      current.quantity = Math.max(1, Number(quantity) || 1)
    }
  }

  function remove(id) {
    items.value = items.value.filter((item) => String(item.id) !== String(id))
  }

  function clearChecked() {
    items.value = items.value.filter((item) => item.checked === false)
  }

  function clear() {
    items.value = []
  }

  return {
    items,
    count,
    total,
    checkedItems,
    checkedTotal,
    add,
    setQuantity,
    remove,
    clearChecked,
    clear
  }
})

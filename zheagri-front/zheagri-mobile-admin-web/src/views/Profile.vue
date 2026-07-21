<template>
  <section class="screen">
    <MobileHeader title="我的" />

    <section class="profile-head">
      <div class="avatar">{{ avatarText }}</div>
      <div>
        <h2>{{ profile.name || profile.username }}</h2>
        <p>{{ session.isFarmer ? '农户' : '消费者' }} · {{ session.isFarmer ? auditText : '正常' }}</p>
      </div>
    </section>

    <van-cell-group inset>
      <van-cell title="账号" :value="profile.username || '-'" icon="contact-o" />
      <van-cell title="手机号" :value="profile.phone || '-'" icon="phone-o" />
      <van-cell title="账号类型" :value="session.isFarmer ? '农户' : '消费者'" icon="manager-o" />
      <van-cell v-if="session.isFarmer" title="农场名称" :value="profile.supplierName || '-'" icon="shop-o" />
      <van-cell v-if="session.isFarmer" title="审核状态" :value="auditText" icon="passed" />
    </van-cell-group>

    <van-cell-group inset class="action-group">
      <van-cell v-if="!session.isFarmer" title="注册成为农户" icon="shop-collect-o" is-link @click="$router.push('/register')" />
      <van-cell v-if="session.isFarmer" title="农户中心" icon="shop-o" is-link @click="$router.push('/farmer')" />
      <van-cell title="我的订单" icon="orders-o" is-link @click="$router.push('/orders')" />
    </van-cell-group>

    <van-button block round type="danger" plain class="logout-button" @click="logout">退出登录</van-button>
  </section>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import MobileHeader from '@/components/MobileHeader.vue'
import { useSessionStore } from '@/stores/session'

const router = useRouter()
const session = useSessionStore()
const profile = computed(() => session.profile)
const avatarText = computed(() => String(profile.value.name || profile.value.username || '浙').slice(0, 1))
const auditText = computed(() => {
  if (session.farmerAuditStatus === 'APPROVED') return '已通过'
  if (session.farmerAuditStatus === 'REJECTED') return '已驳回'
  return '待审核'
})

function logout() {
  session.signOut()
  router.replace('/login')
}
</script>

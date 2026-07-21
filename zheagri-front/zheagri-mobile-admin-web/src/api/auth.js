export { loginAccount as login, registerConsumer, registerFarmer } from '@/api/mobile'

export function logout() {
  return Promise.resolve({ code: 200 })
}

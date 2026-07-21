export const dashboardMetrics = [
  { label: '今日成交额', value: '¥86.4万', trend: '+12.8%', tone: 'green', icon: 'Money' },
  { label: '待处理订单', value: '248', trend: '-6.1%', tone: 'blue', icon: 'Tickets' },
  { label: '上架商品', value: '1,286', trend: '+34', tone: 'orange', icon: 'Goods' },
  { label: '活跃卖家', value: '326', trend: '+18', tone: 'purple', icon: 'Shop' }
]

export const recentOrders = [
  { id: 'ZA202607060001', product: '仙居杨梅精品礼盒', buyer: '杭州优选生鲜', amount: '¥12,860', status: '待发货' },
  { id: 'ZA202607060002', product: '安吉白茶明前茶', buyer: '宁波湾区商超', amount: '¥8,420', status: '配送中' },
  { id: 'ZA202607060003', product: '衢州常山胡柚', buyer: '绍兴社区团购', amount: '¥5,390', status: '已完成' },
  { id: 'ZA202607060004', product: '临安山核桃仁', buyer: '温州精品馆', amount: '¥9,760', status: '待付款' }
]

export const productRows = [
  { id: 1, productName: '仙居杨梅精品礼盒', origin: '台州仙居', sellerName: '仙梅合作社', category: '鲜果', price: 128, stock: 860, status: '上架' },
  { id: 2, productName: '安吉白茶明前茶', origin: '湖州安吉', sellerName: '溪龙茶场', category: '茶叶', price: 268, stock: 320, status: '上架' },
  { id: 3, productName: '临安山核桃仁', origin: '杭州临安', sellerName: '天目山农品', category: '坚果', price: 98, stock: 146, status: '预警' },
  { id: 4, productName: '衢州常山胡柚', origin: '衢州常山', sellerName: '胡柚公社', category: '鲜果', price: 39, stock: 1200, status: '下架' }
]

export const orderRows = [
  { id: 1, orderNo: 'ZA202607060001', buyer: '杭州优选生鲜', product: '仙居杨梅精品礼盒', amount: 12860, payStatus: '已支付', orderStatus: '待发货', createTime: '2026-07-06 09:18' },
  { id: 2, orderNo: 'ZA202607060002', buyer: '宁波湾区商超', product: '安吉白茶明前茶', amount: 8420, payStatus: '已支付', orderStatus: '配送中', createTime: '2026-07-06 10:02' },
  { id: 3, orderNo: 'ZA202607060003', buyer: '绍兴社区团购', product: '衢州常山胡柚', amount: 5390, payStatus: '待支付', orderStatus: '待付款', createTime: '2026-07-06 10:46' }
]

export const stockRows = [
  { id: 1, skuName: '仙居杨梅 3kg 礼盒', warehouse: '杭州中心仓', quantity: 860, safetyStock: 300, turnover: 72, status: '正常' },
  { id: 2, skuName: '临安山核桃仁 500g', warehouse: '临安产地仓', quantity: 146, safetyStock: 200, turnover: 38, status: '预警' },
  { id: 3, skuName: '安吉白茶 250g', warehouse: '湖州茶仓', quantity: 320, safetyStock: 120, turnover: 61, status: '正常' }
]

export const traceRows = [
  { id: 1, traceCode: 'TR-ZJ-20260706-001', productName: '仙居杨梅精品礼盒', origin: '台州仙居', batchNo: 'YM202607A', checkStatus: '已检测', status: '可追溯' },
  { id: 2, traceCode: 'TR-ZJ-20260706-002', productName: '安吉白茶明前茶', origin: '湖州安吉', batchNo: 'BC202604M', checkStatus: '已检测', status: '可追溯' },
  { id: 3, traceCode: 'TR-ZJ-20260706-003', productName: '临安山核桃仁', origin: '杭州临安', batchNo: 'HT202606B', checkStatus: '待复核', status: '待完善' }
]

export const supplierRows = [
  { id: 1, supplierName: '仙梅合作社', city: '台州', contact: '陈经理', phone: '13800000001', level: '核心', status: '正常' },
  { id: 2, supplierName: '溪龙茶场', city: '湖州', contact: '张经理', phone: '13800000002', level: '核心', status: '正常' },
  { id: 3, supplierName: '天目山农品', city: '杭州', contact: '李经理', phone: '13800000003', level: '成长', status: '待审核' }
]

export const marketingRows = [
  { id: 1, activityName: '夏季鲜果满减', channel: '后台商城', budget: 50000, startTime: '2026-07-01', endTime: '2026-07-15', status: '进行中' },
  { id: 2, activityName: '安吉白茶会员专享', channel: '移动端', budget: 30000, startTime: '2026-07-05', endTime: '2026-07-20', status: '进行中' },
  { id: 3, activityName: '产地直播预热', channel: '直播渠道', budget: 12000, startTime: '2026-07-10', endTime: '2026-07-12', status: '待开始' }
]

export const logisticsRows = [
  { id: 1, deliveryNo: 'LG202607060001', carrier: '顺丰冷链', orderNo: 'ZA202607060001', from: '台州仙居', to: '杭州', status: '待揽收', updateTime: '2026-07-06 11:20' },
  { id: 2, deliveryNo: 'LG202607060002', carrier: '京东物流', orderNo: 'ZA202607060002', from: '湖州安吉', to: '宁波', status: '运输中', updateTime: '2026-07-06 12:10' },
  { id: 3, deliveryNo: 'LG202607060003', carrier: '中通快运', orderNo: 'ZA202607060003', from: '衢州常山', to: '绍兴', status: '已签收', updateTime: '2026-07-06 14:30' }
]

export const settlementRows = [
  { id: 1, billNo: 'ST202607060001', supplierName: '仙梅合作社', period: '2026-07', payable: 128600, commission: 6430, status: '待结算' },
  { id: 2, billNo: 'ST202607060002', supplierName: '溪龙茶场', period: '2026-07', payable: 84200, commission: 4210, status: '已结算' },
  { id: 3, billNo: 'ST202607060003', supplierName: '天目山农品', period: '2026-07', payable: 53900, commission: 2695, status: '复核中' }
]

export const userRows = [
  { id: 1, name: '平台管理员', username: 'admin', role: '管理员', dept: '平台运营中心', status: '正常' },
  { id: 2, name: '卖家运营', username: 'seller_ops', role: '运营人员', dept: '卖家服务组', status: '正常' },
  { id: 3, name: '财务结算', username: 'finance', role: '财务人员', dept: '财务结算部', status: '正常' }
]

export const menuGroups = [
  {
    title: '工作台',
    items: [
      { path: '/dashboard', title: '经营看板', icon: 'DataAnalysis' }
    ]
  },
  {
    title: '商品供应',
    items: [
      { path: '/product/list', title: '商品管理', icon: 'Goods' },
      { path: '/stock/monitor', title: '库存监控', icon: 'Box' },
      { path: '/trace/list', title: '溯源管理', icon: 'LocationInformation' }
    ]
  },
  {
    title: '交易履约',
    items: [
      { path: '/order/list', title: '订单管理', icon: 'Tickets' },
      { path: '/logistics/list', title: '物流配送', icon: 'Van' },
      { path: '/settlement/list', title: '财务结算', icon: 'Wallet' }
    ]
  },
  {
    title: '经营增长',
    items: [
      { path: '/supplier/list', title: '卖家管理', icon: 'Shop' },
      { path: '/marketing/list', title: '营销活动', icon: 'Present' },
      { path: '/statistics/index', title: '经营统计', icon: 'TrendCharts' }
    ]
  },
  {
    title: '系统权限',
    items: [
      { path: '/system/users', title: '用户与角色', icon: 'UserFilled' },
      { path: '/system/middleware', title: '中间件控制台', icon: 'Monitor' }
    ]
  }
]

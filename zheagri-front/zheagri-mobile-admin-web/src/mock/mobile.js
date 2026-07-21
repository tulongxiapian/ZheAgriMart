export const categories = ['全部', '鲜果', '茶叶', '坚果', '粮油', '蔬菜']

export const products = [
  {
    id: 1,
    productName: '仙居杨梅精品礼盒',
    origin: '台州仙居',
    sellerName: '仙梅合作社',
    category: '鲜果',
    price: 128,
    stock: 860,
    unit: '3kg/盒',
    status: '上架',
    auditStatus: '已通过',
    image: 'https://i.etsystatic.com/25276159/r/il/076676/6055566436/il_570xN.6055566436_6xnf.jpg',
    tags: ['当季鲜采', '冷链配送', '产地直发'],
    description: '仙居核心产区成熟杨梅，酸甜平衡，适合家庭鲜食和礼盒采购。'
  },
  {
    id: 2,
    productName: '安吉白茶明前茶',
    origin: '湖州安吉',
    sellerName: '溪龙茶场',
    category: '茶叶',
    price: 268,
    stock: 320,
    unit: '250g/罐',
    status: '上架',
    auditStatus: '已通过',
    image: 'https://upload.wikimedia.org/wikipedia/commons/thumb/6/6f/Longjing_Tea_field%2C_Dragon_Well_area%2C_Meijiawu_China.jpg/1280px-Longjing_Tea_field%2C_Dragon_Well_area%2C_Meijiawu_China.jpg',
    tags: ['明前采摘', '清香鲜爽', '礼盒装'],
    description: '来自安吉高山茶园，芽叶匀整，汤色清亮。'
  },
  {
    id: 3,
    productName: '临安山核桃仁',
    origin: '杭州临安',
    sellerName: '天目山农品',
    category: '坚果',
    price: 98,
    stock: 146,
    unit: '500g/袋',
    status: '上架',
    auditStatus: '已通过',
    image: 'https://i.ebayimg.com/images/g/CiMAAOSw2nZkW1HY/s-l1200.jpg',
    tags: ['轻烘焙', '去壳即食', '低温锁鲜'],
    description: '临安山地小籽山核桃仁，香气浓郁。'
  },
  {
    id: 4,
    productName: '常山胡柚家庭装',
    origin: '衢州常山',
    sellerName: '胡柚公社',
    category: '鲜果',
    price: 39,
    stock: 1200,
    unit: '5kg/箱',
    status: '上架',
    auditStatus: '已通过',
    image: 'https://so1.360tres.com/t014c3175870c799942.jpg',
    tags: ['清甜微苦', '耐储存', '产地分级'],
    description: '常山胡柚汁水充足，适合鲜食、泡茶和加工饮品。'
  },
  {
    id: 5,
    productName: '嘉兴有机时蔬组合',
    origin: '嘉兴平湖',
    sellerName: '禾田农场',
    category: '蔬菜',
    price: 59,
    stock: 520,
    unit: '5斤/份',
    status: '上架',
    auditStatus: '已通过',
    image: 'https://mecknc.widen.net/content/pheuhm2x0w/jpeg/farmers-market-seasonal-vegetables.jpeg?w=960&h=540&crop=yes&position=c&color=ffffffff&quality=86&u=rh7mcq',
    tags: ['当天采收', '净菜搭配', '社区团购'],
    description: '按季节搭配叶菜、瓜果、根茎类蔬菜。'
  }
]

export const sampleConsumer = {
  accountId: 'consumer-demo',
  username: 'consumer',
  name: '陈小满',
  phone: '13800000001',
  accountType: 'consumer'
}

export const sampleFarmer = {
  accountId: 'farmer-demo',
  username: 'farmer',
  name: '王师傅',
  phone: '13800000002',
  accountType: 'farmer',
  farmerAuditStatus: 'APPROVED',
  supplierName: '仙居东篱农场',
  city: '台州仙居',
  address: '浙江省台州市仙居县白塔镇'
}

export const samplePendingFarmer = {
  accountId: 'farmer-pending',
  username: 'pending',
  name: '李师傅',
  phone: '13800000003',
  accountType: 'farmer',
  farmerAuditStatus: 'PENDING',
  supplierName: '安吉青禾茶园',
  city: '湖州安吉',
  address: '浙江省湖州市安吉县递铺街道'
}

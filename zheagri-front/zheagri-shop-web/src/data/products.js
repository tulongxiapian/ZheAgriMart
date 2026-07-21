export const imageAssets = {
  hero: 'https://upload.wikimedia.org/wikipedia/commons/6/6f/Longjing_Tea_field%2C_Dragon_Well_area%2C_Meijiawu_China.jpg',
  bayberry: 'https://i.etsystatic.com/25276159/r/il/076676/6055566436/il_570xN.6055566436_6xnf.jpg',
  teaField: 'https://upload.wikimedia.org/wikipedia/commons/thumb/6/6f/Longjing_Tea_field%2C_Dragon_Well_area%2C_Meijiawu_China.jpg/1280px-Longjing_Tea_field%2C_Dragon_Well_area%2C_Meijiawu_China.jpg',
  huyou: 'https://so1.360tres.com/t014c3175870c799942.jpg',
  hickory: 'https://i.ebayimg.com/images/g/CiMAAOSw2nZkW1HY/s-l1200.jpg',
  market: 'https://mecknc.widen.net/content/pheuhm2x0w/jpeg/farmers-market-seasonal-vegetables.jpeg?w=960&h=540&crop=yes&position=c&color=ffffffff&quality=86&u=rh7mcq',
  warehouse: 'https://mecknc.widen.net/content/pheuhm2x0w/jpeg/farmers-market-seasonal-vegetables.jpeg?w=720&h=540&crop=yes&position=c&color=ffffffff&quality=84&u=rh7mcq'
}

export const categories = ['全部', '鲜果', '茶叶', '坚果', '粮油', '蔬菜']

export const products = [
  {
    id: 1,
    productName: '仙居杨梅精品礼盒',
    shortName: '仙居杨梅',
    origin: '台州仙居',
    sellerName: '仙梅合作社',
    category: '鲜果',
    price: 128,
    marketPrice: 158,
    stock: 860,
    status: '上架',
    unit: '3kg/盒',
    image: imageAssets.bayberry,
    tags: ['当季鲜采', '冷链配送', '产地直发'],
    rating: 4.9,
    sold: 3260,
    traceCode: 'TR-ZJ-20260706-001',
    description: '选用仙居核心产区成熟杨梅，果粒饱满，酸甜平衡，适合家庭鲜食与节庆礼盒。',
    specs: ['单果约18-25g', '泡沫保温箱', '48小时达江浙沪']
  },
  {
    id: 2,
    productName: '安吉白茶明前茶',
    shortName: '安吉白茶',
    origin: '湖州安吉',
    sellerName: '溪龙茶场',
    category: '茶叶',
    price: 268,
    marketPrice: 328,
    stock: 320,
    status: '上架',
    unit: '250g/罐',
    image: imageAssets.teaField,
    tags: ['明前采摘', '清香鲜爽', '礼盒装'],
    rating: 4.8,
    sold: 1890,
    traceCode: 'TR-ZJ-20260706-002',
    description: '来自安吉高山茶园，芽叶匀整，汤色清亮，适合办公室冲泡和伴手礼采购。',
    specs: ['一级原叶', '充氮保鲜', '独立密封罐']
  },
  {
    id: 3,
    productName: '临安山核桃仁',
    shortName: '山核桃仁',
    origin: '杭州临安',
    sellerName: '天目山农品',
    category: '坚果',
    price: 98,
    marketPrice: 119,
    stock: 146,
    status: '上架',
    unit: '500g/袋',
    image: imageAssets.hickory,
    tags: ['轻烘焙', '去壳即食', '低温锁鲜'],
    rating: 4.7,
    sold: 2410,
    traceCode: 'TR-ZJ-20260706-003',
    description: '临安山地小籽山核桃仁，香气浓郁，口感酥脆，适合零食、烘焙和企业团购。',
    specs: ['小籽精选', '每日低温分装', '避光密封袋']
  },
  {
    id: 4,
    productName: '衢州常山胡柚',
    shortName: '常山胡柚',
    origin: '衢州常山',
    sellerName: '胡柚公社',
    category: '鲜果',
    price: 39,
    marketPrice: 49,
    stock: 1200,
    status: '上架',
    unit: '5kg/箱',
    image: imageAssets.huyou,
    tags: ['清甜微苦', '家庭装', '耐储存'],
    rating: 4.6,
    sold: 4120,
    traceCode: 'TR-ZJ-20260706-004',
    description: '常山胡柚果香清新，汁水充足，适合鲜食、泡茶和加工饮品。',
    specs: ['单果约250-350g', '透气纸箱', '产地分级']
  },
  {
    id: 5,
    productName: '嘉兴有机时蔬组合',
    shortName: '有机时蔬',
    origin: '嘉兴平湖',
    sellerName: '禾田农场',
    category: '蔬菜',
    price: 59,
    marketPrice: 72,
    stock: 520,
    status: '上架',
    unit: '5斤/份',
    image: imageAssets.market,
    tags: ['当天采收', '净菜搭配', '社区团购'],
    rating: 4.8,
    sold: 1530,
    traceCode: 'TR-ZJ-20260706-005',
    description: '按季节搭配叶菜、瓜果、根茎类蔬菜，适合家庭一周轻食采购。',
    specs: ['不少于5个品类', '可冷藏3-5天', '净重约2.5kg']
  },
  {
    id: 6,
    productName: '湖州生态香米',
    shortName: '湖州香米',
    origin: '湖州南浔',
    sellerName: '浔稻农业',
    category: '粮油',
    price: 86,
    marketPrice: 99,
    stock: 740,
    status: '上架',
    unit: '10kg/袋',
    image: imageAssets.warehouse,
    tags: ['生态稻田', '新米现磨', '家庭刚需'],
    rating: 4.7,
    sold: 2760,
    traceCode: 'TR-ZJ-20260706-006',
    description: '湖州水网稻田生态种植，米粒晶莹，煮饭香气自然，适合家庭长期采购。',
    specs: ['当季新米', '真空包装', '10kg家庭装']
  }
]

const fallbackByName = new Map(products.map((item) => [item.productName, item]))

export function enrichProduct(record) {
  const fallback = fallbackByName.get(record.productName) || products.find((item) => String(item.id) === String(record.id)) || products[0]
  return {
    ...fallback,
    ...record,
    id: record.id ?? fallback.id,
    productName: record.productName || fallback.productName,
    shortName: record.shortName || fallback.shortName,
    image: record.image || fallback.image,
    price: Number(record.price ?? fallback.price),
    stock: Number(record.stock ?? fallback.stock),
    marketPrice: Number(record.marketPrice ?? fallback.marketPrice),
    rating: Number(record.rating ?? fallback.rating),
    tags: record.tags || fallback.tags,
    specs: record.specs || fallback.specs
  }
}

export const traceRecords = products.map((item, index) => ({
  id: item.id,
  traceCode: item.traceCode,
  productName: item.productName,
  origin: item.origin,
  sellerName: item.sellerName,
  image: item.image,
  batchNo: ['YM202607A', 'BC202604M', 'HT202606B', 'HY202611C', 'SC202607D', 'XM202610A'][index],
  checkStatus: index === 2 ? '待复核' : '已检测',
  coldChain: index === 0 || index === 4 ? '全程冷链' : '常温仓配',
  nodes: [
    { title: '产地采收', desc: item.origin + '完成分级采收' },
    { title: '质量检测', desc: index === 2 ? '平台质检员复核中' : '农残与外观检测合格' },
    { title: '入仓发运', desc: item.sellerName + '完成打包发运' }
  ]
}))

export const productCertifications = {
  1: [
    { certId: 'PC-001-1', productId: 1, certName: '绿色食品认证', certNo: 'GF-ZJ-XJYM-2026', issueOrg: '浙江省农产品质量安全中心', issueDate: '2026-04-18', expireDate: '2027-04-17' },
    { certId: 'PC-001-2', productId: 1, certName: '产地检测报告', certNo: 'JC-XJ-202607-001', issueOrg: '台州仙居农检站', issueDate: '2026-07-06', expireDate: '2026-07-16' }
  ],
  2: [
    { certId: 'PC-002-1', productId: 2, certName: '地理标志产品', certNo: 'GI-AJBC-2026', issueOrg: '安吉白茶行业协会', issueDate: '2026-03-12', expireDate: '2027-03-11' },
    { certId: 'PC-002-2', productId: 2, certName: '茶叶农残检测', certNo: 'JC-AJ-202604-018', issueOrg: '湖州市农产品检测中心', issueDate: '2026-04-03', expireDate: '2026-10-02' }
  ],
  3: [
    { certId: 'PC-003-1', productId: 3, certName: '山核桃分级检测', certNo: 'JC-LAHT-202606-009', issueOrg: '临安农品质检中心', issueDate: '2026-06-18', expireDate: '2026-12-17' }
  ],
  4: [
    { certId: 'PC-004-1', productId: 4, certName: '常山胡柚产地证明', certNo: 'OR-CSHY-2026', issueOrg: '常山县农业农村局', issueDate: '2026-06-20', expireDate: '2027-06-19' }
  ],
  5: [
    { certId: 'PC-005-1', productId: 5, certName: '有机转换认证', certNo: 'OC-JXSC-2026', issueOrg: '嘉兴有机农业服务中心', issueDate: '2026-05-01', expireDate: '2027-04-30' },
    { certId: 'PC-005-2', productId: 5, certName: '当日采收检测', certNo: 'JC-PH-202607-021', issueOrg: '平湖农检站', issueDate: '2026-07-06', expireDate: '2026-07-13' }
  ],
  6: [
    { certId: 'PC-006-1', productId: 6, certName: '生态种植备案', certNo: 'ECO-NX-2026', issueOrg: '南浔区农业农村局', issueDate: '2026-04-28', expireDate: '2027-04-27' }
  ]
}

export const productReviews = {
  1: [
    { reviewId: 'RV-001-1', productId: 1, reviewerName: '杭州买家', score: 5, content: '杨梅颗粒完整，冷链到家还是新鲜的，礼盒包装也很稳。', createTime: '2026-07-07 14:20:00' },
    { reviewId: 'RV-001-2', productId: 1, reviewerName: '宁波买家', score: 5, content: '酸甜度刚好，溯源信息能看到产地和检测节点。', createTime: '2026-07-06 19:36:00' }
  ],
  2: [
    { reviewId: 'RV-002-1', productId: 2, reviewerName: '湖州茶友', score: 5, content: '干茶香气清爽，罐装密封不错，送礼也体面。', createTime: '2026-06-29 10:12:00' }
  ],
  3: [
    { reviewId: 'RV-003-1', productId: 3, reviewerName: '企业采购', score: 4, content: '核桃仁香，分装方便，后续希望增加大包装规格。', createTime: '2026-06-25 16:45:00' }
  ],
  4: [
    { reviewId: 'RV-004-1', productId: 4, reviewerName: '绍兴买家', score: 5, content: '胡柚清甜微苦，耐放，家庭装性价比高。', createTime: '2026-06-30 11:08:00' }
  ],
  5: [
    { reviewId: 'RV-005-1', productId: 5, reviewerName: '社区团长', score: 5, content: '菜品搭配合理，叶菜和瓜果都比较新鲜。', createTime: '2026-07-05 09:50:00' },
    { reviewId: 'RV-005-2', productId: 5, reviewerName: '嘉兴买家', score: 4, content: '净菜处理省心，配送时效稳定。', createTime: '2026-07-04 18:22:00' }
  ],
  6: [
    { reviewId: 'RV-006-1', productId: 6, reviewerName: '家庭用户', score: 5, content: '米香自然，真空包装完整，日常囤货合适。', createTime: '2026-06-27 12:31:00' }
  ]
}

export const sellers = [
  {
    id: 1,
    supplierName: '仙梅合作社',
    city: '台州仙居',
    level: '核心卖家',
    score: 98,
    productCount: 18,
    contact: '陈经理',
    phone: '13800000001',
    image: imageAssets.bayberry,
    highlights: ['杨梅标准化种植', '产地冷链仓', '礼盒定制']
  },
  {
    id: 2,
    supplierName: '溪龙茶场',
    city: '湖州安吉',
    level: '核心卖家',
    score: 96,
    productCount: 12,
    contact: '张经理',
    phone: '13800000002',
    image: imageAssets.teaField,
    highlights: ['高山茶园', '明前茶直供', '企业采购']
  },
  {
    id: 3,
    supplierName: '禾田农场',
    city: '嘉兴平湖',
    level: '优选卖家',
    score: 94,
    productCount: 26,
    contact: '周经理',
    phone: '13800000005',
    image: imageAssets.market,
    highlights: ['有机时蔬', '社区团购', '每日采收']
  }
]
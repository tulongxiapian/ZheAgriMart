# ZheAgriMart 娴欐睙鐗硅壊鍐滀骇鍝侀攢鍞钩鍙?
ZheAgriMart 闈㈠悜娴欐睙鐗硅壊鍐滀骇鍝侀攢鍞€佸啘鎴峰叆椹汇€佸晢鍝佸彂甯冦€佽鍗曞饱绾︺€佸簱瀛樼鐞嗐€佺墿娴佽窡韪€佷骇鍦版函婧愬拰缁忚惀缁熻銆傞」鐩繚鐣?RuoYi-Cloud 鐨勭綉鍏炽€佽璇併€佺郴缁熸潈闄愬拰蹇呰鍏叡缁勪欢锛屼笟鍔¤兘鍔涘叏閮ㄦ斁鍦ㄧ嫭绔?Spring Boot 寰湇鍔′腑銆?
## 褰撳墠淇濈暀妯″潡

| 鐩綍 | 浣滅敤 |
| --- | --- |
| ruoyi-gateway | 缁熶竴缃戝叧鍏ュ彛锛岃礋璐ｈ矾鐢便€侀壌鏉冦€佽法鍩熴€侀檺娴佸拰 Knife4j 鑱氬悎鍏ュ彛 |
| ruoyi-auth | 璁よ瘉涓績锛岃礋璐ｇ櫥褰曘€侀€€鍑恒€侀獙璇佺爜鍜?Token 鍙戞斁 |
| ruoyi-modules/ruoyi-system | 绯荤粺鏉冮檺鏈嶅姟锛岃礋璐ｇ敤鎴枫€佽鑹层€佽彍鍗曘€侀儴闂ㄣ€佸矖浣嶃€佹棩蹇楃瓑鍩虹鍚庡彴鑳藉姏 |
| ruoyi-common | 鍏叡鑳藉姏锛屼繚鐣?core銆乻ecurity銆乺edis銆乴og銆乻wagger銆乨atasource銆乨atascope |
| ruoyi-api | 鏈嶅姟闂磋皟鐢ㄦ帴鍙ｏ紝淇濈暀绯荤粺鐢ㄦ埛鍜屾棩蹇楃浉鍏虫帴鍙?|
| zheagri-business | 娴欐睙鍐滀骇鍝佷笟鍔″井鏈嶅姟锛岀埗妯″潡鍙仛鑱氬悎锛屽瓙鏈嶅姟鍧囧彲鐙珛鍚姩 |
| zheagri-front | 鍚庡彴绠＄悊绔€佺Щ鍔ㄧ鐞嗙銆佺綉椤甸攢鍞涓夊 Vite 鍓嶇 |
| nacos-config | Nacos 閰嶇疆鏂囦欢 |
| sql | 鑻ヤ緷瀹氬埗 SQL 涓庡悇涓氬姟搴?SQL |

## 宸插垹闄ょ殑鑻ヤ緷鍛ㄨ竟鑳藉姏

宸茬Щ闄?monitor銆乬en銆乯ob銆乫ile銆乻eata銆乻ensitive銆佹棫 ruoyi-ui 鍓嶇浠ュ強瀵瑰簲鍚姩鑴氭湰銆丏ocker 寮曠敤鍜屾湰鍦?Nacos 閰嶇疆銆傚啘浜у搧鍥剧墖涓婁紶鐢变笟鍔℃湇鍔″鎺?MinIO锛屼笉鍐嶄緷璧栬嫢渚?file 鏈嶅姟銆?
## 鎺ㄨ崘鍚姩椤哄簭

1. 鍚姩 MySQL銆丷edis銆丯acos銆丷abbitMQ銆丼entinel銆丮inIO銆?2. 鍚姩 ruoyi-gateway銆乺uoyi-auth銆乺uoyi-system銆?3. 鎸夐渶鍚姩 zheagri-business 涓嬬殑涓氬姟鏈嶅姟銆?4. 鍚姩 zheagri-front 涓嬬殑鍓嶇搴旂敤銆?
## 涓氬姟寰湇鍔?
| 鏈嶅姟 | 绔彛 | 鑱岃矗 |
| --- | ---: | --- |
| zheagri-product-service | 9301 | 鍟嗗搧銆佸垎绫汇€佸啘鎴峰彂甯冦€佸浘鐗囧湴鍧€銆佷笂涓嬫灦 |
| zheagri-order-service | 9302 | 璁㈠崟銆佽鍗曟槑缁嗐€佺姸鎬佹祦杞€佽鍗曟秷鎭?|
| zheagri-stock-service | 9303 | 搴撳瓨銆佹壒娆°€佸簱瀛橀璀︺€佸簱瀛樿皟鏁?|
| zheagri-trace-service | 9304 | 婧簮鎵规銆佹函婧愯妭鐐广€佷竴鐗╀竴鐮佹煡璇?|
| zheagri-supplier-service | 9305 | 鍐滄埛銆佸崠瀹躲€佷緵搴斿晢銆佸熀鍦板拰璧勮川瀹℃牳 |
| zheagri-marketing-service | 9306 | 浼樻儬鍒搞€佹椿鍔ㄣ€佹弧鍑忋€侀鍞瓑钀ラ攢鍐呭 |
| zheagri-logistics-service | 9307 | 鍙戣揣銆佺墿娴佽建杩广€佸喎閾捐褰曞拰寮傚父澶勭悊 |
| zheagri-settlement-service | 9308 | 璐﹀崟銆佺粨绠椼€佹彁鐜板拰璐㈠姟瀹℃牳 |
| zheagri-statistics-service | 9309 | 閿€鍞€佽鍗曘€佸簱瀛樸€佺粡钀ョ湅鏉跨粺璁?|
| zheagri-admin-bff | 9310 | 鍚庡彴绠＄悊鑱氬悎鎺ュ彛銆佹帶鍒跺彴鍏ュ彛銆佷娇鐢ㄨ褰?|
| zheagri-mobile-admin-bff | 9311 | 绉诲姩绠＄悊绔仛鍚堟帴鍙ｅ拰寰呭姙浠诲姟 |
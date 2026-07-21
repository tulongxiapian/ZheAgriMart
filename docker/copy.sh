#!/bin/sh

usage() {
	echo "Usage: sh copy.sh"
	exit 1
}

echo "begin copy sql "
mkdir -p ./mysql/db/zheagri-modules
cp ../sql/ry_zheagri_20260706.sql ./mysql/db
cp ../sql/zheagri-modules/*.sql ./mysql/db/zheagri-modules

echo "begin copy ruoyi-gateway "
cp ../ruoyi-gateway/target/ruoyi-gateway.jar ./ruoyi/gateway/jar

echo "begin copy ruoyi-auth "
cp ../ruoyi-auth/target/ruoyi-auth.jar ./ruoyi/auth/jar

echo "begin copy ruoyi-modules-system "
cp ../ruoyi-modules/ruoyi-system/target/ruoyi-modules-system.jar ./ruoyi/modules/system/jar
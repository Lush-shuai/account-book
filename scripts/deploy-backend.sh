#!/bin/bash

# 后端部署脚本

cd backend

echo "清理旧构建..."
mvn clean

echo "打包项目..."
mvn package -DskipTests

echo "构建完成！输出目录：target/"

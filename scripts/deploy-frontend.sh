#!/bin/bash

# 前端部署脚本

cd frontend

echo "安装依赖..."
npm install

echo "构建项目..."
npm run build

echo "构建完成！输出目录：dist/"

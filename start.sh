#!/bin/bash
# 后端启动命令
cd /Users/yangkang/project/xh/backend
export JAVA_HOME=/Users/yangkang/Library/Java/JavaVirtualMachines/azul-11.0.22/Contents/Home
cd /Users/yangkang/project/xh/backend
mvn spring-boot:run

# 埥看后端日志确认运行状态
curl http://localhost:8080/api/courses

# 查看前端运行状态
curl http://localhost:5175

#!/bin/bash

# 服务监控和自动重启脚本

APP_NAME="hd-ai-test-api"
APP_DIR="/home/admin/.openclaw/workspace/hd-ai-test-api"
LOG_FILE="/tmp/hd-ai-api.log"
JAVA_HOME="/usr/lib/jvm/java-17-openjdk"
PORT=8081

echo "[$(date '+%Y-%m-%d %H:%M:%S')] 服务监控脚本启动"

while true; do
    # 检查进程是否运行
    if ! pgrep -f "spring-boot:run" > /dev/null; then
        echo "[$(date '+%Y-%m-%d %H:%M:%S')] 服务未运行，尝试启动..."
        
        cd "$APP_DIR"
        export JAVA_HOME="$JAVA_HOME"
        export PATH="$JAVA_HOME/bin:$PATH"
        
        nohup mvn spring-boot:run > "$LOG_FILE" 2>&1 &
        
        echo "[$(date '+%Y-%m-%d %H:%M:%S')] 服务启动中..."
        sleep 30
        
        # 检查是否成功启动
        if pgrep -f "spring-boot:run" > /dev/null && curl -s "http://localhost:$PORT/api/health" > /dev/null; then
            echo "[$(date '+%Y-%m-%d %H:%M:%S')] 服务启动成功"
        else
            echo "[$(date '+%Y-%m-%d %H:%M:%S')] 服务启动失败，查看日志"
            tail -n 50 "$LOG_FILE"
        fi
    fi
    
    # 检查服务健康状态
    if pgrep -f "spring-boot:run" > /dev/null; then
        if ! curl -s --connect-timeout 5 "http://localhost:$PORT/api/health" > /dev/null; then
            echo "[$(date '+%Y-%m-%d %H:%M:%S')] 服务无响应，重启..."
            pkill -f "spring-boot:run"
            sleep 5
        fi
    fi
    
    sleep 60
done
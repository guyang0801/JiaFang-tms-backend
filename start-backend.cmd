@echo off
rem TMS 后端启动包装（计划任务 TMSBackend 调用；日志重定向到 target\backend-start.log）
cd /d C:\工作文件\15-天枢甲方TMS2026\tms-backend
"C:\Program Files\Eclipse Adoptium\jdk-17.0.21.9-hotspot\bin\java.exe" -jar yudao-server\target\yudao-server.jar >> yudao-server\target\backend-start.log 2>&1

# Neo-VHR 部署指南

本项目采用前后端分离架构，前端为 Vue 3 (Vite)，后端为 Spring Boot 3 + H2 内存数据库（含 Flowable）。
为了满足不同场景的需求，本指南提供了 **本地物理机直接部署** 和 **Docker 一键容器化部署** 两种方案，您可以任选其一。

---

## 方案一：本地物理机直接部署 (传统方式)

如果您不想使用 Docker，可以直接在您的服务器/电脑上配置 Nginx 与 Java 环境来运行。

### 1. 前置环境要求
- **JDK 17** 及以上版本
- **Maven** (用于后端打包)
- **Node.js** (用于前端打包)
- **Nginx** (用于前端静态资源托管与请求代理)

### 2. 后端打包与运行
打开终端，进入项目根目录：
```bash
cd backend
# 编译打包 (跳过测试)
mvn clean package -DskipTests

# 启动后端服务 (默认运行在 8088 端口)
java -jar target/neo-vhr-backend-0.1.0.jar
```
*(提示：在生产服务器上，您可以使用 `nohup java -jar target/neo-vhr-backend-0.1.0.jar > output.log 2>&1 &` 将其挂载至后台运行)*

### 3. 前端打包与 Nginx 部署
打开另一个终端，进入项目根目录：
```bash
cd frontend
# 安装依赖并打包
npm install
npm run build
```
执行完毕后，`frontend/dist` 目录下会生成所有的静态资源文件。

接下来配置 Nginx。打开您的 Nginx 配置文件（如 `/etc/nginx/nginx.conf` 或 `vhost` 下的新文件），添加以下配置：

```nginx
server {
    listen       80;
    server_name  localhost; # 替换为您实际的域名或服务器IP

    # 1. 前端静态资源
    location / {
        # 将这里的路径替换为您刚刚打包出的 frontend/dist 的绝对路径
        root   /path/to/your/project/frontend/dist;
        index  index.html index.htm;
        # 支持 Vue Router 的 History 模式
        try_files $uri $uri/ /index.html;
    }

    # 2. 后端 API 代理转发
    location /api/ {
        # 将请求代理到后端的 8088 端口
        proxy_pass http://127.0.0.1:8088/api/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }
}
```
保存配置后，重启 Nginx (`nginx -s reload`)。此时，访问 `http://localhost` 即可进入系统。

---

## 方案二：Docker 一键容器化部署 (推荐)

如果您希望环境彻底隔离且“一键式”拉起，可以直接使用项目中附带的 Docker 配置。
**环境要求**：已安装 Docker (20.10+) 和 Docker Compose。

### 1. 编译代码 (本地执行)
在根目录下分别编译前端和后端文件：
```bash
# 编译前端
cd frontend && npm install && npm run build
# 编译后端
cd ../backend && mvn clean package -DskipTests
```

### 2. 一键启动
回到项目根目录（包含 `docker-compose.yml` 的位置），执行：
```bash
docker-compose up -d --build
```
系统将自动执行以下操作：
1. 构建后端镜像 (Java 17)，并在内部暴露 `8088` 端口。
2. 构建前端镜像 (基于 Nginx)，将其挂载并暴露至外部宿主机的 `80` 端口。
3. 自动完成前后端网络的联通与反向代理。

### 3. 运维相关命令
```bash
# 查看后端日志
docker logs -f neo-vhr-backend

# 停止并移除容器
docker-compose down
```

---

## 💡 登录说明
无论您使用上述哪种方案部署成功，在浏览器中打开网址后，都可以使用以下内置测试账号登录系统：
- **系统管理员账号**：`admin` / 密码：`123456`
- **普通人事账号**：`hr` / 密码：`123456`

*(注：当前后端使用的是轻量级 H2 内存数据库，每次服务重启数据都会重置回初始设定。如需持久化或接入生产环境 MySQL，请修改 `backend/src/main/resources/application.yml` 的 datasource 设定。)*

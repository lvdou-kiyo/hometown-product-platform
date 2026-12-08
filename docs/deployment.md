# 生产部署说明

## 目标结构

```text
浏览器 :80
   ↓
Nginx（Vue 静态页面）
   ├─ /api/** → Spring Boot :8080
   └─ /swagger-ui/** → Spring Boot :8080

Spring Boot
   ├─ MySQL :3306（Docker 内部）
   └─ Redis :6379（Docker 内部）
```

MySQL 和 Redis 只绑定服务器 `127.0.0.1`，不直接暴露给公网。Nginx 的 `80` 端口是网站唯一必需入口。

## 云服务器准备

建议使用 Ubuntu 22.04、1 核 2 GB 以上的云服务器。安装 Docker 与 Docker Compose，然后在云安全组中开放：

```text
80/tcp   网站 HTTP
443/tcp  网站 HTTPS（配置证书后）
22/tcp   SSH 运维
```

不要向公网开放 MySQL 3306 和 Redis 6379。

## 上传与配置

将整个项目上传到服务器，在根目录创建 `.env`：

```bash
cp .env.example .env
nano .env
```

至少修改：

```text
MYSQL_ROOT_PASSWORD=数据库强密码
JWT_SECRET=至少32位随机字符串
```

## 启动

```bash
docker compose up -d --build
docker compose ps
```

访问：

```text
http://服务器公网IP
```

Swagger：

```text
http://服务器公网IP/swagger-ui/index.html
```

## 查看日志

```bash
docker compose logs -f app
docker compose logs -f web
docker compose logs -f mysql
```

## 更新代码

```bash
docker compose up -d --build
```

数据库数据保存在 Docker volume `hometown_market_mysql_data`，重新构建应用容器不会删除数据库。

## 配置域名和 HTTPS

1. 将域名 A 记录解析到服务器公网 IP。
2. 在云服务器安装 Nginx 或 Caddy。
3. 为站点申请免费 TLS 证书。
4. 将 HTTP 自动跳转到 HTTPS。

最简单的 HTTPS 方案是让宿主机 Caddy 反向代理到 `127.0.0.1:80`，或修改 Compose 将网站映射到 `127.0.0.1:8088`，再由 Caddy 对外提供 443。

## 本地验证生产方式

如果本机安装了 Docker：

```bash
docker compose up --build
```

打开：

```text
http://localhost
```

这与云服务器使用相同的 Nginx 和前端生产文件。

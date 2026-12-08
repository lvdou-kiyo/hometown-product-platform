# 家乡特色产品交易平台

本项目是《JAVA+WEB应用开发》课程设计，采用 Spring Boot + Vue 3 + MySQL 构建。平台连接家乡产地商家与买家，覆盖商品浏览、购物车、下单、模拟支付、商家发货、确认收货、商品评价、商家与平台管理。

## 角色

| 角色 | 主要功能 |
|---|---|
| 买家 | 浏览商品、购物车、收货地址、下单、模拟付款、确认收货、评价 |
| 商家 | 查看店铺数据、发布和维护商品、处理订单并发货 |
| 管理员 | 平台数据概览、全部订单、商家审核、分类、用户管理 |

## 工程结构

```text
hometown-product-platform
├─ common               统一返回体、JWT、业务异常、用户上下文
├─ domain               实体、DTO、VO、业务枚举
├─ service              Mapper、认证、商品、购物车、订单和统计服务
├─ web                  REST Controller、权限拦截、统一异常、审计 AOP
├─ hometown-market-ui   Vue3 + Vite + Element Plus 商城前端
└─ docs                 数据库脚本、OpenAPI 和课程设计文档
```

## 本地启动

1. 启动 MySQL80 服务。
2. 在 MySQL 中执行 `docs/database/schema.sql` 和 `docs/database/data.sql`。
3. 使用 IDEA 打开根目录 `pom.xml`，Project SDK 选择 JDK 8。
4. 在运行配置中设置 `DB_PASSWORD` 为你的 MySQL root 密码。
5. 运行 `com.xinxiang.market.HometownMarketApplication`。
6. 后端地址为 `http://localhost:8080`，Swagger 为 `http://localhost:8080/swagger-ui/index.html`。
7. 进入 `hometown-market-ui`，执行 `npm install` 和 `npm run dev`，访问 `http://localhost:5173`。

演示账号统一密码为 `123456`：

| 角色 | 用户名 |
|---|---|
| 买家 | `customer01` |
| 商家 | `sexinyang` |
| 管理员 | `admin01` |

## 核心交易流程

```text
买家加入购物车
→ 选择同一店铺商品结算
→ 创建待付款订单并扣减库存
→ 模拟付款
→ 商家发货并填写物流单号
→ 买家确认收货
→ 买家评价商品
```

订单状态使用条件更新控制，库存扣减要求 `stock >= quantity`，避免超卖。下单、库存扣减、订单明细和购物车删除处于同一数据库事务。

## Docker

```bash
docker compose up --build
```

Compose 启动 MySQL、Redis 和后端。Redis 用于存储登录验证码；本地非 Docker 模式默认使用内存验证码。

## 验证

```bash
mvn clean test
cd hometown-market-ui
npm run lint
npm run build
```

接口清单见 `docs/api/openapi.yaml`，系统设计见 `docs/design/系统设计说明.md`。

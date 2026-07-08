# Butterfly

家庭信息管理系统 + Claude 聊天机器人。Spring Boot 3 + Java 21。

## 功能

### 家庭信息管理(主要)
- **登录**:固定账号 `admin` / `admin*1`
- **家庭成员管理**:新增/编辑/删除成员,保存基本信息、联系方式
- **亲属关系**:父子、母子、配偶关系关联
- **护照**:每个成员可存多本护照信息
- **账户信息**:银行卡/会员/订阅等账户
- **密码保管箱**:AES-GCM 加密存储密码,界面解密显示
- **提醒功能**:带重复(每日/每周/每年)的提醒事项
- **备注**:自由文本备注

### Claude 聊天(附加)
- 多轮对话、流式输出(SSE)
- 需配置 `CLAUDE_API_KEY`

## 数据存储
- H2 内嵌数据库,文件持久化到 `./data/familydb`
- 重启不丢数据

## 本地启动

```bash
# 设置环境变量(密码保管加密密钥,可自定义)
export APP_SECRET_KEY=your-secret-key-at-least-32-chars-long

# (可选)配置 Claude API
export CLAUDE_API_KEY=sk-ant-...

# 启动
./mvnw spring-boot:run
# 或用 jar 包
java -jar target/butterfly-0.0.1-SNAPSHOT.jar
```

访问 `http://localhost:8080/login`,用 `admin` / `admin*1` 登录。

## 部署到腾讯云(或任意 Linux 服务器)

见 [DEPLOY.md](DEPLOY.md)。

## 部署到公网(ngrok 隧道,最快)

```bash
# 1. 注册 ngrok 账号拿 authtoken: https://dashboard.ngrok.com/get-started/your-authtoken
# 2. 配置
ngrok config add-authtoken <你的token>

# 3. 启动应用(本机)
./mvnw spring-boot:run

# 4. 开隧道
ngrok http 8080
```

ngrok 会输出一个公网 https 链接,用该链接访问登录页。

## 安全说明

- `admin/admin*1` 写在源码中,仅限本地/个人使用,生产请改用数据库用户
- 密码保管用 AES-GCM 加密,密钥走环境变量 `APP_SECRET_KEY`
- CSRF 当前已关闭(Thymeleaf 表单简化处理)
- H2 console 在 `/h2-console`,生产建议关闭

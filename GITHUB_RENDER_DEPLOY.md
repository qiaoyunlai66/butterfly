# 部署到 GitHub + Render(免费方案)

代码托管在 GitHub,部署在 Render。完全免费。

## 架构

```
GitHub 仓库 (代码)  ──push──►  Render (自动拉取并部署)
  butterfly.git                    butterfly.onrender.com
```

- **代码**:GitHub 私有库(免费)
- **部署**:Render 免费层 Web Service(免费)
- **数据**:Render Disk 1GB(免费,持久化 H2 数据库)
- **注意**:Render 免费层 15 分钟无访问会休眠,下次访问冷启动约 30-60 秒

---

## 第 1 步:推代码到 GitHub

### 方式 A:用 GitHub Personal Access Token(推荐,无需装 gh CLI)

1. 打开 https://github.com/new 创建新仓库
   - Repository name: `butterfly`
   - 选择 **Private**(私有)
   - **不要**勾选 "Add a README"、".gitignore"、"license"(我们已经有了)
   - 点 Create repository

2. 创建 Personal Access Token:
   - 打开 https://github.com/settings/tokens/new
   - Note: `butterfly-deploy`
   - Expiration: 90 days(或自定义)
   - 勾选 `repo` 权限(完整仓库读写)
   - 点 Generate token,**复制 token**(只显示一次)

3. 推送代码(在项目目录执行):
   ```bash
   cd /Users/joeqiao/Public/project/Butterfly
   # 把 YOUR_USERNAME 和 YOUR_TOKEN 换成你的
   git remote add origin https://YOUR_USERNAME:YOUR_TOKEN@github.com/YOUR_USERNAME/butterfly.git
   git push -u origin main
   ```

### 方式 B:装 gh CLI(如果你经常用 GitHub)

```bash
brew install gh
gh auth login          # 按提示用浏览器登录
gh repo create butterfly --private --source=. --push
```

---

## 第 2 步:在 Render 部署

1. 打开 https://render.com 注册(可用 GitHub 账号登录)

2. 创建 Web Service:
   - 点 **New +** → **Blueprint**
   - 连接你的 GitHub 账号,授权访问 `butterfly` 仓库
   - Render 会自动识别 `render.yaml`,显示要创建的服务 `butterfly`
   - 点 **Apply**

3. 环境变量(在 render.yaml 已配置):
   - `APP_SECRET_KEY`:Render 自动生成随机密钥(密码保管加密用)
   - `CLAUDE_API_KEY`:可选,不填则聊天功能不可用;要填就在 Render 控制台手动加
   - `SPRING_PROFILES_ACTIVE`:已设为 `render`

4. 等待部署(首次约 5-10 分钟,会构建 Docker 镜像)

5. 部署成功后,Render 给你一个链接:
   ```
   https://butterfly-xxxx.onrender.com
   ```

6. 打开该链接 + `/login`,用 `admin` / `admin*1` 登录:
   ```
   https://butterfly-xxxx.onrender.com/login
   ```

---

## 第 3 步:验证

- 登录:`admin` / `admin*1`
- 新增家庭成员、添加护照/账户/密码/提醒
- 数据存在 Render Disk,重新部署不丢

## 注意事项

- **休眠**:Render 免费层 15 分钟无访问会休眠,下次访问冷启动 30-60 秒(Spring Boot 启动时间)。首次访问请耐心等待。
- **国内访问**:Render 服务器在美国/欧洲,国内访问较慢(2-5 秒响应),但可用。
- **Disk**:免费 1GB,存 H2 数据库足够。若超出需付费。
- **密钥**:`APP_SECRET_KEY` 由 Render 自动生成,换密钥后已存密码无法解密。
- **安全**:admin/admin*1 写在源码,私有库别人看不到,但生产建议改成环境变量配置用户(后续可加)。

## 重新部署

代码 push 到 GitHub main 分支后,Render 自动重新部署。无需手动操作。

## 查看日志

Render 控制台 → 你的服务 → Logs 标签,可实时看应用日志。

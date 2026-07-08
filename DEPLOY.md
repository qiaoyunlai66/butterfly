# 部署到腾讯云(或任意 Linux 服务器)

## 前置条件

1. 一台腾讯云 CVM 或轻量应用服务器(已装 Java 21)
2. 服务器有公网 IP
3. 安全组放行 8080 端口(或你想用的端口)

## 步骤

### 1. 本地构建 jar

```bash
cd /Users/joeqiao/Public/project/ai-project
./mvnw clean package -DskipTests
# 产物:target/butterfly-0.0.1-SNAPSHOT.jar (约 75MB)
```

### 2. 上传到服务器

```bash
# 替换为你的服务器公网 IP 和用户名
scp target/butterfly-0.0.1-SNAPSHOT.jar user@<SERVER_IP>:/opt/butterfly/

# 同时上传 application.yml(或直接用环境变量)
ssh user@<SERVER_IP> "mkdir -p /opt/butterfly/data"
```

### 3. 在服务器上启动

```bash
ssh user@<SERVER_IP>
cd /opt/butterfly

# 设置环境变量
export APP_SECRET_KEY=改成你自己的至少32字符的密钥
# 可选:Claude API
# export CLAUDE_API_KEY=sk-ant-...

# 后台启动
nohup java -jar butterfly-0.0.1-SNAPSHOT.jar \
  --server.port=8080 \
  > app.log 2>&1 &

# 查看日志
tail -f app.log
```

### 4. 开放安全组端口

腾讯云控制台 → 云服务器 → 安全组 → 添加规则:
- 入站规则:TCP 8080,来源 0.0.0.0/0(或限制你的 IP)

### 5. 访问

浏览器打开 `http://<SERVER_IP>:8080/login`,用 `admin` / `admin*1` 登录。

## 用 systemd 做开机自启(推荐)

```bash
sudo tee /etc/systemd/system/butterfly.service > /dev/null <<'EOF'
[Unit]
Description=Butterfly Family Hub
After=network.target

[Service]
Type=simple
User=root
WorkingDirectory=/opt/butterfly
Environment=APP_SECRET_KEY=改成你自己的至少32字符的密钥
ExecStart=/usr/bin/java -jar /opt/butterfly/butterfly-0.0.1-SNAPSHOT.jar --server.port=8080
Restart=on-failure

[Install]
WantedBy=multi-user.target
EOF

sudo systemctl daemon-reload
sudo systemctl enable --now butterfly
sudo systemctl status butterfly
```

## 用 Nginx 反向代理 + HTTPS(可选,生产推荐)

```nginx
server {
    listen 80;
    server_name your.domain.com;
    location / {
        proxy_pass http://127.0.0.1:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }
}
```

再用 certbot 申请 Let's Encrypt 证书即可 https 访问。

## 注意事项

- **数据目录**:`/opt/butterfly/data/` 存 H2 数据库,注意备份
- **密钥**:`APP_SECRET_KEY` 用于密码保管加密,务必设成强密钥并保密;换密钥后已存密码无法解密
- **默认账号**:admin/admin*1 写在源码,生产建议改用数据库用户或环境变量配置
- **端口**:8080 可通过 `--server.port=XXXX` 覆盖

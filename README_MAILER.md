# Spring Boot Multi-Domain Mailer

一个功能强大的Spring Boot邮件群发系统，支持多域名发送和反垃圾邮件保护。

## 功能特性

### 🚀 核心功能
- **多域名支持**: 为不同域名配置独立的SMTP服务器
- **批量邮件发送**: 支持大量收件人的批量邮件发送
- **智能域名分组**: 自动按收件人域名分组发送
- **定时发送**: 支持邮件活动定时发送
- **实时统计**: 提供发送状态和统计信息

### 🛡️ 反垃圾邮件保护
- **SPF记录验证**: 支持SPF记录配置和验证
- **DKIM签名**: 支持DKIM数字签名
- **DMARC检查**: 支持DMARC策略配置
- **发送频率控制**: 智能控制发送速度避免被标记为垃圾邮件
- **退订链接**: 自动添加退订头部信息
- **批量大小限制**: 控制单封邮件的最大收件人数量

### 📊 监控和管理
- **发送状态跟踪**: 实时跟踪邮件发送状态
- **失败重试机制**: 自动重试失败的邮件
- **速率限制**: 按域名和时间限制发送频率
- **管理界面**: RESTful API支持完整的CRUD操作

## 技术架构

### 核心技术栈
- **Spring Boot 3.2.0**: 主框架
- **Spring Mail**: 邮件发送核心
- **Spring Data JPA**: 数据持久化
- **H2/MySQL**: 数据库支持
- **Freemarker**: 邮件模板引擎

### 项目结构
```
src/main/java/com/example/mailer/
├── config/          # 配置类
├── controller/      # REST控制器
├── dto/            # 数据传输对象
├── exception/      # 异常处理
├── model/          # 实体模型
├── repository/     # 数据访问层
├── scheduler/      # 定时任务
└── service/        # 业务逻辑层
```

## 快速开始

### 1. 环境要求
- JDK 17+
- Maven 3.6+
- MySQL 8.0+ (生产环境)

### 2. 配置邮件域名

在 `application.properties` 中配置域名：

```properties
# 配置第一个域名
mailer.domains.example1.host=smtp.example1.com
mailer.domains.example1.username=noreply@example1.com
mailer.domains.example1.password=your-password-1
mailer.domains.example1.port=587
mailer.domains.example1.fromName=Example1 Newsletter
mailer.domains.example1.replyTo=unsubscribe@example1.com

# 配置第二个域名
mailer.domains.example2.host=smtp.example2.com
mailer.domains.example2.username=noreply@example2.com
mailer.domains.example2.password=your-password-2
mailer.domains.example2.port=587
mailer.domains.example2.fromName=Example2 Marketing
mailer.domains.example2.replyTo=unsubscribe@example2.com
```

### 3. 反垃圾邮件配置

```properties
# 启用反垃圾邮件保护
mailer.spam-protection.enable-spf-check=true
mailer.spam-protection.enable-dkim-sign=true
mailer.spam-protection.enable-dmarc-check=true

# 发送限制
mailer.spam-protection.max-recipients-per-email=50
mailer.spam-protection.min-delay-between-emails=1000

# 速率限制
mailer.rate-limit.emails-per-minute=60
mailer.rate-limit.emails-per-hour=1000
mailer.rate-limit.emails-per-day=10000
```

### 4. 运行应用

```bash
mvn spring-boot:run
```

## API 使用

### 创建邮件活动

```bash
POST /api/campaigns
Content-Type: application/json

{
  "name": "营销邮件活动",
  "subject": "限时优惠！",
  "textContent": "纯文本内容",
  "htmlContent": "<h1>HTML内容</h1>",
  "fromDomain": "example1",
  "fromEmail": "noreply@example1.com",
  "fromName": "Example1 Newsletter",
  "replyTo": "unsubscribe@example1.com",
  "recipients": [
    {"emailAddress": "user1@example.com", "recipientName": "用户1"},
    {"emailAddress": "user2@example.com", "recipientName": "用户2"}
  ]
}
```

### 发送邮件活动

```bash
POST /api/campaigns/{id}/send
```

### 验证邮件列表

```bash
POST /api/campaigns/validate-emails
Content-Type: application/json

["user1@example.com", "user2@example.com", "invalid-email"]
```

## 反垃圾邮件最佳实践

### 1. SPF 记录配置
在你的DNS中添加SPF记录：
```
v=spf1 include:spf.yourdomain.com ~all
```

### 2. DKIM 设置
- 生成DKIM密钥对
- 将公钥添加到DNS TXT记录
- 在应用中配置私钥

### 3. DMARC 策略
配置DMARC记录：
```
v=DMARC1; p=quarantine; rua=mailto:dmarc@yourdomain.com
```

### 4. 发送建议
- 使用真实的发件人姓名和回复地址
- 提供清晰的退订方式
- 避免使用触发垃圾邮件过滤器的词汇
- 保持合理的发送频率

## 监控和维护

### 健康检查
```bash
GET /api/admin/health
```

### 重置速率限制
```bash
POST /api/admin/rate-limits/reset
```

### 查看H2控制台（开发环境）
```
http://localhost:8080/h2-console
```

## 部署说明

### 开发环境
- 使用H2内存数据库
- 放宽反垃圾邮件检查
- 启用详细日志

### 生产环境
- 使用MySQL数据库
- 启用所有反垃圾邮件保护
- 配置连接池和线程池
- 设置日志轮转

## 注意事项

1. **合规性**: 确保遵守当地邮件发送法规
2. **隐私保护**: 妥善处理用户邮箱地址
3. **性能**: 大量邮件发送时注意系统负载
4. **安全**: 保护SMTP密码和DKIM私钥

## 许可证

MIT License
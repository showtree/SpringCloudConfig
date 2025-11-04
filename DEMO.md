# Spring Boot Multi-Domain Mailer

## 项目概述

这是一个功能完整的Spring Boot邮件群发系统，专门设计用于处理大规模邮件发送，支持多域名配置和全面的反垃圾邮件保护机制。

## 核心特性

### 🎯 多域名支持
- 为不同业务域名配置独立的SMTP服务器
- 智能域名分组，优化发送效率
- 支持每个域名的个性化配置

### 🛡️ 反垃圾邮件保护
- **SPF (Sender Policy Framework)**: 验证发件人IP授权
- **DKIM (DomainKeys Identified Mail)**: 数字签名确保邮件完整性
- **DMARC (Domain-based Message Authentication)**: 统一认证策略
- **智能发送频率控制**: 避免触发垃圾邮件过滤器
- **自动退订机制**: 符合CAN-SPAM法规要求

### 📊 高级功能
- 批量邮件发送与状态跟踪
- 定时发送功能
- 失败重试机制
- 实时发送统计
- RESTful API管理界面

## 技术实现

### 架构设计
- **微服务架构**: 模块化设计，易于扩展
- **异步处理**: 高性能邮件发送
- **数据库持久化**: 完整的发送记录和统计
- **配置驱动**: 灵活的多环境配置

### 技术栈
- Spring Boot 3.2.0
- Spring Mail + JavaMailSender
- Spring Data JPA
- H2/MySQL数据库
- Freemarker模板引擎

## 部署和配置

### 环境要求
- Java 17+
- Maven 3.6+
- MySQL 8.0+ (生产环境)

### 快速启动
1. 配置application.properties中的邮件域名
2. 设置SPF/DKIM/DMARC记录
3. 运行 `mvn spring-boot:run`

### 配置示例
```properties
# 域名配置
mailer.domains.company.host=smtp.company.com
mailer.domains.company.username=noreply@company.com
mailer.domains.company.password=secure-password

# 反垃圾邮件配置
mailer.spam-protection.enable-spf-check=true
mailer.spam-protection.enable-dkim-sign=true
mailer.rate-limit.emails-per-minute=60
```

## API接口

### 邮件活动管理
- `POST /api/campaigns` - 创建邮件活动
- `POST /api/campaigns/{id}/send` - 发送活动
- `GET /api/campaigns/{id}` - 查询活动状态

### 快速发送
- `POST /api/emails/send` - 快速发送邮件

### 管理接口
- `POST /api/admin/rate-limits/reset` - 重置速率限制
- `GET /api/admin/health` - 系统健康检查

## 最佳实践

### 1. DNS记录配置
```
SPF记录: v=spf1 include:spf.yourdomain.com ~all
DKIM记录: default._domainkey.yourdomain.com
DMARC记录: v=DMARC1; p=quarantine; rua=mailto:dmarc@yourdomain.com
```

### 2. 发送策略
- 控制发送频率（建议每分钟不超过60封）
- 使用真实的发件人信息
- 提供清晰的退订方式
- 定期清理无效邮箱地址

### 3. 监控和维护
- 监控发送成功率和失败率
- 定期检查退订请求
- 更新邮件模板和内容
- 优化域名信誉

## 安全考虑

- SMTP密码加密存储
- API访问权限控制
- 邮箱地址隐私保护
- 发送日志审计

## 性能优化

- 异步邮件发送
- 数据库连接池配置
- 智能域名分组
- 批量处理优化

## 合规性

系统设计遵循以下法规和标准：
- CAN-SPAM Act
- GDPR (如适用)
- RFC 5322 (邮件格式标准)
- RFC 7208 (SPF标准)
- RFC 6376 (DKIM标准)

## 支持和扩展

系统支持以下扩展：
- 新增邮件域名配置
- 自定义邮件模板
- 集成第三方邮件服务
- 添加新的反垃圾邮件策略

这个系统为大规模邮件营销提供了企业级的解决方案，确保高送达率的同时维护良好的发送信誉。
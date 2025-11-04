# Spring Boot Mailer Integration Test

This test suite validates the email mass sender functionality with multi-domain support and spam protection.

## Test Scenarios

### 1. Basic Email Sending
- Send single email
- Send batch emails
- Send emails to multiple domains

### 2. Multi-Domain Support
- Configure multiple SMTP domains
- Test domain-specific sending
- Validate domain grouping

### 3. Spam Protection
- SPF record validation
- DKIM signing
- DMARC compliance
- Rate limiting

### 4. Campaign Management
- Create campaign
- Add recipients
- Send campaign
- Track status

### 5. Error Handling
- Invalid email addresses
- SMTP failures
- Rate limit exceeded

## Running Tests

```bash
mvn test
```

## Test Data

Test emails use the following patterns:
- test.user1@example.com
- test.user2@example.org  
- test.user3@example.net

## Configuration

Tests use embedded H2 database and GreenMail SMTP server for isolated testing.
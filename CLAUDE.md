# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

RuoYi v3.9.2 is a前后端分离 (front-end/back-end separated) Java rapid development framework based on Spring Boot + Vue. This is the **Spring Boot 4.x / JDK 17+** branch. The Vue 2.x frontend is in `ruoyi-ui/` directory.

## Build & Run Commands

```bash
# Backend - build all modules
mvn clean package

# Backend - run (from ruoyi-admin after building)
java -jar ruoyi-admin/target/ruoyi-admin.jar

# Or use shell scripts (requires Linux environment)
./bin/ry.sh start|stop|restart|status

# Frontend (ruoyi-ui directory)
npm install
npm run dev     # dev server on port 80
npm run build:prod   # production build
```

## Architecture

### Multi-module Maven Structure

```
ruoyi-admin/          # Web entry point, depends on framework/quartz/generator
ruoyi-framework/      # Core framework: security, web config, aspectj
ruoyi-system/         # Business modules: domain/mapper/service for sys_* tables
ruoyi-common/         # Shared: annotations, utils, exception handling
ruoyi-quartz/         # Scheduled tasks (Spring Quartz integration)
ruoyi-generator/      # Code generator using Apache Velocity templates
```

**Dependency order:** `ruoyi-common` → `ruoyi-system` → `ruoyi-framework` → `ruoyi-admin`

### Key Technologies

| Layer | Technology |
|-------|------------|
| Backend | Spring Boot 4.0.6, Spring Security + JWT |
| ORM | MyBatis 4.0.1 + PageHelper分页插件 |
| Database | MySQL + Druid连接池 |
| Cache | Redis + Spring Cache (Caffeine本地缓存) |
| Frontend | Vue 2.6.12, Element UI 2.15.14, Vuex 3.6.0 |
| API Docs | SpringDoc OpenAPI (springdoc-openapi-starter-webmvc-ui 3.0.3) |

### Backend Package Structure (per module)

Standard layered architecture:
- `controller/` - REST controllers
- `domain/` - Entity objects and DTOs
- `mapper/` - MyBatis mapper interfaces and XML
- `service/` - Business logic
- `util/` - Utility classes

**Note:** The `serve/` sub-package under `ruoyi-admin` contains custom business additions (NursingProject domain/controller/service) that are not part of the standard RuoYi distribution.

### Frontend Structure

```
ruoyi-ui/src/
├── api/          # Axios API calls organized by domain
├── plugins/      # Permission directive, i18n setup
├── router/       # Vue Router config
├── store/        # Vuex modules
└── views/        # Page components (system/, monitor/, tool/)
```

## Configuration

### Key Config Files

| File | Purpose |
|------|---------|
| `ruoyi-admin/src/main/resources/application.yml` | Main config (server, token, mybatis, redis) |
| `ruoyi-admin/src/main/resources/application-druid.yml` | Database connection pool settings |
| `ruoyi-admin/src/main/resources/logback.xml` | Logging configuration |
| `ruoyi-ui/.env.*` | Frontend environment variables |

### Important Configuration Values

- **Server port:** 8080, context-path `/`
- **Token:** 30分钟过期, header `Authorization`, secret in `application.yml`
- **Redis:** configured in `spring.data.redis` section
- **File upload path:** `ruoyi.profile` (default `D:/ruoyi/uploadPath`)
- **Profile switching:** `spring.profiles.active: druid` loads database config

### Logging

Log path is configured in `logback.xml` via `log.path` property. On macOS/local development, ensure this directory exists and is writable. The project includes custom appenders:
- `file_info` - INFO level logs
- `file_error` - ERROR level logs  
- `sys-user` - User access logs (mapped to logger "sys-user")

## Database

- **Schema file:** `sql/ry_20260417.sql` (contains all core tables)
- **Quartz tables:** `sql/quartz.sql`
- **Soft delete:** `del_flag` column (0=active, 2=deleted)
- **Data scope:** Roles support `data_scope` filtering (1=all, 2=custom, 3=dept, 4=dept+children)

### Core Tables

`sys_dept` (tree org), `sys_user`, `sys_role`, `sys_menu` (permissions M/C/F), `sys_dict_type/data`, `sys_config`, `sys_notice`, `sys_oper_log`, `sys_logininfor`, `sys_scheduler`

## Security

- JWT authentication with Redis session storage
- Spring Security permission-based access control
- XSS filtering (`xss.enabled=true` in application.yml)
- Captcha verification (math/char configurable)
- Password retry lockout (5 attempts, 10分钟锁定)
- Anti-referer theft protection

## Code Generation

Access `/tool/gen/` to generate CRUD代码 (Java, HTML, XML, SQL) from database tables.

## Common Issues

- **Log path errors:** `logback.xml` defaults to `/home/ruoyi/logs` which doesn't exist on macOS. Change `log.path` property to a local directory.
- **Port 80 conflict:** Frontend dev server uses port 80 which may conflict with other services.
- **Redis connection:** Default connects to `192.168.97.3:6379` - ensure Redis is running or update `spring.data.redis.host`.

# 🔧 Xử Lý Lỗi Build

## ✅ Lỗi Đã Được Sửa

### 1. RestTemplate Dependency Missing

**Triệu chứng:**
```
error: package org.springframework.boot.web.client does not exist
import org.springframework.boot.web.client.RestTemplateBuilder;
```

**Nguyên nhân:** Sử dụng `spring-boot-starter-webmvc` thay vì `spring-boot-starter-web`

**Giải pháp đã áp dụng:**

`build.gradle`:
```gradle
// ✅ Đã sửa
implementation 'org.springframework.boot:spring-boot-starter-web'
testImplementation 'org.springframework.boot:spring-boot-starter-test'
```

`AppConfig.java`:
```java
@Bean
public RestTemplate restTemplate() {
    return new RestTemplate();  // Simplified
}
```

**Status:** ✅ Fixed

---

### 2. Jackson Property Format

**Triệu chứng:**
```
Failed to bind properties under 'spring.jackson.serialization'
No enum constant ...write-dates-as-timestamps
```

**Nguyên nhân:** Sử dụng dấu gạch ngang `-` thay vì underscore `_`

**Giải pháp đã áp dụng:**

`application.properties`:
```properties
# ✅ Đã sửa - Removed problematic properties
# Jackson uses default settings
```

**Status:** ✅ Fixed

---

## 🛠️ Troubleshooting Commands

### Clean Build
```bash
cd server
./gradlew clean build -x test
```

### Refresh Dependencies
```bash
./gradlew clean build -x test --refresh-dependencies
```

### Check Gradle Version
```bash
./gradlew --version
```

## ❌ Lỗi Thường Gặp

### Lỗi: Gradle Daemon

**Triệu chứng:** Build bị treo hoặc chậm

**Giải pháp:**
```bash
./gradlew --stop
./gradlew clean build -x test
```

### Lỗi: Port Already in Use

**Triệu chứng:**
```
Port 8080 is already in use
```

**Giải pháp 1:** Đổi port trong `application.properties`
```properties
server.port=8081
```

**Giải pháp 2:** Kill process trên port 8080
```bash
# Windows
netstat -ano | findstr :8080
taskkill /PID <PID> /F

# Linux/Mac
lsof -ti:8080 | xargs kill -9
```

### Lỗi: Java Version

**Triệu chứng:**
```
Unsupported class file major version
```

**Giải pháp:** Cài Java 21 hoặc cao hơn
```bash
java -version  # Check current version
```

### Lỗi: Out of Memory

**Triệu chứng:**
```
OutOfMemoryError: Java heap space
```

**Giải pháp:** Tăng heap size
```bash
export GRADLE_OPTS="-Xmx2g"
./gradlew clean build
```

## 🧪 Xác Nhận Build OK

```bash
# 1. Clean
./gradlew clean

# 2. Build
./gradlew build -x test

# 3. Check output
ls build/libs/*.jar

# 4. Run
./gradlew bootRun
```

**Kết quả mong đợi:** JAR file được tạo thành công

## 📚 Tài Liệu Liên Quan

- [Setup Guide](../01-getting-started/SETUP.md)
- [Runtime Issues](RUNTIME_ISSUES.md)
- [Quick Start](../01-getting-started/QUICK_START.md)

---

**Status:** All build issues resolved ✅
**Build:** SUCCESS ✅

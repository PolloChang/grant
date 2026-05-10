# 部署指南 (Deployment Guide)

本文件說明如何將 Grant 系統部署至生產環境。

---

## 🛠 目標環境規範 (Target Environment)

- **作業系統**: Debian 13
- **資料庫**: PostgreSQL 15
- **伺服器**: Apache Tomcat 10+
- **Java 執行環境**: JRE 21

---

## 📦 部署步驟

### 1. 應用程式打包 (Packaging)
本專案配置為 WAR 打包模式，請在開發環境執行：
```bash
./gradlew clean bootWar
```
打包完成後，檔案位於 `build/libs/grant.war`。

### 2. 資料庫環境準備 (PostgreSQL 15)
在 Debian 13 上設定資料庫：
```bash
# 安裝 PostgreSQL 15
sudo apt update
sudo apt install postgresql-15

# 建立資料庫與用戶
sudo -i -u postgres psql -c "CREATE DATABASE grant_db;"
sudo -i -u postgres psql -c "CREATE USER grant_user WITH PASSWORD 'your_secure_password';"
sudo -i -u postgres psql -c "GRANT ALL PRIVILEGES ON DATABASE grant_db TO grant_user;"
```

### 3. Tomcat 伺服器部署
1. **安裝 Tomcat**:
   ```bash
   sudo apt install tomcat10
   ```
2. **部署 WAR 檔**:
   ```bash
   sudo cp build/libs/grant.war /var/lib/tomcat10/webapps/ROOT.war
   ```

3. **環境參數設定**:
   編輯 `/etc/default/tomcat10`，加入以下參數以連接生產資料庫並啟用 `prod` Profile：
   ```bash
   JAVA_OPTS="$JAVA_OPTS -Dspring.profiles.active=prod"
   JAVA_OPTS="$JAVA_OPTS -Dspring.datasource.url=jdbc:postgresql://localhost:5432/grant_db"
   JAVA_OPTS="$JAVA_OPTS -Dspring.datasource.username=grant_user"
   JAVA_OPTS="$JAVA_OPTS -Dspring.datasource.password=your_secure_password"
   ```

4. **重啟服務**:
   ```bash
   sudo systemctl restart tomcat10
   ```

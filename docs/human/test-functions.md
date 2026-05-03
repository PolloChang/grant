# 手動測試方式

## codeql

### install codesql

```bash
cd /opt
sudo git clone https://github.com/github/codeql.git codeql-repo
```

### execute

```bash
❯ codeql database create codeql-financial-system-db \
    --language=java \
    --command="./gradlew clean build -x test --no-daemon -Dorg.gradle.incremental=false"
```

```bash
# 使用 java-security-and-quality.qls 套件進行全面掃描
codeql database analyze codeql-financial-system-db \
    /opt/codeql-repo/java/ql/src/codeql-suites/java-security-and-quality.qls \
    --format=sarif-latest \
    --output=build/code-scan-results.sarif
```
# 手動測試方式

## codeql

### install codesql

```bash
cd /opt
sudo git clone https://github.com/github/codeql.git codeql-repo
```

### execute

```bash
mkdir -p build/codeql
````

```bash
codeql database create ./grant-codeql-db \
    --language=java \
    --overwrite \
    --command="./gradlew clean compileJava --no-daemon"
```

```bash
# 使用 java-security-and-quality.qls 套件進行全面掃描
codeql database analyze grant-codeql-db \
    /opt/codeql-repo/java/ql/src/codeql-suites/java-security-and-quality.qls \
    --format=sarif-latest \
    --output=build/code-scan-results-$(date "+%Y%m%d-%H%M%S").sarif
```
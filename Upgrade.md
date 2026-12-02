# Upgrading Chapter 2 (`catalog-service`) to Spring Boot 4.2, Java 25, and Gradle 9.9.2

This guide documents the exact steps used to upgrade `Chapter02/02-end/catalog-service` from the book's original stack to the newest stack.

## Stack Comparison

| Component | Before | After |
| --- | --- | --- |
| **Java** | 17 | 25 (`Temurin 25.0.5.1`) |
| **Gradle (Wrapper & CLI)** | 8.8 | 9.9.2 |
| **Spring Boot** | 2.7.18 | 4.2.0 |
| **Spring Dependency Management Plugin** | 1.0.15.RELEASE | 1.1.7 |
| **Web Starter** | `spring-boot-starter-web` | `spring-boot-starter-webmvc` |
| **Test Starter** | `spring-boot-starter-test` | `spring-boot-starter-webmvc-test` + `junit-platform-launcher` |

---

## Prerequisites (Windows)

1. **JDK 25** installed (e.g., `C:\Program Files\Eclipse Adoptium\jdk-25.0.5.10002-hotspot`).
2. **Gradle 9.9.2** installed on `PATH` (used to regenerate the Gradle wrapper).
3. **`JAVA_HOME` pointing to the valid JDK 25 directory**.

Verify `JAVA_HOME` in Command Prompt (`cmd`):

```cmd
echo %JAVA_HOME%
"%JAVA_HOME%\bin\java.exe" -version
```

If `JAVA_HOME` points to an outdated or missing directory, update it in Windows Environment Variables (then open a new Command Prompt window), or set it for the current session:

```cmd
set "JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-25.0.5.10002-hotspot"
```

---

## Step 1: Update `build.gradle`

Edit `Chapter02/02-end/catalog-service/build.gradle` with the following changes:

### 1.1 Upgrade Gradle Plugins

- Upgrade `org.springframework.boot` from `2.7.18` to `4.2.0` (supports Gradle 8.14+ / 9.x and Java 17–27).
- Upgrade `io.spring.dependency-management` from `1.0.15.RELEASE` to `1.1.7` (adds Gradle 9 compatibility).

```groovy
plugins {
	id 'org.springframework.boot' version '4.2.0'
	id 'io.spring.dependency-management' version '1.1.7'
	id 'java'
}
```

### 1.2 Replace Legacy `sourceCompatibility` with Java 25 Toolchain

Gradle 9 removed the legacy top-level `sourceCompatibility` project property (`Could not set unknown property 'sourceCompatibility'`). Replace:

```groovy
sourceCompatibility = '17'
```

with a `java` toolchain block targeting Java 25:

```groovy
java {
	toolchain {
		languageVersion = JavaLanguageVersion.of(25)
	}
}
```

### 1.3 Migrate to Spring Boot 4 Modular Starters & Gradle 9 JUnit Launcher

- In **Spring Boot 4**, `spring-boot-starter-web` was deprecated in favor of the modular `spring-boot-starter-webmvc`, and MVC test auto-configuration moved to `spring-boot-starter-webmvc-test`.
- In **Gradle 9**, `org.junit.platform:junit-platform-launcher` must be declared explicitly in `testRuntimeOnly` when using `useJUnitPlatform()`.

```groovy
dependencies {
	implementation 'org.springframework.boot:spring-boot-starter-webmvc'
	testImplementation 'org.springframework.boot:spring-boot-starter-webmvc-test'
	testRuntimeOnly 'org.junit.platform:junit-platform-launcher'
}
```

### Complete Updated `build.gradle`

```groovy
plugins {
	id 'org.springframework.boot' version '4.2.0'
	id 'io.spring.dependency-management' version '1.1.7'
	id 'java'
}

group = 'com.polarbookshop'
version = '0.0.1-SNAPSHOT'

java {
	toolchain {
		languageVersion = JavaLanguageVersion.of(25)
	}
}

description = 'Provides functionality for managing the books in the catalog.'

repositories {
	mavenCentral()
}

dependencies {
	implementation 'org.springframework.boot:spring-boot-starter-webmvc'
	testImplementation 'org.springframework.boot:spring-boot-starter-webmvc-test'
	testRuntimeOnly 'org.junit.platform:junit-platform-launcher'
}

tasks.named('test') {
	useJUnitPlatform()
}
```

---

## Step 2: Upgrade the Gradle Wrapper to 9.9.2

Gradle 8.8 only supports up to Java 22 and fails on Java 25 with `Unsupported class file major version 69`.

From `Chapter02/02-end/catalog-service`, regenerate the wrapper using your installed Gradle 9.9.2:

```cmd
gradle wrapper --gradle-version 9.9.2 --gradle-distribution-sha256-sum 971fcd7150ca4ba04852c0b2ca0d2d0ab9468e14b03473eab19528809914c76b
```

> **Important:** The official SHA-256 checksum for `gradle-9.9.2-bin.zip` comes from `https://services.gradle.org/distributions/gradle-9.9.2-bin.zip.sha256`.
> If you run `gradle wrapper --gradle-version 9.9.2` **without** `--gradle-distribution-sha256-sum`, Gradle keeps the old 8.8 `distributionSha256Sum` in `gradle-wrapper.properties`, which must then be replaced manually.

### Optional: Increase Network Timeout & Retries

If downloading the Gradle distribution times out at the default `10000` ms (`SocketTimeoutException: Read timed out`), update `networkTimeout` and `retries` in `gradle/wrapper/gradle-wrapper.properties`:

```properties
distributionBase=GRADLE_USER_HOME
distributionPath=wrapper/dists
distributionSha256Sum=971fcd7150ca4ba04852c0b2ca0d2d0ab9468e14b03473eab19528809914c76b
distributionUrl=https\://services.gradle.org/distributions/gradle-9.9.2-bin.zip
networkTimeout=60000
retries=3
retryBackOffMs=500
validateDistributionUrl=true
zipStoreBase=GRADLE_USER_HOME
zipStorePath=wrapper/dists
```

### Wrapper Files Updated

- `Chapter02/02-end/catalog-service/gradle/wrapper/gradle-wrapper.properties`
- `Chapter02/02-end/catalog-service/gradle/wrapper/gradle-wrapper.jar`
- `Chapter02/02-end/catalog-service/gradlew`
- `Chapter02/02-end/catalog-service/gradlew.bat`

### Clean Up Old Gradle 8.8 Cache

If the project was previously built with Gradle 8.8, delete the leftover project-local cache directory (`Chapter02/02-end/catalog-service/.gradle/8.8`):

```cmd
rmdir /s /q .gradle\8.8
```

---

## Step 3: Review Source Code & Configuration

All application and test files in `Chapter02/02-end/catalog-service` were checked:

- `src/main/java/com/polarbookshop/catalogservice/CatalogServiceApplication.java`
- `src/main/java/com/polarbookshop/catalogservice/HomeController.java`
- `src/main/resources/application.yml`
- `src/test/java/com/polarbookshop/catalogservice/CatalogServiceApplicationTests.java`

**No source code or configuration changes were required for Chapter 2.**

> **Note for later chapters:** Starting from Chapter 3 onward, upgrading from Spring Boot 2.7 to 4.2 will additionally require Java code/config migrations (such as `javax.*` → `jakarta.*` imports, Spring Boot 3/4 property renames, Spring Security 6/7 DSL updates, and updated Spring Cloud / Testcontainers BOM versions).

---

## Step 4: Verify the Upgrade

Run the following commands in `Chapter02/02-end/catalog-service`:

```cmd
gradlew test
gradlew build
```

You should see Spring Boot `v4.2.0` starting on `Java 25.0.5.1`, `CatalogServiceApplicationTests > contextLoads()` passing, and `BUILD SUCCESSFUL`.

---

## Troubleshooting Reference

| Error | Cause | Fix |
| --- | --- | --- |
| `Unsupported class file major version 69` | Running Gradle 8.8 (via old `gradlew`) on Java 25 | Upgrade the wrapper to Gradle 9.9.2 (Step 2) or run `gradle` instead of `gradlew` |
| `ERROR: JAVA_HOME is set to an invalid directory` | `JAVA_HOME` points to an old/uninstalled JDK folder | Update `JAVA_HOME` to the installed JDK 25 path and open a new Command Prompt |
| `Could not set unknown property 'sourceCompatibility'` | Top-level `sourceCompatibility` was removed in Gradle 9 | Use `java { toolchain { languageVersion = JavaLanguageVersion.of(25) } }` (Step 1.2) |
| `Downloading ... failed: timeout (10000ms)` | Transient slow download exceeding default 10s wrapper timeout | Increase `networkTimeout=60000` and `retries=3` in `gradle-wrapper.properties` (Step 2) |

# Upgrading `catalog-service` to Spring Boot 4.2, Java 25, and Gradle 9.9.2

This guide documents the exact steps used to upgrade modules in this repository from the book's original stack to the newest stack.

- **Chapter 2** (`Chapter02/02-end/catalog-service`) — Baseline Gradle, Java 25, and Spring Boot 4.2.0 upgrade.
- **Chapter 3** (`Chapter03/03-end/catalog-service`) — Adds Jakarta Validation, Spring Boot 4 modular test slices (`@WebMvcTest`, `@JsonTest`, `WebTestClient`), `@MockitoBean`, RFC 9110 `HttpStatus` updates, and CI workflow update.

## Stack Comparison

| Component | Before | After |
| --- | --- | --- |
| **Java** | 17 | 25 (`Temurin 25.0.5.1`) |
| **Gradle (Wrapper & CLI)** | 8.8 | 9.9.2 |
| **Spring Boot** | 2.7.18 | 4.2.0 |
| **Spring Dependency Management Plugin** | 1.0.15.RELEASE | 1.1.7 |
| **Web Starter** | `spring-boot-starter-web` | `spring-boot-starter-webmvc` |
| **Test Starter** | `spring-boot-starter-test` | `spring-boot-starter-webmvc-test` + `junit-platform-launcher` (+ `spring-boot-webtestclient` when using `WebTestClient`) |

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

## Chapter 3 (`Chapter03/03-end/catalog-service`) Additional Migrations

Apply Steps 1–2 above (`build.gradle` plugin/toolchain upgrade and Gradle 9.9.2 wrapper regeneration), then apply the following Chapter 3–specific changes.

### 1. Update `build.gradle` Dependencies

In addition to `spring-boot-starter-webmvc`, `spring-boot-starter-webmvc-test`, and `junit-platform-launcher`, Chapter 3 adds validation and `WebTestClient` integration testing. In Spring Boot 4, `WebTestClient` auto-configuration moved to the dedicated `spring-boot-webtestclient` module (note: it is `spring-boot-webtestclient`, **not** `spring-boot-starter-webtestclient`):

```groovy
dependencies {
	implementation 'org.springframework.boot:spring-boot-starter-webmvc'
	implementation 'org.springframework.boot:spring-boot-starter-validation'

	testImplementation 'org.springframework.boot:spring-boot-starter-webmvc-test'
	testImplementation 'org.springframework.boot:spring-boot-webtestclient'
	testImplementation 'org.springframework.boot:spring-boot-starter-webflux'
	testRuntimeOnly 'org.junit.platform:junit-platform-launcher'
}
```

### 2. Migrate `javax.validation` → `jakarta.validation`

Spring Boot 3+ / 4+ uses Jakarta EE (`jakarta.validation.*`). Update imports in:

- `src/main/java/com/polarbookshop/catalogservice/domain/Book.java`
- `src/main/java/com/polarbookshop/catalogservice/web/BookController.java`
- `src/test/java/com/polarbookshop/catalogservice/domain/BookValidationTests.java`

### 3. Replace Deprecated `HttpStatus.UNPROCESSABLE_ENTITY`

In Spring Framework 7 / Spring Boot 4 (aligned with RFC 9110), `HttpStatus.UNPROCESSABLE_ENTITY` is deprecated in favor of `HttpStatus.UNPROCESSABLE_CONTENT`.

In `src/main/java/com/polarbookshop/catalogservice/web/BookControllerAdvice.java`:

```java
@ExceptionHandler(BookAlreadyExistsException.class)
@ResponseStatus(HttpStatus.UNPROCESSABLE_CONTENT)
String bookAlreadyExistsHandler(BookAlreadyExistsException ex) {
    return ex.getMessage();
}
```

### 4. Migrate Spring Boot 4 Test Annotations

- **`BookControllerMvcTests.java`**:
  - `@WebMvcTest` moved from `org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest` to `org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest`.
  - `@MockBean` (`org.springframework.boot.test.mock.mockito.MockBean`) was removed in Spring Boot 4; replace it with `@MockitoBean` (`org.springframework.test.context.bean.override.mockito.MockitoBean`).
- **`CatalogServiceApplicationTests.java`**:
  - `@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)` no longer implicitly auto-configures `WebTestClient`; add `@AutoConfigureWebTestClient` (`org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient`).
- **`BookJsonTests.java`**:
  - `@JsonTest` remains in `org.springframework.boot.test.autoconfigure.json.JsonTest` and works as-is with `spring-boot-starter-webmvc-test`.

### 5. Update GitHub Actions CI Workflow

In `.github/workflows/commit-stage.yml`, update `java-version` under `actions/setup-java@v4` from `17` to `25`.

### 6. Verify

Run in `Chapter03/03-end/catalog-service`:

```cmd
gradlew clean build
```

All unit, validation, JSON slice, WebMVC slice, and `WebTestClient` integration tests should compile without deprecation warnings and pass.

---

## Troubleshooting Reference

| Error | Cause | Fix |
| --- | --- | --- |
| `Unsupported class file major version 69` | Running Gradle 8.8 (via old `gradlew`) on Java 25 | Upgrade the wrapper to Gradle 9.9.2 (Step 2) or run `gradle` instead of `gradlew` |
| `ERROR: JAVA_HOME is set to an invalid directory` | `JAVA_HOME` points to an old/uninstalled JDK folder | Update `JAVA_HOME` to the installed JDK 25 path and open a new Command Prompt |
| `Could not set unknown property 'sourceCompatibility'` | Top-level `sourceCompatibility` was removed in Gradle 9 | Use `java { toolchain { languageVersion = JavaLanguageVersion.of(25) } }` (Step 1.2) |
| `Downloading ... failed: timeout (10000ms)` | Transient slow download exceeding default 10s wrapper timeout | Increase `networkTimeout=60000` and `retries=3` in `gradle-wrapper.properties` (Step 2) |
| `Could not find org.springframework.boot:spring-boot-starter-webtestclient` | Artifact is not prefixed with `starter-` in Spring Boot 4 | Use `org.springframework.boot:spring-boot-webtestclient` (with `spring-boot-starter-webflux` for `WebTestClient`) |
| `No qualifying bean of type 'WebTestClient'` in `@SpringBootTest` | Spring Boot 4 requires explicit auto-configuration for `WebTestClient` | Add `@AutoConfigureWebTestClient` (`org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient`) |
| `cannot find symbol: class MockBean` / `WebMvcTest` | `@MockBean` was removed and `@WebMvcTest` moved packages in Spring Boot 4 | Use `@MockitoBean` (`org.springframework.test.context.bean.override.mockito.MockitoBean`) and `org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest` |
| `BookControllerAdvice.java uses or overrides a deprecated API` | `HttpStatus.UNPROCESSABLE_ENTITY` deprecated in Spring Framework 7 | Replace with `HttpStatus.UNPROCESSABLE_CONTENT` |

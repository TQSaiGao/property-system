buildscript {
	repositories {
		mavenCentral()
	}
	dependencies {
		classpath("org.flywaydb:flyway-database-postgresql:12.0.3")
		classpath("org.postgresql:postgresql:42.7.4")
	}
}

plugins {
	kotlin("jvm") version "2.2.21"
	kotlin("plugin.spring") version "2.2.21"
	id("org.springframework.boot") version "4.0.1"
	id("io.spring.dependency-management") version "1.1.7"
	id("nu.studer.jooq") version "9.0"
	id("org.flywaydb.flyway") version "12.0.3"
	id("org.jlleitschuh.gradle.ktlint") version "12.1.2"
}

group = "me.tq"
version = "0.0.1-SNAPSHOT"
description = "Demo project for Spring Boot"

java {
	toolchain {
		languageVersion = JavaLanguageVersion.of(24)
	}
}

configurations {
	compileOnly {
		extendsFrom(configurations.annotationProcessor.get())
	}
}

repositories {
	mavenCentral()
}

dependencies {
	// Spring Boot Starters
	implementation("org.springframework.boot:spring-boot-starter-web")
	implementation("org.springframework.boot:spring-boot-starter-security")
	implementation("org.springframework.boot:spring-boot-starter-validation")
	implementation("org.springframework.boot:spring-boot-starter-actuator")
	implementation("org.springframework.boot:spring-boot-starter-jooq")
	implementation("org.springframework.boot:spring-boot-starter-jdbc")

	// Flyway for database migrations
	implementation("org.flywaydb:flyway-core")
	implementation("org.flywaydb:flyway-database-postgresql")

	// Kotlin
	implementation("org.jetbrains.kotlin:kotlin-reflect")
	implementation("com.fasterxml.jackson.module:jackson-module-kotlin")

	// Aliyun SMS
	implementation("com.aliyun:dysmsapi20170525:3.0.0")

	// JWT
	implementation("io.jsonwebtoken:jjwt-api:0.12.6")
	runtimeOnly("io.jsonwebtoken:jjwt-impl:0.12.6")
	runtimeOnly("io.jsonwebtoken:jjwt-jackson:0.12.6")

	// OpenAPI / Swagger
	implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:2.7.0")

	// jOOQ - 使用 Spring Boot 管理的版本
	implementation("org.jooq:jooq")
	implementation("org.jooq:jooq-kotlin")

	// jOOQ 代码生成器依赖
	jooqGenerator("org.jooq:jooq-codegen")
	jooqGenerator("org.postgresql:postgresql")

	// Database
	runtimeOnly("org.postgresql:postgresql")

	// Lombok
	compileOnly("org.projectlombok:lombok")
	annotationProcessor("org.projectlombok:lombok")

	// Development Tools
	developmentOnly("org.springframework.boot:spring-boot-devtools")
	developmentOnly("org.springframework.boot:spring-boot-docker-compose")
	annotationProcessor("org.springframework.boot:spring-boot-configuration-processor")

	// Testing
	testImplementation("org.springframework.boot:spring-boot-starter-test")
	testImplementation("org.springframework.boot:spring-boot-starter-security-test")
	testImplementation("org.jetbrains.kotlin:kotlin-test-junit5")
	testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

kotlin {
	compilerOptions {
		freeCompilerArgs.addAll("-Xjsr305=strict", "-Xannotation-default-target=param-property")
	}
}

tasks.withType<Test> {
	useJUnitPlatform()
}

// jOOQ代码生成配置
jooq {
	// 使用 Spring Boot 管理的版本
	version.set(dependencyManagement.importedProperties["jooq.version"]!!)

	configurations {
		create("main") {
			jooqConfiguration.apply {
				logging = org.jooq.meta.jaxb.Logging.WARN

				jdbc.apply {
					driver = "org.postgresql.Driver"
					url = "jdbc:postgresql://localhost:5432/tq"
					user = "postgres"
					password = "password123"
				}

				generator.apply {
					name = "org.jooq.codegen.KotlinGenerator"

					database.apply {
						name = "org.jooq.meta.postgres.PostgresDatabase"
						inputSchema = "public"

						// 排除Spring相关的表
						excludes = """
							flyway_.*
							|databasechangelog.*
							|schema_version
						""".trimIndent()
					}

					generate.apply {
						isDeprecated = false
						isRecords = true
						isImmutablePojos = false
						isFluentSetters = true
						isJavaTimeTypes = true
						isKotlinNotNullPojoAttributes = true
						isKotlinNotNullRecordAttributes = true
					}

					target.apply {
						packageName = "me.tq.property_system.jooq"
						directory = "build/generated-src/jooq/main"
					}

					strategy.name = "org.jooq.codegen.DefaultGeneratorStrategy"
				}
			}
		}
	}
}

// 确保jOOQ代码生成在编译之前执行
tasks.named("compileKotlin") {
	dependsOn("generateJooq")
}

flyway {
	url = "jdbc:postgresql://localhost:5432/tq"
	user = "postgres"
	password = "password123"
	schemas = arrayOf("public")
	baselineOnMigrate = true
	baselineVersion = "0"
}

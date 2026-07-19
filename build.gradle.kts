import org.gradle.testing.jacoco.tasks.JacocoReport

val jsonapiOpenapiVersion: String by project

plugins {
    java
    alias(libs.plugins.spring.boot)
    alias(libs.plugins.dependency.management)
    alias(libs.plugins.liquibase)
    alias(libs.plugins.jooq)
    id("com.jsonapi.openapi")
    id("jacoco")
}

buildscript {
    dependencies {
        classpath(libs.postgresql)
        classpath(libs.liquibase.core)
    }
}

group = "com.yaatraa"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(libs.versions.java.get().toInt())
    }
}

repositories {
    mavenLocal()
    mavenCentral()
}

dependencyManagement {
    imports {
        mavenBom("de.codecentric:spring-boot-admin-dependencies:${libs.versions.springBootAdmin.get()}")
        mavenBom("org.springframework.ai:spring-ai-bom:${libs.versions.springAi.get()}")
        mavenBom("org.testcontainers:testcontainers-bom:${libs.versions.testcontainers.get()}")
    }
}

dependencies {
    implementation("com.jsonapi.openapi:jsonapi-openapi-spring-boot-starter:$jsonapiOpenapiVersion")

    implementation(libs.spring.boot.starter.webmvc)
    implementation(libs.spring.boot.starter.jackson)
    implementation(libs.spring.boot.starter.jdbc)
    implementation(libs.spring.boot.starter.jooq) {
        exclude(group = "org.jooq")
    }
    implementation(libs.jooq)
    jooqGenerator(libs.jooq)
    jooqGenerator(libs.jooq.meta)
    jooqGenerator(libs.jooq.codegen)
    jooqGenerator(libs.postgresql)
    implementation(libs.spring.boot.starter.liquibase)
    implementation(libs.spring.boot.starter.security)
    implementation(libs.spring.boot.starter.validation)
    implementation(libs.spring.boot.starter.actuator)
    implementation(libs.spring.boot.admin.client)
    implementation(libs.spring.boot.starter.data.redis)
//    implementation(libs.spring.ai.google.genai)
    implementation(libs.spring.ai.openai)

    implementation(libs.restate.spring.boot)
    annotationProcessor(libs.restate.api.gen)

    implementation(libs.postgresql)
    implementation(libs.openhtmltopdf)
    implementation(libs.jjwt.api)
    runtimeOnly(libs.jjwt.impl)
    runtimeOnly(libs.jjwt.jackson)

    compileOnly(libs.lombok)
    annotationProcessor(libs.lombok)

    liquibaseRuntime(libs.liquibase.core)
    liquibaseRuntime(libs.postgresql)
    liquibaseRuntime("info.picocli:picocli:4.7.6")

    testImplementation(libs.spring.boot.starter.test)
    testImplementation(libs.spring.boot.starter.webmvc.test)
    testImplementation(libs.spring.security.test)
    testImplementation(libs.restate.testing)
    testImplementation(libs.testcontainers.postgresql)
    testImplementation(libs.testcontainers.junit)
}

jsonapiOpenapi {
    generatedPackage.set("com.yaatraa.generated")
    controllerSourceDirs.set(listOf("src/main/java"))
}

sourceSets {
    main {
        java {
            srcDir("src/main/java/generated")
        }
    }
}

jooq {
    version.set(libs.versions.jooq.get())
    configurations {
        create("main") {
            generateSchemaSourceOnCompilation.set(false)
            jooqConfiguration.apply {
                logging = org.jooq.meta.jaxb.Logging.WARN
                jdbc.apply {
                    driver = "org.postgresql.Driver"
                    url =
                        "jdbc:postgresql://${System.getenv("DB_HOST") ?: System.getenv("HOST") ?: "localhost"}:${System.getenv("DB_PORT") ?: System.getenv("PORT") ?: "5432"}/${System.getenv("DB_NAME") ?: "yaatraa"}"
                    user = System.getenv("DB_USER") ?: System.getenv("DB_USER_NAME") ?: "yaatraa"
                    password = System.getenv("DB_PASSWORD") ?: "yaatraa"
                }
                generator.apply {
                    name = "org.jooq.codegen.DefaultGenerator"
                    database.apply {
                        name = "org.jooq.meta.postgres.PostgresDatabase"
                        includes =
                            "booking_requests|bookings|cancellations|itineraries|places|platform_config|provider_analytics|provider_availability|provider_categories|provider_media|provider_messages|provider_ratings|referrals|regions|seo_pages|service_providers|sitemap_urls|spatial_ref_sys|trips|users|waypoints|admin_analytics_events|admin_feature_flags|cohort_retention|dispute_evidence|dispute_messages|disputes|funnel_metrics_daily|loyalty_transactions|loyalty_wallets|ltv_metrics|funnel_metrics_daily|provider_availability|provider_categories|provider_media|provider_ratings|provider_analytics|booking_requests|bookings|cancellations|itineraries|places|platform_config|provider_availability|provider_messages|provider_categories|provider_media|provider_ratings|referrals|regions|seo_pages|service_providers|sitemap_urls|trips|users|waypoints"
                        excludes = "databasechangelog|databasechangeloglock|geometry_columns|geography_columns|spatial_ref_sys|postgis_srs|postgis_srs_all|postgis_srs_codes|postgis_srs_search|st_dump|st_dumppoints|st_dumprings|st_dumpsegments|st_fromflatgeobuf|st_hexagongrid|st_squaregrid|st_subdivide|st_fromflatgeobuf"
                        schemata =
                            listOf(
                                org.jooq.meta.jaxb.SchemaMappingType().apply {
                                    inputSchema = "public"
                                    isOutputSchemaToDefault = true
                                }
                            )
                    }
                    generate.apply {
                        isDeprecated = false
                        isRecords = true
                        isImmutablePojos = true
                        isFluentSetters = true
                        isGlobalCatalogReferences = false
                    }
                    target.apply {
                        packageName = "generated.jooq"
                        directory = "src/main/generated"
                    }
                    strategy.name = "org.jooq.codegen.DefaultGeneratorStrategy"
                }
            }
        }
    }
}

tasks.named("generateJooq") {
    doLast {
        delete("src/main/java/generated")
        file("src/main/generated/generated").renameTo(file("src/main/java/generated"))
        delete("src/main/generated")
    }
}

val skipClientBuild: Boolean =
    (project.findProperty("skipClientBuild") as String?)?.toBoolean()
        ?: (System.getenv("MODE") == "test")

tasks.named("processResources") {
    dependsOn("convertOpenApiToJson", "generateWireSchemas")
    if (!skipClientBuild) {
        dependsOn("buildClient")
    }
}

tasks.named("compileJava") {
    dependsOn("generateJsonApiSupport")
    if (System.getenv("SKIP_JOOQ") != "true") {
        dependsOn("generateJooq")
    }
}

tasks.register<Exec>("installClientDependencies") {
    workingDir("${project.file("src/main/client")}")
    commandLine("sh", "-c", "pnpm install --ignore-scripts")
    isIgnoreExitValue = false
}

tasks.register<Exec>("buildClient") {
    dependsOn("installClientDependencies")
    workingDir("${project.file("src/main/client")}")
    val mode: String = System.getenv("MODE") ?: "local"
    commandLine(
        "sh",
        "-c",
        if (mode == "local" || mode == "dev") "pnpm run build-dev || pnpm run build"
        else "pnpm run build"
    )
    isIgnoreExitValue = false
    doLast {
        copy {
            from("src/main/client/dist")
            into("src/main/resources/static")
            include("**/*")
        }
    }
}

liquibase {
    activities.register("main") {
        this.arguments = mapOf(
            "searchPath" to "${project.rootDir}/src/main/resources",
            "changelogFile" to "db/changelog/db.changelog-master.yaml",
            "url" to "jdbc:postgresql://${System.getenv("DB_HOST") ?: System.getenv("HOST") ?: "localhost"}:${System.getenv("DB_PORT") ?: System.getenv("PORT") ?: "5432"}/${System.getenv("DB_NAME") ?: "yaatraa"}",
            "username" to (System.getenv("DB_USER") ?: System.getenv("DB_USER_NAME") ?: "yaatraa"),
            "password" to (System.getenv("DB_PASSWORD") ?: "yaatraa"),
            "driver" to "org.postgresql.Driver"
        )
    }
    runList = "main"
}

jacoco {
    toolVersion = libs.versions.jacoco.get()
}

tasks.withType<Test> {
    useJUnitPlatform()
    environment("MODE", "test")
    finalizedBy("jacocoTestReport")
}

tasks.named("bootRun", JavaExec::class).configure {
    systemProperty("spring.ai.openai.api-key", System.getenv("OPENROUTER_API_KEY") ?: "")
    systemProperty("yaatraa.ai.enabled", "true")
    systemProperty("MODE", "local")
}

tasks.named<JacocoReport>("jacocoTestReport") {
    executionData(fileTree(layout.buildDirectory).include("jacoco/*.exec"))
    sourceSets(sourceSets.main.get())
    reports {
        xml.required = true
        html.required = true
    }
}

tasks.register("printCoverage") {
    group = "verification"
    description = "Print instruction coverage percentage from JaCoCo XML report"
    dependsOn("jacocoTestReport")
    doLast {
        val xmlReport = layout.buildDirectory.file("reports/jacoco/test/jacocoTestReport.xml").get().asFile
        if (!xmlReport.exists()) {
            println("JaCoCo Code Coverage: 0%")
            return@doLast
        }
        val dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance()
        dbf.setFeature("http://apache.org/xml/features/nonvalidating/load-dtd-grammar", false)
        dbf.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false)
        val doc = dbf.newDocumentBuilder().parse(xmlReport)
        doc.documentElement.normalize()
        val xpath = javax.xml.xpath.XPathFactory.newInstance().newXPath()
        val instructionNode =
            xpath.evaluate(
                "(//counter[@type='INSTRUCTION'])[last()]",
                doc,
                javax.xml.xpath.XPathConstants.NODE) as org.w3c.dom.Element
        val covered = instructionNode.getAttribute("covered").toDouble()
        val missed = instructionNode.getAttribute("missed").toDouble()
        val total = covered + missed
        if (total > 0) {
            val percentage = ((covered / total) * 100).toInt()
            println("Server Unit Test Code Coverage: $percentage%")
        } else {
            println("JaCoCo Code Coverage: 0%")
        }
    }
}

tasks.register<Exec>("installE2EDependencies") {
    workingDir("${project.file("e2e")}")
    commandLine("sh", "-c", "pnpm install --ignore-scripts")
    isIgnoreExitValue = false
}

tasks.register<Exec>("e2e") {
    group = "verification"
    description = "Run Playwright PM walkthrough E2E suite"
    dependsOn("bootJar", "installE2EDependencies")
    workingDir("${project.file("e2e")}")
    commandLine("sh", "-c", "pnpm exec playwright test")
    environment(
        mapOf(
            "BASE_URL" to (System.getenv("BASE_URL") ?: "http://localhost:8088"),
            "YAATRAA_ADMIN_EMAIL" to (System.getenv("YAATRAA_ADMIN_EMAIL") ?: "e2e-admin@test.com"),
            "YAATRAA_ADMIN_PASSWORD" to (System.getenv("YAATRAA_ADMIN_PASSWORD") ?: "E2eTestPass123!")
        )
    )
    isIgnoreExitValue = false
}
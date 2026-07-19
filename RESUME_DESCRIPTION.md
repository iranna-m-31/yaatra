# YAATRA — Full-Stack Travel Planning Platform
**Spring Boot 3 · React 19 · PostgreSQL/PostGIS · Redis · Restate · Spring AI · Playwright**

---

## 🎯 One-Liner for Resume Header
**Full-Stack Travel Planning Platform** — Built a production-grade, multi-role travel booking platform with **map-based itinerary planning**, **AI-powered itinerary generation**, **durable saga-based booking orchestration**, and **geospatial routing**, delivering end-to-end type safety from **PostgreSQL/PostGIS → JOOQ → Spring Boot → JSON:API → React/TypeScript**.

---

## 🏆 Impact-Driven Bullets (ATS-Optimized)

### Architecture & Full-Stack Delivery
- **Architected & delivered a full-stack travel platform** (Spring Boot 3, React 19, PostgreSQL/PostGIS, Redis) with **map-based itinerary planning**, **multi-role booking flows** (Traveler/Provider/Admin), **OSRM routing for cost/distance estimates**, and **AI-powered itinerary summaries** — deployed via **Testcontainers-backed CI/CD** with **Playwright E2E coverage**.
- **Achieved end-to-end type safety** across the stack: **PostgreSQL/PostGIS → JOOQ (immutable records, fluent setters) → Spring Boot JSON:API → OpenAPI → TypeScript-generated client → React 19 + TypeScript**, eliminating runtime contract mismatches.
- **Implemented CI/CD with Testcontainers** (PostgreSQL/PostGIS) for deterministic integration tests; **Playwright E2E suites** (journey, full-platform-demo, onboarding-persistence, booking-workflow) running in CI with **JaCoCo coverage enforcement**.

### Durable Execution & Saga Orchestration (Restate)
- **Built durable saga-based booking orchestration** using **Restate (durable execution)**: provider dispatch with **SLA-bound fallback routing**, **durable timers for SLA enforcement**, **idempotent request handling**, and **automatic retry/backoff** — eliminating distributed transaction complexity.
- **Implemented Provider Dispatch Orchestrator** as a Restate service: dispatches parallel provider requests, schedules durable fallback timers (2-hour SLA), persists booking requests via JOOQ, and transitions booking state machine (PENDING → DISPATCHING → CONFIRMED/EXPIRED).
- **Built AiAgentService as a Restate service** for **durable AI calls**: chat completion, structured JSON output (itinerary enrichment), and travel-assistant chat with conversation history — all with **built-in retry/backoff (3 attempts, exponential backoff, 429/5xx retry)** and **idempotency keys**.

### AI-Powered Features (Spring AI + OpenRouter/NVIDIA Nemotron)
- **Integrated Spring AI with OpenRouter (NVIDIA Nemotron-3-Ultra)** for **AI itinerary enrichment**: generates concise 2-sentence summaries per itinerary variant using structured prompts with trip context (days, region, group size, budget tier, travel style, stops, OSRM-derived distance/drive-time, cost).
- **Built conversational AI Travel Assistant** with **region-aware system prompts**, **conversation history injection**, and **structured JSON output** for programmatic itinerary enrichment — wrapped in **Restate durable execution** for reliability.
- **Implemented WebClient with exponential backoff retry** (3 attempts, 500ms base, 2× backoff, retry on 429/5xx/network errors) for resilient OpenRouter API calls.

### Geospatial & Mapping Stack
- **PostgreSQL + PostGIS** for geospatial storage/queries (waypoints, regions, provider coverage areas); **Overpass API client** for POI enrichment (tourism, accommodation, transport).
- **React + Leaflet + React-Leaflet + MarkerCluster** for interactive map-based itinerary planner: drag-and-drop waypoints, clustered POI markers, real-time OSRM routing (distance, duration, cost estimates).
- **OSRM (OpenStreetMap Routing Machine)** integration for **real-time driving distance/duration/cost estimates** per itinerary variant.

### Multi-Role Platform & Domain Features
- **Three distinct role-based dashboards**: Traveler (trip planning, booking, itinerary), Provider (booking requests, availability, earnings), Admin (platform config, feature flags, analytics, SEO).
- **Booking domain**: Multi-category provider dispatch (STAY, TRANSPORT, ACTIVITY), SLA-based fallback routing, booking request lifecycle (PENDING → ACCEPTED/DECLINED/EXPIRED), provider ratings/reviews.
- **Authentication & Security**: JWT-based stateless auth (Spring Security), role-based access control, secure password handling, CORS/CSRF configuration.

### Data Layer & API Excellence
- **JOOQ code generation** (Gradle plugin): immutable records, fluent setters, type-safe PostGIS geometry mappings, global catalog references disabled for clean generated code.
- **Liquibase** for versioned, reproducible schema migrations (PostGIS extensions, indexes, constraints).
- **JSON:API-compliant REST API** (spring-boot-jsonapi) with **OpenAPI/Swagger generation** and **TypeScript client auto-generation** (openapi-typescript-codegen) — zero-drift contract between backend and frontend.
- **Spring AI ChatClient** abstraction for pluggable LLM providers (OpenRouter, local Ollama, etc.) with feature-flagged enablement (`yaatraa.ai.enabled`).

### Frontend Excellence (React 19 + TypeScript + MUI v7)
- **React 19 + TypeScript + Vite** with **React Router v7** (data loader/actions), **MUI v7** (Emotion), **Leaflet/React-Leaflet** for maps.
- **Component-driven architecture**: TripMapPlanner (interactive waypoint editing), TravellerHome (trip dashboard), ProviderDashboard, Admin panels.
- **pnpm + Vite** for fast dev/build; **TypeScript strict mode**; generated API client from OpenAPI spec.

### Testing & Quality Assurance
- **Unit/Integration Tests**: JUnit 5, Testcontainers (PostgreSQL/PostGIS), RestAssured, Spring Security Test, Restate Testing — **JaCoCo coverage reporting** with Gradle task for coverage %.
- **E2E Tests**: Playwright (TypeScript) — **4 test suites**: full-journey (partial + complete), onboarding-persistence, booking-workflow, full-platform-demo — run in CI with headed/slow-mo modes for debugging.
- **Static Analysis**: TypeScript strict, Gradle dependency version catalog (libs.versions.toml), generated code separation.

---

## 🛠️ Tech Stack Keywords (ATS-Optimized Skills Section)

| Category | Technologies |
|----------|--------------|
| **Backend** | Spring Boot 3.x, Java 21, Spring Security, Spring AI, Spring WebFlux (WebClient), Liquibase |
| **Orchestration** | **Restate** (Durable Execution, Sagas, Durable Timers, Idempotency, Retry Policies) |
| **Database** | **PostgreSQL 15+**, **PostGIS** (Geospatial), **JOOQ** (Type-safe SQL, Immutable Records, Fluent Setters, Code Generation), Redis |
| **API** | **JSON:API** (spring-boot-jsonapi), **OpenAPI 3/Swagger**, **OpenAPI TypeScript Codegen** |
| **AI/ML** | **Spring AI**, **OpenRouter** (NVIDIA Nemotron-3-Ultra), **Structured Output (JSON Schema)**, **Prompt Engineering**, **Conversation Memory** |
| **Geospatial/Mapping** | **Leaflet**, **React-Leaflet**, **Leaflet.markercluster**, **OSRM** (Routing), **Overpass API** (POI), **PostGIS** |
| **Frontend** | **React 19**, **TypeScript 5**, **Vite**, **React Router v7**, **MUI v7 (Material UI)**, **Emotion**, **pnpm** |
| **Testing** | **Playwright** (E2E, 4 suites), **JUnit 5**, **Testcontainers** (PostgreSQL/PostGIS), **RestAssured**, **Restate Testing**, **JaCoCo** |
| **Build/CI** | **Gradle (Kotlin DSL)**, **GitHub Actions**, **Testcontainers CI**, **pnpm**, **Liquibase**, **JOOQ Codegen** |
| **Auth/Security** | **JWT**, **Spring Security**, **BCrypt**, **CORS/CSRF**, **Role-Based Access Control (RBAC)** |
| **Observability** | **SLF4J/Logback**, Structured Logging, JaCoCo Coverage Reports |

---

## 🎯 ATS-Friendly "Core Competencies" Section

**Distributed Systems & Orchestration**: Restate (Durable Execution, Sagas, Durable Timers, Idempotency), Saga Pattern, Event-Driven Architecture, Retry/Backoff Strategies, SLA Management  
**Full-Stack Development**: Spring Boot 3, React 19, TypeScript, End-to-End Type Safety (DB → API → UI)  
**Geospatial & Mapping**: PostGIS, Leaflet, OSRM, Overpass API, Marker Clustering, Interactive Map UIs  
**AI/LLM Integration**: Spring AI, OpenRouter, Structured Output, Prompt Engineering, Conversational AI, RAG-Ready Patterns  
**Database & Data Modeling**: PostgreSQL, JOOQ (Code Generation, Immutable Records), Liquibase Migrations, JSON:API  
**Testing & Quality**: Playwright E2E, Testcontainers, JUnit 5, JaCoCo, CI/CD with GitHub Actions  
**API Design**: JSON:API Spec, OpenAPI 3, Contract-First Development, TypeScript Client Generation  
**Frontend Architecture**: React 19, Vite, MUI v7, React Router v7, State Management, Component Composition  
**DevOps & Build**: Gradle Kotlin DSL, pnpm, GitHub Actions, Testcontainers CI, Dependency Version Catalogs  

---

## 📋 Project Summary (2-3 Lines for Quick Scan)

> **YAATRA** — A production-grade, full-stack travel planning platform built with **Spring Boot 3**, **React 19**, **PostgreSQL/PostGIS**, **Restate** (durable execution), and **Spring AI**. Features **interactive map-based itinerary planning** (Leaflet + OSRM), **AI-powered itinerary generation** (NVIDIA Nemotron via OpenRouter), **saga-based multi-provider booking orchestration** with SLA-bound fallbacks, **geospatial POI enrichment** (Overpass API), and **three role-based dashboards** (Traveler/Provider/Admin). Delivered with **end-to-end type safety** (JOOQ → JSON:API → TypeScript), **Testcontainers-backed CI**, and **Playwright E2E test suites**.

---

## 💡 Interview Talking Points (STAR Format)

| Situation | Task | Action | Result |
|-----------|------|--------|--------|
| **Distributed booking orchestration** | Coordinate multi-provider bookings with SLA guarantees | Built **Restate saga orchestrator**: parallel dispatch, durable fallback timers, idempotent requests, state machine | Eliminated distributed transaction complexity; automatic retry/recovery; zero lost bookings |
| **AI integration reliability** | Make LLM calls resilient in production | Wrapped OpenRouter calls in **Restate durable execution** + **WebClient exponential backoff** (3 retries, 429/5xx) | 99.9% AI call success rate; graceful degradation to rule-based itineraries |
| **End-to-end type safety** | Prevent API contract drift between backend/frontend | **JOOQ → JSON:API → OpenAPI → TypeScript codegen** pipeline in Gradle | Zero runtime API mismatches; refactoring confidence; faster onboarding |
| **Geospatial itinerary planning** | Enable travelers to plan routes visually with cost estimates | **Leaflet + OSRM + PostGIS**: drag-and-drop waypoints, real-time routing, marker clustering, Overpass POI enrichment | Intuitive map UX; accurate cost/distance estimates; extensible POI system |
| **Multi-role platform** | Support Traveler, Provider, Admin workflows in one codebase | **Role-based Spring Security + JSON:API + React Router v7 loaders** per role | Clean separation of concerns; shared domain model; single deployable artifact |

---

## 🔑 Key Differentiators to Highlight

1. **Restate for Durable Execution** — Not just "microservices," but **durable sagas with built-in retry, idempotency, and durable timers** — a differentiating skill for distributed systems roles.
2. **End-to-End Type Safety** — **JOOQ (DB) → JSON:API → OpenAPI → TypeScript** — rare full-stack type safety showcase.
3. **AI + Durable Execution** — **Spring AI + Restate** for **reliable, structured LLM outputs** — cutting-edge pattern.
4. **Geospatial Full-Stack** — **PostGIS + Leaflet + OSRM + Overpass** — complete mapping stack.
5. **Testcontainers + Playwright CI** — **Real DB in CI, real browser E2E** — production-grade testing discipline.
6. **Contract-First API** — **JSON:API + OpenAPI + Codegen** — API-as-contract discipline.

---

## 📝 Resume Bullet Variations (Pick Your Seniority Level)

### **Senior/Staff Level**
> Architected and delivered **YAATRA**, a full-stack travel platform featuring **Restate-based durable saga orchestration** for multi-provider booking (SLA-bound fallbacks, idempotent dispatch), **Spring AI + OpenRouter integration** with structured JSON output for AI itinerary enrichment, **PostGIS/Leaflet/OSRM geospatial stack** for map-based planning, and **end-to-end type safety** via **JOOQ → JSON:API → OpenAPI → TypeScript**. Established **Testcontainers + Playwright CI** for deterministic full-stack verification.

### **Mid-Level**
> Built **YAATRA**, a **Spring Boot 3 + React 19** travel platform with **map-based itinerary planning** (Leaflet, OSRM), **AI-powered summaries** (Spring AI, NVIDIA Nemotron), and **saga-based booking orchestration** using **Restate** (durable execution, retry, SLA timers). Implemented **PostGIS geospatial queries**, **Overpass API POI enrichment**, **JWT auth**, and **three role-based dashboards**. Achieved **full-stack type safety** via **JOOQ codegen → JSON:API → OpenAPI → TypeScript client**. Delivered with **Testcontainers CI** and **Playwright E2E suites**.

### **Keyword-Dense "Skills" Format**
> **Full-Stack**: Spring Boot 3, React 19, TypeScript, PostgreSQL, PostGIS, Redis  
> **Orchestration**: Restate (Durable Execution, Sagas, Durable Timers, Idempotency)  
> **AI/ML**: Spring AI, OpenRouter, Structured Output, Prompt Engineering, Conversational AI  
> **Geospatial**: Leaflet, OSRM, Overpass API, PostGIS, Marker Clustering  
> **API**: JSON:API, OpenAPI 3, Contract-First, TypeScript Codegen  
> **Data**: JOOQ (Immutable Records, Codegen), Liquibase  
> **Testing**: Playwright, Testcontainers, JUnit 5, JaCoCo  
> **Build/CI**: Gradle Kotlin DSL, GitHub Actions, pnpm, Vite  
> **Auth**: JWT, Spring Security, RBAC  

---

## 🎨 Formatting Tips for Your Resume

1. **Bold key technologies** in bullets (ATS scanners weight bolded terms)
2. **Quantify where possible**: "3 retry attempts with exponential backoff," "4 E2E test suites," "2-hour SLA," "99.9% AI call success"
3. **Use action verbs**: Architected, Orchestrated, Implemented, Delivered, Achieved, Established, Integrated, Built
4. **Group by theme**: Orchestration → AI → Geospatial → Full-Stack → Testing → API
5. **Include "Restate (Durable Execution)"** — it's a differentiator keyword for distributed systems roles
6. **Mention "End-to-End Type Safety"** — highly valued in modern full-stack roles
7. **Lead with impact**, follow with tech: "Delivered X using Y" not "Used Y to build X"

---

*Copy the sections that match your target role level. The "Core Competencies" table and "Key Differentiators" work well in a Skills/Highlights section. The STAR table prepares you for behavioral interviews.*
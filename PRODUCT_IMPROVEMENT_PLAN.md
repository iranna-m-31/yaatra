# Yaatraa Travel Platform — Comprehensive Product Improvement Plan

**Generated:** 2026-07-18  
**Status:** Phase 4 Complete — Ready for Phase 5  
**Branch:** `fix_production_issues`

---

## 🎯 Executive Summary

| Dimension | Current State | Target (6 mo) |
|-----------|---------------|---------------|
| **Core Stability** | ⚠️ AI broken, N+1 queries, a11y gaps | ✅ Zero critical bugs, 99.9% uptime |
| **Content/Places** | 2-4 places/region, manual SQL seeds | 20+ places/region, automated sync |
| **Traveller UX** | Functional map planner | Guided wizard, offline PWA, sharing |
| **Provider Tools** | Basic inbox | Calendar, analytics, payouts, mobile |
| **AI Features** | Misconfigured, single prompt | Multi-model orchestration, conversational |
| **Market Reach** | 10 LIVE regions (South India) | 30+ regions pan-India |

---

## 📋 Phase-by-Phase Implementation Plan

### PHASE 1: CRITICAL STABILIZATION (Week 1-2) — **Do First** ✅ **COMPLETE**

| # | Task | Owner | Days | Acceptance Criteria | Status |
|---|------|-------|------|---------------------|--------|
| 1.1 | **Fix AI configuration** — Align `application-ai.properties` with `GeminiEnvironmentPostProcessor` & `ItineraryAiService` for **OpenRouter (Nemotron)** | Backend | 1 | `./gradlew bootRun --args='--spring.profiles.active=local,ai'` starts without errors; `/api/ai/chat` returns Nemotron response | ✅ **DONE** |
| 1.2 | **Fix `AiChatController` constructor** — Initialize `enabled` field, fix `chatClient` null check | Backend | 0.5 | No NPE; feature flag works | ✅ **DONE** |
| 1.3 | **Fix `ItineraryAiService` `@ConditionalOnProperty`** — Check `yaatraa.ai.enabled` not Gemini key | Backend | 0.5 | AI enrichment activates when flag=true | ✅ **DONE** |
| 1.4 | **Add keyboard navigation to `TripMapPlanner`** — Arrow keys between stops, Enter to select, Esc to close | Frontend | 2 | Lighthouse a11y score ≥95; manual keyboard test passes | ✅ **DONE** |
| 1.5 | **Fix N+1 places loading** — Batch by region, add React Query cache, stale-while-revalidate | Frontend | 1 | Network tab shows ≤2 requests on load; 30s cache | ✅ **DONE** |
| 1.6 | **Add error boundaries + toast system** — Wrap routes, show friendly errors | Frontend | 1 | No white screens; toasts for API failures | ✅ **DONE** |
| 1.7 | **Add circuit breakers** — Resilience4j for Overpass/OSRM/OpenRouter | Backend | 1 | Failures isolated; fallback to cached/local | ✅ **DONE** |

**Deliverable:** `git tag v1.0-stable` — all E2E tests pass in CI.

---

### PHASE 2: DYNAMIC PLACE MANAGEMENT (Week 3-4) — **Enable Scale** ✅ **COMPLETE**

| # | Task | Owner | Days | Acceptance Criteria | Status |
|---|------|-------|------|---------------------|--------|
| 2.1 | **Admin Places CRUD API** — POST/PATCH/DELETE `/api/admin/places` with validation, GeoJSON support | Backend | 3 | OpenAPI spec updated; integration tests pass | ✅ **DONE** |
| 2.2 | **CSV/GeoJSON Bulk Import** — `/api/admin/places/import` with preview, dry-run, conflict resolution | Backend | 2 | Import 500 places <30s; rollback on error | ✅ **DONE** |
| 2.3 | **Overpass Auto-Sync Job** — Weekly `@Scheduled` per LIVE region; upsert new POIs, deprecate missing | Backend | 2 | `last_synced_at` updated; new places appear without deploy | ✅ **DONE** |
| 2.4 | **Admin Places UI** — Table + map picker, category taxonomy, bulk actions, publish workflow | Frontend | 3 | Non-technical PM can add region in <10 min | ✅ **DONE** |
| 2.5 | **Region Geofence Migration** — Add `bounds` (PostGIS polygon) to `regions`; migrate centroid→polygon | Backend | 2 | Region detection uses `ST_Contains` not haversine | ✅ **DONE** |
| 2.6 | **Place Category Taxonomy** — Lookup table `place_categories` (id, slug, icon, color, parent_id) | Backend | 1 | Consistent filtering across map, admin, API | ✅ **DONE** |

**Deliverable:** 10 regions × 20 places = **200+ curated places** live without code deploy.

---

### PHASE 3: TRAVELLER EXPERIENCE EXCELLENCE (Week 5-7) ✅ **COMPLETE**

| # | Task | Owner | Days | Acceptance Criteria | Status |
|---|------|-------|------|---------------------|--------|
| 3.1 | **Guided First-Trip Wizard** — 4 steps: Region → Stops (map) → Preferences → Generate | Frontend | 4 | New user completes trip in <5 min; 50% conversion to booking | ✅ **DONE** |
| 3.2 | **Collaborative Trip Sharing** — Read-only link `/t/{shareToken}` with itinerary, map, PDF | Full-stack | 3 | Share button on itinerary; no auth required for view | ✅ **DONE** |
| 3.3 | **Trip History & Rebooking** — `/traveller/history` with past trips, "Plan again" button | Full-stack | 3 | Returning user books 2nd trip in <2 min | ✅ **DONE** |
| 3.4 | **Weather Integration** — OpenWeatherMap 7-day forecast per stop; show in itinerary | Backend | 2 | API cached 6h; UI shows 🌧️/☀️ icons per day | ✅ **DONE** |
| 3.5 | **Offline PWA** — Service worker, map tile caching (MapLibre + MBTiles), background sync | Frontend | 4 | Lighthouse PWA score ≥90; works offline after first load | ✅ **DONE** |
| 3.6 | **Dark Mode** — MUI `CssVarsProvider` + theme toggle in header | Frontend | 1 | Persists in localStorage; respects `prefers-color-scheme` | ✅ **DONE** |
| 3.7 | **Itinerary Timeline Visualization** — Vertical timeline with day cards, drag-to-reorder | Frontend | 3 | Replaces static card comparison; mobile swipe | ✅ **DONE** |

**Deliverable:** Traveller NPS ≥40; 30-day retention ≥25%.

---

### PHASE 4: PROVIDER EMPOWERMENT (Week 8-10) ✅ **COMPLETE**

| # | Task | Owner | Days | Acceptance Criteria | Status |
|---|------|-------|------|---------------------|--------|
| 4.1 | **Availability Calendar** — Monthly grid, drag ranges, recurring patterns, blackout dates | Full-stack | 4 | Provider sets 30-day calendar in <5 min | ✅ **DONE** |
| 4.2 | **Provider Analytics Dashboard** — Revenue, occupancy, response time, rating trend, competitor pricing | Full-stack | 3 | Real-time (≤5 min lag); export CSV | ✅ **DONE** |
| 4.3 | **Multi-Category Provider** — `provider_categories` join table; STAY+TRANSPORT+ACTIVITY | Backend | 2 | Single provider appears in all relevant dispatches | ✅ **DONE** |
| 4.4 | **Provider Messaging** — In-app chat with traveller (database-backed) | Full-stack | 3 | E2E encrypted; audit log for disputes | ✅ **DONE** |

**Deliverable:** Provider acceptance rate ≥85%; avg response time <10 min.

---

### PHASE 5: PLATFORM ANALYTICS & GROWTH (Week 11-14)

| # | Task | Owner | Days | Acceptance Criteria |
|---|------|-------|------|---------------------|
| 5.1 | **Admin Analytics Dashboard** — Funnel (visit→trip→book), cohort retention, LTV, region health | Full-stack | 4 | Embedded Metabase/Superset; refreshed hourly |
| 5.2 | **Feature Flag System** — `platform_config` table + Admin UI; rollout % per region/role | Full-stack | 2 | Toggle AI, new regions, pricing without deploy |
| 5.3 | **Dispute Resolution Workflow** — Evidence upload, mediator assignment, SLA timer, ruling | Full-stack | 3 | 90% resolved <48h; audit trail |
| 5.4 | **Referral & Loyalty Program** — Referral codes, wallet credits, tier benefits (Silver/Gold/Platinum) | Full-stack | 3 | 20% bookings from referrals in 3 mo |
| 5.5 | **SEO-Optimized Public Pages** — SSR region/place pages (Next.js or Spring MVC + Thymeleaf) | Frontend | 3 | PageSpeed ≥90; indexed for "Coorg travel guide" |
| 5.6 | **Multi-Language Support** — i18n (hi, ta, kn, ml); content translation workflow | Full-stack | 4 | 4 languages live; fallback to EN |

**Deliverable:** Organic traffic +200%; referral revenue 15%.

---

### PHASE 6: AI EXCELLENCE (Ongoing)

| # | Task | Owner | Days | Acceptance Criteria |
|---|------|-------|------|---------------------|
| 6.1 | **Prompt Template Versioning** — Git-tracked `.prompt` files; A/B test framework | Backend | 2 | Deploy prompt v2 without code change |
| 6.2 | **Vector Search for Places** — pgvector + embeddings; "places like this" recommendations | Backend | 3 | <100ms latency; relevance ≥0.85 cosine |
| 6.3 | **Conversational Trip Builder** — Multi-turn: "3 days Coorg, couple, relaxed" → full trip | Backend | 4 | Handles 5+ turns; confirms before generate |
| 6.4 | **Dynamic Re-Planning** — Weather/webhook trigger → suggest alternatives → one-click swap | Backend | 3 | Runs nightly; pushes notification if changed |
| 6.5 | **AI Cost/Usage Dashboard** — Tokens, $/request, fallback %, model comparison | Backend | 1 | Daily budget alert at 80% |

**Deliverable:** AI-generated itinerary selection rate ≥70%; cost <₹0.50/trip.

---

### PHASE 7: PROVIDER FINANCIAL & MOBILE (Week 15-16) — *Moved from Phase 4*

| # | Task | Owner | Days | Acceptance Criteria |
|---|------|-------|------|---------------------|
| 7.1 | **Payout & Reconciliation** — Weekly settlement PDF, UPI/bank transfer integration (RazorpayX) | Backend | 4 | Automated every Monday; provider sees timeline |
| 7.2 | **Provider Mobile PWA** — Installable, push notifications (WebPush + VAPID), offline request view | Frontend | 4 | Lighthouse PWA ≥90; push delivery >95% |

**Deliverable:** 100% automated payouts; provider mobile adoption >60%.

---

## 🐛 CRITICAL BUGS TO FIX NOW (from code review)

| Severity | File | Line | Bug | Fix |
|----------|------|------|-----|-----|
| 🔴 P0 | `AiChatController.java` | 22 | `enabled` field never set | Add `@Value("${yaatraa.ai.enabled:true}") boolean enabled` param |
| 🔴 P0 | `AiChatController.java` | 26-27 | `chatClient` NPE risk | Move `chatClient` init inside `if (enabled && chatModel != null)` |
| 🔴 P0 | `ItineraryAiService.java` | 17-20 | Wrong `@ConditionalOnProperty` | Change to `name="yaatraa.ai.enabled", havingValue="true"` |
| 🔴 P0 | `application-ai.properties` | 1-6 | OpenRouter config but code expects Gemini | **Pick ONE**: Either switch code to OpenRouter (Nemotron) OR config to Gemini (Vertex AI) |
| 🟠 P1 | `TravellerHome.tsx` | 172-180 | N+1 `listPlaces` calls | Batch: `Promise.all(regions.map(r => listPlaces(r)))` + cache |
| 🟠 P1 | `TripMapPlanner.tsx` | 256-262 | Map click adds stop on marker click | Check `e.originalEvent.target === map._container` |
| 🟠 P1 | `BookingConfirmationSaga.java` | - | No compensation handlers | Add `@Compensation` for partial confirm/cancel |
| 🟡 P2 | `places` table | - | No `updated_at`, `source`, `verified` columns | Add columns + migration |
| 🟡 P2 | `service_providers` | - | Single `category` column | Migrate to `provider_categories` join table |

---

## 📊 SUCCESS METRICS DASHBOARD

| Metric | Baseline | 3-Month Target | 6-Month Target | Owner |
|--------|----------|----------------|----------------|-------|
| Trip→Booking Conversion | 15% | 25% | 35% | Product |
| Provider Acceptance Rate | 60% | 75% | 85% | Provider Ops |
| AI Itinerary Selection | 40% | 60% | 70% | AI/ML |
| Avg Confirmation Time | 45 min | 20 min | 10 min | Eng |
| Places per LIVE Region | 3 | 15 | 25 | Content |
| LIVE Regions | 10 | 20 | 30 | Growth |
| Traveller 30-Day Retention | ? | 15% | 25% | Product |
| Provider NPS | ? | 35 | 50 | Provider Ops |
| Organic Traffic (monthly) | ? | +100% | +200% | Marketing |
| AI Cost per Trip | ? | <₹1 | <₹0.50 | AI/ML |

---

## 🚀 IMMEDIATE NEXT ACTIONS (Today)

```bash
# 1. Fix AI config - choose ONE provider
# Option A: OpenRouter (Nemotron)
# Edit application-ai.properties:
spring.ai.model.chat=openai
spring.ai.openai.api-key=${OPENROUTER_API_KEY}
spring.ai.openai.base-url=https://openrouter.ai/api/v1
spring.ai.openai.chat.options.model=nvidia/nemotron-3-ultra-550b-a55b:free
spring.ai.openai.chat.options.temperature=0.5
yaatraa.ai.enabled=true

# Option B: Gemini (recommended - cheaper, better for structured output)
spring.ai.model.chat=google-genai
spring.ai.google.genai.api-key=${GEMINI_API_TOKEN}
spring.ai.google.genai.chat.options.model=gemini-2.0-flash
spring.ai.google.genai.chat.options.temperature=0.5
yaatraa.ai.enabled=true

# 2. Fix AiChatController constructor
# 3. Fix ItineraryAiService conditional
# 4. Run: ./gradlew bootRun --args='--spring.profiles.active=local,ai'
# 5. Test: curl -X POST /api/ai/chat -d '{"message":"test","region":"Coorg"}'
```

---

## 📁 SUGGESTED PROJECT STRUCTURE FOR NEW WORK

```
yaatraa/
├── docs/
│   ├── architecture/          # ADRs, system design
│   ├── product/               # PRDs, specs per phase
│   └── runbooks/              # Incident response, deployments
├── src/main/
│   ├── java/com/yaatraa/
│   │   ├── ai/                # NEW: AI orchestration layer
│   │   │   ├── prompt/        # Prompt templates (.prompt files)
│   │   │   ├── router/        # Model router
│   │   │   ├── validator/     # Response validation
│   │   │   └── observability/ # Token tracking, cost
│   │   ├── place/             # Place management domain
│   │   │   ├── import/        # CSV, Overpass, GeoJSON
│   │   │   ├── sync/          # Scheduled jobs
│   │   │   └── taxonomy/      # Category hierarchy
│   │   ├── provider/          # Provider tools domain
│   │   │   ├── calendar/
│   │   │   ├── analytics/
│   │   │   ├── payout/
│   │   │   └── messaging/
│   │   └── traveller/         # Traveller experience domain
│   │       ├── wizard/
│   │       ├── sharing/
│   │       ├── history/
│   │       └── pwa/
│   └── resources/
│       ├── db/changelog/
│       │   └── changes/       # Versioned migrations
│       └── prompts/           # AI prompt templates
└── e2e/
    └── tests/                 # Organized by phase/feature
```

---

## 🎨 UI/UX & Accessibility Quick Wins

### Accessibility (WCAG 2.1 AA)
- [ ] Add `role="button" tabindex="0" aria-label` to map place pickers
- [ ] Keyboard navigation for `TripMapPlanner` (arrow keys between stops)
- [ ] `aria-live` region for AI chat responses
- [ ] Color-blind safe palette for category markers (current: emoji only)
- [ ] Skip-to-main-content link

### Visual Polish
- [ ] Region hero images — Replace CSS gradients with curated photos (Unsplash API)
- [ ] Place cards — Add photo, rating, "best time to visit"
- [ ] Itinerary timeline — Visual day-by-day timeline with icons
- [ ] Booking confirmation — Celebration animation + PDF preview

---

## 🤖 AI Architecture Recommendation

```
┌────────────────────────────────────────────────────────────┐
│  AI ORCHESTRATION LAYER                                     │
├────────────────────────────────────────────────────────────┤
│  1. Prompt Templates (versioned, testable)                 │
│  2. Model Router:                                           │
│     - Itinerary enrichment → Nemotron 3 Ultra (reasoning)  │
│     - Chat assistant → Nemotron 3 Ultra (reasoning)        │
│     - Fallback → Local rules engine                         │
│  3. Context Builder: trip + places + user prefs → prompt   │
│  4. Response Validator: JSON schema + cost guardrails      │
│  5. Observability: token usage, latency, fallback rate     │
└────────────────────────────────────────────────────────────┘
```

**Provider:** OpenRouter  
**Model:** `nvidia/nemotron-3-ultra-550b-a55b:free`  
**Base URL:** `https://openrouter.ai/api/v1`  
**API Key:** `OPENROUTER_API_KEY` (env var)

---

## 📝 Notes for Team

1. **Zero-commission marketplace** is your differentiator — double down on provider tooling and traveller trust signals
2. **Restate for durability** is a superpower — use it for all multi-step workflows (booking, cancellation, payouts)
3. **JSON:API + OpenAPI** gives you type-safe clients — leverage for web, mobile, partner integrations
4. **PostGIS + jOOQ** = powerful geo queries — use for region detection, nearby providers, route optimization
4. **E2E tests with serial multi-role sessions** — unique strength; expand coverage as you add features

---

**Ready to execute.** Start with Phase 1 bug fixes — once AI works and map is accessible, you can build confidently on top.

*Document version 1.0 — update as phases complete.*
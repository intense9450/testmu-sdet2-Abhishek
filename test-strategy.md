# Test Strategy — TestMu SDET-2

## Coverage Rationale

### What I Chose to Cover and Why

**UI Tests (Selenium + POM)**
- Login flow: highest-impact path; broken login = zero access to the product
- Dashboard smoke: first thing users see post-login; validates session + routing
- Form validation: most common source of user-reported bugs; data-driven to cover edge cases cheaply
- Cross-browser: at minimum Chrome + Firefox, since both have meaningful user share

**API Tests (REST Assured)**
- CRUD on `/users`: the fundamental resource lifecycle; tests create, read, update (PUT + PATCH), and delete
- Auth flows: register + login success and failure; token issuance and validity
- Schema validation: catches unannounced contract breaks that don't show up in status codes
- Response-time assertions: SLA enforcement; 3s threshold flags regressions early
- 4xx/5xx error handling: ensures the API fails gracefully and returns machine-readable errors

**Integration Tests**
- API-create → UI-assert: validates the full stack end-to-end; catches DB/cache/rendering gaps that pure unit tests miss
- Auth token lifecycle: ensures token returned by API is usable across layers

### Coverage I Would Add Next
- BDD specs (Cucumber) for business stakeholder alignment
- Database-layer assertions (JDBC) to confirm persistence beyond API responses
- Visual regression snapshots (Percy/Applitools) for UI regressions
- Contract tests (Pact.io) to prevent API consumer/provider drift
- Load tests (Gatling) to establish performance baselines before releases

---

## Top 3 Risks Flagged to the Team

### Risk 1 — No Shared Selector Strategy
**Impact:** HIGH  
Tests break on every CSS/DOM refactor. The framework enforces `data-testid` locators in page objects, but if developers don't add `data-testid` attributes, tests fall back to brittle selectors.  
**Mitigation:** Add `data-testid` to the frontend coding standard. Block PRs that remove existing test IDs.

### Risk 2 — Test Flakiness from Timing Issues
**Impact:** HIGH  
UI tests that rely on `Thread.sleep()` or too-short explicit waits fail intermittently and erode trust in the suite.  
**Mitigation:** All waits in this framework are config-driven explicit waits via `WaitUtils`. `RetryAnalyzer` catches transient flakes. Flaky tests must be flagged immediately and quarantined, not left to pollute the baseline.

### Risk 3 — API Contract Drift
**Impact:** MEDIUM  
JSON schema validation catches structural breaks, but subtle semantic changes (field meaning, enum value additions) pass silently.  
**Mitigation:** Adopt consumer-driven contract testing (Pact.io). Every API consumer registers its expectations; the provider must not break them. Integrate into CI so contract violations block the API team's PRs.

---

## Improvement Plan

| Sprint | Action |
|---|---|
| Sprint 1 | Add `data-testid` to all interactive elements (with dev team) |
| Sprint 2 | Introduce Pact.io contracts for top-3 API consumers |
| Sprint 3 | Build flakiness dashboard (pass-rate trending by test) |
| Sprint 4 | Add Gatling load tests for critical API endpoints |
| Sprint 5 | Integrate visual regression with Percy on login + dashboard |

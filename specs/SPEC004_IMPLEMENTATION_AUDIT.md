# SPEC-004 Implementation Audit

**Audit date:** 2026-12-19

**Scope:** Read-only repository audit for the SPEC-004 change. No application code was modified.

## 1. Executive Result

SPEC-004 is **not implemented**. The specification, plan, data model, OpenAPI contract, and task backlog were updated and saved, but the implementation tasks T037-T056 remain unchecked. The running application exposes only existing or partial functionality.

The repository has:

- One Spring Boot backend project: `backend/`
- One React/Vite frontend project: `frontend/`
- One active frontend entry point: `frontend/src/main.jsx`
- One active backend entry point: `backend/src/main/java/com/skillbridge/tracker/SkillGapTrackerApplication.java`
- No duplicate React `package.json` project
- No source-code changes for SPEC-004 implementation

## 2. Project and Entry-Point Locations

| Area | Actual location | Evidence |
|---|---|---|
| Spring Boot backend | `backend/` | `backend/pom.xml`; Spring Boot parent, Java 17, Web/JPA/H2 dependencies |
| Backend entry point | `backend/src/main/java/com/skillbridge/tracker/SkillGapTrackerApplication.java` | `@SpringBootApplication` and `main()` calling `SpringApplication.run(...)` |
| React frontend | `frontend/` | `frontend/package.json`; React/Vite scripts and dependencies |
| React entry point | `frontend/src/main.jsx` | `createRoot(document.getElement...)`; renders `App.jsx` through `BrowserRouter` |
| React application root | `frontend/src/App.jsx` | Defines dashboard, employees, skills, roles, gap, and learning routes |
| Vite port/proxy | `frontend/vite.config.js` | Frontend port `5173`; `/api` proxied to `http://localhost:8080` |
| Backend port | `backend/src/main/resources/application.properties` | `server.port=8080`; H2 file database at `./data/skillbridge` |

## 3. SDD Artifact Locations

- Feature specification: `specs/001-skill-gap-tracker/spec.md`
- Implementation plan: `specs/001-skill-gap-tracker/plan.md`
- Data model: `specs/001-skill-gap-tracker/data-model.md`
- OpenAPI contract: `specs/001-skill-gap-tracker/contracts/openapi.yaml`
- Current implementation tasks: `specs/001-skill-gap-tracker/tasks.md`
- Research: `specs/001-skill-gap-tracker/research.md`
- Quickstart: `specs/001-skill-gap-tracker/quickstart.md`
- Checklist: `specs/001-skill-gap-tracker/checklists/requirements.md`
- Change log: `specs/SPEC_CHANGELOG.md`
- Active feature directory: `specs/001-skill-gap-tracker` from `.specify/feature.json`

SPEC-004 requirements are in `spec.md` under the SPEC-004 change addendum and functional requirement IDs:

- Dashboard: `SPEC-004-FR-DASH-001` through `SPEC-004-FR-DASH-011`
- Learning: `SPEC-004-FR-LEARN-001` through `SPEC-004-FR-LEARN-015`
- Required role skills: `SPEC-004-FR-ROLE-001` through `SPEC-004-FR-ROLE-011`

## 4. Task Completion State

All SPEC-004 tasks T037-T056 are marked `[ ]`/unchecked in `specs/001-skill-gap-tracker/tasks.md`.

Examples:

- T037-T039 dashboard
- T040-T046 learning
- T047-T049 required role skills
- T050-T052 test generation
- T053-T056 verification/change management

The change log records SPEC-004 at versions 1.8 and 1.9 as specification/planning only. It does not contain a completed implementation entry.

## 5. Git and Generated-File State

The Git working tree currently reports:

- Modified: `backend/data/skillbridge.mv.db`
- Modified: SDD specification, plan, data model, contract, checklist, quickstart, research, tasks, and `specs/SPEC_CHANGELOG.md`
- No modified frontend source files
- No modified backend application source files
- No untracked implementation source files

Generated/saved artifacts found:

- SDD/specification artifacts under `specs/001-skill-gap-tracker/`
- SPEC-004 tasks and change log
- H2 database file `backend/data/skillbridge.mv.db`
- Existing generated coverage directories under `frontend/coverage/`
- Existing test/source artifacts from earlier SPEC-003 or baseline implementation

The SPEC-004 planning artifacts were saved. No SPEC-004 implementation regeneration is present in frontend or backend source.

## 6. Feature Audit

The following classifications are source-based. A feature marked missing is not treated as implemented even when a partial or adjacent UI/API exists.

### A. Target Roles

| Requirement ID | Expected behavior | Actual implementation | Missing React component | Missing backend API | File path | Root cause | Required correction |
|---|---|---|---|---|---|---|---|
| SPEC-004-FR-ROLE-001 | Every target role provides Manage Required Skills. | Roles table lists only role name/status/count and has no action. | Dedicated Manage Required Skills action/component | No dedicated required-skill action needed if same existing API; dedicated API still missing | `frontend/src/pages/RolesPage.jsx`; `frontend/src/App.jsx` | Roles UI only implements role creation/listing | Add per-role action and open dedicated required-skill manager |
| SPEC-004-FR-ROLE-002 | Load selectable skills and existing role assignments. | Roles page loads roles only; it never loads `/api/skills` or existing pair records into a manager. | Catalogue/assignment loader and manager table/modal | No explicit role-required-skill GET collection | `frontend/src/pages/RolesPage.jsx`; `backend/src/main/java/com/skillbridge/tracker/controller/TargetRoleController.java` | UI has no skill catalogue integration; backend exposes only nested role creation/update | Add `/api/target-roles/{roleId}/required-skills` GET and React state/loading |
| SPEC-004-FR-ROLE-003 | Select required proficiency 1 through 5. | Role creation accepts only nested `requiredSkills`; no 1-5 dedicated selector exists. | Required-level selector and save form | No POST required-skill pair endpoint | `frontend/src/pages/RolesPage.jsx`; `backend/src/main/java/com/skillbridge/tracker/controller/TargetRoleController.java` | SPEC-004 required-skill CRUD was not added | Add POST pair endpoint and 1-5 select/input validation |
| SPEC-004-FR-ROLE-004 | Support multiple required skills. | A role entity/repository model supports a set, and role create/update can submit nested requirements. | Dedicated multi-skill assignment controls | Dedicated POST/GET collection is missing | `backend/src/main/java/com/skillbridge/tracker/entity/TargetRole.java`; `backend/src/main/java/com/skillbridge/tracker/service/TargetRoleService.java`; `frontend/src/pages/RolesPage.jsx` | Management is only available in general role create/update payload | Add independent add/remove operations to support pair management |
| SPEC-004-FR-ROLE-005 | Authorized users can update required proficiency. | No dedicated required-skill update UI/API. Nested role update can replace the full set, but it is not pair update behavior. | Update control for existing assignment | PUT `/api/target-roles/{roleId}/required-skills/{skillId}` | `backend/src/main/java/com/skillbridge/tracker/controller/TargetRoleController.java`; `frontend/src/pages/RolesPage.jsx` | T047 and T048 are unimplemented | Add pair PUT and UI update action |
| SPEC-004-FR-ROLE-006 | Authorized users can remove required skills. | No remove action for an individual role-skill pair. | Remove Required Skill button/confirmation | DELETE `/api/target-roles/{roleId}/required-skills/{skillId}` | `backend/src/main/java/com/skillbridge/tracker/controller/TargetRoleController.java`; `frontend/src/pages/RolesPage.jsx` | T047/T048 remain incomplete | Add pair DELETE and UI confirmation |
| SPEC-004-FR-ROLE-007 | Reject duplicate role-skill pairs. | Service nested construction may prevent duplicates by set behavior, but no explicit pair conflict API or 409 contract implementation exists. | Duplicate submit feedback | Explicit POST pair duplicate/409 behavior | `backend/src/main/java/com/skillbridge/tracker/service/TargetRoleService.java`; `backend/src/main/java/com/skillbridge/tracker/repository/RoleRequiredSkillRepository.java` | No dedicated pair repository query/endpoint | Add pair lookup and 409 duplicate rejection |
| SPEC-004-FR-ROLE-008 | Required skills persist across restart. | Existing `RoleRequiredSkill` entity and nested role persistence exist, but the dedicated CRUD and independent persistence path do not. | No dedicated UI; persistence is backend concern | Dedicated pair CRUD needed | `backend/src/main/java/com/skillbridge/tracker/entity/RoleRequiredSkill.java`; `backend/src/main/java/com/skillbridge/tracker/controller/TargetRoleController.java` | SPEC-004 pair CRUD not implemented | Persist pair entity through dedicated POST/PUT/DELETE and add restart tests |
| SPEC-004-FR-ROLE-009 | Target Role Details display required skills/levels. | Roles table only shows count; no details view or level display. | Role details panel/modal with level column | Existing GET role response contains nested skills, but no dedicated pair details required | `frontend/src/pages/RolesPage.jsx`; `backend/src/main/java/com/skillbridge/tracker/dto/TargetRoleDtos.java` | UI does not render pair names/levels | Add details view rendering `skillName` and `requiredLevel` |
| SPEC-004-FR-ROLE-010 | Gap Analysis uses persisted required skills. | Gap service reads `role.getRequiredSkills()`, so persisted nested records are used for existing gap calculations. | No missing React component; GapPage exists | Existing gap API | `backend/src/main/java/com/skillbridge/tracker/service/SkillGapService.java`; `frontend/src/pages/GapPage.jsx` | Partial baseline behavior exists; dedicated add/update/remove is not connected | Preserve gap formula while exposing dedicated pair CRUD and recalculation tests |
| SPEC-004-FR-ROLE-011 | Dashboard uses persisted required skills. | Dashboard calls `SkillGapService`, which reads role requirements. | No missing component for formula; dashboard exists partially | Existing dashboard GET | `backend/src/main/java/com/skillbridge/tracker/service/DashboardService.java`; `backend/src/main/java/com/skillbridge/tracker/service/SkillGapService.java` | Partial baseline behavior; dedicated pair changes do not have SPEC-004 management/UI | Reuse shared gap formula after dedicated pair CRUD |

### B. Learning Recommendations

| Requirement ID | Expected behavior | Actual implementation | Missing React component | Missing backend API | File path | Root cause | Required correction |
|---|---|---|---|---|---|---|---|
| SPEC-004-FR-LEARN-001 | Create, view, edit, and delete learning resources. | Backend GET list and POST create exist; no view-by-ID, PUT, or DELETE. Frontend has no resource management controls. | Learning Resource management panel with add/edit/view/delete | GET `/learning-resources/{resourceId}`, PUT, DELETE | `backend/src/main/java/com/skillbridge/tracker/controller/LearningController.java`; `frontend/src/pages/LearningPage.jsx`; `frontend/src/api/api.js` | T040-T042 are unchecked; implementation has only list/create | Add resource DTO/entity fields and full CRUD routes/UI |
| SPEC-004-FR-LEARN-002 | Unique Course ID, title, description, associated skills, optional URL/duration. | Entity/DTO lack `courseId` and `durationHours`; URL is required; provider is required; description is optional. | Course ID/title/description/URL/duration fields | Resource POST/PUT contract fields | `backend/src/main/java/com/skillbridge/tracker/entity/LearningResource.java`; `backend/src/main/java/com/skillbridge/tracker/dto/LearningDtos.java`; `frontend/src/pages/LearningPage.jsx` | SPEC-004 entity/DTO update was skipped | Add fields, unique constraint, optional validation, and CRUD DTO |
| SPEC-004-FR-LEARN-003 | Associate one or more technical skills. | Baseline POST resource supports `skillIds` and entity has a many-to-many set. | Resource skill multi-select | Existing create association; missing update/delete resource associations | `backend/src/main/java/com/skillbridge/tracker/service/LearningService.java`; `frontend/src/pages/LearningPage.jsx` | Baseline association exists but resource CRUD/UI does not | Add reusable association updates on create/update and skill selection UI |
| SPEC-004-FR-LEARN-004 | Generate recommendations from employee skill-gap records. | Recommendations calculate role gaps and matching resources. | Gap/recommendation view exists partially | Existing recommendation GET | `backend/src/main/java/com/skillbridge/tracker/service/LearningService.java`; `frontend/src/pages/LearningPage.jsx` | Baseline implementation is present but SPEC-004 acceptance and tests are incomplete | Retain gap-based calculation and add SPEC-004 traceability/tests |
| SPEC-004-FR-LEARN-005 | Recommend only when current proficiency is below required. | `LearningService` uses `gap = required-current`; it skips gap zero and includes missing as zero. | No missing component for filtering | Existing recommendation GET | `backend/src/main/java/com/skillbridge/tracker/service/LearningService.java` | Implemented in partial source | Add validation tests and ensure equal/higher resources are excluded |
| SPEC-004-FR-LEARN-006 | Recommendations show title, skill, gap, description, status, actions. | Table shows skill, gap, course title/link, status, and actions; it does not show course description and status/action rules are incomplete. | Enhanced recommendation card/table with description/status-specific actions | Existing recommendation response includes resource description, but UI does not render it | `frontend/src/pages/LearningPage.jsx`; `backend/src/main/java/com/skillbridge/tracker/dto/LearningDtos.java` | UI was not upgraded for SPEC-004 presentation | Render description and status-specific actions |
| SPEC-004-FR-LEARN-007 | NOT_STARTED shows Start Learning. | UI always shows `Start` and `Complete` for every status and labels Start instead of exact Start Learning. | Status-specific recommendation action component | Existing progress update generic PUT | `frontend/src/pages/LearningPage.jsx`; `backend/src/main/java/com/skillbridge/tracker/controller/LearningController.java` | Status/action rules absent | Render exact Start Learning only for NOT_STARTED |
| SPEC-004-FR-LEARN-008 | Start changes NOT_STARTED to IN_PROGRESS. | Generic PUT accepts status; backend sets IN_PROGRESS but does not enforce allowed source status. | Exact Start Learning action | Dedicated start endpoint or enforced transition | `backend/src/main/java/com/skillbridge/tracker/service/LearningService.java`; `backend/src/main/java/com/skillbridge/tracker/controller/LearningController.java` | No lifecycle validation | Implement NOT_STARTED-only transition and repeated-action handling |
| SPEC-004-FR-LEARN-009 | IN_PROGRESS shows Complete Learning. | UI always shows both actions; no status-specific Complete rule. | Status-specific Complete action | Existing progress PUT only | `frontend/src/pages/LearningPage.jsx` | UI/status lifecycle not implemented | Show exact Complete Learning only for IN_PROGRESS |
| SPEC-004-FR-LEARN-010 | Complete changes IN_PROGRESS to COMPLETED. | Generic PUT can set COMPLETED from any status and never validates source. | Status-specific completion | Dedicated complete endpoint or enforced transition | `backend/src/main/java/com/skillbridge/tracker/service/LearningService.java` | Invalid transitions allowed | Add IN_PROGRESS-only completion validation |
| SPEC-004-FR-LEARN-011 | Status/dates persist across restart. | JPA progress entity and H2 persistence exist; completion/start dates are stored. | No missing component | Existing progress APIs use persistence | `backend/src/main/java/com/skillbridge/tracker/entity/EmployeeLearningProgress.java`; `backend/src/main/java/com/skillbridge/tracker/service/LearningService.java` | Persistence exists; lifecycle transitions/tests do not meet SPEC-004 | Add restart continuity and lifecycle tests |
| SPEC-004-FR-LEARN-012 | Completion percentage = completed/tracked*100. | No completion percentage field or UI calculation. | Completion percentage indicator | Progress summary/DTO percentage API or frontend calculation | `frontend/src/pages/LearningPage.jsx`; `backend/src/main/java/com/skillbridge/tracker/dto/LearningDtos.java`; `backend/src/main/java/com/skillbridge/tracker/service/LearningService.java` | T046 not implemented | Calculate with divide-by-zero guard and 0/partial/100 tests |
| SPEC-004-FR-LEARN-013 | Prevent duplicate progress records. | Database and repository pair lookup are present; create returns 409 if pair exists. | Clear duplicate-action feedback | Existing POST plus repository lookup | `backend/src/main/java/com/skillbridge/tracker/repository/EmployeeLearningProgressRepository.java`; `backend/src/main/java/com/skillbridge/tracker/service/LearningService.java` | Partially implemented baseline | Retain and test restart/duplicate behavior |
| SPEC-004-FR-LEARN-014 | COMPLETED remains completed after refresh/restart. | Status is persisted, but generic progress PUT can overwrite it. | Terminal COMPLETED status UI | Lifecycle enforcement on PUT/start/complete | `backend/src/main/java/com/skillbridge/tracker/service/LearningService.java`; `frontend/src/pages/LearningPage.jsx` | No terminal-state guard | Reject repeated completion or return existing terminal record |
| SPEC-004-FR-LEARN-015 | Reject invalid/repeated transitions with clear messages. | Generic status PUT accepts CANCELED and arbitrary transitions; repeated repeated actions have no lifecycle guard. | Clear status/action/error UI | Explicit transition validation or endpoints | `backend/src/main/java/com/skillbridge/tracker/service/LearningService.java`; `frontend/src/pages/LearningPage.jsx` | T044/T045 missing | Implement allowed-transition state machine and clear 400/409 responses |

### C. Employee Readiness Dashboard

| Requirement ID | Expected behavior | Actual implementation | Missing React component | Missing backend API | File path | Root cause | Required correction |
|---|---|---|---|---|---|---|---|
| SPEC-004-FR-DASH-001 | Target Role dropdown from `/api/target-roles`. | Dashboard uses a manual `Role ID` text input; no role dropdown. | Role dropdown using `roleApi.list()` | Existing `/api/target-roles` is sufficient | `frontend/src/pages/DashboardPage.jsx`; `frontend/src/api/api.js` | T038 not implemented | Replace text input with dropdown populated from backend |
| SPEC-004-FR-DASH-002 | Exact label “Minimum Readiness (%)”. | Label is `"Minimum readiness"` and placeholder `"Minimum %"`. | Exact label/control | No backend label concern | `frontend/src/pages/DashboardPage.jsx` | UI text differs from requirement | Set exact label and visible text |
| SPEC-004-FR-DASH-003 | Exact label “Maximum Readiness (%)”. | Label is `"Maximum readiness"` and placeholder `"Maximum %"`. | Exact label/control | No backend label concern | `frontend/src/pages/DashboardPage.jsx` | UI text differs from requirement | Set exact label and visible text |
| SPEC-004-FR-DASH-004 | Integer filters from 0 through 100. | HTML input sets range attributes, but blank and numeric strings are not fully validated; no explicit integer validation or no-request guard. | Client validation UI | Backend validates numeric range but not integer syntax explicitly | `frontend/src/pages/DashboardPage.jsx`; `backend/src/main/java/com/skillbridge/tracker/controller/DashboardController.java` | T039 not implemented | Reject blanks/decimals/out-of-range and send no request |
| SPEC-004-FR-DASH-005 | Minimum defaults to 0. | Frontend state starts `''`; backend parameters are nullable and service does not normalize omitted minimum to 0. | Default state/control | Backend default normalization | `frontend/src/pages/DashboardPage.jsx`; `backend/src/main/java/com/skillbridge/tracker/controller/DashboardController.java` | Dashboard contract omitted defaults | Initialize frontend `0`; backend default or normalize to 0 |
| SPEC-004-FR-DASH-006 | Maximum defaults to 100. | Frontend state starts `''`; backend parameters are nullable and service does not normalize omitted maximum to 100. | Default state/control | Backend default normalization | `frontend/src/pages/DashboardPage.jsx`; `backend/src/main/java/com/skillbridge/tracker/controller/DashboardController.java` | Dashboard contract omitted defaults | Initialize frontend `100`; backend default or normalize to 100 |
| SPEC-004-FR-DASH-007 | Apply sends role/range and filters rows. | Apply exists and sends params, but role is manual ID and range sends blank or partial values. | Improved Apply flow | Existing GET; backend range filter is partial | `frontend/src/pages/DashboardPage.jsx`; `backend/src/main/java/com/skillbridge/tracker/controller/DashboardController.java`; `backend/src/main/java/com/skillbridge/tracker/service/DashboardService.java` | T037-T039 missing | Validate and send `roleId`, `minimumPercentage`, `maximumPercentage` |
| SPEC-004-FR-DASH-008 | Rows show employee, role, readiness, gap count. | Table shows required columns plus learning counts. | Existing table needs no new component, but role dropdown is missing | Existing dashboard response | `frontend/src/pages/DashboardPage.jsx`; `backend/src/main/java/com/skillbridge/tracker/service/DashboardService.java` | Partial implementation is present | Preserve required fields and validate via SPEC-004 tests |
| SPEC-004-FR-DASH-009 | Reset Filters. | No Reset button and no reset state function. | Reset Filters button | No backend reset operation | `frontend/src/pages/DashboardPage.jsx` | T038/T039 missing | Reset role to blank and readiness to 0/100, then reload |
| SPEC-004-FR-DASH-010 | Display explicit no-match message. | Generic “No readiness records match the current filters.” is present, but no distinct loading/error/no-match state handling and initial load is conflated. | Loading/no-match/API-error states | Existing response 200; no-match is frontend data handling | `frontend/src/pages/DashboardPage.jsx` | T038 incomplete | Add loading/error/no-match distinct states |
| SPEC-004-FR-DASH-011 | Minimum must not exceed maximum. | Backend service rejects this if both are non-null; frontend sends no explicit validation and no API-request guard. | Client range validation | Backend range validation should be enforced before service | `frontend/src/pages/DashboardPage.jsx`; `backend/src/main/java/com/skillbridge/tracker/controller/DashboardController.java` | T039 not implemented; controller relies partly on service | Frontend reject reversed range; backend reject before query and keep 50/50 valid |

## 7. Mock Data and API Verification

### Runtime frontend mock data

No runtime frontend mock data was found in `frontend/src/pages/` or `frontend/src/api/`. Production pages call Axios-backed API services.

Vitest files do mock `../api/api`, but mocks are test-only. They do not prove a missing or implemented backend feature.

### Backend seed data

`backend/src/main/java/com/skillbridge/tracker/config/SampleDataConfig.java` seeds H2 sample employees, roles, skills, required skills, and learning resources. This is backend runtime seed data, not frontend mock data.

### Backend URL and port

- Frontend Axios: `baseURL: '/api'` in `frontend/src/api/client.js`
- Vite proxy: `/api` to `http://localhost:8080`
- Spring Boot: port `8080`
- Frontend listener: port `5173`
- API route shape matches `/api/...` backend mappings
- Live backend verified:
  - `GET /api/target-roles` returned role records
  - `GET /api/dashboard/readiness?minimumPercentage=0&maximumPercentage=100` returned a dashboard row

The URL/port wiring is correct. The missing behavior is feature implementation, not a base URL mismatch.

## 8. Duplicate Application and Running-Process Audit

- One `package.json` exists under `frontend/`; no second React application was found.
- One `pom.xml` exists under `backend/`.
- Port `5173` was owned by Node in `SkillBridge/frontend/`.
- Port `8080` was owned by Java running from this repository's backend.
- The running frontend is the repository's `frontend/` project, as it is the only React project and is listening on the configured Vite port.
- The running frontend is the repository frontend but does **not** contain the SPEC-004 implementation; it renders the partial/old UI from `frontend/src/App.jsx` and `frontend/src/pages/*`.

## 9. Root-Cause Summary

1. SPEC-004 planning and task generation were completed, but T037-T056 implementation tasks were never executed.
2. Git changes are confined to SDD artifacts, H2 data, and the change log; backend/frontend source is unchanged for SPEC-004.
3. Only baseline/SPEC-003 functionality exists.
4. Dashboard, learning, and required-role UI/API surfaces are partial rather than complete.
5. The running frontend is correct and calls the correct backend path, so stale visible behavior is caused by missing implementation, not by a separate or wrong React project.

## 10. Required Correction

1. Implement T037-T039: dashboard dropdown, exact labels, 0/100 defaults, Apply/Reset, client/server validation, and no-match/loading/error states.
2. Implement T040-T046: learning resource entity/DTO CRUD fields and full APIs/UI, lifecycle transitions, persistence, duplicate protection, and completion percentage.
3. Implement T047-T049: explicit target-role required-skill CRUD APIs/UI and immediate gap/dashboard integration.
4. Generate T050-T052 backend/frontend tests for all SPEC-004 requirement IDs.
5. Run T053-T054 build/test/coverage verification.
6. Complete T055-T056 and add a 1.10 implementation entry to `specs/SPEC_CHANGELOG.md`.
7. Do not mark tasks or features complete until source code and passing tests exist.

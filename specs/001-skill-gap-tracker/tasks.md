# Tasks: Employee Skill Gap and Learning Path Tracker

**Input**: Design documents from `/specs/001-skill-gap-tracker/`

**Prerequisites**: [plan.md](./plan.md), [spec.md](./spec.md), [research.md](./research.md), [data-model.md](./data-model.md), [contracts/openapi.yaml](./contracts/openapi.yaml), [quickstart.md](./quickstart.md)

**Organization**: Tasks are grouped into setup, foundational infrastructure, user-story delivery, and polish work. All implementation and test code must be AI-generated from the approved specification and this plan.

## Phase 1: Setup

- [X] T001 Initialize the Spring Boot 3.5.x Maven project for Java 17 and configure Spring Web, Spring Data JPA, Spring Validation, H2, JUnit 5, Mockito, and JaCoCo in `backend/pom.xml` and `backend/src/main/resources/application.properties`; Acceptance: Requirements FR-001-FR-029 and NFR-001/NFR-006/NFR-008 are represented, Maven resolves dependencies and `mvn test` starts a Spring context; Affected files: `backend/pom.xml`, `backend/src/main/resources/application.properties`; Required tests: backend project smoke test in `backend/src/test/java/`; AI-generated code only.
- [X] T010 [P] Initialize the React + Vite project with React Router, Axios, Vitest, React Testing Library, and `@vitest/coverage-v8` in `frontend/package.json`, `frontend/vite.config.js`, and `frontend/src/`; Acceptance: Requirements NFR-004/NFR-007/NFR-008 are represented, `npm test -- --run` and `npm run coverage` execute successfully; Affected files: `frontend/package.json`, `frontend/vite.config.js`, `frontend/src/`; Required tests: frontend initialization smoke test in `frontend/src/test/`; AI-generated code only.

## Phase 2: Foundational

- [X] T002 Configure H2 development and test persistence, JPA settings, and centralized environment configuration in `backend/src/main/resources/application.properties` and `backend/src/main/resources/application-test.properties`; Acceptance: NFR-005/NFR-003/NFR-002 pass: H2 is selected in both profiles, committed test data persists as configured, and no unsupported database configuration is accepted; Affected files: both application property files; Required tests: H2 context and configuration tests in `backend/src/test/java/`; AI-generated code only.
- [X] T003 Implement JPA entities and repositories for `Employee`, `Skill`, `EmployeeSkill`, `TargetRole`, `RoleRequiredSkill`, `LearningResource`, `LearningResourceSkill`, and `EmployeeLearningProgress` using explicit constraints in [data-model.md](./data-model.md): `Employee.employeeNumber`, `Employee.name`, `Employee.department`, `Employee.status`, `Employee.deletedAt`; `Skill.name`, `Skill.category`, `Skill.description`, `Skill.active`; `EmployeeSkill.employeeId`, `EmployeeSkill.skillId`, `EmployeeSkill.proficiencyLevel`, `EmployeeSkill.assessmentDate`; `TargetRole.name`, `TargetRole.description`, `TargetRole.status`; `RoleRequiredSkill.roleId`, `RoleRequiredSkill.skillId`, `RoleRequiredSkill.requiredLevel`; `LearningResource.title`, `LearningResource.provider`, `LearningResource.url`, `LearningResource.description`, `LearningResource.active`; `LearningResourceSkill.learningResourceId` and `LearningResourceSkill.skillId`; `EmployeeLearningProgress.employeeId`, `EmployeeLearningProgress.learningResourceId`, `EmployeeLearningProgress.status`, `EmployeeLearningProgress.completedAt` in `backend/src/main/java/.../entity/` and `backend/src/main/java/.../repository/`; Acceptance: FR-002-FR-008, FR-009-FR-019, FR-027-FR-029 pass: primary/foreign keys, unique constraints, 1-5 levels, soft-deletion fields, statuses, indexes, and relationships are mapped; Affected files: entity and repository packages plus H2 schema configuration; Required tests: repository and JPA constraint tests in `backend/src/test/java/repository/`; AI-generated code only.

**Checkpoint**: Backend setup and foundational persistence are complete; no user story implementation should proceed until H2 and JPA mappings validate.

## Phase 3: User Story 1 - Manage Employees and Skills (Priority: P1) MVP

**Goal**: Administrators can create, view, update, soft-delete, and search employees and maintain the skill directory.

**Independent Test**: Employee and skill CRUD flows pass without gap, role, or recommendation features, including positive, duplicate, unauthorized, validation, and boundary cases.

- [X] T004 [US1] Implement employee create, update, view, search, and soft-delete DTO contracts and Controller -> Service -> Repository flows in `backend/src/main/java/.../dto/employee/`, `backend/src/main/java/.../controller/EmployeeController.java`, `backend/src/main/java/.../service/EmployeeService.java`, and `backend/src/main/java/.../repository/EmployeeRepository.java`; Acceptance: FR-001, FR-001-DELETE, FR-002, FR-005, FR-022-FR-026 and OpenAPI `/employees` operations pass; Affected files: employee DTO, controller, service, and repository files plus centralized exception mapping; Required tests: employee unit, MVC contract, and integration cases for create/update/view/search/soft-delete/duplicate/unauthorized/boundary behavior in `backend/src/test/java/`; AI-generated code only.
- [X] T005 [P] [US1] Implement skill CRUD and deactivation DTO contracts and Controller -> Service -> Repository flows in `backend/src/main/java/.../dto/skill/`, `backend/src/main/java/.../controller/SkillController.java`, `backend/src/main/java/.../service/SkillService.java`, and `backend/src/main/java/.../repository/SkillRepository.java`, citing `data-model.md Skill.name`, `Skill.category`, `Skill.description`, and `Skill.active`; Acceptance: FR-003-FR-005 and OpenAPI `/skills` operations pass: active and inactive records, duplicate rejection, length validation, unauthorized denial, and 2/100-character boundaries work; Affected files: skill DTO, controller, service, and repository files plus centralized exception mapping; Required tests: skill unit, MVC contract, and integration cases in `backend/src/test/java/`; AI-generated code only.
- [X] T012 [P] [US1] Build responsive employee management pages and components using React Router, Axios, Pages -> Components -> API Services in `frontend/src/pages/EmployeesPage.jsx`, `frontend/src/components/EmployeeForm.jsx`, `frontend/src/components/EmployeeTable.jsx`, and `frontend/src/api/employeeApi.js`; Acceptance: FR-001, FR-001-DELETE, FR-002, FR-005, FR-022-FR-024 and NFR-004 pass: create/update/view/search/soft-delete flows, 1-to-5 skill assignment UI, validation feedback, and mobile/desktop behavior work without mock API responses; Affected files: employee UI and API service files; Required tests: employee page/component tests in `frontend/src/test/`; AI-generated code only.

**Checkpoint**: The US1 MVP is independently functional for employee and skill directory workflows.

## Phase 4: User Story 2 - Record and Review Employee Proficiency (Priority: P1)

**Goal**: Administrators can assign technical skills and persist 1-to-5 proficiency assessments.

**Independent Test**: Technical-skill assignment and reassessment work independently, reject 0/6 and unauthorized changes, and retain latest/current history.

- [X] T006 [US2] Implement employee skill assignment and proficiency assessment APIs in `backend/src/main/java/.../dto/employeeskill/`, `backend/src/main/java/.../controller/EmployeeSkillController.java`, `backend/src/main/java/.../service/EmployeeSkillService.java`, and `backend/src/main/java/.../repository/EmployeeSkillRepository.java`, citing `data-model.md EmployeeSkill.proficiencyLevel` and `EmployeeSkill.assessmentDate`; Acceptance: FR-006-FR-008, FR-022-FR-028 and OpenAPI `/employees/{employeeId}/skills` operations pass: 1 and 5 are accepted, 0 and 6 are rejected, future dates are rejected, only Administrators update assessments, and latest assessment remains current; Affected files: employee-skill DTO, controller, service, repository, and centralized exception classes; Required tests: unit, MVC, and integration tests for positive, negative, boundary, and authorization cases in `backend/src/test/java/`; AI-generated code only.

**Checkpoint**: US2 independently proves technical-skill and proficiency management.

## Phase 5: User Story 3 - Define Target Roles (Priority: P2)

**Goal**: Authorized users can create target roles, define required skill levels, and assign roles to employees.

**Independent Test**: Target-role CRUD and assignment work independently of gap and recommendation APIs.

- [X] T007 [US3] Implement target-role and role-assignment APIs in `backend/src/main/java/.../dto/targetrole/`, `backend/src/main/java/.../controller/TargetRoleController.java`, `backend/src/main/java/.../service/TargetRoleService.java`, `backend/src/main/java/.../repository/TargetRoleRepository.java`, and `backend/src/main/java/.../repository/RoleRequiredSkillRepository.java`, citing `data-model.md TargetRole.name`, `TargetRole.status`, `RoleRequiredSkill.requiredLevel`, and the target-role/employee assignment constraints; Acceptance: FR-009-FR-010, FR-022-FR-026 and OpenAPI `/target-roles` and employee role-assignment operations pass: valid roles save, empty roles remain incomplete, draft/inactive assignments are denied, duplicate requirements/assignments are rejected, and 1/5 levels are boundaries; Affected files: target-role DTO, controller, service, repositories, and exception mapping; Required tests: unit, MVC, and integration tests for positive, negative, duplicate, inactive, and boundary cases in `backend/src/test/java/`; AI-generated code only.

**Checkpoint**: US3 independently proves target-role and required-skill management.

## Phase 6: User Story 4 - Analyze Skill Gaps (Priority: P2)

**Goal**: The system compares employee proficiency with target-role requirements and calculates percentage readiness.

**Independent Test**: Gap analysis returns MISSING, SHORTFALL, MET, and EXCEEDED states and exact 0%, 100%, and rounded fractional percentages.

- [X] T008 [US4] Implement gap analysis and readiness calculation in `backend/src/main/java/.../service/SkillGapService.java`, `backend/src/main/java/.../dto/gap/`, `backend/src/main/java/.../controller/GapAnalysisController.java`, and repository query methods, using the canonical readiness formula in [data-model.md](./data-model.md); Acceptance: FR-011-FR-015, FR-027, FR-022-FR-024 and OpenAPI `/employees/{employeeId}/gap-analysis` pass: missing skill contributes zero, achievement is capped, readiness uses achieved/required levels, 0/100/fractional rounds are exact, role-with-no-skills is incomplete, and changed proficiency/requirements trigger recalculation; Affected files: gap DTO, controller, service, and repository query files; Required tests: JUnit and Mockito service tests plus MVC/integration tests for all gap states and formula boundaries in `backend/src/test/java/`; AI-generated code only.

**Checkpoint**: US4 independently proves skill-gap and readiness calculation.

## Phase 7: User Story 5 - Recommend and Track Learning (Priority: P2)

**Goal**: The system recommends administrator-curated resources for gaps and tracks course progress.

**Independent Test**: Recommendations map gaps to courses by descending gap priority and progress transitions work without changing proficiency.

- [X] T009 [P] [US5] Implement learning-resource recommendation and progress APIs in `backend/src/main/java/.../dto/learning/`, `backend/src/main/java/.../controller/LearningController.java`, `backend/src/main/java/.../service/LearningRecommendationService.java`, `backend/src/main/java/.../service/LearningProgressService.java`, and learning repositories, citing `data-model.md LearningResource`, `LearningResourceSkill`, and `EmployeeLearningProgress.status/completedAt`; Acceptance: FR-016-FR-19, FR-029, FR-022-FR-024 and OpenAPI `/learning-resources`, `/employees/{employeeId}/learning-recommendations`, and `/employees/{employeeId}/learning-progress` operations pass: curated courses map to gaps, no-gap returns no actions, progress states transition correctly, duplicate resource mappings are rejected, and course completion does not change proficiency; Affected files: learning DTO, controllers, services, and repositories; Required tests: unit, MVC, and integration tests for positive, unavailable, duplicate, invalid-transition, and completion/no-proficiency-change cases in `backend/src/test/java/`; AI-generated code only.
- [X] T014 [P] [US5] Build learning recommendation and progress UI in `frontend/src/pages/LearningPage.jsx`, `frontend/src/components/LearningRecommendationList.jsx`, `frontend/src/components/LearningProgressTracker.jsx`, and `frontend/src/api/learningApi.js`; Acceptance: FR-016-FR-020 and NFR-004 pass: gap priority, course availability, progress states, no-gap and no-resource states, validation feedback, and responsive behavior are shown from live API responses; Affected files: learning UI and API service files; Required tests: React Testing Library component/page tests in `frontend/src/test/`; AI-generated code only.

**Checkpoint**: US5 independently proves learning recommendations and course progress.

## Phase 8: User Story 6 - Monitor the Readiness Dashboard (Priority: P3)

**Goal**: Authorized users can view aggregated readiness, gaps, recommendations, and course progress.

**Independent Test**: Dashboard filters, role details, 0/100/boundary percentage ranges, and unauthorized access work independently.

- [X] T011 [US6] Implement the dashboard page, components, routing, and API service in `frontend/src/pages/DashboardPage.jsx`, `frontend/src/components/ReadinessSummary.jsx`, `frontend/src/components/GapTable.jsx`, `frontend/src/App.jsx`, and `frontend/src/api/dashboardApi.js`; Acceptance: FR-020-FR-025 and NFR-004 pass: readiness percentage, gaps, courses, learning progress, role/percentage/skill filters, employee detail, empty state, unauthorized UI behavior, and responsive layout are driven by live API data; Affected files: dashboard pages/components/router/API service files; Required tests: React Testing Library and Vitest tests for positive, negative, empty, 0%, 100%, and combined-filter cases in `frontend/src/test/`; AI-generated code only.
- [X] T013 [P] [US6] Build skill-gap analysis UI in `frontend/src/pages/SkillGapPage.jsx`, `frontend/src/components/GapAnalysisTable.jsx`, and `frontend/src/api/gapApi.js`; Acceptance: FR-011-FR-015, FR-020-FR-021 and NFR-004 pass: MISSING/SHORTFALL/MET/EXCEEDED states, required/current levels, gap magnitude, role percentage, incomplete role, and live dashboard refresh are displayed correctly; Affected files: gap UI and API service files; Required tests: React Testing Library component/page tests including 0%, 100%, missing, and unauthorized cases in `frontend/src/test/`; AI-generated code only.

**Checkpoint**: US6 independently proves dashboard and gap visibility.

## Phase 9: Testing and Quality

- [X] T015 [P] Add backend unit tests with JUnit 5 and Mockito for services and validation under `backend/src/test/java/`, covering FR-001-FR-029 and NFR-002/NFR-003; Acceptance: positive, negative, and boundary cases run; all Administrator-only, soft-delete, 1/5 and 0/6, readiness formula, and course-progress behavior are asserted; Affected files: `backend/src/test/java/unit/` and service test support files; Required tests: backend unit suite; AI-generated test code only.
- [X] T016 [P] Add backend integration tests for H2, JPA repositories, REST contracts, centralized exceptions, and role permissions under `backend/src/test/java/`, using OpenAPI contracts in [contracts/openapi.yaml](./contracts/openapi.yaml); Acceptance: FR-001-FR-029 and NFR-001-NFR-003/NFR-005 pass; 200/201/204/400/403/404/409 responses and transaction rollback are verified; Affected files: `backend/src/test/java/integration/` and contract test support files; Required tests: Spring integration/MVC suite against H2; AI-generated test code only.
- [X] T017 [P] Add React component and page tests with Vitest and React Testing Library under `frontend/src/test/`; Acceptance: FR-020-FR-025 and NFR-004/NFR-007 pass: positive, negative, empty, 320-pixel, 0%, 100%, filter, and unauthorized cases render and call Axios services correctly; Affected files: `frontend/src/test/**/*.test.*` and test setup; Required tests: complete frontend component suite; AI-generated test code only.
- [X] T018 Add independent automated coverage verification in `backend/pom.xml`, `backend/src/test/java/`, `frontend/package.json`, and `frontend/vite.config.js`; Acceptance: NFR-006/NFR-007/NFR-008 pass: JaCoCo backend and coverage-v8 frontend generate separate reports, both line coverage are >85.0%, and 85.0% or lower fails verification; Affected files: Maven and Vite coverage configuration and coverage gate scripts; Required tests: `mvn verify` and frontend coverage command; AI-generated code/configuration only.

## Phase 10: Change Management and Documentation

- [X] T019 [P] Maintain specification and implementation change records in `specs/SPEC_CHANGELOG.md` and the feature change-log section in [spec.md](./spec.md); Acceptance: NFR-009/NFR-008 pass: every implementation phase has specification version, change description, affected requirements, regenerated components, test results, and coverage results; Affected files: `specs/SPEC_CHANGELOG.md`, `specs/001-skill-gap-tracker/spec.md`; Required tests: change-log consistency check against FR/NFR/SC identifiers and generated artifacts; AI-generated documentation only.
- [X] T020 [P] Create README and execution instructions in `README.md` and `specs/001-skill-gap-tracker/quickstart.md`; Acceptance: NFR-001-NFR-008 pass: Java 17, Spring Boot, Maven, H2, React, Vite, test, run, API, coverage, and validation commands are reproducible; Affected files: `README.md`, [quickstart.md](./quickstart.md); Required tests: execute documented setup, backend/frontend test, run, and coverage commands; AI-generated documentation only.

---

## Dependencies & Execution Order

### Phase Dependencies

- Setup (T001/T010) has no dependencies and can begin immediately.
- Foundational (T002/T003) depends on setup and blocks all user stories.
- User stories proceed by priority: US1 and US2 are P1, US3-US5 are P2, and US6 is P3.
- Testing (T015-T018) depends on the associated story implementation.
- Change management and documentation (T019/T020) occur after implementation evidence is available.

### User Story Dependencies

- US1: independent after T002/T003.
- US2: depends on US1 entities/APIs for employee and skill data.
- US3: depends on US1 employee/skill records.
- US4: depends on US2 and US3.
- US5: depends on US4 for gap data.
- US6: depends on US2-US5 for complete dashboard information.

## Parallel Opportunities

- T001 and T010 can run concurrently as backend/frontend setup.
- T004/T005/T012 can run after foundation where file ownership is distinct.
- T009/T014 can run together for backend and frontend learning work.
- T011/T013 can run together for dashboard and gap UI work.
- T015/T016/T017 can run independently once implementation behavior exists.
- T019 and T020 can run together after artifacts and test evidence are available.

## Parallel Example: User Story 1

```text
T004 Employee backend APIs
T005 Skill backend APIs
T012 Employee management React UI
T015 or later employee unit/contract tests
```

## Implementation Strategy

### MVP First

1. Complete T001-T003.
2. Complete T004-T005 and T012 for US1.
3. Stop and independently validate employee and skill management.
4. Use T015-T018 only after associated implementation is complete.

### Incremental Delivery

1. US1 directory and skill catalog.
2. US2 proficiency tracking.
3. US3 target roles.
4. US4 gap analysis.
5. US5 learning recommendations and progress.
6. US6 dashboard.

---

## Format Validation

All 20 tasks use the required checkbox + sequential T-number format and include requirement references, acceptance criteria, affected files, required tests, and AI-generated-code-only constraints. US-specific tasks have `[USn]` labels; setup/foundation/polish tasks omit story labels.
The combined backlog contains 36 tasks: the original T001-T020 implementation backlog plus the 16 SPEC-003 T001-T016 change tasks.

---

# SPEC-003 Implementation Tasks

**Change**: Employee Role, Skill Assignment and Gap Analysis Fixes

**Tests**: Generate AI-derived JUnit 5, Mockito, MockMvc, Spring Boot Test, Vitest, and React Testing Library coverage for all SPEC-003 requirements.

## Phase 11: User Story 7 - Employee Current Role (Priority: P1)

**Goal**: Employee Create/Edit and Details preserve an optional current target role.

**Independent Test**: Create an employee without a role, create or edit with a target role, reopen Employee Details, and verify clearing/updating preserves correct state.

- [X] T021 [US7] Update the `Employee` entity in `backend/src/main/java/com/skillbridge/tracker/entity/Employee.java` with an optional many-to-one `currentRole` relationship to `TargetRole`, nullable `current_role_id` foreign key, and existing-record null compatibility; cite [data-model.md](./data-model.md) `Employee.currentRole` and `Employee.status`; Map SPEC-003-FR-001-SPEC-003-FR-006; Acceptance: existing employee rows remain valid with null current role, selecting a role persists, clearing is accepted, and the relationship is not confused with the existing target-role assignment collection; Affected files: Employee entity and JPA/H2 schema initialization; Required tests: JPA relationship test, null-current-role test, current-role save/update test in `backend/src/test/java/com/skillbridge/tracker/`; AI-generated code only.
- [X] T022 [P] [US7] Extend employee create/update/response DTOs and employee REST flows in `backend/src/main/java/com/skillbridge/tracker/dto/EmployeeDtos.java`, `backend/src/main/java/com/skillbridge/tracker/service/EmployeeService.java`, and `backend/src/main/java/com/skillbridge/tracker/controller/EmployeeController.java`; add backward-compatible `currentRoleId` and `currentRoleName`, resolve roles through `TargetRoleRepository`, and reject unknown/inactive selections; Map SPEC-003-FR-001-SPEC-003-FR-006; Acceptance: create/edit accepts optional role, selected role saves and appears in details, editing preserves role unless changed/cleared, unknown or inactive role selection returns a clear validation/404/409 response, and existing employee JSON fields remain compatible; Affected files: employee DTO, service, controller, and repository injection; Required tests: DTO unit tests, EmployeeService tests, MockMvc employee create/update/details tests, 404/409/boundary tests in `backend/src/test/java/com/skillbridge/tracker/`; AI-generated code only.
- [X] T023 [P] [US7] Add a backend-loaded Current Role dropdown to the Employee create/edit UI and display it in details or the employee row/detail view in `frontend/src/pages/EmployeesPage.jsx`, `frontend/src/api/api.js`, and existing employee components; Map SPEC-003-FR-001-SPEC-003-FR-006; Acceptance: target roles load from `/api/target-roles`, no-role is selectable, saving sends `currentRoleId`, details show current role name, editing preserves or clears it, loading/error/empty states are visible, and existing employee fields remain usable; Affected files: employee React page/components and API service; Required tests: React Testing Library create/edit/details tests for loaded roles, no role, selected role, update, clear, loading, empty, and API-error states in `frontend/src/test/`; AI-generated code only.

**US7 Checkpoint**: Employee current-role create/edit/details behavior works independently and existing employee records remain valid.

## Phase 12: User Story 8 - Employee Skill Assignment (Priority: P1)

**Goal**: Employees can have catalogue skills assigned, updated, and removed with proficiency 1-5.

**Independent Test**: Assign, update, remove, and reload an employee skill; verify duplicate and invalid proficiency values fail without changing existing data.

- [X] T024 [US8] Repair employee skill persistence APIs in `backend/src/main/java/com/skillbridge/tracker/controller/EmployeeSkillController.java` and `backend/src/main/java/com/skillbridge/tracker/service/EmployeeSkillService.java` for `GET`, create-only `POST`, update-only `PUT`, and `DELETE`; enforce `EmployeeSkill.proficiencyLevel` 1-5, active employee/skill checks, and unique `(employeeId, skillId)` conflict handling; cite [data-model.md](./data-model.md) `EmployeeSkill.employeeId`, `EmployeeSkill.skillId`, `EmployeeSkill.proficiencyLevel`, and `EmployeeSkill.assessmentDate`; Map SPEC-003-FR-007-SPEC-003-FR-015; Acceptance: GET lists assignments, POST creates missing assignments only and returns 409 for duplicates, PUT updates only existing assignments and accepts 1/5 boundaries but rejects 0/6/invalid values, DELETE removes only the selected assignment, and H2 persistence survives restart; Affected files: employee-skill controller/service/repository DTO; Required tests: Mockito unit tests and MockMvc REST tests for all four methods, duplicate, inactive, missing employee/skill, and boundary cases in `backend/src/test/java/com/skillbridge/tracker/`; AI-generated code only.
- [X] T025 [P] [US8] Implement the Manage Skills UI in `frontend/src/pages/EmployeesPage.jsx` and a reusable employee-skill modal/page component under `frontend/src/components/`, with Manage Skills for every employee, catalogue loading, assignment loading, success/error feedback, and empty state; Map SPEC-003-FR-007-SPEC-003-FR-010 and SPEC-003-FR-015; Acceptance: Manage Skills is visible per employee, opens for the selected employee, loads catalogue skills and existing assignments from backend APIs, and does not expose duplicate or inactive catalogue choices for new assignment; Affected files: employee page, employee-skill component, and API service; Required tests: React Testing Library modal/page tests for open/close, employee selection, catalogue, assignments, loading, empty, and API-error states in `frontend/src/test/`; AI-generated code only.
- [X] T026 [P] [US8] Implement employee skill assignment in `frontend/src/components/` and `frontend/src/api/api.js` by adding skill selection and a proficiency control for integer values 1-5, using POST for save and preserving actual catalogue/employee IDs; Map SPEC-003-FR-009-SPEC-003-FR-011 and SPEC-003-FR-014; Acceptance: a valid skill/proficiency pair saves once and appears in the assignment list/details, 0/6/invalid values show validation and are not sent or accepted, duplicate assignment returns a clear conflict, and a successful save closes loading state and remains after refresh/restart; Affected files: employee-skill UI and API service; Required tests: component tests for Save, success, duplicate, invalid 0/6, boundary 1/5, loading, and API-error states in `frontend/src/test/`; AI-generated code only.
- [X] T027 [P] [US8] Implement proficiency update and skill removal in `frontend/src/components/` and `frontend/src/api/api.js` using PUT and DELETE; Map SPEC-003-FR-012-SPEC-003-FR-015; Acceptance: update changes an existing proficiency, removal deletes only the selected employee-skill pair, no stale assignment remains, cancel/error leaves data unchanged, and details refresh immediately after success; Affected files: employee-skill UI/API files; Required tests: component tests for update, 1/5 boundaries, invalid update, removal confirmation/cancel, API conflict/error, and empty assigned-skill state in `frontend/src/test/`; AI-generated code only.

**US8 Checkpoint**: Employee skill assignment, update, removal, duplicate prevention, and persistence work independently.

## Phase 13: User Story 9 - Dropdown-Based Skill Gap Analysis (Priority: P1)

**Goal**: Gap Analysis accepts selected employee and target-role database IDs and accurately returns gap and readiness details.

**Independent Test**: Select employee/role dropdown values, analyze a role with missing/partial/exceeding skills, and verify formula output and error states.

- [X] T028 [US9] Fix the backend gap calculation in `backend/src/main/java/com/skillbridge/tracker/service/SkillGapService.java` and `backend/src/main/java/com/skillbridge/tracker/controller/GapAnalysisController.java`; validate employee existence, target-role existence, and at least one required skill; Map SPEC-003-FR-016-SPEC-003-FR-024; Acceptance: employee missing returns 404, role missing returns 404, role with no requirements returns not-applicable, missing proficiency is 0, gap equals `max(required-current,0)`, readiness equals the specified capped-sum formula, and legacy omitted-role behavior remains backward compatible; cite [data-model.md](./data-model.md) `Readiness Formula` and `SPEC-003 Gap Formula`; Affected files: gap controller/service/DTO and repository query paths; Required tests: Mockito/JUnit formula tests for missing/zero/shortfall/met/exceeded/0%/100%/fractional/empty-role/boundary cases in `backend/src/test/java/com/skillbridge/tracker/`; AI-generated code only.
- [X] T029 [P] [US9] Fix the Skill Gap Analysis frontend in `frontend/src/pages/GapPage.jsx` and `frontend/src/api/api.js` to use actual backend APIs and remove manual ID text entry; Map SPEC-003-FR-016-SPEC-003-FR-019 and SPEC-003-FR-023-SPEC-003-FR-024; Acceptance: Employee and Target Role selections provide internal IDs, Analyze sends both IDs, loading/error/empty states are visible, skill-wise gaps and overall readiness render, and failed requests do not display stale successful data; Affected files: GapPage and gap API service; Required tests: React Testing Library tests for dropdown selection, missing selection, API success/error, 0%, 100%, missing skill, incomplete role, and stale-result prevention in `frontend/src/test/`; AI-generated code only.
- [X] T030 [P] [US9] Implement Employee and Target Role dropdown population in `frontend/src/pages/GapPage.jsx` using `/api/employees` and `/api/target-roles`; Map SPEC-003-FR-016-SPEC-003-FR-019; Acceptance: each dropdown loads existing backend records, labels are user-readable, values are internal database IDs, no employees/roles show empty states, API loading/error states are visible, and dropdown values are reused for the gap request; Affected files: GapPage and existing employee/role API exports; Required tests: dropdown rendering/loading/empty/error/single-record/multi-record tests in `frontend/src/test/`; AI-generated code only.

**US9 Checkpoint**: Dropdown-based employee/role gap analysis works independently with accurate formula and validation behavior.

## Phase 14: Testing and Regression

- [X] T031 [P] Add backend unit tests with JUnit 5 and Mockito for current role, employee-skill APIs, and gap formulas in `backend/src/test/java/com/skillbridge/tracker/`; Map SPEC-003-FR-001-SPEC-003-FR-024 and NFR-002/NFR-003; Acceptance: positive, negative, duplicate, null-role, 1/5, 0/6, missing skill, 0/100/fractional, and empty-role scenarios pass; Affected files: backend unit test classes; Required tests: Maven JUnit/Mockito suite; AI-generated test code only.
- [X] T032 [P] Add REST integration tests with Spring Boot Test and MockMvc for employee current role, employee-skill CRUD, and gap dropdown APIs in `backend/src/test/java/com/skillbridge/tracker/controller/`; Map SPEC-003-FR-001-SPEC-003-FR-024 and NFR-001-NFR-003/NFR-005; Acceptance: create/update/details, skill GET/POST/PUT/DELETE, 400/404/409 status behavior, H2 persistence, and gap formula integration pass; Affected files: MockMvc integration test classes; Required tests: `mvn test` and `mvn verify`; AI-generated test code only.
- [X] T033 [P] Add React component tests with Vitest, React Testing Library, and `@vitest/coverage-v8` in `frontend/src/test/`; Map SPEC-003-FR-001-SPEC-003-FR-024 and NFR-004/NFR-007; Acceptance: current role, Manage Skills, save/update/remove, dropdown gap analysis, loading, success, error, empty, 1/5 and 0/6 UI behavior pass; Affected files: React test files and test setup; Required tests: `npm test -- --run` and `npm run coverage`; AI-generated test code only.
- [X] T034 Run the complete backend and frontend regression suite with `mvn clean verify`, `npm test -- --run`, `npm run build`, and frontend coverage; Map SPEC-003-FR-001-SPEC-003-FR-024 and NFR-001-NFR-009; Acceptance: no prior employee/skill/gap/dashboard/learning behavior regression, all 16 SPEC-003 tasks have passing acceptance evidence, and documented commands succeed; Affected files: verification configuration and existing suites; Required tests: all backend and frontend test suites plus production build; AI-generated test/configuration only.
- [X] T035 Verify independent backend and frontend line coverage remains above 85 percent; configure JaCoCo and V8 thresholds at no lower than 86 percent if the change specifications require it; Map NFR-006/NFR-007 and SPEC-003-FR-001-SPEC-003-FR-024; Acceptance: JaCoCo and coverage-v8 generate HTML reports and fail below 85 percent; actual measured percentages must be reported; Affected files: `backend/pom.xml`, `frontend/vite.config.js`, `frontend/package.json`; Required tests: `mvn clean verify` and `npm run coverage`; AI-generated configuration/tests only.

## Phase 15: Change Management

- [X] T036 [P] Update `specs/SPEC_CHANGELOG.md` and the SPEC-003 change record in [spec.md](./spec.md) with implementation components, test results, measured coverage, and regenerated artifacts after implementation; Map NFR-008/NFR-009 and all SPEC-003-FR requirements; Acceptance: one dated entry records every regenerated component and test/coverage evidence, no change log entry is added before the affected implementation is complete, and requirement traceability is preserved; Affected files: `specs/SPEC_CHANGELOG.md`, `specs/001-skill-gap-tracker/spec.md`; Required tests: change-log consistency check against SPEC-003 requirement IDs and implementation artifacts; AI-generated documentation only.

## SPEC-003 Dependencies

- T021-T022 before T023.
- T024 before T025-T027.
- T028 before T029-T030.
- T031-T033 before T034.
- T034 before T035.
- T035 before T036.

## SPEC-003 Parallel Opportunities

- T022 and T023 can proceed separately after T021 when backend/frontend ownership is clear.
- T025-T027 can proceed in parallel after T024 API contracts are finalized.
- T029 and T030 can proceed together after T028 contract behavior is defined.
- T031-T033 can run in parallel across backend and frontend.
- T035 and T036 follow completed verification.

## SPEC-003 Implementation Strategy

1. Complete T021-T023 for current-role MVP.
2. Complete T024-T027 for employee skill management MVP.
3. Complete T028-T030 for dropdown gap analysis.
4. Complete T031-T033 tests.
5. Run T034-T035 regression and coverage gates.
6. Record T036 completion evidence.

---

# SPEC-004 Implementation Tasks

**Change**: Employee Readiness Dashboard, Learning Recommendations and Target Role Required Skills Enhancements

**Organization**: Tasks T037-T056 are grouped by dashboard, learning, target-role requirements, testing, coverage, and change management. All implementation and test code must be AI-generated from approved SPEC-004 artifacts.

## Phase 16: User Story 10 - Employee Readiness Dashboard (Priority: P1)

**Goal**: Managers and administrators filter readiness by target role and 0-100 range with clear loading, validation, no-match, and error states.

**Independent Test**: Load target roles, apply default and custom ranges, reset filters, and verify only matching backend rows are shown.

- [ ] T037 [US10] Repair the dashboard backend contract in `backend/src/main/java/com/skillbridge/tracker/controller/DashboardController.java` and `backend/src/main/java/com/skillbridge/tracker/service/DashboardService.java`; Map SPEC-004-FR-DASH-001-SPEC-004-FR-DASH-011; Acceptance: roleId is accepted, omitted or explicit minimum/maximum defaults to 0/100, 0 <= minimum <= maximum <= 100 is validated, and readiness rows use `SkillGapService` without a separate formula; Affected files: dashboard controller, dashboard service, centralized exception mapping; Required tests: JUnit/Mockito dashboard range tests and MockMvc filter validation tests in `backend/src/test/java/com/skillbridge/tracker/`; AI-generated code only.
- [ ] T038 [P] [US10] Update the dashboard role and readiness filters in `frontend/src/pages/DashboardPage.jsx` and `frontend/src/api/api.js`; Map SPEC-004-FR-DASH-001-SPEC-004-FR-DASH-010; Acceptance: target-role dropdown loads `/api/target-roles`, minimum/maximum display exact labels and default 0/100, Apply sends role/range, Reset restores defaults, loading/error/no-match states are distinct, and employee/role/readiness/gap-count columns remain visible; Affected files: DashboardPage, dashboard API service; Required tests: React Testing Library dashboard dropdown, Apply/Reset, range, no-match, loading, and API-error tests in `frontend/src/test/`; AI-generated code only.
- [ ] T039 [P] [US10] Add dashboard minimum/maximum client validation in `frontend/src/pages/DashboardPage.jsx`; Map SPEC-004-FR-DASH-004 and SPEC-004-FR-DASH-011; Acceptance: values outside 0-100 or minimum greater than maximum show clear validation, no API request is sent, and minimum equal to maximum is accepted; Affected files: DashboardPage; Required tests: Vitest boundary tests for 0, 100, 50/50, negative, 101, and reversed ranges in `frontend/src/test/`; AI-generated code only.

**US10 Checkpoint**: Dashboard filtering works through backend-backed role selection and validated 0-100 ranges.

## Phase 17: User Story 11 - Learning Resources and Progress (Priority: P1)

**Goal**: Learning resources are manageable and progress follows NOT_STARTED -> IN_PROGRESS -> COMPLETED without duplicates or stale status.

**Independent Test**: Create/edit/delete/view a resource, associate skills, recommend it only for a gap, start/complete it, restart, and verify percentage/status.

- [ ] T040 [US11] Update `LearningResource` and learning resource DTO/persistence for SPEC-004 fields in `backend/src/main/java/com/skillbridge/tracker/entity/LearningResource.java`, `backend/src/main/java/com/skillbridge/tracker/dto/LearningDtos.java`, and `backend/src/main/java/com/skillbridge/tracker/repository/LearningResourceRepository.java`; cite [data-model.md](./data-model.md) `LearningResource.courseId`, `LearningResource.durationHours`, `LearningResource.url`, and `LearningResource.skills`; Map SPEC-004-FR-LEARN-001-SPEC-004-FR-LEARN-003; Acceptance: courseId is unique and required, title/description/skills are validated, URL and duration are optional, duration is not negative, and one or more skill associations persist; Affected files: learning resource entity, DTO, repository, H2 mapping; Required tests: JUnit entity/DTO validation tests and repository integration tests in `backend/src/test/java/com/skillbridge/tracker/`; AI-generated code only.
- [ ] T041 [P] [US11] Implement learning-resource GET/POST/PUT/DELETE APIs in `backend/src/main/java/com/skillbridge/tracker/controller/LearningController.java` and `backend/src/main/java/com/skillbridge/tracker/service/LearningService.java`; Map SPEC-004-FR-LEARN-001-SPEC-004-FR-LEARN-003; Acceptance: list/view/create/edit/delete endpoints return 200/201/204/400/404/409 as applicable, skill associations update safely, duplicate courseId is rejected, and resource deletion does not silently alter historical progress; Affected files: learning controller, learning service, DTO, repository; Required tests: Mockito unit tests and MockMvc CRUD/validation tests in `backend/src/test/java/com/skillbridge/tracker/`; AI-generated code only.
- [ ] T042 [P] [US11] Implement learning-resource management UI in `frontend/src/pages/LearningPage.jsx` or a reusable learning-resource component, with add/edit/view/delete and skill selection; Map SPEC-004-FR-LEARN-001-SPEC-004-FR-LEARN-003; Acceptance: course ID/title/description/skills/URL/duration controls exist, CRUD success/error/loading/empty states are visible, and associated skills can be one or many; Affected files: learning React page/components and API service; Required tests: React Testing Library create/edit/view/delete/duplicate/invalid-duration tests in `frontend/src/test/`; AI-generated code only.
- [ ] T043 [US11] Repair course recommendation calculation in `backend/src/main/java/com/skillbridge/tracker/service/LearningService.java` and `backend/src/main/java/com/skillbridge/tracker/service/SkillGapService.java`; Map SPEC-004-FR-LEARN-004-SPEC-004-FR-LEARN-006; Acceptance: recommendations use RoleRequiredSkill and EmployeeSkill gap, recommend only current < required, display title/skill/gap/description/status/actions, and exclude equal or higher proficiency; Affected files: learning service, gap service, learning DTO; Required tests: JUnit/Mockito gap recommendation tests for missing skill, exact level, underlevel, and resource multi-skill mapping in `backend/src/test/java/com/skillbridge/tracker/`; AI-generated code only.
- [ ] T044 [P] [US11] Implement Start Learning and Complete Learning lifecycle in `backend/src/main/java/com/skillbridge/tracker/controller/LearningController.java` and `backend/src/main/java/com/skillbridge/tracker/service/LearningService.java`; cite [data-model.md](./data-model.md) `EmployeeLearningProgress.status`, `EmployeeLearningProgress.startedAt`, `EmployeeLearningProgress.completedAt`; Map SPEC-004-FR-LEARN-007-SPEC-004-FR-LEARN-015; Acceptance: NOT_STARTED -> IN_PROGRESS start, IN_PROGRESS -> COMPLETED complete, invalid and repeated transitions are rejected or deduplicated, completed is persisted, and course completion never modifies proficiency; Affected files: learning controller/service, progress DTO, progress entity/repository; Required tests: JUnit/Mockito and MockMvc lifecycle/duplicate/invalid-transition/restart tests in `backend/src/test/java/com/skillbridge/tracker/`; AI-generated code only.
- [ ] T045 [P] [US11] Update LearningPage actions and status indicators in `frontend/src/pages/LearningPage.jsx` and `frontend/src/api/api.js`; Map SPEC-004-FR-LEARN-006-SPEC-004-FR-LEARN-015; Acceptance: Start appears only for NOT_STARTED, Complete appears only for IN_PROGRESS, COMPLETED is terminal, repeated actions do not duplicate progress, completion percentage is shown, and invalid/API states display clear messages; Affected files: learning React page and API service; Required tests: React Testing Library status workflow, repeated action, completion percentage, loading/error/empty tests in `frontend/src/test/`; AI-generated code only.
- [ ] T046 [US11] Implement and verify learning completion percentage in `backend/src/main/java/com/skillbridge/tracker/service/LearningService.java` and `frontend/src/pages/LearningPage.jsx`; Map SPEC-004-FR-LEARN-011-SPEC-004-FR-LEARN-014; Acceptance: completed tracked resources divided by tracked resources multiplied by 100, no tracked resources returns 0 or not-applicable rather than divide-by-zero, and 0/partial/100 boundaries are accurate after restart; Affected files: learning progress service/DTO and learning page; Required tests: JUnit/Mockito percentage tests and React component boundary tests in `backend/src/test/java/com/skillbridge/tracker/` and `frontend/src/test/`; AI-generated code only.

**US11 Checkpoint**: Learning resources, recommendations, lifecycle, persistence, duplicate prevention, and completion percentage work independently.

## Phase 18: User Story 12 - Target Role Required Skills (Priority: P1)

**Goal**: Roles manage multiple required skills at 1-5 proficiency and feed gap/dashboard calculations.

**Independent Test**: Add/update/remove role requirements, restart, and verify gap and dashboard results reflect persisted requirements.

- [ ] T047 [US12] Implement target-role required-skill CRUD APIs in `backend/src/main/java/com/skillbridge/tracker/controller/TargetRoleController.java`, `backend/src/main/java/com/skillbridge/tracker/service/TargetRoleService.java`, and `backend/src/main/java/com/skillbridge/tracker/repository/RoleRequiredSkillRepository.java`; cite [data-model.md](./data-model.md) `RoleRequiredSkill.roleId`, `RoleRequiredSkill.skillId`, `RoleRequiredSkill.requiredLevel`; Map SPEC-004-FR-ROLE-001-SPEC-004-FR-ROLE-008; Acceptance: GET/POST/PUT/DELETE under existing target-role resources, duplicate pair 409, requiredLevel 1-5 validation, unknown role/skill 404, removal only selected pair, and H2 persistence; Affected files: target-role controller/service/repository/DTO; Required tests: JUnit/Mockito and MockMvc CRUD/duplicate/boundary/persistence tests in `backend/src/test/java/com/skillbridge/tracker/`; AI-generated code only.
- [ ] T048 [P] [US12] Implement Manage Required Skills UI in `frontend/src/pages/RolesPage.jsx` or a reusable role-required-skill component; Map SPEC-004-FR-ROLE-001-SPEC-004-FR-ROLE-009; Acceptance: every role has Manage Required Skills, catalogue skills load, required proficiency selects 1-5, existing assignments display, add/update/remove and loading/error/empty states work; Affected files: RolesPage or role component and existing role/skill API services; Required tests: React Testing Library role required-skill CRUD/boundary/duplicate/empty/error tests in `frontend/src/test/`; AI-generated code only.
- [ ] T049 [US12] Integrate persisted role required skills into Skill Gap Analysis and Dashboard in `backend/src/main/java/com/skillbridge/tracker/service/SkillGapService.java` and `backend/src/main/java/com/skillbridge/tracker/service/DashboardService.java`; Map SPEC-004-FR-ROLE-010-SPEC-004-FR-ROLE-011 and SPEC-004-FR-DASH-008/SPEC-004-FR-DASH-010; Acceptance: gap and dashboard use current RoleRequiredSkill records, updates/removals immediately affect formulas and gap counts, missing required skill contributes 0, and no stale role requirement is used; Affected files: skill gap service, dashboard service, role required-skill repository; Required tests: JUnit/Mockito integration formula tests for add/update/remove and dashboard/gap consistency in `backend/src/test/java/com/skillbridge/tracker/`; AI-generated code only.

**US12 Checkpoint**: Target-role required-skill CRUD is persisted and drives gap and dashboard results.

## Phase 19: Testing and Coverage

- [ ] T050 [P] Generate backend unit tests for SPEC-004 in `backend/src/test/java/com/skillbridge/tracker/`; Map SPEC-004-FR-DASH-001-SPEC-004-FR-DASH-011, SPEC-004-FR-LEARN-001-SPEC-004-FR-LEARN-015, SPEC-004-FR-ROLE-001-SPEC-004-FR-ROLE-011; Acceptance: dashboard ranges, learning lifecycle/resource validation, required-skill 1-5/duplicates, and formulas pass positive/negative/boundary cases; Affected files: backend unit test classes; Required tests: JUnit 5/Mockito suite under Maven; AI-generated test code only.
- [ ] T051 [P] Generate backend Spring Boot/MockMvc integration tests in `backend/src/test/java/com/skillbridge/tracker/controller/`; Map SPEC-004-FR-DASH-001-SPEC-004-FR-DASH-011, SPEC-004-FR-LEARN-001-SPEC-004-FR-LEARN-015, SPEC-004-FR-ROLE-001-SPEC-004-FR-ROLE-011; Acceptance: REST CRUD/status/duplicate/persistence/range/formula behavior passes against H2, including 400/404/409 responses and restart continuity fixtures; Affected files: Spring Boot integration test classes; Required tests: `mvn test` and `mvn verify`; AI-generated test code only.
- [ ] T052 [P] Generate React component tests in `frontend/src/test/`; Map SPEC-004-FR-DASH-001-SPEC-004-FR-DASH-011, SPEC-004-FR-LEARN-001-SPEC-004-FR-LEARN-015, SPEC-004-FR-ROLE-001-SPEC-004-FR-ROLE-011; Acceptance: dashboard dropdown/filters/reset, learning CRUD/status/percentage, required-skill CRUD/loading/error/empty/validation, and 0/100 boundaries pass; Affected files: React test files and setup; Required tests: `npm test -- --run` and `npm run coverage`; AI-generated test code only.
- [ ] T053 Run backend and frontend regression suites and builds; Map SPEC-004-FR-DASH-001-SPEC-004-FR-DASH-011, SPEC-004-FR-LEARN-001-SPEC-004-FR-LEARN-015, SPEC-004-FR-ROLE-001-SPEC-004-FR-ROLE-011 and existing SPEC-003 behavior; Acceptance: `mvn clean verify`, `npm test -- --run`, `npm run coverage`, and `npm run build` pass; no existing SPEC-003 or core behavior regressions are introduced; Affected files: build/coverage configuration and test suites; Required tests: backend/frontend complete suites and production build; AI-generated test/configuration only.
- [ ] T054 Verify independent backend and frontend line coverage remains >85 percent; Map SPEC-004-FR-DASH-001-SPEC-004-FR-DASH-011, SPEC-004-FR-LEARN-001-SPEC-004-FR-LEARN-015, SPEC-004-FR-ROLE-001-SPEC-004-FR-ROLE-011 and NFR-006/NFR-007; Acceptance: JaCoCo and coverage-v8 generate HTML reports and fail below or equal to 85 percent; measured percentages are reported and no exclusions hide SPEC-004 behavior; Affected files: `backend/pom.xml`, `frontend/vite.config.js`, `frontend/package.json`; Required tests: `mvn clean verify` and `npm run coverage`; AI-generated configuration/tests only.

## Phase 20: Change Management

- [ ] T055 [P] Update `specs/SPEC_CHANGELOG.md` and the SPEC-004 change record in [spec.md](./spec.md) with regenerated components, test results, coverage, and no unapproved files; Map NFR-008/NFR-009 and all SPEC-004 requirement IDs; Acceptance: a dated entry identifies implementation components, test results, measured backend/frontend coverage, and every regenerated API/UI artifact; Affected files: `specs/SPEC_CHANGELOG.md`, `specs/001-skill-gap-tracker/spec.md`; Required tests: change-log consistency check; AI-generated documentation only.
- [ ] T056 [P] Run final SPEC-004 traceability validation across spec, plan, data model, contracts, tasks, backend/frontend tests, and change log; Map all SPEC-004 requirements and NFR-008/NFR-009; Acceptance: every SPEC-004 requirement maps to at least one task and test, every cited `Entity.field` is present in data-model and task text, no duplicate IDs/APIs/services, and no generated implementation outside SPEC-004 scope; Affected files: [spec.md](./spec.md), [plan.md](./plan.md), [data-model.md](./data-model.md), [openapi.yaml](./contracts/openapi.yaml), [tasks.md](./tasks.md), [SPEC_CHANGELOG.md](../../SPEC_CHANGELOG.md); Required tests: traceability/format validation commands and checklist review; AI-generated verification artifacts only.

## SPEC-004 Dependencies

- T037-T039 before T038 testing and dashboard completion.
- T040-T043 before T044-T046 learning lifecycle implementation.
- T047-T049 depend on existing target role and gap services.
- T050-T052 test implementation surfaces.
- T053 depends on T037-T052.
- T054 depends on T053; T055-T056 depend on T053-T054.

## SPEC-004 Parallel Opportunities

- T038 and T039 can proceed together after dashboard backend contract T037.
- T041 and T042 can proceed in parallel after resource model/DTO T040.
- T044 and T045 can proceed in parallel after recommendation T043.
- T047 and T048 can proceed in parallel for backend and frontend required-skill surfaces.
- T050-T052 can run independently across backend/frontend.
- T055 and T056 can run after verification evidence exists.

## SPEC-004 Implementation Strategy

1. Complete T037-T039 dashboard MVP.
2. Complete T040-T046 learning resource and progress MVP.
3. Complete T047-T049 required-skill integration MVP.
4. Complete T050-T052 tests.
5. Run T053-T054 verification and coverage.
6. Complete T055-T056 change management and traceability.

# Backend Coverage Expansion

## Phase 21: JaCoCo Coverage Recovery

- [X] T057 Analyze JaCoCo misses and prioritize employee, role, skill, gap, learning, and dashboard business logic.
- [X] T058 Add positive, negative, boundary, exception, and validation JUnit 5/Mockito tests for uncovered service branches.
- [X] T059 Extend controller delegation tests for learning resource and required-skill CRUD routes.
- [X] T060 Run `mvn clean verify` and confirm the JaCoCo 86 percent gate passes with at least 90 percent line coverage.

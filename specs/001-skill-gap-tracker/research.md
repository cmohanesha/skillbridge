# Phase 0 Research: Employee Skill Gap and Learning Path Tracker

## Decision: Spring Boot 3.5.x layered REST backend

**Rationale**: The approved stack provides Spring Web for resources, Spring Validation for request validation, Spring Data JPA for persistence, and a clear Controller -> Service -> Repository architecture.

**Alternatives considered**: Direct repository access from controllers was rejected because it weakens authorization, transaction, and gap-calculation consistency.

## Decision: DTOs for every REST request and response

**Rationale**: DTOs prevent internal entity exposure, stabilize JSON contracts, and allow validation annotations and centralized HTTP mapping.

**Alternatives considered**: Returning entities directly was rejected because it couples API behavior to persistence models and can expose internal fields.

## Decision: Constructor injection

**Rationale**: Constructor injection makes dependencies explicit, supports immutable configuration, and simplifies JUnit/Mockito testing.

**Alternatives considered**: Field injection was rejected because it is harder to test and hides dependencies.

## Decision: H2 with JPA and schema/index configuration

**Rationale**: H2 matches the approved database and supports the initial development and test profile. JPA entities provide portable mappings.

**Alternatives considered**: In-memory-only repositories were rejected because they do not satisfy persisted data behavior.

## Decision: Percentage-based readiness calculation

**Rationale**: Required-level achievement is summed, each achieved level is capped at the corresponding requirement, missing proficiency contributes zero, and the result is the achieved sum divided by required sum, rounded to a whole percentage.

**Alternatives considered**: Percentage of skills whose minimum level is met was rejected because it ignores partial improvement within a skill.

## Decision: Recalculate immediately on proficiency or role-requirement changes

**Rationale**: This avoids stale normal dashboard and gap views and matches FR-027.

**Alternatives considered**: Scheduled recalculation was rejected because the specification requires immediate relevant updates.

## Decision: Soft deletion for employees

**Rationale**: A deleted employee is excluded from active operations while assessments, gaps, and learning history remain available to authorized reports.

**Alternatives considered**: Physical deletion was rejected because it conflicts with historical traceability.

## Decision: Centralized authorization and exception handling

**Rationale**: Services enforce role capabilities and a global exception handler returns consistent, non-sensitive validation, conflict, authorization, and internal-error responses.

**Alternatives considered**: Controller-only checks were rejected because they would not protect service-level operations.

## Decision: Separate backend and frontend coverage gates

**Rationale**: JaCoCo and @vitest/coverage-v8 enforce >85% line coverage independently, preventing one suite from masking another.

**Alternatives considered**: Combined repository coverage was rejected because it would not guarantee both implemented surfaces are covered.

## Decision: Maven and Vite build verification

**Rationale**: Maven is the approved backend build tool and Vite is the approved frontend development/test tool.

**Alternatives considered**: No alternative build systems are needed for the approved scope.

## SPEC-003 Decision: Optional singular Employee current role

**Decision**: Add `Employee.currentRole` as an optional many-to-one relationship to `TargetRole`, while retaining the existing employee-target-role many-to-many collection for development assignments.

**Rationale**: This represents one current role without breaking existing assignments or records. Existing rows remain valid with null.

**Alternatives considered**: Reusing the target-role assignment collection as current role was rejected because it can represent multiple roles and cannot distinguish the current role.

## SPEC-003 Decision: Separate POST and PUT employee-skill operations

**Decision**: POST creates only, returns conflict for an existing `(employeeId, skillId)`, and PUT updates only an existing pair.

**Rationale**: This makes create/update semantics explicit and uses the existing database unique constraint to prevent duplicates.

**Alternatives considered**: Upsert-style POST was rejected because it does not clearly distinguish Save from Update and conflicts with expected duplicate prevention.

## SPEC-003 Decision: Required roleId for explicit gap requests

**Decision**: Use the existing `/employees/{employeeId}/gap-analysis` endpoint and make `roleId` required in the SPEC-003 UI contract. Preserve legacy omitted-roleId behavior as backward compatibility.

**Rationale**: It avoids duplicate APIs, validates both selected IDs, and supports existing clients.

**Alternatives considered**: A new gap endpoint or manual text IDs was rejected because they duplicate functionality and violate the internal-ID dropdown requirement.

## SPEC-004 Decision: Shared readiness calculation and dashboard role filter

**Decision**: Use `SkillGapService` as the source of truth for readiness and skill-gap results; dashboard filters 0-100 defaults and validates minimum <= maximum.

**Rationale**: This prevents dashboard and gap analysis from calculating different readiness values.

**Alternatives considered**: A separate dashboard formula was rejected because it could diverge from gap analysis.

## SPEC-004 Decision: Learning resource CRUD in the existing resource

**Decision**: Extend `LearningResource` and `LearningController` with courseId, durationHours, GET/PUT/DELETE, skill associations, and persisted progress transitions.

**Rationale**: Reuses existing entities and APIs while satisfying resource management.

**Alternatives considered**: A separate learning module was rejected as a duplicate implementation.

## SPEC-004 Decision: Explicit role-required-skill CRUD

**Decision**: Add REST operations under `/target-roles/{roleId}/required-skills` while retaining existing nested target-role requirement updates.

**Rationale**: Provides Manage Required Skills UI without replacing backward-compatible role APIs.

**Alternatives considered**: Using only nested role PUT was rejected because it does not provide independent add/update/remove operations.

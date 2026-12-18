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

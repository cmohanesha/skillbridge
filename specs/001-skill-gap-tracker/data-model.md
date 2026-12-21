# Data Model

## Employee

- Primary key: `id` BIGINT
- Unique: `employeeNumber` VARCHAR(50)
- Fields: `name`, `department`, `status`, `deletedAt`, `currentRole`
- Constraints: employee number and name required; name 2-120 characters; status ACTIVE or INACTIVE; soft-deleted records excluded from active queries
- Indexes: unique employee number; index `(status, deletedAt)`
- Relationships: one optional current TargetRole, many EmployeeSkill, many TargetRole assignments, many EmployeeLearningProgress
- SPEC-003: `currentRole` is an optional foreign key `current_role_id` to `TargetRole.id`; existing employee rows remain valid with null

## Skill

- Primary key: `id` BIGINT
- Unique: `name`
- Fields: `name`, `category`, `description`, `active`
- Constraints: name 2-100 characters; category 2-100; description maximum 500; active required
- Indexes: unique normalized name; index `(active, category)`

## EmployeeSkill

- Primary key: `id` BIGINT
- Foreign keys: `employeeId`, `skillId`
- Fields: `proficiencyLevel`, `assessmentDate`, `assessedBy`, `createdAt`, `updatedAt`
- Constraints: unique `(employeeId, skillId)` for current assignment; proficiency integer 1-5; assessment date cannot be future-dated; employee and skill must be active for new assignments
- Indexes: unique `(employeeId, skillId)`; index `(skillId, proficiencyLevel)`
- Relationships: Employee many-to-one; Skill many-to-one
- SPEC-003: POST creates a missing combination and must reject an existing pair with conflict; PUT updates only an existing pair; DELETE removes only that pair

EmployeeSkill represents current proficiency. Historical proficiency assessments may be retained in the same table through assessment history or a companion append-only history table if required during implementation.

## TargetRole

- Primary key: `id` BIGINT
- Unique: `(name)` in the active role namespace
- Fields: `name`, `description`, `status`
- Constraints: name 2-100 characters; description maximum 500; status DRAFT or ACTIVE or INACTIVE
- Indexes: unique name; index `(status)`
- Relationships: many RoleRequiredSkill; many Employee assignments

## RoleRequiredSkill

- Primary key: `id` BIGINT
- Foreign keys: `roleId`, `skillId`
- Fields: `requiredLevel`
- Constraints: unique `(roleId, skillId)`; requiredLevel integer 1-5; role and skill must be active for active role requirements
- Indexes: unique `(roleId, skillId)`; index `(skillId)`
- SPEC-004: add explicit CRUD operations; update requiredLevel only on existing pair; DELETE removes only the selected role/skill pair

## LearningResource

- Primary key: `id` BIGINT
- Unique: `(title, provider)`
- SPEC-004: Add unique `courseId`; add optional `durationHours`
- Fields: `title`, `provider`, `url`, `description`, `active`
- SPEC-004: `courseId` required and unique; `title` required; `description` required for learning management; `url` optional; `durationHours` optional and positive when present
- Constraints: title 2-150 characters; provider 2-100; URL valid and required; description maximum 1000
- Relationships: many-to-many with Skill through `LearningResourceSkill`
- Indexes: unique `(title, provider)`; index `(active)`

## LearningResourceSkill

- Primary key: `id` BIGINT
- Foreign keys: `learningResourceId`, `skillId`
- Constraints: unique `(learningResourceId, skillId)`
- Indexes: index `(skillId, learningResourceId)`

## EmployeeLearningProgress

- Primary key: `id` BIGINT
- Foreign keys: `employeeId`, `learningResourceId`
- Fields: `status`, `startedAt`, `completedAt`, `updatedAt`
- Constraints: unique `(employeeId, learningResourceId)`; status NOT_STARTED, IN_PROGRESS, COMPLETED, or CANCELED; completedAt required for COMPLETED
- SPEC-004: Lifecycle for the main workflow is NOT_STARTED -> IN_PROGRESS -> COMPLETED; CANCELED remains only as a backward-compatible legacy status if not separately removed
- SPEC-004: repeated Start/Complete actions must not create another row and invalid transitions must be rejected
- Indexes: unique `(employeeId, learningResourceId)`; index `(employeeId, status)`

## Assignment and Gap Storage

Employee-to-role assignment is a join entity with unique `(employeeId, roleId)`, active role enforcement, assignment date, and optional removal date. Gap and readiness summaries may be calculated synchronously and stored as calculated snapshots, preserving latest and historical values. If snapshots are retained, uniqueness applies only to one current snapshot and calculation date identifies history.

## Readiness Formula

For a role with required skills:

`achieved = sum(min(employeeLevel or 0, requiredLevel))`
`required = sum(requiredLevel)`
`readinessPercentage = achieved == 0 and required > 0 ? 0 : round(achieved * 100 / required)`

A role with no required skills has no calculated percentage and is marked incomplete. Missing proficiency contributes zero.

## SPEC-003 Gap Formula

For each required skill:

`gap = max(requiredLevel - currentLevel, 0)`
`currentLevel = 0` when no EmployeeSkill record exists

Overall readiness:

`readinessPercentage = round(100 * sum(min(currentLevel, requiredLevel)) / sum(requiredLevel))`

If `sum(requiredLevel) == 0`, readiness is not applicable.

# Quickstart Validation Guide

## Prerequisites

- Java 17
- Maven
- Node.js with npm
- A browser

## Planned Backend Validation

```text
cd backend
mvn test
mvn verify
```

Expected:
- JUnit and Spring integration tests pass.
- JaCoCo backend line coverage exceeds 85%.
- REST contract tests cover success, validation, authorization, conflict, not-found, and boundary cases.

## Planned Frontend Validation

```text
cd frontend
npm install
npm test -- --run
npm run coverage
```

Expected:
- Vitest and React Testing Library suites pass.
- @vitest/coverage-v8 frontend line coverage exceeds 85%.
- Employee, skill, role, gap, recommendation, and dashboard flows are exercised.

## End-to-End Validation Scenarios

1. Administrator creates an employee and technical skills.
2. Administrator assigns proficiency 1 and 5, including boundary tests.
3. Administrator creates an active target role with required skill levels.
4. Skill-gap analysis shows missing, shortfall, met, and exceeded states.
5. Readiness is calculated at 0%, 100%, and a fractional value rounded per specification.
6. Course recommendations list administrator-curated resources for gaps.
7. Employee learning progress moves through valid states.
8. Dashboard shows readiness percentage, gaps, courses, and progress.
9. Unauthorized Employee/Manager actions are rejected.
10. Soft-deleted employees are removed from active workflows but retain historical records.

## SPEC-003 Validation Scenarios

1. Create an employee without Current Role and verify it remains valid.
2. Load target roles in the Employee form, select one, save, reopen, and verify it persists.
3. Edit Current Role and clear it; verify save and employee details reflect the result.
4. Open Manage Skills, assign a skill at proficiency 1 and 5 boundaries, and verify duplicate assignment conflict.
5. Update existing proficiency and remove the employee-skill pair.
6. Restart the application and verify persisted employee skills remain available.
7. Open gap analysis and select Employee and Target Role dropdown values.
8. Verify missing skill proficiency is 0, gap is max(required-current,0), and readiness uses the specified sum formula.
9. Verify unknown employee, unknown role, and role with no required skills return clear contract statuses.

## Automated Quality Gate

Both coverage reports must be generated and checked independently. A 85.0% or lower line coverage result fails; a >85.0% result passes.

## SPEC-004 Validation Scenarios

1. Open the dashboard, verify target-role dropdown, 0/100 defaults, Apply, Reset, no-match, loading, and API-error states.
2. Reject minimum > maximum and values outside 0-100.
3. Create, view, edit, and delete a learning resource with course ID, description, skills, URL, and duration.
4. Verify recommendations only include resources for current proficiency below required proficiency.
5. Start and complete learning progress; verify NOT_STARTED -> IN_PROGRESS -> COMPLETED and duplicate prevention.
6. Restart the backend and verify completed learning progress remains persisted.
7. Manage role required skills; add/update/remove 1-5 levels and prevent duplicates.
8. Verify Skill Gap Analysis and Dashboard change immediately after role-required-skill updates.

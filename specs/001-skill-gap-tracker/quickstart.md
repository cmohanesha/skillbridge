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

## Automated Quality Gate

Both coverage reports must be generated and checked independently. A 85.0% or lower line coverage result fails; a >85.0% result passes.

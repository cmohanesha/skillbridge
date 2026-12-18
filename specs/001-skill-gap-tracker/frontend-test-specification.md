# Frontend Test Specification

| Area | Specification criteria | Test scenarios |
|---|---|---|
| Dashboard rendering | FR-020-FR-021 | Successful rows, filters, 0/100 percentage values, employee/role display |
| Employee list | FR-001-FR-002 | Loaded employee rows, empty list, API failure |
| Employee creation form | FR-001-FR-002, FR-005 | Valid submit, server conflict, loading and validation feedback |
| Employee validation | FR-001-FR-002 | Required fields, missing data, boundary/invalid API response |
| Skill management | FR-003-FR-005 | Create, list, deactivate, duplicate/validation API errors |
| Target role selection | FR-009-FR-010 | Role list, DRAFT/ACTIVE/INACTIVE display, empty role state |
| Skill gap display | FR-011-FR-015 | MISSING, SHORTFALL, MET, EXCEEDED, 0/100/incomplete role |
| Learning recommendations | FR-016-FR-017, FR-029 | Recommended courses, no-gap, no-resource, API failure |
| Learning progress | FR-018-FR-019 | IN_PROGRESS/COMPLETED/CANCELED states, start/complete actions |
| API error handling | NFR-001-NFR-003 | Rejected Axios calls and visible non-sensitive error messages |
| Loading states | NFR-004 | Pending request feedback with existing UI stable |
| Empty states | FR-020-FR-024 | Empty employees, skills, roles, gaps, recommendations, dashboard |

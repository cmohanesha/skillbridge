# Backend Test Specification

| Area | Specification criteria | Unit/MockMvc scenarios | Boundary/invalid scenarios |
|---|---|---|---|
| Employee CRUD | FR-001, FR-001-DELETE, FR-002, FR-005 | Create, read, update, list, soft delete | Missing fields, duplicate number, not found, maximum-length fields |
| Skill CRUD | FR-003-FR-005 | Create, read, update, list, deactivate | Duplicate name, missing name/category, 2/100-character boundaries |
| Employee skills | FR-006-FR-008, FR-028 | Assign and list technical skills | 0/6 invalid, 1/5 valid, future assessment, inactive skill |
| Target roles | FR-009-FR-010, FR-022-FR-026 | Create, update, deactivate, assign, remove | Duplicate skill/role, inactive/draft role, empty required skills |
| Skill gaps | FR-011-FR-015, FR-027 | MISSING, SHORTFALL, MET, EXCEEDED, 0/100/fractional readiness | Empty role, missing role assignment, stale/incomplete result |
| Learning recommendations | FR-016-FR-017, FR-029 | Curated resources for gaps, no-gap result | Missing skill, unavailable resource, duplicate resource/skill mapping |
| Learning progress | FR-018-FR-19 | Create, list, update progress | Invalid status, duplicate progress, completed course without proficiency change |
| Exception handling | NFR-002-NFR-003 | 400, 404, 409, 403-style and unexpected errors | Malformed JSON, missing fields, negative IDs |
| Dashboard | FR-020-FR-021 | Filter and aggregate readiness | 0/100 ranges, reversed range, out-of-range percentage |

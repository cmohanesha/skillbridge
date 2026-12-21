# Feature Specification: Employee Skill Gap and Learning Path Tracker

**Feature Branch**: `001-skill-gap-tracker`

**Created**: 2026-12-18

**Status**: Draft

**Input**: User description: "Build an Employee Skill Gap and Learning Path Tracker using Spec-Driven Development. Functional requirements include employee management, skill management, employee skill proficiency tracking, target role management, skill gap analysis, learning recommendations, and an employee readiness dashboard."

## SPEC-003 Change Addendum

**Change ID**: SPEC-003

**Title**: Employee Role, Skill Assignment and Gap Analysis Fixes

**Status**: Approved for specification update

This change corrects existing employee, skill-assignment, and skill-gap behavior without creating a separate application or unrelated feature.

## SPEC-004 Change Addendum

**Change ID**: SPEC-004

**Title**: Employee Readiness Dashboard, Learning Recommendations and Target Role Required Skills Enhancements

**Status**: Approved for specification update

This enhancement extends the existing SkillBridge application for clearer dashboard filtering, managed learning resources and progress, and role-level required-skill management. It does not create a separate application or duplicate module.

## Clarifications

### Session 2026-12-18

- Q: How should employee readiness be classified? → A: Readiness percentage with a role-level percentage summary
- Q: Which primary user roles should access the system? → A: Employee/Manager/Admin
- Q: When should skill gaps and readiness be recalculated? → A: Immediately after relevant changes
- Q: Who may submit or update employee proficiency assessments? → A: Administrators only
- Q: How should learning recommendations be sourced for a skill gap? → A: Administrator-curated catalog only

### Specification Update 2026-12-18

- Added employee deletion with historical retention, technical-skill assignment, 1-to-5 proficiency validation, percentage-based readiness calculation, course completion tracking, measurable acceptance criteria for every functional requirement, non-functional requirements, and specification change tracking.
- Added SPEC-003 for current-role selection, employee skill assignment, and corrected skill-gap calculations.

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Manage the Employee and Skill Directory (Priority: P1)

An HR or learning administrator maintains an accurate employee directory and a reusable catalog of skills. The administrator can add, update, deactivate, search, and view employee and skill records.

**Why this priority**: Employees and skills are the foundational data required by every other capability.

**Independent Test**: An administrator can create and update employee and skill records, deactivate a record, and find active records through search without any proficiency or recommendation features being available.

**Acceptance Scenarios**:

1. **Given** an administrator is viewing employee management, **When** required employee information is entered and saved, **Then** the employee is available in search and employee lists.
2. **Given** an employee record is active, **When** an administrator updates allowed fields or assigns a technical skill, **Then** the changes are saved and shown in the employee profile.
3. **Given** an employee or skill is active, **When** an administrator deletes or deactivates it with a confirmed action, **Then** it is excluded from default active lists while historical records remain available to authorized users.
4. **Given** an administrator searches employees or skills, **When** the search is run, **Then** matching records are returned and can be filtered by status.
5. **Given** invalid or duplicate employee data is submitted, **When** the administrator saves it, **Then** the system rejects the change and identifies the invalid fields without changing existing records.

---

### User Story 2 - Record and Review Employee Skill Proficiency (Priority: P1)

An employee or authorized assessor records and reviews proficiency for each skill. Proficiency evidence and assessment history make current skill strength understandable.

**Why this priority**: Reliable proficiency data is required to determine skill gaps and readiness.

**Independent Test**: An authorized user can assign proficiency to an employee for a skill, update it, and review its assessment history independently of target roles or learning recommendations.

**Acceptance Scenarios**:

1. **Given** an active employee and skill, **When** an authorized user records a proficiency level with an assessment date, **Then** the employee skill profile shows the recorded level and date.
2. **Given** a proficiency record already exists, **When** an authorized user adds a new assessment, **Then** the latest assessment becomes the current level and prior assessments remain available in history.
3. **Given** an employee profile is opened, **When** proficiency records are reviewed, **Then** the employee's skills are grouped by level and identify which records are missing or outdated.
4. **Given** a user does not have assessment authority, **When** the user attempts to change a proficiency record, **Then** the change is denied and no data is altered.
5. **Given** an administrator enters proficiency 0 or 6, **When** the assessment is submitted, **Then** the system rejects it and allows no record change.
6. **Given** an administrator assigns proficiency 1 or 5, **When** the assessment is submitted, **Then** the boundary values are accepted and reflected in the employee profile.

---

### User Story 3 - Define Target Roles and Required Skills (Priority: P2)

A learning administrator or manager creates target roles and defines the skills and minimum proficiency levels required for each role. Employees can be associated with one or more target roles for development planning.

**Why this priority**: Target roles establish the desired skill profile used for gap and readiness analysis.

**Independent Test**: An authorized user can create a role, define its skill requirements, assign it to employees, and revise it independently of learning recommendation generation.

**Acceptance Scenarios**:

1. **Given** an administrator is creating a target role, **When** required role information and skill requirements are entered, **Then** the role is saved as active or draft according to the administrator's status selection.
2. **Given** a target role has required skills, **When** an employee is assigned to that role, **Then** the employee and role appear in each other's relevant records.
3. **Given** a target role is updated, **When** a skill requirement or minimum level changes, **Then** the role revision is visible while previously calculated gap results remain traceable.
4. **Given** an inactive or draft role, **When** an employee assignment is attempted, **Then** the system prevents the assignment and explains the role status.

---

### User Story 4 - Analyze Skill Gaps and Readiness (Priority: P2)

An employee or manager requests a skill gap analysis against a target role. The system shows which skills meet, exceed, or fall below the role requirements and calculates an overall readiness percentage.

**Why this priority**: Gap analysis turns employee and role data into clear development priorities.

**Independent Test**: Given an employee with proficiency records and an assigned target role, a user can view an accurate gap report and readiness summary.

**Acceptance Scenarios**:

1. **Given** an employee is assigned to a target role, **When** gap analysis is opened, **Then** every required skill is compared with the employee's current proficiency.
2. **Given** a required skill has no proficiency record, **When** gap analysis is calculated, **Then** the skill is identified as missing and contributes to a readiness gap.
3. **Given** an employee meets or exceeds every required skill level, **When** readiness is calculated, **Then** the role readiness percentage is 100 percent.
4. **Given** one or more required skill levels are not met, **When** readiness is calculated, **Then** the report shows unmet skills, the required level, the current level, the gap magnitude, and a percentage from 0 through 100.
5. **Given** a required skill has no assessment, **When** readiness is calculated, **Then** that skill contributes zero achievement to the percentage and is shown as missing.
6. **Given** a role has no required skills, **When** readiness is requested, **Then** the system reports that readiness cannot be calculated and marks the role as incomplete.

---

### User Story 5 - Receive Learning Recommendations (Priority: P2)

An employee or manager receives prioritized learning recommendations for the skills identified as gaps. Recommendations explain how they support role readiness and can be tracked through completion.

**Why this priority**: Recommendations provide an actionable learning path instead of only reporting deficiencies.

**Independent Test**: With a known skill gap, an authorized user can view, select, and track a learning recommendation independently of the dashboard.

**Acceptance Scenarios**:

1. **Given** an employee has one or more skill gaps, **When** learning recommendations are requested, **Then** courses are mapped to the missing skills and grouped in descending gap-priority order.
2. **Given** a learning item is unavailable or no longer suitable, **When** the learning path is reviewed, **Then** the item is identified as unavailable or completed and does not remain an active priority.
3. **Given** an employee starts or completes a recommended course, **When** the course status is updated, **Then** progress is visible in the employee's learning path.
4. **Given** no skill gaps exist, **When** learning recommendations are opened, **Then** the system indicates that no immediate learning actions are required.

---

### User Story 6 - Monitor Employee Readiness (Priority: P3)

A manager or learning administrator uses a dashboard to understand readiness across employees and target roles, identify highest-priority gaps, and review progress over time.

**Why this priority**: Aggregate visibility enables workforce planning and follow-up.

**Independent Test**: With readiness and learning data available, an authorized dashboard user can filter, sort, and open employee or role summaries.

**Acceptance Scenarios**:

1. **Given** multiple employees have readiness results, **When** the dashboard is opened, **Then** readiness percentage summaries are shown and employees can be filtered by target role, percentage range, and skill.
2. **Given** an employee dashboard record is selected, **When** the user opens its detail view, **Then** the employee's role target, readiness percentage, gaps, recommendations, and course progress are visible together.
3. **Given** learning or proficiency data changes, **When** the dashboard is refreshed, **Then** the displayed summary reflects the latest available results.
4. **Given** the user lacks dashboard access, **When** the dashboard is requested, **Then** access is denied and no employee information is disclosed.

---

### User Story 7 - Assign a Current Role to an Employee (Priority: P1)

An authorized employee administrator selects a current target role for an employee while creating or editing that employee. The selected role is saved, displayed in employee details, and may be changed or cleared.

**Why this priority**: Current role is required context for employee profiles and gap analysis.

**Independent Test**: An administrator can create an employee with no role, create or edit an employee with an existing target role, and confirm the role remains visible after reopening the employee.

**Acceptance Scenarios**:

1. **Given** the employee create or edit screen is open, **When** target roles exist, **Then** a Current Role dropdown is visible and lists the existing target roles.
2. **Given** no Current Role is selected, **When** the employee is created or updated, **Then** the employee is saved successfully with no current role.
3. **Given** a target role is selected, **When** the employee is saved, **Then** that role is stored against the employee and shown in employee details.
4. **Given** an employee already has a current role, **When** the employee edit screen is opened and saved, **Then** the selected role is preserved unless the user explicitly changes or clears it.
5. **Given** a target role is no longer available or active, **When** employee details are viewed, **Then** the historical selected role remains identifiable without allowing it as a new selection.

---

### User Story 8 - Manage Employee Skills and Proficiency (Priority: P1)

An authorized employee administrator opens Manage Skills for an employee, selects skills from the skill catalogue, and assigns or updates proficiency levels from 1 to 5. The administrator can remove assignments and review assigned skills in employee details.

**Why this priority**: Employee skill assignments are the source data for gap analysis and readiness calculations.

**Independent Test**: An administrator can assign, update, and remove a skill independently, and reopening the application still shows persisted assignments.

**Acceptance Scenarios**:

1. **Given** an employee is in the employee list, **When** the user views the row or actions, **Then** a Manage Skills button is visible.
2. **Given** Manage Skills is opened, **When** catalogue skills are available, **Then** available skills are displayed in a screen or modal.
3. **Given** a skill and proficiency level 1 through 5 are selected, **When** the assignment is saved, **Then** the employee-skill combination is persisted and shown in the employee details.
4. **Given** a skill is already assigned, **When** its proficiency is changed and saved, **Then** the existing level is updated rather than duplicated.
5. **Given** an assigned skill is selected for removal, **When** removal is confirmed, **Then** it is removed while the skill catalogue record remains available.
6. **Given** an invalid proficiency level or duplicate employee-skill combination is submitted, **When** save is attempted, **Then** the system rejects the request and leaves existing assignments unchanged.

---

### User Story 9 - Select Employee and Role for Skill Gap Analysis (Priority: P1)

A user performs Skill Gap Analysis by selecting an employee and target role from dropdowns populated by existing records. The analysis uses internal identifiers and shows skill-level gaps and the overall readiness percentage.

**Why this priority**: A selectable, accurate analysis flow is the primary way users identify missing skills and readiness.

**Independent Test**: A user can select an employee and target role, execute analysis, and verify skill-wise gaps and readiness against known proficiency and role requirements.

**Acceptance Scenarios**:

1. **Given** employees and target roles exist, **When** the Skill Gap Analysis screen is opened, **Then** Employee and Target Role dropdowns are populated from the backend.
2. **Given** dropdown selections are made, **When** analysis is run, **Then** the request uses the selected employee and target-role internal identifiers.
3. **Given** a required skill has no employee proficiency, **When** analysis is calculated, **Then** that employee skill is treated as level 0.
4. **Given** required and current levels are known, **When** gap details are calculated, **Then** each gap equals the maximum of required level minus current level and zero.
5. **Given** every required skill and employee proficiency is known, **When** readiness is calculated, **Then** the displayed percentage equals 100 multiplied by the sum of each minimum current/required level divided by the sum of required levels.
6. **Given** a role has no required skills, **When** analysis is requested, **Then** the system identifies that readiness cannot be calculated and does not display a misleading percentage.

---

### User Story 10 - Filter Employee Readiness by Role and Percentage (Priority: P1)

A manager or administrator filters the readiness dashboard by target role and a minimum/maximum readiness range. The dashboard shows employee name, target role, readiness percentage, and skill gap count using current backend results.

**Why this priority**: Clear filters are required for users to find employees needing development.

**Independent Test**: The dashboard can load target roles, apply 0-100 defaults and custom ranges, reset filters, show loading/error/no-match states, and return only matching backend readiness rows.

**Acceptance Scenarios**:

1. **Given** target roles exist, **When** the dashboard opens, **Then** the Target Role dropdown is populated and the minimum and maximum readiness values default to 0 and 100.
2. **Given** a role and readiness range are selected, **When** Apply is used, **Then** only matching employee readiness results are shown.
3. **Given** no employees match, **When** Apply is used, **Then** an appropriate no-match message is displayed.
4. **Given** minimum readiness is greater than maximum readiness or a value is outside 0-100, **When** Apply is used, **Then** validation errors are shown and no filter request is sent.
5. **Given** filters have been changed, **When** Reset Filters is used, **Then** role selection is cleared and minimum/maximum restore to 0/100.
6. **Given** dashboard data is loading or the backend request fails, **When** the dashboard is refreshed or filtered, **Then** loading and error states are displayed without stale or fabricated rows.

---

### User Story 11 - Manage and Track Learning Resources (Priority: P1)

An authorized learning administrator maintains learning resources and associates them with one or more technical skills. Employees and managers receive only resources relevant to unmet skill requirements and can start or complete tracked learning.

**Why this priority**: Learning resources and persisted progress are required to turn skill gaps into actionable learning paths.

**Independent Test**: A resource can be created, edited, viewed, deleted, associated with skills, recommended for a gap, started, completed, and reloaded after refresh or restart.

**Acceptance Scenarios**:

1. **Given** an authorized administrator, **When** a learning resource is created with title and required catalog fields, **Then** the resource is saved and listed.
2. **Given** a learning resource exists, **When** it is edited or deleted, **Then** its details or availability change while historical completed progress remains traceable.
3. **Given** a resource is associated with a skill, **When** an employee's current proficiency is below that skill's required proficiency, **Then** the resource appears in recommendations.
4. **Given** a recommended resource is in NOT_STARTED status, **When** Start Learning is selected, **Then** status changes to IN_PROGRESS and no duplicate progress record is created.
5. **Given** a progress record is IN_PROGRESS, **When** Complete Learning is selected, **Then** status changes to COMPLETED and course completion does not change skill proficiency.
6. **Given** an action is repeated or an invalid transition is attempted, **When** it is submitted, **Then** the system rejects or does not duplicate the action and displays a clear message.
7. **Given** progress exists, **When** the page is refreshed or the backend restarts, **Then** completed and in-progress status remain available.
8. **Given** learning progress records exist, **When** completion percentage is calculated, **Then** it equals completed resources divided by recommended or tracked resources multiplied by 100, rounded consistently.

---

### User Story 12 - Manage Target Role Required Skills (Priority: P1)

An authorized administrator manages required skills for each target role through a dedicated role action. Required skill proficiency, updates, removals, and persistence feed gap analysis and readiness calculations.

**Why this priority**: Required-role skill records define every dashboard and gap result.

**Independent Test**: A role can have multiple catalogue skills assigned at levels 1-5, update/remove those records, restart, and verify gap and dashboard results reflect the changes.

**Acceptance Scenarios**:

1. **Given** a target role is listed, **When** its actions are viewed, **Then** a Manage Required Skills button is visible.
2. **Given** Manage Required Skills is opened, **When** the catalogue loads, **Then** available skills and existing required skill assignments are displayed.
3. **Given** a skill and required proficiency 1-5 are selected, **When** Save is used, **Then** the role-skill assignment is persisted.
4. **Given** an existing role-skill assignment, **When** required proficiency is updated or removed, **Then** gap and readiness results use the latest requirement.
5. **Given** the same skill is assigned twice to a role, **When** assignment is attempted, **Then** it is rejected without changing the existing assignment.
6. **Given** a role requirement changes, **When** Skill Gap Analysis or the Readiness Dashboard is opened, **Then** the updated required levels are reflected.

---

### Edge Cases

- An employee is assigned to multiple target roles with conflicting skill requirements; the system presents each role separately and a combined priority view.
- A target role has no required skills; the system does not calculate gaps and records the role as incomplete until at least one skill requirement is defined.
- A skill is deactivated after proficiency or target-role records exist; existing history remains viewable but the skill cannot be assigned to new requirements or assessments.
- A proficiency assessment is recorded for a future date; the system validates the date and prevents future-dated records unless explicitly authorized.
- A learning recommendation is marked complete before reassessment; the system records completion but does not automatically change skill proficiency.
- No learning resources are available for a gap; the system identifies the unmet skill and states that no recommendation is currently available.
- Duplicate employee or skill records are attempted; the system detects matching key identifiers or names and provides a confirmation or merge decision.
- An employee has no current role; employee creation remains valid and role-dependent gap analysis requires a separately selected target role.
- A target role is changed or removed after being selected as an employee's current role; existing employee detail remains traceable and the unavailable role cannot be newly selected.
- A duplicate employee-skill assignment is attempted; the system rejects it and displays the existing assignment.
- A proficiency value is 0, negative, greater than 5, decimal, or nonnumeric; the system rejects it and leaves the employee-skill level unchanged.
- A missing employee skill contributes zero only during gap and readiness calculation and does not create an assignment record unless the user assigns it.
- A target role has no required skills or a zero-sum requirement set; skill-gap analysis reports that readiness is not applicable instead of dividing by zero.
- Minimum dashboard readiness is greater than maximum; the system rejects the filter and leaves results unchanged.
- A target role has no employees matching the selected readiness range; the dashboard displays a no-match message.
- A learning resource is associated with multiple skills; it may be recommended for every applicable unmet skill without duplicate progress records.
- Duplicate learning progress for the same employee/resource is attempted; the system returns an existing record or conflict and does not create a second record.
- Start is repeated for IN_PROGRESS or Complete is repeated for COMPLETED; the system does not duplicate data and explains the existing status.
- A COMPLETED learning resource is later requested for a new recommendation; it remains completed and does not overwrite completion history.
- A role required-skill pair is duplicated; the system rejects the duplicate and preserves the existing required level.
- A role has required skills removed while historical gaps exist; existing gap history remains viewable and future calculations exclude removed requirements.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: System MUST allow authorized administrators to create, view, search, update, and deactivate employee records.
- **FR-001-DELETE**: System MUST allow authorized administrators to delete an employee record using soft deletion, preserving historical assessments, gap results, and learning progress for authorized reporting.
- **FR-002**: Employee records MUST include the employee identifier, name, status, and organizational assignment needed for workforce reporting.
- **FR-003**: System MUST allow authorized administrators to create, view, search, update, and deactivate skill records.
- **FR-004**: Skill records MUST include a unique skill name, category, description, and active status.
- **FR-005**: System MUST prevent duplicate active employees or skills that use the same configured unique identifier or name.
- **FR-006**: System MUST allow authorized users to assign an employee a proficiency level for a skill and record the assessment date.
- **FR-006-ASSIGN**: System MUST allow authorized administrators to assign or remove technical skills from an employee profile.
- **FR-007**: System MUST maintain proficiency assessment history and identify the latest assessment as the employee's current level.
- **FR-008**: Proficiency levels MUST use integer values from 1 through 5, where 1 is beginner and 5 is expert.
- **FR-009**: System MUST allow authorized users to create and update target roles with name, description, status, and required skill levels.
- **FR-010**: System MUST allow authorized users to assign an active target role to one or more employees and remove assignments.
- **FR-011**: System MUST compare an employee's current proficiency for every skill required by a target role.
- **FR-012**: For every required skill, gap analysis MUST identify missing proficiency, level shortfall, level met, or level exceeded.
- **FR-013**: System MUST calculate each assigned role's skill readiness percentage. For each required skill, achievement MUST be capped at the required level, missing proficiency MUST contribute zero, and the percentage MUST equal the sum of achieved levels divided by the sum of required levels multiplied by 100, rounded to the nearest whole percentage.
- **FR-014**: Gap results MUST include the target role, employee, required level, current level, gap size, and calculation date.
- **FR-015**: System MUST preserve previous gap and readiness results when role requirements or employee proficiency change.
- **FR-016**: System MUST provide prioritized learning recommendations from an administrator-curated catalog for each unmet skill.
- **FR-017**: Recommendations MUST identify the skill, purpose, priority, availability, and progress status.
- **FR-018**: System MUST allow authorized users to update learning recommendation progress through not started, in progress, completed, and canceled states.
- **FR-019**: Completing a learning recommendation MUST NOT automatically change an employee's proficiency level.
- **FR-020**: System MUST provide an employee readiness dashboard showing role assignments, readiness percentages, skill gaps, courses, and learning progress.
- **FR-021**: Dashboard users MUST be able to filter and sort by employee, target role, readiness percentage range, and priority skill.
- **FR-022**: System MUST restrict employee, proficiency, role, recommendation, and dashboard actions according to the user's authorized role.
- **FR-023**: System MUST reject prohibited changes and leave employee, skill, role, proficiency, or recommendation data unchanged.
- **FR-024**: System MUST allow Employees to view their own profile, readiness, gaps, and learning progress.
- **FR-025**: System MUST allow Managers to view readiness and learning information for their assigned team, assign target roles, and view gap and recommendation summaries.
- **FR-026**: System MUST allow Administrators to manage employees, skills, target roles, role requirements, and learning recommendations, subject to data validation rules.
- **FR-027**: System MUST recalculate affected skill gaps and target-role readiness immediately after an employee's proficiency changes or a target role's requirements change.
- **FR-028**: System MUST allow only Administrators to create or update employee proficiency assessments.
- **FR-029**: System MUST allow Administrators to curate learning catalog items and associate each item with one or more skills.
- **SPEC-004-FR-DASH-001**: The readiness dashboard MUST replace manual Target Role ID entry with a dropdown populated from target-role records.
- **SPEC-004-FR-DASH-002**: The minimum readiness filter MUST be labeled "Minimum Readiness (%)".
- **SPEC-004-FR-DASH-003**: The maximum readiness filter MUST be labeled "Maximum Readiness (%)".
- **SPEC-004-FR-DASH-004**: Readiness filters MUST accept integer values from 0 through 100.
- **SPEC-004-FR-DASH-005**: Minimum Readiness MUST default to 0.
- **SPEC-004-FR-DASH-006**: Maximum Readiness MUST default to 100.
- **SPEC-004-FR-DASH-007**: Apply MUST filter readiness rows using the selected target role and readiness range.
- **SPEC-004-FR-DASH-008**: Readiness rows MUST display employee name, target role, readiness percentage, and skill gap count.
- **SPEC-004-FR-DASH-009**: The dashboard MUST provide Reset Filters.
- **SPEC-004-FR-DASH-010**: The dashboard MUST display an explicit no-match message when filters return no employees.
- **SPEC-004-FR-DASH-011**: Minimum Readiness MUST NOT exceed Maximum Readiness.
- **SPEC-004-FR-LEARN-001**: The system MUST provide learning-resource management for create, view, edit, and delete operations.
- **SPEC-004-FR-LEARN-002**: A learning resource MUST contain a unique Course ID, Course Title, Description, associated skill or skills, optional URL, and optional duration in hours.
- **SPEC-004-FR-LEARN-003**: A learning resource MUST support association with one or more technical skills.
- **SPEC-004-FR-LEARN-004**: Course recommendations MUST be generated from employee skill-gap records.
- **SPEC-004-FR-LEARN-005**: A course MUST be recommended only for a skill whose current proficiency is lower than the required proficiency.
- **SPEC-004-FR-LEARN-006**: Recommendations MUST display course title, associated skill, skill gap, description, learning status, and available actions.
- **SPEC-004-FR-LEARN-007**: A NOT_STARTED recommendation MUST provide Start Learning.
- **SPEC-004-FR-LEARN-008**: Start Learning MUST change NOT_STARTED to IN_PROGRESS.
- **SPEC-004-FR-LEARN-009**: An IN_PROGRESS recommendation MUST provide Complete Learning.
- **SPEC-004-FR-LEARN-010**: Complete Learning MUST change IN_PROGRESS to COMPLETED.
- **SPEC-004-FR-LEARN-011**: Learning progress status and dates MUST be persisted for application and backend restart continuity.
- **SPEC-004-FR-LEARN-012**: The system MUST calculate learning completion percentage as completed tracked resources divided by tracked resources, multiplied by 100.
- **SPEC-004-FR-LEARN-013**: The system MUST prevent duplicate progress records for the same employee and learning resource.
- **SPEC-004-FR-LEARN-014**: A COMPLETED learning status MUST remain completed after refresh or backend restart.
- **SPEC-004-FR-LEARN-015**: The system MUST reject invalid status transitions and repeated terminal actions with clear messages.
- **SPEC-004-FR-ROLE-001**: Each target role MUST provide Manage Required Skills.
- **SPEC-004-FR-ROLE-002**: Required-skill management MUST load selectable skills from the existing skill catalogue.
- **SPEC-004-FR-ROLE-003**: Required-skill management MUST support required proficiency levels from 1 through 5.
- **SPEC-004-FR-ROLE-004**: A target role MUST support multiple required skills.
- **SPEC-004-FR-ROLE-005**: Users authorized to manage roles MUST be able to update required proficiency.
- **SPEC-004-FR-ROLE-006**: Users authorized to manage roles MUST be able to remove required skills.
- **SPEC-004-FR-ROLE-007**: The system MUST prevent duplicate skill assignments for the same target role.
- **SPEC-004-FR-ROLE-008**: Target-role required skills MUST be persisted and remain available after restart.
- **SPEC-004-FR-ROLE-009**: Target Role Details MUST display required skills and proficiency levels.
- **SPEC-004-FR-ROLE-010**: Skill Gap Analysis MUST use persisted role required-skill records.
- **SPEC-004-FR-ROLE-011**: Employee Readiness Dashboard MUST use persisted role required-skill records.
- **SPEC-003-FR-001**: Employee Create and Edit screens MUST provide a visible Current Role dropdown.
- **SPEC-003-FR-002**: The Current Role dropdown MUST be populated with existing target roles.
- **SPEC-003-FR-003**: Saving an employee MUST persist the selected current target role when one is selected.
- **SPEC-003-FR-004**: Employee Details MUST display the employee's current role.
- **SPEC-003-FR-005**: Users authorized to edit employees MUST be able to change or clear the current role.
- **SPEC-003-FR-006**: Current Role MUST be optional when creating an employee.
- **SPEC-003-FR-007**: Employee lists MUST provide a Manage Skills action for each employee.
- **SPEC-003-FR-008**: The Manage Skills action MUST open a skill-management screen or modal for the selected employee.
- **SPEC-003-FR-009**: Manage Skills MUST display skills available from the skill catalogue.
- **SPEC-003-FR-010**: Authorized users MUST be able to assign a catalogue skill to an employee.
- **SPEC-003-FR-011**: Employee skill assignments MUST support a current proficiency integer from 1 through 5.
- **SPEC-003-FR-012**: Authorized users MUST be able to update the proficiency of an existing employee-skill assignment.
- **SPEC-003-FR-013**: Authorized users MUST be able to remove an employee-skill assignment.
- **SPEC-003-FR-014**: Employee-skill assignments and proficiency levels MUST remain persisted across application restarts.
- **SPEC-003-FR-015**: Employee Details MUST display each assigned skill and its current proficiency.
- **SPEC-003-FR-016**: Skill Gap Analysis MUST provide an Employee dropdown instead of requiring manual Employee ID entry.
- **SPEC-003-FR-017**: Skill Gap Analysis MUST provide a Target Role dropdown instead of requiring manual Target Role ID entry.
- **SPEC-003-FR-018**: Both Skill Gap Analysis dropdowns MUST be populated using existing backend records.
- **SPEC-003-FR-019**: Gap-analysis requests MUST use the internal database IDs represented by the selected employee and target role.
- **SPEC-003-FR-020**: Each skill gap MUST equal the maximum of required level minus current level and zero.
- **SPEC-003-FR-021**: A required employee skill with no current assignment or proficiency MUST be treated as proficiency 0 during analysis.
- **SPEC-003-FR-022**: Overall readiness percentage MUST equal 100 multiplied by the sum of the minimum of current and required level for each skill divided by the sum of required levels.
- **SPEC-003-FR-023**: Skill Gap Analysis MUST display skill-wise required level, current level, and gap.
- **SPEC-003-FR-024**: Skill Gap Analysis MUST display one overall readiness percentage.

### Functional Acceptance Criteria

Each acceptance criterion applies to its referenced requirement and must pass before the requirement is considered complete.

| Requirement | Positive case | Negative case | Boundary case |
|---|---|---|---|
| FR-001 / FR-001-DELETE | Valid employee creation, update, view, search, soft delete, and active-record filtering succeed. | Missing required fields, duplicate identifiers, unauthorized operations, or delete confirmation cancellation leave records unchanged. | An employee with the minimum valid fields and an employee with maximum-length text are both handled correctly. |
| FR-002 | Employee identifier, name, status, and organizational assignment are stored and displayed consistently. | Empty required fields or unsupported status values are rejected. | Identifier and name length limits are accepted at the allowed maximum and rejected only above it. |
| FR-003 | Active, inactive, and searchable skill records can be created and maintained. | Duplicate names or unauthorized changes are rejected. | A skill name at the minimum or maximum allowed length is accepted. |
| FR-004 | Name, category, description, and active status are saved and displayed. | Missing name or invalid status is rejected. | Empty optional description is accepted; description over the limit is rejected. |
| FR-005 | A unique employee or skill is accepted once. | A duplicate active identifier or name is rejected with a clear explanation. | Reactivating a duplicate and changing its case or spacing do not create a duplicate. |
| FR-006 / FR-006-ASSIGN | An authorized administrator assigns 1-to-5 proficiency and assigns or removes technical skills. | A non-administrator or an assignment with an inactive employee or skill is rejected. | Proficiency values 1 and 5 are accepted; 0 and 6 are rejected. |
| FR-007 | The latest dated assessment becomes current and prior assessments remain available. | An assessment missing its date, skill, employee, or value is rejected. | Equal-dated assessments follow a deterministic latest-record rule. |
| FR-008 | Integer values 1, 2, 3, 4, and 5 are stored and shown. | Decimal, text, negative, zero, or value above 5 is rejected. | Values 1 and 5 are accepted as valid boundaries. |
| FR-009 | A target role and valid skill requirements are created or updated. | Missing role name or invalid requirement level is rejected. | An empty role is marked incomplete; a role with one and with many requirements is supported. |
| FR-010 | An active target role can be assigned to or removed from an employee. | A draft, inactive, or duplicate role assignment is rejected. | Assigning multiple roles succeeds and assigning or removing the final role is handled correctly. |
| FR-011 | Every required skill is compared with the latest employee proficiency. | Missing employee, role, or skill data produces a clear validation or gap status. | A role with one skill and one with maximum configured skills are both compared completely. |
| FR-012 | Missing, shortfall, met, and exceeded states are all shown correctly. | An invalid proficiency or required level is not included in a calculated result. | Zero achievement, exact equality, and current proficiency above required level are tested. |
| FR-013 | Readiness is calculated as a whole percentage for each assigned role. | Missing role requirements result in no misleading percentage. | 0 percent, 100 percent, and a fractional result rounded according to the defined rule are verified. |
| FR-014 | Gap output includes employee, role, skill, required/current level, gap, and calculation date. | A result omits no required fields or use stale input silently. | A missing proficiency is shown with current level zero and gap equal to required level. |
| FR-015 | Prior and latest gap results remain distinguishable after changes. | Historical results cannot be overwritten or deleted by recalculation. | Repeated recalculation with unchanged inputs produces one current result and preserved history. |
| FR-016 | Courses are recommended and prioritized for each unmet skill. | An unmatched or unavailable course is not presented as an active recommendation. | A skill gap of 1 and a skill gap of 4 receive different priority positions. |
| FR-017 | Recommendation displays skill, purpose, priority, availability, and progress status. | Invalid or missing recommendation fields are rejected. | A course at any valid progress state is displayed consistently. |
| FR-018 | Progress can move between Not started, In progress, Completed, and Canceled. | Invalid transitions or unauthorized changes are rejected. | Reopening Canceled or Completed items is controlled by explicit authorized action. |
| FR-019 | Completing a course leaves proficiency unchanged until reassessment. | A course completion cannot modify the proficiency level. | Completing a course for a skill at level 5 does not alter that value. |
| FR-020 | Dashboard shows role, percentage, gaps, courses, and progress. | Unauthorized users receive no employee or dashboard data. | Employees with zero gaps, 100 percent readiness, and no courses are displayed correctly. |
| FR-021 | Dashboard filters and sorts return the selected subset. | Unknown filter values or unauthorized data access are rejected. | Combined filters return an empty result rather than unrelated records. |
| FR-022 | Role permissions are enforced consistently across all operations. | A non-permitted action is denied and leaves data unchanged. | Boundary users with no role or only team-level access receive no broader data than authorized. |
| FR-023 | A prohibited change is rejected. | Data remains unchanged and the denial is clear. | Validation failure in a multi-record request rolls back all related changes. |
| FR-024 | Employees view only their own profile, readiness, gaps, and progress. | An employee cannot view another employee's information. | Viewing with no role assignments shows an empty or not-applicable state. |
| FR-025 | Managers view assigned-team readiness and manage target-role assignment. | Managers cannot access employees outside their assigned team. | Team size zero and team with many employees are both handled. |
| FR-026 | Administrators manage all catalog and role operations. | Invalid or unauthorized operations are rejected. | Administrator operations at minimum and maximum allowed data sizes succeed or return clear limits. |
| FR-027 | Relevant changes trigger immediate gap and readiness recalculation. | A failed recalculation does not present stale values as current. | Multiple changes submitted together produce one consistent latest result. |
| FR-028 | Only Administrators create or update proficiency assessments. | Managers and employees cannot alter proficiency. | Boundary attempt to set value 1 or 5 is authorized for an Administrator only. |
| FR-029 | Administrators associate curated courses with skills. | Duplicate course-skill links or invalid skill IDs are rejected. | A course mapped to one skill and to many skills is supported. |

### SPEC-003 Functional Acceptance Criteria

| Requirement | Positive case | Negative case | Boundary case |
|---|---|---|---|
| SPEC-003-FR-001 / 002 | Create and edit employee screens show a Current Role dropdown populated by existing target roles. | No target roles exist or role data cannot be loaded, and a clear empty or unavailable state is shown. | The employee has no current role and the dropdown has no selection. |
| SPEC-003-FR-003 / 005 | A selected current role is saved and can be changed or cleared. | An unavailable or unauthorized role is rejected and the existing role remains unchanged. | Removing the final role leaves the employee role value empty. |
| SPEC-003-FR-004 / 006 | Employee Details displays a selected role, while creation succeeds without a role. | An invalid or deleted role reference is not displayed as an active selection. | An employee with no role shows an explicit not-assigned state. |
| SPEC-003-FR-007 / 008 | Every employee row provides Manage Skills and opens its skill-management view. | No employee is selected or the employee no longer exists and no skill changes occur. | Managing an employee with no assigned skills shows an empty skill state. |
| SPEC-003-FR-009 / 010 | Available catalogue skills can be selected and assigned. | Inactive or unavailable skills cannot be newly assigned. | Skill names at allowed length limits and one or many catalogue records are handled. |
| SPEC-003-FR-011 / 012 | Proficiency 1, 2, 3, 4, and 5 are accepted and existing levels can be updated. | 0, 6, negative, decimal, text, or missing proficiency is rejected. | Values 1 and 5 are accepted at both boundaries. |
| SPEC-003-FR-013 | A confirmed skill removal deletes only that employee-skill assignment. | Cancelled removal or a missing assignment leaves data unchanged. | Removing the final assigned skill leaves employee Details with an empty skill list. |
| SPEC-003-FR-014 / 015 | Assigned skills and levels remain after restart and appear in Employee Details. | Duplicate assignment or invalid level is rejected without overwriting prior data. | One assigned skill and multiple assigned skills are both displayed. |
| SPEC-003-FR-016 / 018 | Employee and target-role dropdowns load from existing backend records. | API failure or no records shows a clear unavailable or empty state. | A single record and a large list are selectable without manual identifier entry. |
| SPEC-003-FR-017 / 019 | The selected employee and role internal IDs are used in the gap request. | Manual text, missing IDs, unknown IDs, or unauthorized selections are rejected. | Selecting the same employee and role repeatedly produces one current analysis. |
| SPEC-003-FR-020 / 021 | Gap is required minus current, minimum zero, with missing skills treated as zero. | Negative current or required levels are rejected; missing employee and role data produces no calculated row. | Required 1/current 0 gives gap 1; required 5/current 5 gives gap 0. |
| SPEC-003-FR-022 | Readiness is calculated from the specified sum formula. | Missing role requirements produce not-applicable rather than division by zero. | 0 percent and 100 percent readiness are accepted at the boundaries. |
| SPEC-003-FR-023 / 024 | Skill-wise rows and the overall readiness percentage are both displayed. | A failed analysis does not show partial or stale gap data as successful. | A role with one skill and with many skills produces complete summaries. |

### SPEC-004 Functional Acceptance Criteria

#### Dashboard

| Requirement | Positive case | Negative case | Boundary case |
|---|---|---|---|
| SPEC-004-FR-DASH-001 | Target Role dropdown loads existing roles and sends the selected role ID. | Role API failure or no roles shows a clear empty or error state. | A single role and a large role list are both selectable. |
| SPEC-004-FR-DASH-002 / 003 | Readiness controls display the exact minimum and maximum labels. | Renamed fields are not confused with role ID inputs. | 0 and 100 remain valid labels and values. |
| SPEC-004-FR-DASH-004 | Values from 0 through 100 are accepted. | Nonnumeric, negative, or above-100 values are rejected. | 0 and 100 are accepted. |
| SPEC-004-FR-DASH-005 / 006 | Minimum initializes at 0 and maximum at 100. | Existing stale filter values are not reused after reset. | Opening and resetting both preserve 0/100 defaults. |
| SPEC-004-FR-DASH-007 | Apply sends the selected role and range and renders matching backend rows. | Invalid range or API failure produces no fabricated result rows. | Boundary ranges 0/100 and exact 50/50 are tested. |
| SPEC-004-FR-DASH-008 | Rows show employee name, target role, readiness percentage, and skill gap count. | Missing or stale fields are not displayed as successful data. | Zero gap count and 0/100 readiness are displayed correctly. |
| SPEC-004-FR-DASH-009 | Reset restores role selection to none and 0/100 range. | Reset does not issue a change to persisted employee data. | Repeated reset is harmless. |
| SPEC-004-FR-DASH-010 | No-match results show an explicit no-match message. | Loading or error states are not mistaken for no-match results. | Empty result at 0/100 and a narrow range are both handled. |
| SPEC-004-FR-DASH-011 | Minimum <= maximum is accepted. | Minimum greater than maximum is rejected with a clear error. | Minimum equal to maximum is accepted. |

#### Learning

| Requirement | Positive case | Negative case | Boundary case |
|---|---|---|---|
| SPEC-004-FR-LEARN-001 | Administrators create, view, edit, and delete learning resources. | Invalid or missing resource data is rejected. | Empty and maximum-length descriptions are handled. |
| SPEC-004-FR-LEARN-002 | Resource stores Course ID, title, description, skills, optional URL, and optional duration. | Missing title, duplicate Course ID, or invalid duration is rejected. | Duration 0 or negative is rejected; positive fractional or whole hours are validated consistently. |
| SPEC-004-FR-LEARN-003 | A resource supports one or multiple skill associations. | Unknown or duplicate skill association is rejected. | One skill and maximum allowed skill associations are supported. |
| SPEC-004-FR-LEARN-004 | Recommendations are generated from current skill gaps. | No gap or unavailable resource produces no recommendation. | Exact proficiency and missing proficiency are handled differently. |
| SPEC-004-FR-LEARN-005 | Courses appear only for current proficiency below required proficiency. | Equal or higher proficiency does not produce a recommendation. | Gap 1 and gap 4 produce accurate inclusion. |
| SPEC-004-FR-LEARN-006 | Recommendation shows title, skill, gap, description, status, and actions. | Missing resource or stale progress is not shown as current. | NOT_STARTED, IN_PROGRESS, and COMPLETED all display correctly. |
| SPEC-004-FR-LEARN-007 | Start Learning is available for NOT_STARTED. | Start is hidden or rejected for IN_PROGRESS/COMPLETED. | Repeated Start does not create a duplicate. |
| SPEC-004-FR-LEARN-008 | NOT_STARTED changes to IN_PROGRESS. | Invalid repeat or reverse transition is rejected. | One transition from NOT_STARTED is successful. |
| SPEC-004-FR-LEARN-009 | Complete Learning is available for IN_PROGRESS. | Complete is hidden or rejected for NOT_STARTED/COMPLETED. | Repeated Complete is harmless or clearly rejected. |
| SPEC-004-FR-LEARN-010 | IN_PROGRESS changes to COMPLETED. | Completed status is not changed to IN_PROGRESS. | Completing the final resource produces 100 percent. |
| SPEC-004-FR-LEARN-011 | Progress status and dates persist. | Invalid progress data is not stored. | Progress remains after refresh and backend restart. |
| SPEC-004-FR-LEARN-012 | Completion percentage equals completed divided by tracked resources multiplied by 100. | No tracked resources do not show 100 percent or divide by zero. | 0 percent, partial percentage, and 100 percent are accurate. |
| SPEC-004-FR-LEARN-013 | Same employee/resource has one progress record. | Duplicate POST or repeated action is rejected or deduplicated. | First and repeated create are distinguishable. |
| SPEC-004-FR-LEARN-014 | COMPLETED remains completed after restart. | No action can downgrade completed progress. | Repeated access does not alter completion. |
| SPEC-004-FR-LEARN-015 | Invalid transitions show clear messages. | NOT_STARTED-to-COMPLETED or COMPLETED-to-IN_PROGRESS is rejected. | Valid transition boundaries are accepted only. |

#### Target Role Required Skills

| Requirement | Positive case | Negative case | Boundary case |
|---|---|---|---|
| SPEC-004-FR-ROLE-001 | Every target role has Manage Required Skills. | Missing role or role access does not expose an invalid control. | Role list of zero or many works. |
| SPEC-004-FR-ROLE-002 | Catalogue skills are selectable in required-skill management. | Inactive or unknown skills are not available or are rejected. | One and many catalogue skills are selectable. |
| SPEC-004-FR-ROLE-003 | Required proficiency 1-5 is accepted. | 0, 6, negative, decimal, or missing values are rejected. | 1 and 5 are accepted. |
| SPEC-004-FR-ROLE-004 | Multiple required skills can be assigned to a role. | Invalid or duplicate skill assignments are rejected. | One skill and multiple skills are supported. |
| SPEC-004-FR-ROLE-005 | Existing required proficiency updates. | Unknown assignment or invalid level leaves existing value unchanged. | Updating to 1 or 5 is accepted. |
| SPEC-004-FR-ROLE-006 | Required skill removal deletes only that role-skill record. | Unknown or cancelled removal leaves records unchanged. | Removing the final required skill leaves role incomplete. |
| SPEC-004-FR-ROLE-007 | Duplicate role-skill assignment is rejected. | Repeating or case-varying equivalent assignment does not create a duplicate. | The existing pair remains unchanged. |
| SPEC-004-FR-ROLE-008 | Required skills persist across restart. | Invalid or unauthorized changes are not stored. | Empty and populated role requirements persist. |
| SPEC-004-FR-ROLE-009 | Target Role Details show required skills and levels. | Missing data shows an explicit empty state. | One and many required skills are displayed. |
| SPEC-004-FR-ROLE-010 | Gap Analysis uses current persisted required skills. | Stale role requirements are not used silently. | 1/5 and missing employee proficiency produce formula-accurate results. |
| SPEC-004-FR-ROLE-011 | Dashboard readiness uses current persisted role requirements. | Filtered dashboard does not use stale or unrelated role requirements. | 0 and 100 readiness remain accurate. |

### Non-Functional Requirements

- **NFR-001 REST and API**: The application MUST expose a RESTful API architecture, with consistent resource representations, HTTP methods, status codes, and error responses.
- **NFR-002 Validation**: The application MUST validate required fields, identifier uniqueness, proficiency boundaries, role requirements, course transitions, and authorization before changing data.
- **NFR-003 Exception Handling**: The application MUST use centralized exception handling to return consistent, non-sensitive error responses for validation, authorization, conflict, and unexpected failures.
- **NFR-004 Responsive UI**: The React UI MUST remain usable on desktop, tablet, and mobile viewport widths without overlapping controls or inaccessible primary actions.
- **NFR-005 Data Store**: The application MUST use H2 for persisted application data in the initial implementation and test environments.
- **NFR-006 Backend Coverage**: Backend line coverage MUST exceed 85 percent, measured separately from frontend coverage.
- **NFR-007 Frontend Coverage**: Frontend line coverage MUST exceed 85 percent, measured separately from backend coverage.
- **NFR-008 Generated Changes**: Application and test changes MUST originate from this specification and generated implementation artifacts; no application code or configuration may be hand-authored outside the approved Spec-Driven Development workflow.
- **NFR-009 Specification Traceability**: Every functional and non-functional change MUST have a specification entry and change-log record before implementation begins.

### Non-Functional Acceptance Criteria

| Requirement | Positive case | Negative case | Boundary case |
|---|---|---|---|
| NFR-001 | REST resources return documented success responses and standard HTTP status codes. | Invalid routes or methods return consistent error responses. | Empty collections, final-page responses, and malformed resource identifiers are handled correctly. |
| NFR-002 | Valid requests and proficiency values 1 through 5 pass validation. | Invalid required fields and values 0 or 6 are rejected. | Lengths, collection counts, and percentage values at allowed boundaries are verified. |
| NFR-003 | Business, validation, and authorization exceptions use one centralized response format. | Unexpected exceptions expose no stack trace or sensitive data. | An exception during a multi-record operation leaves the operation fully rolled back. |
| NFR-004 | Primary workflows remain visible and operable at desktop, tablet, and mobile widths. | Content does not become unusable or inaccessible at reduced widths. | A 320-pixel viewport and the minimum supported desktop viewport are both verified. |
| NFR-005 | Data created in the application is available from H2 according to configured persistence. | Unsupported data-store configurations do not silently replace H2 in scope. | Restarting the test application preserves committed H2 data as configured. |
| NFR-006 | Backend line coverage report shows more than 85 percent. | A report at 85 percent or below fails the quality gate. | A coverage level of 85.0 percent is a failure; 85.1 percent is a pass if calculations are exact. |
| NFR-007 | Frontend line coverage report shows more than 85 percent. | A report at 85 percent or below fails the quality gate. | A coverage level of 85.0 percent is a failure; 85.1 percent is a pass if calculations are exact. |
| NFR-008 | All implementation changes map to at least one specification requirement. | A manually authored change or implementation artifact without specification traceability is rejected. | A generated change that has no behavioral effect is still reviewed against the relevant specification requirement. |
| NFR-009 | A specification change includes an entry in this change log before implementation. | An implementation change without a matching specification entry is blocked. | A typo-only specification correction is logged with no functional or acceptance-criteria impact. |

### Key Entities *(include if feature involves data)*

- **Employee**: A person tracked in the workforce system; key attributes include employee identifier, name, organizational assignment, status, current role, and target-role assignments.
- **Employee Skill Assignment**: A unique employee-skill relationship; key attributes include employee, skill, current proficiency from 1 through 5, and persistence state.
- **Skill**: A reusable capability in the catalog; key attributes include name, category, description, and status.
- **Proficiency Assessment**: A dated employee-skill evaluation; key attributes include employee, skill, proficiency level, assessment date, assessor, and evidence or notes.
- **Target Role**: A desired role or position; key attributes include name, description, status, and required skill-level mappings.
- **Skill Gap**: A calculated comparison for an employee against a target role; key attributes include employee, role, skill, required level, current level, gap, status, and calculation date.
- **Learning Recommendation**: A suggested learning action for closing a skill gap; key attributes include employee, skill, priority, availability, status, and progress.
- **Learning Resource**: A course or learning item; key attributes include Course ID, title, description, associated skills, optional URL, optional duration in hours, and availability.
- **Learning Progress**: An employee-resource relationship; key attributes include employee, resource, status, started date, completed date, and unique employee/resource identity.
- **Role Required Skill**: A target-role skill requirement; key attributes include target role, skill, required proficiency from 1 through 5, and unique role/skill identity.
- **Readiness Summary**: An aggregate view for an employee and target role; key attributes include readiness percentage, gaps, completed actions, and latest calculation date.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: Authorized administrators can create or update an employee and skill record in under 3 minutes each in a usability test.
- **SC-002**: 95 percent of target-role gap analyses are completed and reviewed without navigation or interpretation assistance.
- **SC-003**: 90 percent of users can identify an employee's unmet skills and learning priorities from the readiness dashboard within 2 minutes.
- **SC-004**: Gap and readiness results reflect the latest saved employee proficiency and role requirements with no stale result visible in normal user flows.
- **SC-005**: At least 95 percent of test employees receive an accurate role readiness percentage for every assigned target role.
- **SC-009**: Readiness percentages are correct for at least 95 percent of test employees and roles, including missing skills and values at both 0 and 100 percent.
- **SC-010**: Soft-deleted employees remain excluded from active workflows and preserve historical assessment, gap, and learning records for authorized reporting.
- **SC-011**: Backend and frontend line coverage are each reported separately and both exceed 85 percent.
- **SC-006**: 85 percent of pilot users report that learning recommendations clearly explain the skill and readiness benefit.
- **SC-007**: No employee or skill data is disclosed through dashboard or detail views to a user lacking the required authorization.
- **SC-008**: Administrators can reconcile duplicate or inactive employee and skill records without losing historical proficiency or gap information.
- **SC-012**: At least 95 percent of tested employee create/edit flows preserve or correctly update the selected current role.
- **SC-013**: In a usability test, 90 percent of users can assign or update an employee skill and proficiency in under 2 minutes.
- **SC-014**: 100 percent of duplicate employee-skill assignments and invalid proficiency values are rejected in positive/negative test runs.
- **SC-015**: 95 percent of tested gap analyses return the exact skill-wise gap and readiness percentage using the specified formulas.
- **SC-016**: 95 percent of dashboard filter tests return only the employee rows within the selected target role and readiness range.
- **SC-017**: 95 percent of learning recommendation tests match only skills with current proficiency below required proficiency.
- **SC-018**: 100 percent of valid NOT_STARTED-to-IN_PROGRESS and IN_PROGRESS-to-COMPLETED transitions persist successfully.
- **SC-019**: 100 percent of duplicate learning progress records and invalid status transitions are rejected or deduplicated in test runs.
- **SC-020**: 95 percent of target-role required-skill test changes immediately affect gap and dashboard results.

## Assumptions

- The system is used by employees, managers, and learning or HR administrators with distinct permissions.
- Employee names and unique employee identifiers, and unique skill names, are suitable business identifiers for duplicate detection.
- Proficiency is represented by integer levels 1 through 5.
- Employees may be assigned to multiple target roles; role progress is reported individually and in an aggregate view.
- Learning items or resources are maintained by authorized administrators and are not necessarily purchased or integrated for the initial specification.
- The initial release focuses on core organizational users and does not include external candidate tracking or regulatory certification workflows.
- Historical proficiency, gap, role requirement, and learning progress records are retained and viewable according to organizational access rules.
- A role readiness percentage is calculated by summing achieved levels, capped at each role requirement, divided by the sum of required levels and rounded to a whole percentage.
- Employee deletion is a soft delete to preserve historical reports and auditability.
- An employee has at most one current role; target-role assignments remain separately available for development and gap planning.
- Skills assigned to an employee use a unique employee-skill relationship and persist independently of learning-resource progress.
- Skill Gap Analysis uses employee and target-role identifiers selected from backend-backed dropdowns rather than free-text identifiers.
- If a target role has no required skills, readiness is not applicable instead of a numeric result based on division by zero.
- Dashboard readiness filters use inclusive minimum and maximum values from 0 through 100.
- Learning completion percentage uses completed tracked resource records as numerator and all tracked or recommended resource records in scope as denominator.
- Learning resource duration, when provided, is a positive nonnegative hours value; URL is optional and stored as descriptive resource information.
- Target-role required skills are separate from employee assigned skills and are the source for readiness and gap calculations.

## Specification Change Log

| Date | Change | Reason | Requirements affected |
|---|---|---|---|
| 2026-12-18 | Created initial specification and quality checklist. | Establish the employee skill-gap and learning-path tracker scope. | FR-001 through FR-029 |
| 2026-12-18 | Added employee soft deletion, technical-skill assignment, 1-to-5 proficiency, percentage readiness, course tracking, measurable acceptance criteria, non-functional requirements, and change tracking. | Complete the requested functional scope and quality constraints. | FR-001 through FR-029; NFR-001 through NFR-009; SC-009 through SC-011 |
| 2026-12-18 | Regenerated the Spring Boot backend and React/Vite frontend from the approved plan and tasks. | Deliver the implementation and verified tests while preserving specification traceability. | FR-001 through FR-029; NFR-001 through NFR-009; SC-001 through SC-011 |
| 2026-12-18 | Added malformed-JSON 400 handling and transactional lazy-read behavior to test specifications. | Verify centralized exception handling and prevent 500 responses during gap, learning, role, and dashboard reads. | NFR-002, NFR-003, FR-011-FR-021 |
| 2026-12-18 | Added SPEC-003 for current-role selection, employee skill assignment, and corrected gap-analysis selection and formulas. | Fix missing or incorrect employee role, skill-management, and gap-analysis behavior in the existing application. | SPEC-003-FR-001 through SPEC-003-FR-024; SC-012 through SC-015 |
| 2026-12-18 | Implemented and verified SPEC-003 backend, frontend, and tests. | Deliver current-role, employee-skill, and dropdown-based gap-analysis fixes. | SPEC-003-FR-001 through SPEC-003-FR-024; SC-012 through SC-015 |
| 2026-12-19 | Updated the technical plan and API contracts for SPEC-004 dashboard, learning, and target-role required-skills enhancements. | Preserve existing modules while defining the approved backend and frontend design. | SPEC-004-FR-DASH-001 through SPEC-004-FR-DASH-011; SPEC-004-FR-LEARN-001 through SPEC-004-FR-LEARN-015; SPEC-004-FR-ROLE-001 through SPEC-004-FR-ROLE-011 |
| 2026-12-19 | Added SPEC-004 dashboard, learning, and target-role required-skills enhancement specification. | Improve dashboard filtering, learning progress and recommendations, and role requirement management. | SPEC-004-FR-DASH-001 through SPEC-004-FR-DASH-011; SPEC-004-FR-LEARN-001 through SPEC-004-FR-LEARN-015; SPEC-004-FR-ROLE-001 through SPEC-004-FR-ROLE-011; SC-016 through SC-020 |
| 2026-12-21 | Expanded backend JUnit 5 and Mockito coverage for employee, role, skill, gap, learning, and dashboard scenarios. | Restore the Maven JaCoCo quality gate and maintain at least 90 percent line coverage. | NFR-006; FR-001 through FR-029; SPEC-003-FR-001 through SPEC-003-FR-024; SPEC-004-FR-DASH-001 through SPEC-004-FR-DASH-011; SPEC-004-FR-LEARN-001 through SPEC-004-FR-LEARN-015; SPEC-004-FR-ROLE-001 through SPEC-004-FR-ROLE-011 |

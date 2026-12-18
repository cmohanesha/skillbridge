# Employee Skill Gap and Learning Path Tracker

## Prerequisites

- Java 17
- Maven
- Node.js and npm

## Backend

```powershell
cd backend
mvn test
mvn verify
java -jar target/skill-gap-tracker-0.0.1-SNAPSHOT.jar
```

The API runs at `http://localhost:8080/api`; H2 console is available at `http://localhost:8080/h2-console`.

## Frontend

```powershell
cd frontend
npm install
npm test -- --run
npm run coverage
npm run build
npm run dev
```

The UI runs at `http://localhost:5173`.

## Verification

- Backend tests: `mvn verify`
- Backend JaCoCo coverage: `backend/target/site/jacoco/index.html`
- Frontend tests: `npm test -- --run`
- Frontend coverage: `frontend/coverage/index.html`
- Frontend build: `npm run build`

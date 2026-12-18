import { Link, NavLink, Route, Routes } from 'react-router-dom'
import DashboardPage from './pages/DashboardPage'
import EmployeesPage from './pages/EmployeesPage'
import SkillsPage from './pages/SkillsPage'
import RolesPage from './pages/RolesPage'
import GapPage from './pages/GapPage'
import LearningPage from './pages/LearningPage'
import './App.css'

export default function App() {
  return (
    <div className="app-shell">
      <header className="topbar">
        <Link className="brand" to="/">SkillBridge</Link>
        <nav aria-label="Primary navigation">
          <NavLink to="/dashboard">Dashboard</NavLink>
          <NavLink to="/employees">Employees</NavLink>
          <NavLink to="/skills">Skills</NavLink>
          <NavLink to="/roles">Roles</NavLink>
          <NavLink to="/gaps">Gap Analysis</NavLink>
          <NavLink to="/learning">Learning</NavLink>
        </nav>
      </header>
      <main>
        <Routes>
          <Route path="/" element={<DashboardPage />} />
          <Route path="/dashboard" element={<DashboardPage />} />
          <Route path="/employees" element={<EmployeesPage />} />
          <Route path="/skills" element={<SkillsPage />} />
          <Route path="/roles" element={<RolesPage />} />
          <Route path="/gaps" element={<GapPage />} />
          <Route path="/learning" element={<LearningPage />} />
        </Routes>
      </main>
    </div>
  )
}

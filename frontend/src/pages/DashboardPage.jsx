import { useEffect, useState } from 'react'
import { dashboardApi } from '../api/api'

export default function DashboardPage() {
  const [rows, setRows] = useState([])
  const [roleId, setRoleId] = useState('')
  const [minimum, setMinimum] = useState('')
  const [maximum, setMaximum] = useState('')
  const [error, setError] = useState('')

  async function load() {
    try {
      const params = {}
      if (roleId) params.roleId = roleId
      if (minimum) params.minimumPercentage = minimum
      if (maximum) params.maximumPercentage = maximum
      const response = await dashboardApi.rows(params)
      setRows(response.data)
      setError('')
    } catch {
      setError('Unable to load readiness data.')
    }
  }

  useEffect(() => { load() }, [])

  return (
    <section>
      <h1>Employee Readiness Dashboard</h1>
      <div className="filters">
        <input aria-label="Role ID" value={roleId} onChange={e => setRoleId(e.target.value)} placeholder="Role ID" />
        <input aria-label="Minimum readiness" type="number" min="0" max="100" value={minimum} onChange={e => setMinimum(e.target.value)} placeholder="Minimum %" />
        <input aria-label="Maximum readiness" type="number" min="0" max="100" value={maximum} onChange={e => setMaximum(e.target.value)} placeholder="Maximum %" />
        <button onClick={load}>Apply</button>
      </div>
      {error && <p role="alert">{error}</p>}
      {rows.length === 0 ? <p>No readiness records match the current filters.</p> :
        <div className="table-wrap">
          <table>
            <thead><tr><th>Employee</th><th>Role</th><th>Readiness</th><th>Skill gaps</th><th>Learning in progress</th><th>Learning completed</th></tr></thead>
            <tbody>{rows.map(row => <tr key={`${row.employeeId}-${row.roleId}`}><td>{row.employeeName}</td><td>{row.roleName}</td><td>{row.readinessPercentage}%</td><td>{row.gapCount}</td><td>{row.learningInProgressCount}</td><td>{row.learningCompletedCount}</td></tr>)}</tbody>
          </table>
        </div>}
    </section>
  )
}

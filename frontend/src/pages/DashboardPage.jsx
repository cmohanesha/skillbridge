import { useEffect, useState } from 'react'
import { dashboardApi, roleApi } from '../api/api'

export default function DashboardPage() {
  const [rows, setRows] = useState([])
  const [roles, setRoles] = useState([])
  const [roleId, setRoleId] = useState('')
  const [minimum, setMinimum] = useState('0')
  const [maximum, setMaximum] = useState('100')
  const [error, setError] = useState('')
  const [validationError, setValidationError] = useState('')
  const [loading, setLoading] = useState(false)

  async function load(filters = { roleId, minimum, maximum }) {
    if(filters.minimum === '' || filters.maximum === '') {
      setValidationError('Minimum and maximum readiness are required.')
      setError('')
      return false
    }
    const minValue = Number(filters.minimum)
    const maxValue = Number(filters.maximum)
    if(!Number.isInteger(minValue) || !Number.isInteger(maxValue) ||
       minValue < 0 || minValue > 100 || maxValue < 0 || maxValue > 100) {
      setValidationError('Minimum and maximum readiness must be integers from 0 through 100.')
      setError('')
      return false
    }
    if(minValue > maxValue) {
      setValidationError('Minimum Readiness (%) cannot exceed Maximum Readiness (%).')
      setError('')
      return false
    }
    setValidationError('')
    setLoading(true)
    try {
      const params = {}
      if (filters.roleId) params.roleId = filters.roleId
      params.minimumPercentage = minValue
      params.maximumPercentage = maxValue
      const response = await dashboardApi.rows(params)
      setRows(response.data)
      setError('')
    } catch (ex) {
      setRows([])
      setValidationError('')
      setError('Unable to load readiness data.')
    } finally {
      setLoading(false)
    }
    return true
  }

  useEffect(() => {
    roleApi.list()
      .then(response => setRoles(Array.isArray(response.data) ? response.data : []))
      .catch(() => setRoles([]))
  }, [])

  useEffect(() => { load({ roleId: '', minimum: '0', maximum: '100' }) }, [])

  function resetFilters() {
    setRoleId('')
    setMinimum('0')
    setMaximum('100')
    setValidationError('')
    setError('')
    load({ roleId: '', minimum: '0', maximum: '100' })
  }

  return (
    <section>
      <h1>Employee Readiness Dashboard</h1>
      <div className="filters">
        <label>
          Target Role
          <select aria-label="Target Role" value={roleId} onChange={e => setRoleId(e.target.value)}>
            <option value="">All roles</option>
            {roles.map(role => <option key={role.id} value={role.id}>{role.name}</option>)}
          </select>
        </label>
        <label>
          Minimum Readiness (%)
          <input aria-label="Minimum Readiness (%)" type="number" min="0" max="100" step="1" value={minimum} onChange={e => setMinimum(e.target.value)} />
        </label>
        <label>
          Maximum Readiness (%)
          <input aria-label="Maximum Readiness (%)" type="number" min="0" max="100" step="1" value={maximum} onChange={e => setMaximum(e.target.value)} />
        </label>
        <button type="button" onClick={() => load()}>Apply Filters</button>
        <button type="button" onClick={resetFilters}>Reset Filters</button>
      </div>
      {error && <p role="alert">{error}</p>}
      {validationError && <p role="alert">{validationError}</p>}
      {loading ? <p>Loading readiness data...</p> :
        rows.length === 0 ? <p>No readiness records match the current filters.</p> :
        <div className="table-wrap">
          <table>
            <thead><tr><th>Employee</th><th>Role</th><th>Readiness</th><th>Skill gaps</th><th>Learning in progress</th><th>Learning completed</th></tr></thead>
            <tbody>{rows.map(row => <tr key={`${row.employeeId}-${row.roleId}`}><td>{row.employeeName}</td><td>{row.roleName}</td><td>{row.readinessPercentage}%</td><td>{row.gapCount}</td><td>{row.learningInProgressCount}</td><td>{row.learningCompletedCount}</td></tr>)}</tbody>
          </table>
        </div>}
    </section>
  )
}

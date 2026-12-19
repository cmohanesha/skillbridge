import { useEffect, useState } from 'react'
import { employeeApi, gapApi, roleApi } from '../api/api'

export default function GapPage() {
  const [employeeId, setEmployeeId] = useState('')
  const [roleId, setRoleId] = useState('')
  const [employees, setEmployees] = useState([])
  const [roles, setRoles] = useState([])
  const [results, setResults] = useState([])
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')

  useEffect(() => {
    let active = true
    async function loadOptions() {
      setLoading(true)
      try {
        const [employeeResult, roleResult] = await Promise.all([employeeApi.list(), roleApi.list()])
        if (!active) return
        setEmployees(employeeResult.data.content || employeeResult.data || [])
        setRoles(roleResult.data || [])
        setError('')
      } catch {
        if (active) setError('Unable to load employees or target roles.')
      } finally {
        if (active) setLoading(false)
      }
    }
    loadOptions()
    return () => { active = false }
  }, [])

  async function analyze(e) {
    e.preventDefault()
    if (!employeeId || !roleId) {
      setError('Employee and target role are required.')
      return
    }
    setLoading(true)
    try {
      const response = await gapApi.analyze(Number(employeeId), Number(roleId))
      setResults(response.data)
      setError('')
    } catch (ex) {
      setResults([])
      setError(ex.response?.data?.message || 'Unable to calculate skill gaps.')
    } finally {
      setLoading(false)
    }
  }

  return (
    <section>
      <h1>Skill Gap Analysis</h1>
      <form className="card" onSubmit={analyze}>
        <select aria-label="Employee" value={employeeId} onChange={e => setEmployeeId(e.target.value)}>
          <option value="">Select employee</option>
          {employees.map(employee => <option key={employee.id} value={employee.id}>{employee.name}</option>)}
        </select>
        <select aria-label="Target Role" value={roleId} onChange={e => setRoleId(e.target.value)}>
          <option value="">Select target role</option>
          {roles.map(role => <option key={role.id} value={role.id}>{role.name}</option>)}
        </select>
        <button type="submit" disabled={loading || !employeeId || !roleId}>{loading ? 'Analyzing...' : 'Analyze'}</button>
      </form>
      {loading && <p role="status">Loading...</p>}
      {error && <p role="alert">{error}</p>}
      {results.map(role => (
        <article className="card" key={role.roleId}>
          <h2>{role.roleName}</h2>
          {role.incomplete
            ? <p>Role is incomplete: add at least one required skill.</p>
            : <p>Readiness: <strong>{role.readinessPercentage}%</strong></p>}
          <div className="table-wrap">
            <table>
              <thead><tr><th>Skill</th><th>Required</th><th>Current</th><th>Gap</th><th>State</th></tr></thead>
              <tbody>{role.gaps.map(gap => (
                <tr key={gap.skillId}>
                  <td>{gap.skillName}</td><td>{gap.requiredLevel}</td><td>{gap.currentLevel}</td>
                  <td>{gap.gap}</td><td>{gap.state}</td>
                </tr>
              ))}</tbody>
            </table>
          </div>
        </article>
      ))}
    </section>
  )
}

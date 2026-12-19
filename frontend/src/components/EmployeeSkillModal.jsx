import { useEffect, useState } from 'react'
import { employeeSkillApi, skillApi } from '../api/api'

export default function EmployeeSkillModal({ employee, onClose }) {
  const [catalogue, setCatalogue] = useState([])
  const [assigned, setAssigned] = useState([])
  const [skillId, setSkillId] = useState('')
  const [proficiency, setProficiency] = useState('1')
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')

  async function load() {
    setLoading(true)
    try {
      const [skillResult, assignmentResult] = await Promise.all([
        skillApi.list(),
        employeeSkillApi.list(employee.id)
      ])
      setCatalogue((skillResult.data || []).filter(skill => skill.active))
      setAssigned(assignmentResult.data || [])
      setError('')
    } catch {
      setError('Unable to load employee skills.')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => { load() }, [employee.id])

  async function save(e) {
    e.preventDefault()
    const level = Number(proficiency)
    if (!skillId || level < 1 || level > 5 || !Number.isInteger(level)) {
      setError('Proficiency must be an integer from 1 to 5.')
      return
    }
    setLoading(true)
    try {
      await employeeSkillApi.assign(employee.id, { skillId: Number(skillId), proficiencyLevel: level })
      await load()
    } catch (ex) {
      setError(ex.response?.data?.message || 'Unable to assign employee skill.')
      setLoading(false)
    }
  }

  async function update(skill, level) {
    setLoading(true)
    try {
      await employeeSkillApi.update(employee.id, skill.skillId, { proficiencyLevel: level })
      await load()
    } catch (ex) {
      setError(ex.response?.data?.message || 'Unable to update employee skill.')
      setLoading(false)
    }
  }

  async function remove(skillIdToRemove) {
    setLoading(true)
    try {
      await employeeSkillApi.remove(employee.id, skillIdToRemove)
      await load()
    } catch (ex) {
      setError(ex.response?.data?.message || 'Unable to remove employee skill.')
      setLoading(false)
    }
  }

  return (
    <div className="modal-backdrop" role="dialog" aria-label={`Manage skills for ${employee.name}`}>
      <section className="card skill-modal">
        <h2>Manage Skills - {employee.name}</h2>
        {loading && <p role="status">Loading...</p>}
        {error && <p role="alert">{error}</p>}
        <form onSubmit={save}>
          <select aria-label="Skill" value={skillId} onChange={e => setSkillId(e.target.value)}>
            <option value="">Select skill</option>
            {catalogue.map(skill => <option key={skill.id} value={skill.id}>{skill.name}</option>)}
          </select>
          <select aria-label="Proficiency" value={proficiency} onChange={e => setProficiency(e.target.value)}>
            {[1,2,3,4,5].map(level => <option key={level} value={level}>{level}</option>)}
          </select>
          <button type="submit" disabled={loading}>Save</button>
        </form>
        {assigned.length === 0 ? <p>No assigned skills.</p> :
          <table>
            <thead><tr><th>Skill</th><th>Proficiency</th><th>Actions</th></tr></thead>
            <tbody>
              {assigned.map(skill =>
                <tr key={skill.skillId}>
                  <td>{skill.skillName}</td>
                  <td>
                    <select aria-label={`Proficiency for ${skill.skillName}`} defaultValue={skill.proficiencyLevel}
                      onChange={e => update(skill, Number(e.target.value))}>
                      {[1,2,3,4,5].map(level => <option key={level} value={level}>{level}</option>)}
                    </select>
                  </td>
                  <td><button type="button" onClick={() => remove(skill.skillId)}>Remove</button></td>
                </tr>)}
            </tbody>
          </table>}
        <button type="button" onClick={onClose}>Close</button>
      </section>
    </div>
  )
}

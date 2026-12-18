import { useState } from 'react'
import { gapApi } from '../api/api'

export default function GapPage(){
  const [employeeId,setEmployeeId]=useState('')
  const [roleId,setRoleId]=useState('')
  const [results,setResults]=useState([])
  const [error,setError]=useState('')
  async function analyze(e){e.preventDefault();if(!employeeId){setError('Employee ID is required.');return}try{const r=await gapApi.analyze(employeeId,roleId);setResults(r.data);setError('')}catch(ex){setError(ex.response?.data?.message||'Unable to calculate skill gaps.')}}
  return <section><h1>Skill Gap Analysis</h1><form className="card" onSubmit={analyze}><input aria-label="Employee ID" required value={employeeId} onChange={e=>setEmployeeId(e.target.value)} placeholder="Employee ID"/><input aria-label="Role ID" value={roleId} onChange={e=>setRoleId(e.target.value)} placeholder="Optional role ID"/><button type="submit">Analyze</button></form>{error&&<p role="alert">{error}</p>}{results.map(role=><article className="card" key={role.roleId}><h2>{role.roleName}</h2>{role.incomplete?<p>Role is incomplete: add at least one required skill.</p>:<p>Readiness: <strong>{role.readinessPercentage}%</strong></p>}<div className="table-wrap"><table><thead><tr><th>Skill</th><th>Required</th><th>Current</th><th>Gap</th><th>State</th></tr></thead><tbody>{role.gaps.map(g=><tr key={g.skillId}><td>{g.skillName}</td><td>{g.requiredLevel}</td><td>{g.currentLevel}</td><td>{g.gap}</td><td>{g.state}</td></tr>)}</tbody></table></div></article>)}</section>
}

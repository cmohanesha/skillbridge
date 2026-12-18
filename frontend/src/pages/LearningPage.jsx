import { useState } from 'react'
import { learningApi } from '../api/api'

export default function LearningPage(){
  const [employeeId,setEmployeeId]=useState('')
  const [recommendations,setRecommendations]=useState([])
  const [progress,setProgress]=useState([])
  const [error,setError]=useState('')
  async function load(e){e?.preventDefault();if(!employeeId){setError('Employee ID is required.');return}try{const [r,p]=await Promise.all([learningApi.recommendations(employeeId),learningApi.progress(employeeId)]);setRecommendations(r.data);setProgress(p.data);setError('')}catch(ex){setError(ex.response?.data?.message||'Unable to load learning information.')}}
  async function update(resourceId,status){try{await learningApi.updateProgress(employeeId,resourceId,status);await load()}catch(ex){setError(ex.response?.data?.message||'Unable to update learning progress.')}}
  return <section><h1>Learning Recommendations</h1><form className="card" onSubmit={load}><input aria-label="Learning employee ID" required value={employeeId} onChange={e=>setEmployeeId(e.target.value)} placeholder="Employee ID"/><button type="submit">Load learning path</button></form>{error&&<p role="alert">{error}</p>}<h2>Recommended courses</h2>{recommendations.length===0?<p>No course recommendations are currently available.</p>:<div className="table-wrap"><table><thead><tr><th>Skill</th><th>Gap</th><th>Course</th><th>Status</th><th>Action</th></tr></thead><tbody>{recommendations.map(r=><tr key={`${r.skillId}-${r.resource.id}`}><td>{r.skillName}</td><td>{r.gapMagnitude}</td><td><a href={r.resource.url} target="_blank" rel="noreferrer">{r.resource.title}</a></td><td>{r.progressStatus}</td><td><button onClick={()=>update(r.resource.id,'IN_PROGRESS')}>Start</button> <button onClick={()=>update(r.resource.id,'COMPLETED')}>Complete</button></td></tr>)}</tbody></table></div>}<h2>Course progress</h2><ul>{progress.map(p=><li key={p.resourceId}>{p.resourceId}: {p.status}</li>)}</ul></section>
}

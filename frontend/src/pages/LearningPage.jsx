import { useEffect, useState } from 'react'
import { employeeApi, learningApi, skillApi } from '../api/api'

const emptyResource = { courseId:'', title:'', provider:'', url:'', description:'', durationHours:'', active:true, skillIds:[] }

export default function LearningPage(){
  const [employeeId,setEmployeeId]=useState('')
  const [employees,setEmployees]=useState([])
  const [skills,setSkills]=useState([])
  const [resources,setResources]=useState([])
  const [recommendations,setRecommendations]=useState([])
  const [progress,setProgress]=useState([])
  const [completionPercentage,setCompletionPercentage]=useState(0)
  const [resourceForm,setResourceForm]=useState(emptyResource)
  const [editingId,setEditingId]=useState(null)
  const [error,setError]=useState('')
  const [loading,setLoading]=useState(false)

  async function loadResources(){
    const [resourceResponse,skillResponse,employeeResponse] = await Promise.all([
      learningApi.resources(),
      skillApi.list(),
      employeeApi.options()
    ])
    setResources(resourceResponse.data)
    setSkills(skillResponse.data)
    setEmployees(employeeResponse.data)
  }

  useEffect(()=>{
    loadResources().catch(ex=>setError(ex.response?.data?.message||'Unable to load learning resources.'))
  },[])

  async function load(e){
    e?.preventDefault()
    if(!employeeId){setError('Employee is required.');return}
    setLoading(true)
    try{
      const [recommendationResponse,progressResponse] = await Promise.all([
        learningApi.recommendations(employeeId),
        learningApi.progress(employeeId)
      ])
      setRecommendations(recommendationResponse.data)
      setProgress(progressResponse.data)
      try{
        const summary=await learningApi.progressSummary(employeeId)
        setCompletionPercentage(summary.data.completionPercentage||0)
      }catch{
        const completed=progressResponse.data.filter(p=>p.status==='COMPLETED').length
        setCompletionPercentage(progressResponse.data.length===0?0:Math.round(completed*100/progressResponse.data.length))
      }
      setError('')
    }catch(ex){
      setError(ex.response?.data?.message||'Unable to load learning information.')
    }finally{setLoading(false)}
  }

  async function start(resourceId){
    try{
      await learningApi.start(employeeId,resourceId)
      await load()
    }catch(ex){setError(ex.response?.data?.message||'Unable to start learning.')}
  }
  async function complete(resourceId){
    try{
      await learningApi.complete(employeeId,resourceId)
      await load()
    }catch(ex){setError(ex.response?.data?.message||'Unable to complete learning.')}
  }

  function editResource(resource){
    setEditingId(resource.id)
    setResourceForm({
      courseId:resource.courseId||'',
      title:resource.title||'',
      provider:resource.provider||'',
      url:resource.url||'',
      description:resource.description||'',
      durationHours:resource.durationHours==null?'':resource.durationHours,
      active:resource.active,
      skillIds:resource.skillIds||[]
    })
  }

  async function saveResource(e){
    e.preventDefault()
    if(!resourceForm.courseId||!resourceForm.title||resourceForm.skillIds.length===0){
      setError('Course ID, title, and at least one skill are required.')
      return
    }
    const payload={
      ...resourceForm,
      durationHours:resourceForm.durationHours===''?null:Number(resourceForm.durationHours),
      skillIds:resourceForm.skillIds.map(Number)
    }
    try{
      if(editingId) await learningApi.updateResource(editingId,payload)
      else await learningApi.createResource(payload)
      setResourceForm(emptyResource)
      setEditingId(null)
      await loadResources()
      setError('')
    }catch(ex){setError(ex.response?.data?.message||'Unable to save learning resource.')}
  }

  async function removeResource(resourceId){
    try{
      await learningApi.deleteResource(resourceId)
      await loadResources()
      setError('')
    }catch(ex){setError(ex.response?.data?.message||'Unable to delete learning resource.')}
  }

  return <section>
    <h1>Learning Recommendations</h1>
    <form className="card" onSubmit={load}>
      <select aria-label="Learning employee ID" required value={employeeId} onChange={e=>setEmployeeId(e.target.value)}>
        <option value="">Select employee</option>
        {employees.map(employee=><option key={employee.id} value={employee.id}>{employee.id} - {employee.name} ({employee.employeeNumber})</option>)}
      </select>
      <button type="submit">Load learning path</button>
    </form>
    {error&&<p role="alert">{error}</p>}
    {loading&&<p>Loading learning information...</p>}

    <h2>Learning Resources</h2>
    <form className="card" onSubmit={saveResource}>
      <input aria-label="Course ID" value={resourceForm.courseId} onChange={e=>setResourceForm({...resourceForm,courseId:e.target.value})} placeholder="Course ID"/>
      <input aria-label="Course Title" value={resourceForm.title} onChange={e=>setResourceForm({...resourceForm,title:e.target.value})} placeholder="Course title"/>
      <input aria-label="Course Provider" value={resourceForm.provider} onChange={e=>setResourceForm({...resourceForm,provider:e.target.value})} placeholder="Provider"/>
      <input aria-label="Course URL" value={resourceForm.url} onChange={e=>setResourceForm({...resourceForm,url:e.target.value})} placeholder="URL"/>
      <textarea aria-label="Course Description" value={resourceForm.description} onChange={e=>setResourceForm({...resourceForm,description:e.target.value})} placeholder="Description"/>
      <input aria-label="Duration Hours" type="number" min="0" step="0.5" value={resourceForm.durationHours} onChange={e=>setResourceForm({...resourceForm,durationHours:e.target.value})}/>
      <label>Associated Skills
        <select aria-label="Resource Skills" multiple value={resourceForm.skillIds.map(String)} onChange={e=>setResourceForm({...resourceForm,skillIds:Array.from(e.target.selectedOptions,o=>Number(o.value))})}>
          {skills.map(skill=><option key={skill.id} value={skill.id}>{skill.name}</option>)}
        </select>
      </label>
      <label><input type="checkbox" checked={resourceForm.active} onChange={e=>setResourceForm({...resourceForm,active:e.target.checked})}/> Active</label>
      <button type="submit">{editingId?'Update Resource':'Add Learning Resource'}</button>
      {editingId&&<button type="button" onClick={()=>{setEditingId(null);setResourceForm(emptyResource)}}>Cancel edit</button>}
    </form>
    {resources.length===0?<p>No learning resources are available.</p>:<div className="table-wrap"><table><thead><tr><th>Course ID</th><th>Title</th><th>Skills</th><th>Duration</th><th>Actions</th></tr></thead><tbody>{resources.map(resource=><tr key={resource.id}><td>{resource.courseId||'-'}</td><td>{resource.title}</td><td>{resource.skillIds.length}</td><td>{resource.durationHours==null?'N/A':`${resource.durationHours}h`}</td><td><button type="button" onClick={()=>editResource(resource)}>Edit</button> <button type="button" onClick={()=>removeResource(resource.id)}>Delete</button></td></tr>)}</tbody></table></div>}

    <h2>Recommended courses</h2>
    {recommendations.length===0?<p>No course recommendations are currently available.</p>:<div className="table-wrap"><table><thead><tr><th>Skill</th><th>Gap</th><th>Course</th><th>Description</th><th>Status</th><th>Action</th></tr></thead><tbody>{recommendations.map(r=><tr key={`${r.skillId}-${r.resource.id}`}><td>{r.skillName}</td><td>{r.gapMagnitude}</td><td>{r.resource.url?<a href={r.resource.url} target="_blank" rel="noreferrer">{r.resource.title}</a>:r.resource.title}</td><td>{r.resource.description||'-'}</td><td>{r.progressStatus}</td><td>{r.progressStatus==='NOT_STARTED'&&<button type="button" onClick={()=>start(r.resource.id)}>Start Learning</button>}{r.progressStatus==='IN_PROGRESS'&&<button type="button" onClick={()=>complete(r.resource.id)}>Complete Learning</button>}{r.progressStatus==='COMPLETED'&&<span>Completed</span>}</td></tr>)}</tbody></table></div>}

    <h2>Learning Progress</h2>
    <p>Completion Percentage: {completionPercentage}%</p>
    <ul>{progress.map(p=><li key={p.resourceId}>{p.resourceId}: {p.status}{p.completedAt?` (completed ${p.completedAt})`:''}</li>)}</ul>
  </section>
}

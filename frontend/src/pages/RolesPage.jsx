import { useEffect, useState } from 'react'
import { roleApi, skillApi } from '../api/api'

export default function RolesPage(){
  const [roles,setRoles]=useState([])
  const [form,setForm]=useState({name:'',description:'',status:'DRAFT',requiredSkills:[]})
  const [error,setError]=useState('')
  const [skills,setSkills]=useState([])
  const [managedRole,setManagedRole]=useState(null)
  const [requiredSkills,setRequiredSkills]=useState([])
  const [skillId,setSkillId]=useState('')
  const [requiredLevel,setRequiredLevel]=useState('3')
  async function load(){try{const [roleResponse,skillResponse]=await Promise.all([roleApi.list(),skillApi.list({active:true})]);setRoles(roleResponse.data);setSkills(skillResponse.data);setError('')}catch{setError('Unable to load roles.')}}
  useEffect(()=>{load()},[])
  async function submit(e){e.preventDefault();try{await roleApi.create(form);setForm({name:'',description:'',status:'DRAFT',requiredSkills:[]});await load()}catch(ex){setError(ex.response?.data?.message||'Unable to save role.')}}
  async function openRequiredSkills(role){
    try{
      const response=await roleApi.requiredSkills(role.id)
      setManagedRole(role)
      setRequiredSkills(response.data)
      setSkillId('')
      setError('')
    }catch(ex){setError(ex.response?.data?.message||'Unable to load required skills.')}
  }
  async function addRequiredSkill(e){
    e.preventDefault()
    if(!managedRole||!skillId){setError('Select a skill.');return}
    try{
      await roleApi.addRequiredSkill(managedRole.id,{skillId:Number(skillId),requiredLevel:Number(requiredLevel)})
      const response=await roleApi.requiredSkills(managedRole.id)
      setRequiredSkills(response.data)
      setSkillId('')
      setError('')
    }catch(ex){setError(ex.response?.data?.message||'Unable to add required skill.')}
  }
  async function updateRequiredSkill(skill,level){
    try{
      await roleApi.updateRequiredSkill(managedRole.id,skill.skillId,{skillId:skill.skillId,requiredLevel:Number(level)})
      const response=await roleApi.requiredSkills(managedRole.id)
      setRequiredSkills(response.data)
      setError('')
    }catch(ex){setError(ex.response?.data?.message||'Unable to update required skill.')}
  }
  async function removeRequiredSkill(skillId){
    try{
      await roleApi.removeRequiredSkill(managedRole.id,skillId)
      const response=await roleApi.requiredSkills(managedRole.id)
      setRequiredSkills(response.data)
      setError('')
    }catch(ex){setError(ex.response?.data?.message||'Unable to remove required skill.')}
  }
  return <section>
    <h1>Target Roles</h1>
    {error&&<p role="alert">{error}</p>}
    <form className="card" onSubmit={submit}>
      <input aria-label="Role name" required value={form.name} onChange={e=>setForm({...form,name:e.target.value})} placeholder="Role name"/>
      <input aria-label="Role description" value={form.description} onChange={e=>setForm({...form,description:e.target.value})} placeholder="Description"/>
      <select aria-label="Role status" value={form.status} onChange={e=>setForm({...form,status:e.target.value})}><option>DRAFT</option><option>ACTIVE</option><option>INACTIVE</option></select>
      <button type="submit">Create role</button>
    </form>
    <div className="table-wrap">
      <table>
        <thead><tr><th>Name</th><th>Status</th><th>Required skills</th><th>Actions</th></tr></thead>
        <tbody>{roles.map(r=><tr key={r.id}><td>{r.name}</td><td>{r.status}</td><td>{r.requiredSkills?.length||0}</td><td><button type="button" onClick={()=>openRequiredSkills(r)}>Manage Required Skills</button></td></tr>)}</tbody>
      </table>
    </div>
    {managedRole&&<div className="card" aria-label={`Manage Required Skills for ${managedRole.name}`}>
      <h2>Manage Required Skills - {managedRole.name}</h2>
      <form onSubmit={addRequiredSkill}>
        <label>Skill
          <select aria-label="Required Skill" value={skillId} onChange={e=>setSkillId(e.target.value)}>
            <option value="">Select skill</option>
            {skills.filter(skill=>skill.active!==false).map(skill=><option key={skill.id} value={skill.id}>{skill.name}</option>)}
          </select>
        </label>
        <label>Required proficiency
          <select aria-label="Required Proficiency" value={requiredLevel} onChange={e=>setRequiredLevel(e.target.value)}>
            {[1,2,3,4,5].map(level=><option key={level} value={level}>{level}</option>)}
          </select>
        </label>
        <button type="submit">Add Skill</button>
      </form>
      {requiredSkills.length===0?<p>No required skills are assigned.</p>:<div className="table-wrap"><table><thead><tr><th>Skill</th><th>Required level</th><th>Actions</th></tr></thead><tbody>{requiredSkills.map(skill=><tr key={skill.skillId}><td>{skill.skillName}</td><td><select aria-label={`Required proficiency for ${skill.skillName}`} value={skill.requiredLevel} onChange={e=>updateRequiredSkill(skill,e.target.value)}>{[1,2,3,4,5].map(level=><option key={level} value={level}>{level}</option>)}</select></td><td><button type="button" onClick={()=>removeRequiredSkill(skill.skillId)}>Remove</button></td></tr>)}</tbody></table></div>}
    </div>}
  </section>
}

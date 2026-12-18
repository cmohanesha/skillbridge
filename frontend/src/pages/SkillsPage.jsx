import { useEffect, useState } from 'react'
import { skillApi } from '../api/api'

export default function SkillsPage(){
  const [skills,setSkills]=useState([])
  const [form,setForm]=useState({name:'',category:'',description:'',active:true})
  const [error,setError]=useState('')
  async function load(){try{const r=await skillApi.list();setSkills(r.data);setError('')}catch{setError('Unable to load skills.')}}
  useEffect(()=>{load()},[])
  async function submit(e){e.preventDefault();try{await skillApi.create(form);setForm({name:'',category:'',description:'',active:true});await load()}catch(ex){setError(ex.response?.data?.message||'Unable to save skill.')}}
  async function deactivate(id){try{await skillApi.remove(id);await load()}catch{setError('Unable to deactivate skill.')}}
  return <section><h1>Skills</h1>{error&&<p role="alert">{error}</p>}<form className="card" onSubmit={submit}><input aria-label="Skill name" required maxLength="100" value={form.name} onChange={e=>setForm({...form,name:e.target.value})} placeholder="Skill name"/><input aria-label="Category" required maxLength="100" value={form.category} onChange={e=>setForm({...form,category:e.target.value})} placeholder="Category"/><input aria-label="Description" maxLength="500" value={form.description} onChange={e=>setForm({...form,description:e.target.value})} placeholder="Description"/><button type="submit">Create skill</button></form><div className="table-wrap"><table><thead><tr><th>Name</th><th>Category</th><th>Description</th><th>Status</th><th>Action</th></tr></thead><tbody>{skills.map(s=><tr key={s.id}><td>{s.name}</td><td>{s.category}</td><td>{s.description}</td><td>{s.active?'Active':'Inactive'}</td><td><button disabled={!s.active} onClick={()=>deactivate(s.id)}>Deactivate</button></td></tr>)}</tbody></table></div></section>
}

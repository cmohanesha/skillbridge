import { useEffect, useState } from 'react'
import { roleApi } from '../api/api'

export default function RolesPage(){
  const [roles,setRoles]=useState([])
  const [form,setForm]=useState({name:'',description:'',status:'DRAFT',requiredSkills:[]})
  const [error,setError]=useState('')
  async function load(){try{const r=await roleApi.list();setRoles(r.data);setError('')}catch{setError('Unable to load roles.')}}
  useEffect(()=>{load()},[])
  async function submit(e){e.preventDefault();try{await roleApi.create(form);setForm({name:'',description:'',status:'DRAFT',requiredSkills:[]});await load()}catch(ex){setError(ex.response?.data?.message||'Unable to save role.')}}
  return <section><h1>Target Roles</h1>{error&&<p role="alert">{error}</p>}<form className="card" onSubmit={submit}><input aria-label="Role name" required value={form.name} onChange={e=>setForm({...form,name:e.target.value})} placeholder="Role name"/><input aria-label="Role description" value={form.description} onChange={e=>setForm({...form,description:e.target.value})} placeholder="Description"/><select aria-label="Role status" value={form.status} onChange={e=>setForm({...form,status:e.target.value})}><option>DRAFT</option><option>ACTIVE</option><option>INACTIVE</option></select><button type="submit">Create role</button></form><div className="table-wrap"><table><thead><tr><th>Name</th><th>Status</th><th>Required skills</th></tr></thead><tbody>{roles.map(r=><tr key={r.id}><td>{r.name}</td><td>{r.status}</td><td>{r.requiredSkills?.length||0}</td></tr>)}</tbody></table></div></section>
}

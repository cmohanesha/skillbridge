import { useEffect, useState } from 'react'
import { employeeApi } from '../api/api'

export default function EmployeesPage() {
  const [employees, setEmployees] = useState([])
  const [form, setForm] = useState({ employeeNumber: '', name: '', department: '', status: 'ACTIVE' })
  const [error, setError] = useState('')
  async function load() { try { const r=await employeeApi.list(); setEmployees(r.data.content||[]); setError('') } catch { setError('Unable to load employees.') } }
  useEffect(() => { load() }, [])
  async function submit(e) {
    e.preventDefault()
    try { await employeeApi.create(form); setForm({ employeeNumber:'', name:'', department:'', status:'ACTIVE' }); await load() } catch (ex) { setError(ex.response?.data?.message||'Unable to save employee.') }
  }
  async function remove(id) { try { await employeeApi.remove(id); await load() } catch { setError('Unable to delete employee.') } }
  return (
    <section>
      <h1>Employees</h1>
      {error && <p role="alert">{error}</p>}
      <form className="card" onSubmit={submit}>
        <input aria-label="Employee number" required value={form.employeeNumber} onChange={e=>setForm({...form,employeeNumber:e.target.value})} placeholder="Employee number" />
        <input aria-label="Employee name" required value={form.name} onChange={e=>setForm({...form,name:e.target.value})} placeholder="Name" />
        <input aria-label="Department" required value={form.department} onChange={e=>setForm({...form,department:e.target.value})} placeholder="Department" />
        <select aria-label="Employee status" value={form.status} onChange={e=>setForm({...form,status:e.target.value})}><option>ACTIVE</option><option>INACTIVE</option></select>
        <button type="submit">Create employee</button>
      </form>
      <div className="table-wrap"><table><thead><tr><th>Number</th><th>Name</th><th>Department</th><th>Status</th><th>Action</th></tr></thead>
        <tbody>{employees.map(e=><tr key={e.id}><td>{e.employeeNumber}</td><td>{e.name}</td><td>{e.department}</td><td>{e.status}</td><td><button onClick={()=>remove(e.id)}>Soft delete</button></td></tr>)}</tbody></table></div>
    </section>
  )
}

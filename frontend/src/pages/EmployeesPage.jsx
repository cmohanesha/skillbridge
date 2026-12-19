import { useEffect, useState } from 'react'
import { employeeApi } from '../api/api'
import { roleApi } from '../api/api'
import EmployeeSkillModal from '../components/EmployeeSkillModal'

export default function EmployeesPage() {
  const [employees, setEmployees] = useState([])
  const [roles, setRoles] = useState([])
  const [form, setForm] = useState({ employeeNumber: '', name: '', department: '', status: 'ACTIVE', currentRoleId: '' })
  const [selectedEmployee, setSelectedEmployee] = useState(null)
  const [editingId, setEditingId] = useState(null)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  async function load() { try { const r=await employeeApi.list(); setEmployees(r.data.content||[]); setError('') } catch { setError('Unable to load employees.') } }
  async function loadRoles() { try { const r=await roleApi.list(); setRoles(r.data||[]) } catch { setError('Unable to load target roles.') } }
  useEffect(() => { load(); loadRoles() }, [])
  async function submit(e) {
    e.preventDefault()
    setLoading(true)
    try {     const payload={...form, currentRoleId: form.currentRoleId ? Number(form.currentRoleId) : null}
    if(editingId) await employeeApi.update(editingId,payload)
    else await employeeApi.create(payload)
    setForm({ employeeNumber:'', name:'', department:'', status:'ACTIVE', currentRoleId:'' })
    setEditingId(null)
    await load()
    setError('') } catch (ex) { setError(ex.response?.data?.message||'Unable to save employee.') } finally { setLoading(false) }
  }
  async function remove(id) { try { await employeeApi.remove(id); await load() } catch { setError('Unable to delete employee.') } }
  function edit(employee) {
    setEditingId(employee.id)
    setForm({
      employeeNumber: employee.employeeNumber,
      name: employee.name,
      department: employee.department,
      status: employee.status,
      currentRoleId: employee.currentRoleId ? String(employee.currentRoleId) : ''
    })
  }
  return (
    <section>
      <h1>Employees</h1>
      {error && <p role="alert">{error}</p>}
      <form className="card" onSubmit={submit}>
        <input aria-label="Employee number" required value={form.employeeNumber} onChange={e=>setForm({...form,employeeNumber:e.target.value})} placeholder="Employee number" />
        <input aria-label="Employee name" required value={form.name} onChange={e=>setForm({...form,name:e.target.value})} placeholder="Name" />
        <input aria-label="Department" required value={form.department} onChange={e=>setForm({...form,department:e.target.value})} placeholder="Department" />
        <select aria-label="Employee status" value={form.status} onChange={e=>setForm({...form,status:e.target.value})}><option>ACTIVE</option><option>INACTIVE</option></select>
        <select aria-label="Current Role" value={form.currentRoleId} onChange={e=>setForm({...form,currentRoleId:e.target.value})}><option value="">No current role</option>{roles.map(role=><option key={role.id} value={role.id}>{role.name}</option>)}</select>
        <button type="submit" disabled={loading}>{loading?'Saving...':editingId?'Update employee':'Create employee'}</button>
        {editingId && <button type="button" onClick={()=>{setEditingId(null);setForm({employeeNumber:'',name:'',department:'',status:'ACTIVE',currentRoleId:''})}}>Cancel edit</button>}
      </form>
      <div className="table-wrap"><table><thead><tr><th>Number</th><th>Name</th><th>Department</th><th>Status</th><th>Current Role</th><th>Action</th></tr></thead>
        <tbody>{employees.map(e=><tr key={e.id}><td>{e.employeeNumber}</td><td>{e.name}</td><td>{e.department}</td><td>{e.status}</td><td>{e.currentRoleName||'Not assigned'}</td><td><button onClick={()=>edit(e)}>Edit</button> <button onClick={()=>setSelectedEmployee(e)}>Manage Skills</button> <button onClick={()=>remove(e.id)}>Soft delete</button></td></tr>)}</tbody></table></div>
      {selectedEmployee && <EmployeeSkillModal employee={selectedEmployee} onClose={()=>setSelectedEmployee(null)} />}
    </section>
  )
}

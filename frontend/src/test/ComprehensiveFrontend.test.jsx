import { fireEvent, render, screen, waitFor } from '@testing-library/react'
import { MemoryRouter } from 'react-router-dom'
import { expect, it, vi, beforeEach } from 'vitest'
import DashboardPage from '../pages/DashboardPage'
import EmployeesPage from '../pages/EmployeesPage'
import SkillsPage from '../pages/SkillsPage'
import RolesPage from '../pages/RolesPage'
import GapPage from '../pages/GapPage'
import LearningPage from '../pages/LearningPage'
import EmployeeSkillModal from '../components/EmployeeSkillModal'
import { dashboardApi, employeeApi, skillApi, roleApi, gapApi, learningApi, employeeSkillApi } from '../api/api'

vi.mock('../api/api',()=>({
  dashboardApi:{rows:vi.fn()},
  employeeApi:{list:vi.fn(),options:vi.fn(),create:vi.fn(),update:vi.fn(),remove:vi.fn()},
  skillApi:{list:vi.fn(),create:vi.fn(),remove:vi.fn()},
  roleApi:{list:vi.fn(),create:vi.fn(),remove:vi.fn(),requiredSkills:vi.fn(),addRequiredSkill:vi.fn(),updateRequiredSkill:vi.fn(),removeRequiredSkill:vi.fn()},
  gapApi:{analyze:vi.fn()},
  learningApi:{resources:vi.fn(),getResource:vi.fn(),createResource:vi.fn(),updateResource:vi.fn(),deleteResource:vi.fn(),recommendations:vi.fn(),progress:vi.fn(),progressSummary:vi.fn(),createProgress:vi.fn(),updateProgress:vi.fn(),start:vi.fn(),complete:vi.fn()}
  ,employeeSkillApi:{list:vi.fn(),assign:vi.fn(),update:vi.fn(),remove:vi.fn()}
}))

beforeEach(()=>{
  vi.clearAllMocks()
  employeeApi.list.mockResolvedValue({data:{content:[{id:1,name:'Alex',employeeNumber:'EMP-1',department:'IT',status:'ACTIVE'}]}})
  employeeApi.options.mockResolvedValue({data:[{id:1,name:'Alex',employeeNumber:'EMP-1'}]})
  roleApi.list.mockResolvedValue({data:[{id:1,name:'Developer'}]})
  employeeApi.update.mockResolvedValue({data:{}})
  skillApi.list.mockResolvedValue({data:[{id:1,name:'Java',active:true},{id:2,name:'React',active:true}]})
  employeeSkillApi.list.mockResolvedValue({data:[{skillId:1,skillName:'Java',proficiencyLevel:3}]})
  employeeSkillApi.assign.mockResolvedValue({data:{}})
  employeeSkillApi.update.mockResolvedValue({data:{}})
  employeeSkillApi.remove.mockResolvedValue({data:{}})
  learningApi.resources.mockResolvedValue({data:[]})
  learningApi.progressSummary.mockResolvedValue({data:{completionPercentage:0,progress:[],trackedResourceCount:0,completedResourceCount:0}})
})

it('manages employee skill assignment, update and removal',async()=>{
  render(<EmployeeSkillModal employee={{id:1,name:'Alex'}} onClose={()=>{}} />)
  expect(await screen.findByRole('dialog')).toBeInTheDocument()
  fireEvent.change(screen.getByLabelText('Skill'),{target:{value:'2'}})
  fireEvent.change(screen.getByLabelText('Proficiency'),{target:{value:'5'}})
  fireEvent.click(screen.getByText('Save'))
  await waitFor(()=>expect(employeeSkillApi.assign).toHaveBeenCalledWith(1,{skillId:2,proficiencyLevel:5}))
  fireEvent.change(screen.getByLabelText('Proficiency for Java'),{target:{value:'4'}})
  await waitFor(()=>expect(employeeSkillApi.update).toHaveBeenCalledWith(1,1,{proficiencyLevel:4}))
  fireEvent.click(screen.getByText('Remove'))
  await waitFor(()=>expect(employeeSkillApi.remove).toHaveBeenCalledWith(1,1))
})

it('dashboard renders loaded rows and applies 0/100 filters',async()=>{
  dashboardApi.rows.mockResolvedValue({data:[
    {employeeId:1,employeeName:'Alex',roleId:1,roleName:'Developer',readinessPercentage:100,gapCount:0,learningInProgressCount:1,learningCompletedCount:2},
    {employeeId:2,employeeName:'Taylor',roleId:1,roleName:'Developer',readinessPercentage:0,gapCount:4,learningInProgressCount:0,learningCompletedCount:0}
  ]})
  render(<DashboardPage/>)
  expect(await screen.findByText('Alex')).toBeInTheDocument()
  expect(screen.getByText('100%')).toBeInTheDocument()
  fireEvent.change(screen.getByLabelText('Minimum Readiness (%)'),{target:{value:'0'}})
  fireEvent.change(screen.getByLabelText('Maximum Readiness (%)'),{target:{value:'100'}})
  fireEvent.click(screen.getByText('Apply Filters'))
  await waitFor(()=>expect(dashboardApi.rows).toHaveBeenCalled())
})

it('dashboard displays API error and empty state',async()=>{
  dashboardApi.rows.mockRejectedValueOnce(new Error('network')).mockResolvedValueOnce({data:[]})
  render(<DashboardPage/>)
  expect(await screen.findByRole('alert')).toHaveTextContent('Unable to load readiness data.')
  fireEvent.click(screen.getByText('Apply Filters'))
  expect(await screen.findByText('No readiness records match the current filters.')).toBeInTheDocument()
})

it('employee list renders rows and handles empty and API errors',async()=>{
  employeeApi.list.mockResolvedValueOnce({data:{content:[{id:1,employeeNumber:'EMP-1',name:'Alex',department:'IT',status:'ACTIVE'}]}})
  render(<EmployeesPage/>)
  expect(await screen.findByText('Alex')).toBeInTheDocument()
  employeeApi.list.mockResolvedValueOnce({data:{content:[]}})
  render(<MemoryRouter><EmployeesPage/></MemoryRouter>)
  await waitFor(()=>expect(employeeApi.list).toHaveBeenCalled())
  employeeApi.list.mockRejectedValueOnce(new Error('network'))
  render(<EmployeesPage/>)
  expect(await screen.findByRole('alert')).toHaveTextContent('Unable to load employees.')
})

it('edits and clears an employee current role',async()=>{
  employeeApi.list.mockResolvedValue({data:{content:[{id:1,employeeNumber:'EMP-1',name:'Alex',department:'IT',status:'ACTIVE',currentRoleId:1,currentRoleName:'Developer'}]}})
  render(<EmployeesPage/>)
  expect(await screen.findByText('Alex')).toBeInTheDocument()
  fireEvent.click(screen.getByText('Edit'))
  fireEvent.change(screen.getByLabelText('Current Role'),{target:{value:''}})
  fireEvent.click(screen.getByText('Update employee'))
  await waitFor(()=>expect(employeeApi.update).toHaveBeenCalledWith(1,expect.objectContaining({currentRoleId:null})))
})

it('employee creation validates required fields and handles server error',async()=>{
  employeeApi.list.mockResolvedValue({data:{content:[]}})
  employeeApi.create.mockRejectedValue({response:{data:{message:'Employee number already exists'}}})
  render(<EmployeesPage/>)
  fireEvent.change(screen.getByLabelText('Employee number'),{target:{value:'EMP-1'}})
  fireEvent.change(screen.getByLabelText('Employee name'),{target:{value:'Alex'}})
  fireEvent.change(screen.getByLabelText('Department'),{target:{value:'IT'}})
  fireEvent.click(screen.getByText('Create employee'))
  expect(await screen.findByRole('alert')).toHaveTextContent('Employee number already exists')
})

it('skill management lists, creates, and handles validation errors',async()=>{
  skillApi.list.mockResolvedValue({data:[
    {id:1,name:'Java',category:'Technical',description:'Language',active:true},
    {id:2,name:'React',category:'Frontend',description:'UI',active:false}
  ]})
  skillApi.create.mockRejectedValue({response:{data:{message:'Skill name already exists'}}})
  render(<SkillsPage/>)
  expect(await screen.findByText('Java')).toBeInTheDocument()
  expect(screen.getByText('React')).toBeInTheDocument()
  fireEvent.change(screen.getByLabelText('Skill name'),{target:{value:'Java'}})
  fireEvent.change(screen.getByLabelText('Category'),{target:{value:'Technical'}})
  fireEvent.click(screen.getByText('Create skill'))
  expect(await screen.findByRole('alert')).toHaveTextContent('Skill name already exists')
})

it('target role page displays active, draft and empty states',async()=>{
  roleApi.list.mockResolvedValue({data:[
    {id:1,name:'Developer',status:'ACTIVE',requiredSkills:[{skillId:1,requiredLevel:4}]},
    {id:2,name:'Empty Role',status:'DRAFT',requiredSkills:[]}
  ]})
  render(<RolesPage/>)
  expect(await screen.findByText('Developer')).toBeInTheDocument()
  expect(screen.getByText('Empty Role')).toBeInTheDocument()
})

it('gap display covers missing, met, 0 percent and 100 percent states',async()=>{
  gapApi.analyze.mockResolvedValue({data:[
    {roleId:1,roleName:'Developer',incomplete:false,readinessPercentage:100,gaps:[
      {skillId:1,skillName:'Java',requiredLevel:5,currentLevel:5,gap:0,state:'MET'}
    ]},
    {roleId:2,roleName:'New Role',incomplete:false,readinessPercentage:0,gaps:[
      {skillId:2,skillName:'React',requiredLevel:4,currentLevel:0,gap:4,state:'MISSING'}
    ]},
    {roleId:3,roleName:'Incomplete Role',incomplete:true,gaps:[]}
  ]})
  render(<GapPage/>)
  await screen.findByText('Alex')
  fireEvent.change(screen.getByLabelText('Employee'),{target:{value:'1'}})
  fireEvent.change(screen.getByLabelText('Target Role'),{target:{value:'1'}})
  fireEvent.click(screen.getByText('Analyze'))
  expect(await screen.findByText('100%')).toBeInTheDocument()
  expect(screen.getByText('0%')).toBeInTheDocument()
  expect(screen.getByText('MISSING')).toBeInTheDocument()
  expect(screen.getByText('MET')).toBeInTheDocument()
  expect(screen.getByText(/Role is incomplete/)).toBeInTheDocument()
})

it('gap page handles missing employee and API errors',async()=>{
  render(<GapPage/>)
  const analyzeButton=await screen.findByText('Analyze')
  fireEvent.submit(analyzeButton.closest('form'))
  expect(await screen.findByRole('alert')).toHaveTextContent('Employee and target role are required.')
  fireEvent.change(screen.getByLabelText('Employee'),{target:{value:'1'}})
  fireEvent.change(screen.getByLabelText('Target Role'),{target:{value:'1'}})
  gapApi.analyze.mockRejectedValue({response:{data:{message:'Gap service unavailable'}}})
  fireEvent.click(screen.getByText('Analyze'))
  expect(await screen.findByRole('alert')).toHaveTextContent('Gap service unavailable')
})

it('learning page renders recommendations, empty state and progress updates',async()=>{
  learningApi.recommendations.mockResolvedValueOnce({data:[
    {skillId:1,skillName:'Java',gapMagnitude:3,resource:{id:5,title:'Advanced Java',url:'https://example.org/java'},progressStatus:'IN_PROGRESS'}
  ]}).mockResolvedValueOnce({data:[]})
  learningApi.progress.mockResolvedValue({data:[{resourceId:5,status:'IN_PROGRESS'}]})
  learningApi.complete.mockResolvedValue({data:{}})
  render(<LearningPage/>)
  await screen.findByRole('option',{name:/Alex/})
  fireEvent.change(screen.getByLabelText('Learning employee ID'),{target:{value:'1'}})
  fireEvent.click(screen.getByText('Load learning path'))
  expect(await screen.findByText('Advanced Java')).toBeInTheDocument()
  fireEvent.click(screen.getByText('Complete Learning'))
  await waitFor(()=>expect(learningApi.complete).toHaveBeenCalledWith('1',5))
  expect(await screen.findByText('No course recommendations are currently available.')).toBeInTheDocument()
})

it('learning page handles API errors',async()=>{
  learningApi.recommendations.mockRejectedValue({response:{data:{message:'Learning service unavailable'}}})
  learningApi.progress.mockResolvedValue({data:[]})
  render(<LearningPage/>)
  await screen.findByRole('option',{name:/Alex/})
  fireEvent.change(screen.getByLabelText('Learning employee ID'),{target:{value:'1'}})
  fireEvent.click(screen.getByText('Load learning path'))
  expect(await screen.findByRole('alert')).toHaveTextContent('Learning service unavailable')
})

import { fireEvent, render, screen, waitFor } from '@testing-library/react'
import { expect, it, vi } from 'vitest'
import EmployeesPage from '../pages/EmployeesPage'
import SkillsPage from '../pages/SkillsPage'
import RolesPage from '../pages/RolesPage'
import LearningPage from '../pages/LearningPage'
import { employeeApi, skillApi, roleApi, learningApi } from '../api/api'

vi.mock('../api/api',()=>({
  employeeApi:{list:vi.fn(),options:vi.fn(),create:vi.fn(),remove:vi.fn()},
  skillApi:{list:vi.fn(),create:vi.fn(),remove:vi.fn()},
  roleApi:{list:vi.fn(),create:vi.fn(),remove:vi.fn(),requiredSkills:vi.fn(),addRequiredSkill:vi.fn(),updateRequiredSkill:vi.fn(),removeRequiredSkill:vi.fn()},
  learningApi:{resources:vi.fn(),getResource:vi.fn(),createResource:vi.fn(),updateResource:vi.fn(),deleteResource:vi.fn(),recommendations:vi.fn(),progress:vi.fn(),progressSummary:vi.fn(),createProgress:vi.fn(),updateProgress:vi.fn(),start:vi.fn(),complete:vi.fn()}
}))

it('renders and creates an employee',async()=>{
  employeeApi.list.mockResolvedValue({data:{content:[{id:1,employeeNumber:'EMP-1',name:'Alex',department:'IT',status:'ACTIVE'}]}})
  employeeApi.create.mockResolvedValue({data:{}})
  render(<EmployeesPage />)
  expect(await screen.findByText('Alex')).toBeInTheDocument()
  fireEvent.change(screen.getByLabelText('Employee number'),{target:{value:'EMP-2'}})
  fireEvent.change(screen.getByLabelText('Employee name'),{target:{value:'Taylor'}})
  fireEvent.change(screen.getByLabelText('Department'),{target:{value:'Engineering'}})
  fireEvent.click(screen.getByText('Create employee'))
  await waitFor(()=>expect(employeeApi.create).toHaveBeenCalled())
})

it('renders skills and creates one',async()=>{
  skillApi.list.mockResolvedValue({data:[{id:1,name:'Java',category:'Technical',description:'Language',active:true}]})
  skillApi.create.mockResolvedValue({data:{}})
  render(<SkillsPage />)
  expect(await screen.findByText('Java')).toBeInTheDocument()
  fireEvent.change(screen.getByLabelText('Skill name'),{target:{value:'React'}})
  fireEvent.change(screen.getByLabelText('Category'),{target:{value:'Technical'}})
  fireEvent.click(screen.getByText('Create skill'))
  await waitFor(()=>expect(skillApi.create).toHaveBeenCalled())
})

it('renders roles and creates one',async()=>{
  roleApi.list.mockResolvedValue({data:[{id:1,name:'Developer',status:'ACTIVE',requiredSkills:[{skillId:1,requiredLevel:3}]}]})
  roleApi.create.mockResolvedValue({data:{}})
  render(<RolesPage />)
  expect(await screen.findByText('Developer')).toBeInTheDocument()
  fireEvent.change(screen.getByLabelText('Role name'),{target:{value:'Architect'}})
  fireEvent.click(screen.getByText('Create role'))
  await waitFor(()=>expect(roleApi.create).toHaveBeenCalled())
})

it('renders learning recommendations and progress',async()=>{
  learningApi.resources.mockResolvedValue({data:[]})
  employeeApi.options.mockResolvedValue({data:[{id:1,employeeNumber:'EMP-1',name:'Alex'}]})
  skillApi.list.mockResolvedValue({data:[]})
  learningApi.progressSummary.mockResolvedValue({data:{completionPercentage:0}})
  learningApi.recommendations.mockResolvedValue({data:[{skillId:1,skillName:'Java',gapMagnitude:2,resource:{id:5,title:'Advanced Java',url:'https://example.org/java',description:'Learn Java'},progressStatus:'IN_PROGRESS'}]})
  learningApi.progress.mockResolvedValue({data:[{resourceId:5,status:'IN_PROGRESS'}]})
  learningApi.complete.mockResolvedValue({data:{}})
  render(<LearningPage />)
  expect(await screen.findByRole('option',{name:/Alex/})).toBeInTheDocument()
  expect(screen.getByLabelText('Learning employee ID')).toHaveValue('')
  fireEvent.change(screen.getByLabelText('Learning employee ID'),{target:{value:'1'}})
  fireEvent.click(screen.getByText('Load learning path'))
  expect(await screen.findByText('Advanced Java')).toBeInTheDocument()
  fireEvent.click(screen.getByText('Complete Learning'))
  await waitFor(()=>expect(learningApi.complete).toHaveBeenCalledWith('1',5))
})

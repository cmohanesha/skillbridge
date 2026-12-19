import { fireEvent, render, screen } from '@testing-library/react'
import { expect, it, vi } from 'vitest'
import GapPage from '../pages/GapPage'
import { gapApi } from '../api/api'

vi.mock('../api/api',()=>({
  gapApi:{analyze:vi.fn()},
  employeeApi:{list:vi.fn().mockResolvedValue({data:{content:[{id:1,name:'Alex'}]}})},
  roleApi:{list:vi.fn().mockResolvedValue({data:[{id:1,name:'Backend'}]})}
}))

it('shows 100 percent readiness and a met skill',async()=>{
  gapApi.analyze.mockResolvedValue({data:[{roleId:1,roleName:'Backend',incomplete:false,readinessPercentage:100,gaps:[{skillId:1,skillName:'Java',requiredLevel:5,currentLevel:5,gap:0,state:'MET'}]}]})
  render(<GapPage />)
  await screen.findByText('Alex')
  fireEvent.change(screen.getByLabelText('Employee'),{target:{value:'1'}})
  fireEvent.change(screen.getByLabelText('Target Role'),{target:{value:'1'}})
  fireEvent.click(screen.getByText('Analyze'))
  expect(await screen.findByText('100%')).toBeInTheDocument()
  expect(screen.getByText('MET')).toBeInTheDocument()
})

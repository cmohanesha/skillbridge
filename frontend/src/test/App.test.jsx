import { render, screen } from '@testing-library/react'
import { MemoryRouter } from 'react-router-dom'
import { describe, expect, it, vi } from 'vitest'
import App from '../App'

vi.mock('../api/api',()=>({
  dashboardApi:{rows:vi.fn().mockResolvedValue({data:[]})},
  employeeApi:{},
  skillApi:{},
  roleApi:{list:vi.fn().mockResolvedValue({data:[]})},
  gapApi:{},
  learningApi:{}
}))

describe('App',()=>{
  it('renders primary navigation and dashboard',()=>{
    render(<MemoryRouter><App /></MemoryRouter>)
    expect(screen.getByText('SkillBridge')).toBeInTheDocument()
    expect(screen.getByText('Employee Readiness Dashboard')).toBeInTheDocument()
  })
})

import { describe, it, expect, beforeEach } from 'vitest'
import { useAuthStore } from '../authStore'
import { act } from '@testing-library/react'

describe('authStore', () => {
  beforeEach(() => {
    // Reset store before each test
    act(() => {
      useAuthStore.setState({
        user: null,
        accessToken: null,
        refreshToken: null,
        isAuthenticated: false,
        isLoading: false,
      })
    })
    localStorage.clear()
  })

  it('should have initial state', () => {
    const state = useAuthStore.getState()
    
    expect(state.user).toBeNull()
    expect(state.accessToken).toBeNull()
    expect(state.refreshToken).toBeNull()
    expect(state.isAuthenticated).toBe(false)
    expect(state.isLoading).toBe(false)
  })

  it('should set auth on login', () => {
    const mockAuth = {
      accessToken: 'test-access-token',
      refreshToken: 'test-refresh-token',
      user: {
        id: 1,
        email: 'test@example.com',
        username: 'TestUser',
        role: 'USER' as const,
        createdAt: '2024-01-01',
        updatedAt: '2024-01-01',
      },
    }

    act(() => {
      useAuthStore.getState().setAuth(mockAuth)
    })

    const state = useAuthStore.getState()
    expect(state.user).toEqual(mockAuth.user)
    expect(state.accessToken).toBe('test-access-token')
    expect(state.refreshToken).toBe('test-refresh-token')
    expect(state.isAuthenticated).toBe(true)
    
    expect(localStorage.setItem).toHaveBeenCalledWith('accessToken', 'test-access-token')
    expect(localStorage.setItem).toHaveBeenCalledWith('refreshToken', 'test-refresh-token')
  })

  it('should clear auth on logout', () => {
    // First set auth
    act(() => {
      useAuthStore.getState().setAuth({
        accessToken: 'token',
        refreshToken: 'refresh',
        user: {
          id: 1,
          email: 'test@example.com',
          username: 'TestUser',
          role: 'USER',
          createdAt: '2024-01-01',
          updatedAt: '2024-01-01',
        },
      })
    })

    // Then logout
    act(() => {
      useAuthStore.getState().logout()
    })

    const state = useAuthStore.getState()
    expect(state.user).toBeNull()
    expect(state.accessToken).toBeNull()
    expect(state.refreshToken).toBeNull()
    expect(state.isAuthenticated).toBe(false)
    
    expect(localStorage.removeItem).toHaveBeenCalledWith('accessToken')
    expect(localStorage.removeItem).toHaveBeenCalledWith('refreshToken')
  })

  it('should update access token', () => {
    act(() => {
      useAuthStore.getState().updateAccessToken('new-access-token')
    })

    const state = useAuthStore.getState()
    expect(state.accessToken).toBe('new-access-token')
    expect(state.isAuthenticated).toBe(true)
  })

  it('should update user', () => {
    const newUser = {
      id: 2,
      email: 'new@example.com',
      username: 'NewUser',
      role: 'ADMIN' as const,
      createdAt: '2024-01-01',
      updatedAt: '2024-01-02',
    }

    act(() => {
      useAuthStore.getState().setUser(newUser)
    })

    expect(useAuthStore.getState().user).toEqual(newUser)
  })
})

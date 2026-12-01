import { describe, expect, it } from 'vitest'
import { API_BASE_URL } from '../apiConfig.js'

describe('API client configuration', () => {
  it('uses a normalized API base URL', () => {
    expect(API_BASE_URL).not.toMatch(/\/$/)
  })
})

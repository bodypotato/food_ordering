import { apiClient, unwrap } from './client'

export async function login(userEmail: string, userPassword: string) {
  return unwrap<string>(
    apiClient.post('/auth/login', { userEmail, userPassword }),
  )
}

export async function register(data: {
  userName: string
  userEmail: string
  userPassword: string
  userPhone?: string
}) {
  return unwrap<boolean>(apiClient.post('/auth/register', data))
}

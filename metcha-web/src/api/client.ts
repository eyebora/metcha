export type ApiVersion = 'v1' | 'v2'

/** 버전이 붙은 API 경로로 GET 요청을 보낸다. 예: apiGet('v1', '/greetings') → /api/v1/greetings */
export async function apiGet<T>(version: ApiVersion, path: string, init?: RequestInit): Promise<T> {
  const res = await fetch(`/api/${version}${path}`, init)
  if (!res.ok) {
    throw new Error(`${res.status} ${res.statusText}`)
  }
  return (await res.json()) as T
}

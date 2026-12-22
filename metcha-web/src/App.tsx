import { useEffect, useState } from 'react'
import { apiGet, type ApiVersion } from './api/client'
import './App.css'

const versions: ApiVersion[] = ['v1', 'v2']

function App() {
  const [version, setVersion] = useState<ApiVersion>('v1')
  const [result, setResult] = useState<string>('')

  useEffect(() => {
    const controller = new AbortController()
    apiGet<unknown>(version, '/greetings?name=metcha', { signal: controller.signal })
      .then((data) => setResult(JSON.stringify(data, null, 2)))
      .catch((err: Error) => {
        if (err.name !== 'AbortError') setResult(`요청 실패: ${err.message}`)
      })
    return () => controller.abort()
  }, [version])

  return (
    <main>
      <h1>metcha</h1>
      <p>
        <code>GET /api/{version}/greetings</code>
      </p>
      <div className="versions">
        {versions.map((v) => (
          <button key={v} type="button" aria-pressed={v === version} onClick={() => setVersion(v)}>
            {v}
          </button>
        ))}
      </div>
      <pre>{result}</pre>
    </main>
  )
}

export default App

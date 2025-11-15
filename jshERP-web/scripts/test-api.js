const axios = require('axios')
const crypto = require('crypto')

async function main() {
  const baseURL = 'http://localhost:9999/jshERP-boot'
  const http = axios.create({ baseURL, timeout: 30000 })

  const md5 = (s) => crypto.createHash('md5').update(s).digest('hex')

  const loginName = process.env.LOGIN_NAME || 'admin'
  const password = process.env.PASSWORD || '123456'

  console.log('Login as', loginName)
  const loginRes = await http.post('/user/login', {
    loginName,
    password: md5(password)
  }).then(r => r.data).catch(e => {
    if (e.response) return e.response.data
    throw e
  })
  console.log('Login response:', loginRes)
  if (loginRes.code !== 200 || !loginRes.data || !loginRes.data.token) {
    console.error('Login failed')
    process.exit(1)
  }
  const token = loginRes.data.token
  console.log('Token:', token)

  http.interceptors.request.use(cfg => {
    cfg.headers['X-Access-Token'] = token
    return cfg
  })

  const cases = [
    { name: 'User info', method: 'get', url: '/user/getUserSession' },
    { name: 'Depot list', method: 'get', url: '/depot/list', params: { search: '{}' } },
    { name: 'Material list', method: 'get', url: '/material/list', params: { search: '{}' } },
    { name: 'Purchase apply list', method: 'get', url: '/depotHead/list', params: { search: JSON.stringify({ type: '其它', subType: '请购单' }), currentPage: 1, pageSize: 10 } },
    { name: 'Platform config list', method: 'get', url: '/platformConfig/list' },
  ]

  const results = []
  for (const c of cases) {
    try {
      const resp = await http.request({ method: c.method, url: c.url, params: c.params })
      results.push({ name: c.name, code: 200, summary: summarize(resp.data) })
    } catch (e) {
      if (e.response) {
        results.push({ name: c.name, code: e.response.status, body: e.response.data })
      } else {
        results.push({ name: c.name, error: e.message })
      }
    }
  }

  console.log('\nTest results:')
  for (const r of results) {
    console.log('-', r.name, '=>', r.code ?? r.error, r.summary ? JSON.stringify(r.summary) : '')
  }
}

function summarize(data) {
  if (!data) return null
  if (data.rows && Array.isArray(data.rows)) {
    return { total: data.total, rows: data.rows.length }
  }
  if (data.data && data.data.rows && Array.isArray(data.data.rows)) {
    return { total: data.data.total, rows: data.data.rows.length }
  }
  return { keys: Object.keys(data).slice(0, 5) }
}

main().catch(err => { console.error(err); process.exit(1) })
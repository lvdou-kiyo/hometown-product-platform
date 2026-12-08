/**
 * 生产静态托管 + API 反向代理
 * 用法: node serve-dist.mjs [端口]
 *  - 托管 ./dist 静态文件，SPA 路由回退到 index.html
 *  - /api/* 与 /swagger-ui/*、/v3/api-docs/* 代理到 http://127.0.0.1:8080
 */
import http from 'node:http'
import https from 'node:https'
import fs from 'node:fs'
import path from 'node:path'
import { fileURLToPath } from 'node:url'

const __dirname = path.dirname(fileURLToPath(import.meta.url))
const DIST = path.join(__dirname, 'dist')
const PORT = Number(process.argv[2] || 4173)
const API_TARGET = { host: '127.0.0.1', port: 8080 }
const PROXY_PREFIX = ['/api', '/swagger-ui', '/v3/api-docs', '/actuator']

const MIME = {
  '.html': 'text/html; charset=utf-8',
  '.js': 'text/javascript; charset=utf-8',
  '.mjs': 'text/javascript; charset=utf-8',
  '.css': 'text/css; charset=utf-8',
  '.json': 'application/json; charset=utf-8',
  '.svg': 'image/svg+xml',
  '.png': 'image/png',
  '.jpg': 'image/jpeg',
  '.jpeg': 'image/jpeg',
  '.webp': 'image/webp',
  '.gif': 'image/gif',
  '.ico': 'image/x-icon',
  '.woff': 'font/woff',
  '.woff2': 'font/woff2',
  '.ttf': 'font/ttf',
  '.map': 'application/json; charset=utf-8',
}

// 静态资源强缓存，index.html 不缓存
function cacheHeader(ext) {
  if (ext === '.html') return 'no-cache'
  if (['.js', '.css', '.woff2', '.woff', '.png', '.jpg', '.jpeg', '.webp', '.svg'].includes(ext)) {
    return 'public, max-age=31536000, immutable'
  }
  return 'public, max-age=3600'
}

function proxy(req, res) {
  const options = {
    host: API_TARGET.host,
    port: API_TARGET.port,
    path: req.url,
    method: req.method,
    headers: { ...req.headers, host: `${API_TARGET.host}:${API_TARGET.port}` },
  }
  const upstream = http.request(options, (up) => {
    res.writeHead(up.statusCode || 502, up.headers)
    up.pipe(res)
  })
  upstream.on('error', (err) => {
    console.error('[proxy error]', req.url, err.message)
    if (!res.headersSent) {
      res.writeHead(502, { 'content-type': 'application/json; charset=utf-8' })
    }
    res.end(JSON.stringify({ code: 502, message: '后端服务暂不可用' }))
  })
  req.pipe(upstream)
}

function sendFile(res, filePath, status = 200) {
  const ext = path.extname(filePath).toLowerCase()
  const stream = fs.createReadStream(filePath)
  stream.on('error', () => {
    if (!res.headersSent) res.writeHead(500)
    res.end('read error')
  })
  res.writeHead(status, {
    'content-type': MIME[ext] || 'application/octet-stream',
    'cache-control': cacheHeader(ext),
    'x-content-type-options': 'nosniff',
  })
  stream.pipe(res)
}

const server = http.createServer((req, res) => {
  const urlPath = decodeURIComponent((req.url || '/').split('?')[0])

  // 接口转发
  if (PROXY_PREFIX.some((p) => urlPath === p || urlPath.startsWith(p + '/'))) {
    return proxy(req, res)
  }

  // 静态文件
  let filePath = path.join(DIST, urlPath)
  // 防目录穿越
  if (!filePath.startsWith(DIST)) {
    res.writeHead(403)
    return res.end('forbidden')
  }

  fs.stat(filePath, (err, stat) => {
    if (!err && stat.isFile()) return sendFile(res, filePath)
    if (!err && stat.isDirectory()) {
      const indexFile = path.join(filePath, 'index.html')
      if (fs.existsSync(indexFile)) return sendFile(res, indexFile)
    }
    // 无扩展名的路径交给前端路由
    const indexFile = path.join(DIST, 'index.html')
    if (!path.extname(urlPath) && fs.existsSync(indexFile)) return sendFile(res, indexFile, 200)
    res.writeHead(404, { 'content-type': 'text/plain; charset=utf-8' })
    res.end('404 Not Found')
  })
})

// 空实现占位，避免未使用告警
void https

server.listen(PORT, '0.0.0.0', () => {
  console.log(`[serve] http://127.0.0.1:${PORT}  ->  ${DIST}`)
  console.log(`[proxy] /api -> http://${API_TARGET.host}:${API_TARGET.port}`)
})
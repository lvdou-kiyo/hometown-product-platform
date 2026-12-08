import { spawn } from 'node:child_process'
import { createHmac } from 'node:crypto'
import { mkdir, writeFile } from 'node:fs/promises'
import path from 'node:path'

const edge = 'C:\\Program Files (x86)\\Microsoft\\Edge\\Application\\msedge.exe'
const port = 9333
const outputDir = path.resolve('D:/codex/hometown-product-platform/docs/screenshots')
await mkdir(outputDir, { recursive: true })

function tokenFor(id, username, role, realName) {
  const secret = 'hometown-market-local-dev-secret-2026-change-me'
  const encode = (value) => Buffer.from(JSON.stringify(value)).toString('base64url')
  const header = encode({ alg: 'HS256', typ: 'JWT' })
  const payload = encode({
    sub: String(id),
    username,
    role,
    realName,
    exp: Math.floor(Date.now() / 1000) + 3600,
  })
  const unsigned = `${header}.${payload}`
  const signature = createHmac('sha256', secret).update(unsigned).digest('base64url')
  return `${unsigned}.${signature}`
}

function userFor(id, username, role, realName) {
  return { id, username, role, realName, status: 'ACTIVE', shopId: role === 'SELLER' ? 1 : null, shopName: role === 'SELLER' ? '信阳山水茶铺' : null }
}

const browser = spawn(edge, [
  '--headless=new',
  '--disable-gpu',
  '--hide-scrollbars',
  `--remote-debugging-port=${port}`,
  '--user-data-dir=D:\\codex\\.report-work\\edge-profile',
  '--window-size=1440,960',
  'about:blank',
], { stdio: 'ignore' })

async function waitForJson(url, attempts = 60) {
  for (let i = 0; i < attempts; i++) {
    try {
      const response = await fetch(url)
      if (response.ok) return response.json()
    } catch {}
    await new Promise((resolve) => setTimeout(resolve, 250))
  }
  throw new Error(`Timed out waiting for ${url}`)
}

await waitForJson(`http://127.0.0.1:${port}/json/version`)
const response = await fetch(`http://127.0.0.1:${port}/json/new?http://127.0.0.1:5173/login`, { method: 'PUT' })
const page = await response.json()
const socket = new WebSocket(page.webSocketDebuggerUrl)
await new Promise((resolve, reject) => {
  socket.addEventListener('open', resolve, { once: true })
  socket.addEventListener('error', reject, { once: true })
})

let sequence = 0
const pending = new Map()
socket.addEventListener('message', (event) => {
  const message = JSON.parse(event.data)
  if (message.id && pending.has(message.id)) {
    const { resolve, reject } = pending.get(message.id)
    pending.delete(message.id)
    if (message.error) reject(new Error(message.error.message))
    else resolve(message.result)
  }
})

function send(method, params = {}) {
  const id = ++sequence
  socket.send(JSON.stringify({ id, method, params }))
  return new Promise((resolve, reject) => pending.set(id, { resolve, reject }))
}

async function wait(ms = 1600) {
  await new Promise((resolve) => setTimeout(resolve, ms))
}

async function navigate(url) {
  await send('Page.navigate', { url })
  await wait(1700)
}

async function screenshot(name) {
  const result = await send('Page.captureScreenshot', { format: 'png', captureBeyondViewport: false })
  await writeFile(path.join(outputDir, `${name}.png`), Buffer.from(result.data, 'base64'))
}

async function loginAs(id, username, role, realName, target, name) {
  const token = tokenFor(id, username, role, realName)
  const user = userFor(id, username, role, realName)
  await send('Runtime.evaluate', {
    expression: `localStorage.setItem('market_token', ${JSON.stringify(token)});localStorage.setItem('market_user', ${JSON.stringify(JSON.stringify(user))});location.href='${target}'`,
  })
  await wait(1900)
  await screenshot(name)
}

await send('Page.enable')
await send('Runtime.enable')
await send('Emulation.setDeviceMetricsOverride', {
  width: 1440,
  height: 960,
  deviceScaleFactor: 1,
  mobile: false,
})
await navigate('http://127.0.0.1:5173/login')
await screenshot('login')
await loginAs(4, 'customer01', 'CUSTOMER', '王同学', '/home', 'buyer-home')
await navigate('http://127.0.0.1:5173/shop')
await screenshot('product-list')
await navigate('http://127.0.0.1:5173/products/1')
await screenshot('product-detail')
await navigate('http://127.0.0.1:5173/cart')
await screenshot('cart')
await navigate('http://127.0.0.1:5173/checkout?ids=1,2')
await screenshot('checkout')
await navigate('http://127.0.0.1:5173/orders')
await screenshot('buyer-orders')
await navigate('http://127.0.0.1:5173/orders/1')
await screenshot('order-detail')
await navigate('http://127.0.0.1:5173/addresses')
await screenshot('addresses')
await loginAs(2, 'seller01', 'SELLER', '信阳茶农小周', '/seller/dashboard', 'seller-dashboard')
await navigate('http://127.0.0.1:5173/seller/products')
await screenshot('seller-products')
await navigate('http://127.0.0.1:5173/seller/orders')
await screenshot('seller-orders')
await loginAs(1, 'admin01', 'ADMIN', '平台管理员', '/admin/dashboard', 'admin-dashboard')
await navigate('http://127.0.0.1:5173/admin/orders')
await screenshot('admin-orders')
await navigate('http://127.0.0.1:5173/admin/users')
await screenshot('admin-users')
await navigate('http://127.0.0.1:5173/admin/categories')
await screenshot('admin-categories')
await navigate('http://127.0.0.1:5173/admin/shops')
await screenshot('admin-shops')
await navigate('http://127.0.0.1:8080/swagger-ui/index.html')
await screenshot('swagger')
await send('Browser.close').catch(() => {})
socket.close()
browser.kill()
console.log(outputDir)

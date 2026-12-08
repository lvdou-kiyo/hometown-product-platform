function New-TestToken([long]$id, [string]$username, [string]$role, [string]$name) {
    $secret = 'hometown-market-local-dev-secret-2026-change-me'
    function Base64Url([byte[]]$bytes) {
        [Convert]::ToBase64String($bytes).TrimEnd('=').Replace('+', '-').Replace('/', '_')
    }
    $header = Base64Url([Text.Encoding]::UTF8.GetBytes('{"alg":"HS256","typ":"JWT"}'))
    $expiry = [DateTimeOffset]::UtcNow.ToUnixTimeSeconds() + 3600
    $json = "{`"sub`":`"$id`",`"username`":`"$username`",`"role`":`"$role`",`"realName`":`"$name`",`"exp`":$expiry}"
    $payload = Base64Url([Text.Encoding]::UTF8.GetBytes($json))
    $unsigned = "$header.$payload"
    $hmac = [Security.Cryptography.HMACSHA256]::new(
        [Text.Encoding]::UTF8.GetBytes($secret))
    $signature = Base64Url($hmac.ComputeHash([Text.Encoding]::UTF8.GetBytes($unsigned)))
    "$unsigned.$signature"
}

$customerHeaders = @{ Authorization = "Bearer $(New-TestToken 4 'customer01' 'CUSTOMER' 'Customer')" }
$sellerHeaders = @{ Authorization = "Bearer $(New-TestToken 2 'seller01' 'SELLER' 'Seller')" }
$adminHeaders = @{ Authorization = "Bearer $(New-TestToken 1 'admin01' 'ADMIN' 'Admin')" }

$products = Invoke-RestMethod -Uri 'http://127.0.0.1:8080/api/products?page=1&size=10' -Headers $customerHeaders
$cart = Invoke-RestMethod -Uri 'http://127.0.0.1:8080/api/cart' -Headers $customerHeaders
$orders = Invoke-RestMethod -Uri 'http://127.0.0.1:8080/api/orders?page=1&size=10' -Headers $customerHeaders
$seller = Invoke-RestMethod -Uri 'http://127.0.0.1:8080/api/seller/dashboard' -Headers $sellerHeaders
$admin = Invoke-RestMethod -Uri 'http://127.0.0.1:8080/api/admin/dashboard' -Headers $adminHeaders

"PRODUCTS_CODE=$($products.code) PRODUCTS_TOTAL=$($products.data.total)"
"CART_CODE=$($cart.code) CART_ITEMS=$($cart.data.Count)"
"ORDERS_CODE=$($orders.code) ORDERS_TOTAL=$($orders.data.total)"
"SELLER_CODE=$($seller.code) SELLER_PRODUCTS=$($seller.data.totalProducts)"
"ADMIN_CODE=$($admin.code) ADMIN_ORDERS=$($admin.data.totalOrders) SALES=$($admin.data.totalSales)"

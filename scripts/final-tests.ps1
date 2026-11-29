
# Local integration tests for Video Game Store API.
# Normal mode records one real demonstration sale and deactivates a test seller.
# ExpiryOnly mode requires the server to have JWT_EXPIRATION=15000.

param([switch]$ExpiryOnly)

$ErrorActionPreference = 'Stop'
$base = 'http://localhost:8080/videogame/api'

function Assert-Test {
    param(
        [bool]$condition,
        [string]$message
    )

    if (-not $condition) {
        throw "FAIL: $message"
    }

    Write-Host "PASS: $message" -ForegroundColor Green
}

function Test-Api {
    param(
        [string]$method,
        [string]$path,
        [int]$expected,
        [string]$jwt = '',
        $body = $null,
        [string]$contentType = 'application/json; charset=utf-8'
    )

    $headers = @{
        'Accept-Language' = 'es-MX'
    }

    if ($jwt) {
        $headers['Authorization'] = "Bearer $jwt"
    }

    $params = @{
        Uri = "$base$path"
        Method = $method
        Headers = $headers
        UseBasicParsing = $true
        ErrorAction = 'Stop'
    }

    if ($null -ne $body) {

        $params['ContentType'] = $contentType

        if ($body -is [string]) {
            $params['Body'] = $body
        } else {
            $params['Body'] = (
                $body | ConvertTo-Json -Depth 10
            )
        }
    }

    $raw = ''

    try {

        $response = Invoke-WebRequest @params
        $status = [int]$response.StatusCode
        $raw = $response.Content

    } catch {

        if ($null -eq $_.Exception.Response) {
            throw
        }

        $status = [int]$_.Exception.Response.StatusCode
        $raw = $_.ErrorDetails.Message

        if ([string]::IsNullOrWhiteSpace($raw)) {

            if ($_.Exception.Response -is [System.Net.HttpWebResponse]) {

                $stream = $_.Exception.Response.GetResponseStream()

                if ($null -ne $stream) {

                    $reader = [System.IO.StreamReader]::new($stream)

                    try {
                        $raw = $reader.ReadToEnd()
                    } finally {
                        $reader.Dispose()
                    }
                }

            } elseif ($_.Exception.Response.Content) {

                $raw = $_.Exception.Response.Content.ReadAsStringAsync().GetAwaiter().GetResult()
            }
        }
    }

    Assert-Test (
        $status -eq $expected
    ) "$method $path -> $status (expected $expected)"

    $result = $null

    if (-not [string]::IsNullOrWhiteSpace($raw)) {
        $result = $raw | ConvertFrom-Json
    }

    if ($expected -ge 400) {

        Assert-Test (
            $null -ne $result
        ) 'Error contains JSON'

        foreach ($property in @(
            'timestamp',
            'status',
            'error',
            'message',
            'path',
            'fieldErrors'
        )) {

            Assert-Test (
                $result.PSObject.Properties.Name -contains $property
            ) "Error contains $property"
        }

        Assert-Test (
            $result.status -eq $expected
        ) 'JSON status matches HTTP status'

        Assert-Test (
            $result.path -eq ([uri]"$base$path").AbsolutePath
        ) 'Error path matches request'

        Assert-Test (
            -not [string]::IsNullOrWhiteSpace($result.message)
        ) 'Error message is present'

        Assert-Test (
            $result.PSObject.Properties.Name -notcontains 'trace'
        ) 'No stack trace exposed'
    }

    return $result
}

function Get-AdminToken {

    $secure = Read-Host 'Admin password' -AsSecureString

    $credential = [PSCredential]::new(
        'admin',
        $secure
    )

    try {

        $login = Test-Api POST '/auth/login' 200 '' @{
            username = 'admin'
            password = $credential.GetNetworkCredential().Password
        }

        Assert-Test (
            -not [string]::IsNullOrWhiteSpace($login.jwt)
        ) 'Administrator JWT generated'

        return $login.jwt

    } finally {

        $secure.Dispose()

        Remove-Variable credential,secure `
            -ErrorAction SilentlyContinue
    }
}

$adminJwt = Get-AdminToken

# ==================================================
# JWT EXPIRATION TEST
# ==================================================

if ($ExpiryOnly) {

    Test-Api GET '/products' 200 $adminJwt | Out-Null

    Write-Host 'Waiting 20 seconds for the short-lived test JWT to expire...'

    Start-Sleep -Seconds 20

    Test-Api GET '/products' 401 $adminJwt | Out-Null

    Remove-Variable adminJwt

    Write-Host 'JWT EXPIRATION TEST PASSED' `
        -ForegroundColor Green

    return
}

# ==================================================
# AUTHENTICATION AND VALIDATION
# ==================================================

Test-Api GET '/products' 401 | Out-Null

Test-Api GET '/products' 401 'invalid-token' | Out-Null

Test-Api POST '/auth/login' 401 '' @{
    username = 'admin'
    password = [Guid]::NewGuid().ToString('N')
} | Out-Null

# Unsupported content type

Test-Api POST '/categories' 415 $adminJwt `
    'not-json' 'text/plain' | Out-Null

# Product validation

$validation = Test-Api POST '/products' 400 $adminJwt @{
    categoryId = 1
    name = 'Invalid test'
    type = 'GAME'
    price = -1
    stock = -1
    active = $true
}

Assert-Test (
    $validation.fieldErrors.PSObject.Properties.Name -contains 'price'
) 'Price validation'

Assert-Test (
    $validation.fieldErrors.PSObject.Properties.Name -contains 'stock'
) 'Stock validation'

Assert-Test (
    $validation.fieldErrors.price -match '(?i)greater than or equal'
) 'Default validation message is English even with Spanish Accept-Language'

# Invalid request parameters

Test-Api GET '/products/not-a-number' `
    400 $adminJwt | Out-Null

Test-Api GET '/products/2147483647' `
    404 $adminJwt | Out-Null

Test-Api POST '/products/1' `
    405 $adminJwt @{} | Out-Null

# ==================================================
# SWAGGER DOCUMENTATION
# ==================================================

$doc = Invoke-RestMethod `
    -Uri "$base/v3/api-docs" `
    -ErrorAction Stop

Assert-Test (
    $doc.info.title -eq 'Video Game Store API'
) 'OpenAPI title'

Assert-Test (
    $doc.components.securitySchemes.bearerAuth.scheme -eq 'bearer'
) 'OpenAPI Bearer authentication'

Assert-Test (
    $null -ne $doc.components.schemas.ApiError
) 'OpenAPI error schema'

$count = 0

foreach ($path in $doc.paths.PSObject.Properties) {

    foreach ($entry in $path.Value.PSObject.Properties) {

        if ($entry.Name -notin @(
            'get',
            'post',
            'put',
            'delete',
            'patch'
        )) {
            continue
        }

        $operation = $entry.Value
        $label = "$($entry.Name) $($path.Name)"

        $count++

        Assert-Test (
            -not [string]::IsNullOrWhiteSpace(
                $operation.summary
            )
        ) "$label summary"

        $bearer = @(
            $operation.security |
                Where-Object {
                    $_.PSObject.Properties.Name -contains 'bearerAuth'
                }
        ).Count

        if ($path.Name -eq '/auth/login') {

            Assert-Test (
                $bearer -eq 0
            ) 'Public login'

        } else {

            Assert-Test (
                $bearer -gt 0
            ) "$label JWT documented"

            foreach ($code in @('401','403')) {

                Assert-Test (
                    $null -ne $operation.responses.$code
                ) "$label HTTP $code documented"
            }
        }

        if ($entry.Name -in @('post','put')) {

            $media = $operation.requestBody.content.'application/json'

            Assert-Test (
                $null -ne $media.examples -or
                $null -ne $media.example
            ) "$label request example"
        }

        foreach ($responseEntry in $operation.responses.PSObject.Properties) {

            if ($responseEntry.Name -match '^[45][0-9]{2}$') {

                $ref = $responseEntry.Value.content.'application/json'.schema.'$ref'

                Assert-Test (
                    $ref -eq '#/components/schemas/ApiError'
                ) "$label HTTP $($responseEntry.Name) error schema"
            }
        }
    }
}

Assert-Test (
    $count -eq 31
) 'All 31 operations documented'

# ==================================================
# SELECT ACTIVE DATABASE RECORDS
# ==================================================

$admin = Test-Api GET '/users/username/admin' 200 $adminJwt

Assert-Test (
    $admin.role -eq 'ADMIN'
) 'Administrator role'

$categories = @(Test-Api GET '/categories' 200 $adminJwt)

$clients = @(Test-Api GET '/clients' 200 $adminJwt)

$products = @(Test-Api GET '/products' 200 $adminJwt)

$client = $clients |
    Where-Object {
        $_.active -eq $true
    } |
    Select-Object -First 1

$selected = @(
    $products |
        Where-Object {
            $_.active -eq $true -and $_.stock -ge 2
        } |
        Sort-Object productId |
        Select-Object -First 2
)

Assert-Test (
    $null -ne $client
) 'Active client available'

Assert-Test (
    $selected.Count -eq 2
) 'Two active products with at least two units each'

$p1 = $selected[0]
$p2 = $selected[1]

Test-Api GET "/products/category/$($p1.categoryId)" `
    200 $adminJwt | Out-Null

Test-Api GET "/products/type/$($p1.type)" `
    200 $adminJwt | Out-Null

Test-Api GET '/products/scarce/5' `
    200 $adminJwt | Out-Null

$salesBefore = @(Test-Api GET '/sales' 200 $adminJwt)

# ==================================================
# REGISTER TEMPORARY SELLER
# ==================================================

$suffix = [Guid]::NewGuid().ToString('N').Substring(0,8)

$sellerUsername = "final_test_$suffix"

$sellerPassword = [Guid]::NewGuid().ToString('N')

$seller = Test-Api POST '/users' 201 $adminJwt @{
    username = $sellerUsername
    name = 'Final Integration Seller'
    role = 'SELLER'
    active = $true
    password = $sellerPassword
}

$sellerId = $seller.userId

Assert-Test (
    $null -ne $sellerId
) 'Temporary seller registered'

try {

    # Seller authentication

    $sellerLogin = Test-Api POST '/auth/login' 200 '' @{
        username = $sellerUsername
        password = $sellerPassword
    }

    $sellerJwt = $sellerLogin.jwt

    Assert-Test (
        -not [string]::IsNullOrWhiteSpace($sellerJwt)
    ) 'Seller JWT generated'

    # Seller permissions

    Test-Api GET '/users' `
        403 $sellerJwt | Out-Null

    Test-Api POST '/categories' 403 $sellerJwt @{
        name = 'Forbidden test'
        active = $true
    } | Out-Null

    Test-Api GET '/products' `
        200 $sellerJwt | Out-Null

    Test-Api GET '/clients' `
        200 $sellerJwt | Out-Null

    # ==============================================
    # MASTER-DETAIL SALE
    # ==============================================

    $sale = Test-Api POST '/sales' 201 $sellerJwt @{
        clientId = $client.clientId

        items = @(
            @{
                productId = $p1.productId
                quantity = 1
            },
            @{
                productId = $p2.productId
                quantity = 1
            }
        )
    }

    $saleId = $sale.saleId

    Assert-Test (
        $null -ne $saleId
    ) 'Sale ID generated'

    Write-Host "Registered demonstration sale ID: $saleId"

    Assert-Test (
        $sale.userId -eq $sellerId
    ) 'Sale associated with authenticated seller'

    Assert-Test (
        $sale.clientId -eq $client.clientId
    ) 'Sale associated with client'

    Assert-Test (
        @($sale.items).Count -eq 2
    ) 'Two details returned'

    $expectedTotal = [decimal]$p1.price + [decimal]$p2.price

    Assert-Test (
        [decimal]$sale.total -eq $expectedTotal
    ) 'Server-calculated sale total'

    # ==============================================
    # DATABASE PERSISTENCE
    # ==============================================

    $saved = Test-Api GET "/sales/$saleId" 200 $adminJwt

    Assert-Test (
        @($saved.items).Count -eq 2
    ) 'Both details persisted'

    Assert-Test (
        [decimal]$saved.total -eq $expectedTotal
    ) 'Persisted total correct'

    foreach ($item in $saved.items) {

        $original = $selected |
            Where-Object {
                $_.productId -eq $item.productId
            } |
            Select-Object -First 1

        Assert-Test (
            $null -ne $original
        ) 'Persisted product relationship'

        Assert-Test (
            $item.quantity -eq 1
        ) 'Persisted quantity'

        Assert-Test (
            [decimal]$item.unitPrice -eq [decimal]$original.price
        ) 'Price from database'

        Assert-Test (
            [decimal]$item.subtotal -eq [decimal]$original.price
        ) 'Persisted subtotal'
    }

    # ==============================================
    # INVENTORY VERIFICATION
    # ==============================================

    $afterP1 = Test-Api GET `
        "/products/$($p1.productId)" 200 $adminJwt

    $afterP2 = Test-Api GET `
        "/products/$($p2.productId)" 200 $adminJwt

    Assert-Test (
        $afterP1.stock -eq ($p1.stock - 1)
    ) 'First product stock decreased'

    Assert-Test (
        $afterP2.stock -eq ($p2.stock - 1)
    ) 'Second product stock decreased'

    # ==============================================
    # TRANSACTION ROLLBACK
    # ==============================================

    Test-Api POST '/sales' 409 $sellerJwt @{
        clientId = $client.clientId

        items = @(
            @{
                productId = $p1.productId
                quantity = 1
            },
            @{
                productId = $p2.productId
                quantity = ($afterP2.stock + 1)
            }
        )
    } | Out-Null

    $rollbackP1 = Test-Api GET `
        "/products/$($p1.productId)" 200 $adminJwt

    $rollbackP2 = Test-Api GET `
        "/products/$($p2.productId)" 200 $adminJwt

    Assert-Test (
        $rollbackP1.stock -eq $afterP1.stock
    ) 'First item stock rolled back'

    Assert-Test (
        $rollbackP2.stock -eq $afterP2.stock
    ) 'Second item stock unchanged'

    $salesAfter = @(Test-Api GET '/sales' 200 $adminJwt)

    Assert-Test (
        $salesAfter.Count -eq ($salesBefore.Count + 1)
    ) 'Only valid sale persisted'

    # ==============================================
    # SALES HISTORY
    # ==============================================

    $byClient = @(
        Test-Api GET "/sales/client/$($client.clientId)" 200 $adminJwt
    )

    $byUser = @(
        Test-Api GET "/sales/user/$sellerId" 200 $adminJwt
    )

    Assert-Test (
        $byClient.saleId -contains $saleId
    ) 'Sale in client history'

    Assert-Test (
        $byUser.saleId -contains $saleId
    ) 'Sale in seller history'

} finally {

    # Deactivate test seller even if a test fails.

    Test-Api DELETE "/users/$sellerId" `
        204 $adminJwt | Out-Null
}

# ==================================================
# VERIFY DISABLED SELLER
# ==================================================

Test-Api GET '/products' `
    401 $sellerJwt | Out-Null

$disabled = Test-Api GET `
    "/users/$sellerId" 200 $adminJwt

Assert-Test (
    $disabled.active -eq $false
) 'Seller disabled; sales history preserved'

Test-Api POST '/auth/login' 401 '' @{
    username = $sellerUsername
    password = $sellerPassword
} | Out-Null

Test-Api GET "/sales/$saleId" `
    200 $adminJwt | Out-Null

Remove-Variable adminJwt,sellerJwt,sellerPassword,sellerLogin

# ==================================================
# FINAL RESULTS
# ==================================================

Write-Host ''

Write-Host 'ALL FINAL INTEGRATION TESTS PASSED' `
    -ForegroundColor Green

Write-Host "Sale ID: $saleId"

Write-Host "Disabled test seller ID: $sellerId"

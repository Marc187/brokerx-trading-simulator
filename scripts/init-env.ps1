$ErrorActionPreference = "Stop"
$root = Split-Path $PSScriptRoot -Parent
function New-LocalSecret {
    $bytes = New-Object byte[] 32
    $rng = [Security.Cryptography.RandomNumberGenerator]::Create()
    try { $rng.GetBytes($bytes) } finally { $rng.Dispose() }
    return [BitConverter]::ToString($bytes).Replace("-", "").ToLowerInvariant()
}
$template = Get-Content -LiteralPath (Join-Path $root ".env.example") -Raw
$config = $template.Replace("DB_PASS=", "DB_PASS=$(New-LocalSecret)").Replace("JWT_SECRET=", "JWT_SECRET=$(New-LocalSecret)")
$config | Out-File -FilePath (Join-Path $root ".env") -Encoding ascii -NoClobber

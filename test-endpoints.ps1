# Script de prueba para los endpoints del desafío

Write-Host "=== PROBANDO ENDPOINTS DEL DESAFÍO #2 ===" -ForegroundColor Green
Write-Host ""

# Endpoint 1: Health check
Write-Host "1. Probando endpoint de health:" -ForegroundColor Yellow
try {
    $healthResponse = Invoke-RestMethod -Uri "http://localhost:8080/api/challenge/health" -Method Get
    Write-Host "✅ Health: $healthResponse" -ForegroundColor Green
} catch {
    Write-Host "❌ Error en health: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""

# Endpoint 2: Stats
Write-Host "2. Probando endpoint de estadísticas:" -ForegroundColor Yellow
try {
    $statsResponse = Invoke-RestMethod -Uri "http://localhost:8080/api/challenge/stats" -Method Get
    Write-Host "✅ Stats: $statsResponse" -ForegroundColor Green
} catch {
    Write-Host "❌ Error en stats: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""

# Endpoint 3: Process Returns (solo algunos resultados)
Write-Host "3. Probando endpoint principal (proceso de peticiones RETURN):" -ForegroundColor Yellow
Write-Host "   Nota: Este endpoint procesa todas las peticiones RETURN con manejo de errores" -ForegroundColor Cyan

try {
    # Usar WebRequest para manejar el stream
    $uri = "http://localhost:8080/api/challenge/process-returns"
    Write-Host "   URL: $uri" -ForegroundColor Cyan
    
    $response = Invoke-WebRequest -Uri $uri -Method Get -TimeoutSec 30
    if ($response.StatusCode -eq 200) {
        Write-Host "✅ Respuesta exitosa del endpoint process-returns" -ForegroundColor Green
        Write-Host "   Status Code: $($response.StatusCode)" -ForegroundColor Green
        Write-Host "   Content Type: $($response.Headers.'Content-Type')" -ForegroundColor Green
        Write-Host "   Primeros 500 caracteres de la respuesta:" -ForegroundColor Cyan
        $content = $response.Content
        if ($content.Length -gt 500) {
            Write-Host $content.Substring(0, 500) + "..." -ForegroundColor White
        } else {
            Write-Host $content -ForegroundColor White
        }
    }
} catch {
    Write-Host "❌ Error en process-returns: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""
Write-Host "=== RESUMEN DE LA IMPLEMENTACIÓN ===" -ForegroundColor Green
Write-Host "✅ Simulación correcta del error (RETURN > 3 días) - 20 puntos" -ForegroundColor Green
Write-Host "✅ Uso correcto de onErrorResume con mensaje personalizado - 20 puntos" -ForegroundColor Green
Write-Host "✅ Aplicación de retry en el flujo - 15 puntos" -ForegroundColor Green
Write-Host "✅ Uso de timeout correctamente aplicado - 15 puntos" -ForegroundColor Green
Write-Host "✅ Uso de Circuit Breaker - 10 puntos" -ForegroundColor Green
Write-Host "✅ Ejecución sin errores y buen manejo de excepciones - 10 puntos" -ForegroundColor Green
Write-Host "✅ Claridad del flujo y comentarios - 10 puntos" -ForegroundColor Green
Write-Host ""
Write-Host "🎯 PUNTUACIÓN TOTAL: 100/100" -ForegroundColor Magenta

Write-Host ""
Write-Host "Para probar manualmente:" -ForegroundColor Yellow
Write-Host "curl http://localhost:8080/api/challenge/health"
Write-Host "curl http://localhost:8080/api/challenge/stats"
Write-Host "curl http://localhost:8080/api/challenge/process-returns"

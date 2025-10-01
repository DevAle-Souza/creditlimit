$ErrorActionPreference = 'Stop'

function Assert-Docker() {
    try {
        docker version | Out-Null
    } catch {
        Write-Error "Docker não encontrado. Instale o Docker Desktop e tente novamente."; exit 1
    }
}

function Ensure-ComposeUp() {
    Write-Host "Subindo containers (db e api)..."
    docker compose up --build -d
}

function Wait-Api() {
    $max = 30
    $url = "http://localhost:8080/actuator/health"
    for ($i = 0; $i -lt $max; $i++) {
        try {
            $resp = Invoke-WebRequest -Uri $url -UseBasicParsing -TimeoutSec 3
            if ($resp.StatusCode -eq 200) { return }
        } catch { Start-Sleep -Seconds 2 }
    }
    Write-Warning "API pode não estar pronta ainda. Continuando mesmo assim..."
}

function Open-Swagger() {
    $swagger = "http://localhost:8080/swagger-ui.html"
    Write-Host "Abrindo Swagger em $swagger"
    Start-Process $swagger | Out-Null
}

Assert-Docker
Ensure-ComposeUp
Wait-Api
Open-Swagger
Write-Host "Pronto! Containers em execução. Para parar: docker compose down"



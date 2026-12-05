$requiredPaths = @(
    "apps/web/src/app/page.tsx",
    "apps/web/src/types/job.ts",
    "services/control-plane/src/main/java/com/aether/controlplane/job/Job.java",
    "services/worker-engine/internal/worker/worker.go",
    "services/execution-engine/src/lib.rs",
    "contracts/openapi/jobs.yaml",
    "contracts/protobuf/worker.proto",
    "docs/architecture/overview.md"
)

$missing = @()

foreach ($path in $requiredPaths) {
    if (Test-Path $path) {
        Write-Host "[OK] $path" -ForegroundColor Green
    }
    else {
        Write-Host "[MISSING] $path" -ForegroundColor Red
        $missing += $path
    }
}

if ($missing.Count -gt 0) {
    throw "Repository structure validation failed."
}

Write-Host "Aether repository structure is valid." -ForegroundColor Green

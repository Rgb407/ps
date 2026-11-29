
# HWID-Tool.ps1
# Windows Hardware Identifier Inspector
# Run: powershell -ExecutionPolicy Bypass -File .\HWID-Tool.ps1

$ErrorActionPreference = "Continue"

$OutputDir = Join-Path $PSScriptRoot "HWID-Reports"
if (!(Test-Path $OutputDir)) {
    New-Item -ItemType Directory -Path $OutputDir -Force | Out-Null
}

$LogFile = Join-Path $OutputDir "hwid-tool.log"

function Write-Log {
    param([string]$Message)

    $line = "$(Get-Date -Format 'yyyy-MM-dd HH:mm:ss') $Message"
    Add-Content -Path $LogFile -Value $line
}

function Get-HWIDInfo {
    $info = [ordered]@{}

    try {
        $cs = Get-CimInstance Win32_ComputerSystem
        $bios = Get-CimInstance Win32_BIOS
        $board = Get-CimInstance Win32_BaseBoard
        $cpu = Get-CimInstance Win32_Processor
        $disks = Get-CimInstance Win32_DiskDrive
        $network = Get-CimInstance Win32_NetworkAdapter |
            Where-Object { $_.PhysicalAdapter -eq $true }

        $machineGuid = (Get-ItemProperty `
            "HKLM:\SOFTWARE\Microsoft\Cryptography" `
            -Name MachineGuid).MachineGuid

        $info.ComputerName = $env:COMPUTERNAME
        $info.Manufacturer = $cs.Manufacturer
        $info.Model = $cs.Model
        $info.UUID = $cs.UUID
        $info.BIOSSerial = $bios.SerialNumber
        $info.BIOSVersion = $bios.SMBIOSBIOSVersion
        $info.MotherboardManufacturer = $board.Manufacturer
        $info.MotherboardProduct = $board.Product
        $info.MotherboardSerial = $board.SerialNumber
        $info.CPU = @($cpu | ForEach-Object {
            $_.Name
        })
        $info.MachineGuid = $machineGuid

        $info.Disks = @($disks | ForEach-Object {
            [PSCustomObject]@{
                Model = $_.Model
                SerialNumber = $_.SerialNumber
                InterfaceType = $_.InterfaceType
            }
        })

        $info.NetworkAdapters = @($network | ForEach-Object {
            [PSCustomObject]@{
                Name = $_.Name
                MACAddress = $_.MACAddress
                Manufacturer = $_.Manufacturer
            }
        })

        Write-Log "Hardware information collected."
    }
    catch {
        Write-Log "ERROR: $($_.Exception.Message)"
        Write-Host "Collection error: $_" -ForegroundColor Red
    }

    return $info
}

function Show-HWID {
    $info = Get-HWIDInfo

    Write-Host "`n========== HARDWARE IDENTIFIERS ==========" -ForegroundColor Cyan

    foreach ($key in $info.Keys) {
        if ($key -notin @("Disks", "NetworkAdapters", "CPU")) {
            Write-Host "$key : $($info[$key])"
        }
    }

    Write-Host "`nCPU:" -ForegroundColor Yellow
    $info.CPU | ForEach-Object { Write-Host "  $_" }

    Write-Host "`nDISKS:" -ForegroundColor Yellow
    $info.Disks | Format-Table -AutoSize

    Write-Host "`nNETWORK:" -ForegroundColor Yellow
    $info.NetworkAdapters | Format-Table -AutoSize
}

function Export-HWID {
    $info = Get-HWIDInfo
    $timestamp = Get-Date -Format "yyyyMMdd-HHmmss"
    $file = Join-Path $OutputDir "HWID-$timestamp.json"

    $info | ConvertTo-Json -Depth 6 |
        Set-Content -Path $file -Encoding UTF8

    Write-Log "Exported hardware report: $file"
    Write-Host "Saved: $file" -ForegroundColor Green
}

function Compare-HWID {
    $info = Get-HWIDInfo
    $file = Join-Path $OutputDir "HWID-baseline.json"

    if (!(Test-Path $file)) {
        $info | ConvertTo-Json -Depth 6 |
            Set-Content -Path $file -Encoding UTF8

        Write-Host "Baseline created." -ForegroundColor Green
        return
    }

    $baseline = Get-Content $file -Raw | ConvertFrom-Json

    Write-Host "`n========== CHANGES ==========" -ForegroundColor Cyan

    foreach ($property in @(
        "UUID",
        "BIOSSerial",
        "MotherboardSerial",
        "MachineGuid"
    )) {
        $old = $baseline.$property
        $new = $info[$property]

        if ($old -ne $new) {
            Write-Host "$property changed:" -ForegroundColor Yellow
            Write-Host "  Previous: $old"
            Write-Host "  Current:  $new"
        }
        else {
            Write-Host "$property : unchanged" -ForegroundColor Green
        }
    }
}

function Show-Menu {
    Clear-Host
    Write-Host "====================================" -ForegroundColor Cyan
    Write-Host "       WINDOWS HWID TOOL"
    Write-Host "====================================" -ForegroundColor Cyan
    Write-Host "1. Display hardware identifiers"
    Write-Host "2. Export identifiers to JSON"
    Write-Host "3. Create/compare hardware baseline"
    Write-Host "4. Open report directory"
    Write-Host "5. Exit"
    Write-Host "===================================="
}

do {
    Show-Menu
    $choice = Read-Host "Select option"

    switch ($choice) {
        "1" {
            Show-HWID
            Pause
        }
        "2" {
            Export-HWID
            Pause
        }
        "3" {
            Compare-HWID
            Pause
        }
        "4" {
            Invoke-Item $OutputDir
        }
        "5" {
            Write-Host "Exiting..."
        }
        default {
            Write-Host "Invalid option." -ForegroundColor Red
            Start-Sleep -Seconds 1
        }
    }
} while ($choice -ne "5")


$desktop = [Environment]::GetFolderPath('Desktop')
Write-Host "Target Desktop path: $desktop"

$wshShell = New-Object -ComObject WScript.Shell
$shortcutPath = Join-Path $desktop "FindIt - Lost and Found.lnk"
$shortcut = $wshShell.CreateShortcut($shortcutPath)
$shortcut.TargetPath = "C:\Users\karth\eclipse-workspace\findit-console\start-findit.bat"
$shortcut.WorkingDirectory = "C:\Users\karth\eclipse-workspace\findit-console"
$shortcut.WindowStyle = 1
$shortcut.Description = "FindIt - Smart Lost & Found Management System"
$shortcut.IconLocation = "shell32.dll,22"
$shortcut.Save()

Write-Host "Shortcut created successfully at: $shortcutPath"
if (Test-Path $shortcutPath) {
    Write-Host "Verification: OK"
} else {
    Write-Host "Verification: FAILED"
}

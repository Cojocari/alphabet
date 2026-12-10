# Felt app icon, step 1: logo-master-1024.png (Muse, rounded white corners) -> a full square icon-1024.png
# (corners filled with felt, pale rim trimmed) for iOS (iosApp/.../AppIcon.appiconset) and icon-512.png for Google Play.
# Usage (PowerShell): .make-icons.ps1 -Src logo-master-1024.png -Out <folder>
param([string]$Src, [string]$Out)
Add-Type -AssemblyName System.Drawing
$m = New-Object System.Drawing.Bitmap ([System.Drawing.Bitmap]::FromFile($Src))
$r = 147.0
# Fill the white rounded corners with felt copied from just beside them (top: from below, bottom: from higher up).
$corners = @(@{cx=147;cy=147;oy=200}, @{cx=876;cy=147;oy=200}, @{cx=147;cy=876;oy=-400}, @{cx=876;cy=876;oy=-400})
foreach ($c in $corners) {
  $x0 = if ($c.cx -lt 512) { 0 } else { $c.cx }; $y0 = if ($c.cy -lt 512) { 0 } else { $c.cy }
  for ($x = $x0; $x -lt $x0 + 148; $x++) { for ($y = $y0; $y -lt $y0 + 148; $y++) {
    $dx = $x - $c.cx; $dy = $y - $c.cy
    if (($c.cx -lt 512 -and $dx -gt 0) -or ($c.cx -gt 512 -and $dx -lt 0) -or ($c.cy -lt 512 -and $dy -gt 0) -or ($c.cy -gt 512 -and $dy -lt 0)) { continue }
    $dist = [Math]::Sqrt($dx*$dx + $dy*$dy)
    $w = [Math]::Min(1.0, [Math]::Max(0.0, ($dist - ($r - 18)) / 12.0))
    if ($w -le 0) { continue }
    $a = $m.GetPixel($x, $y); $p = $m.GetPixel($x, $y + $c.oy)
    $m.SetPixel($x, $y, [System.Drawing.Color]::FromArgb(255, [int]($a.R + ($p.R - $a.R) * $w), [int]($a.G + ($p.G - $a.G) * $w), [int]($a.B + ($p.B - $a.B) * $w)))
  } }
}
function New-Scaled($img, [int]$size, [int]$inset, $format) {
  $b = New-Object System.Drawing.Bitmap $size, $size, $format
  $g = [System.Drawing.Graphics]::FromImage($b)
  $g.InterpolationMode = 'HighQualityBicubic'; $g.SmoothingMode = 'HighQuality'; $g.PixelOffsetMode = 'HighQuality'
  $attr = New-Object System.Drawing.Imaging.ImageAttributes; $attr.SetWrapMode('TileFlipXY')
  $src = 1024 - 2 * $inset
  $g.DrawImage($img, (New-Object System.Drawing.Rectangle 0, 0, $size, $size), $inset, $inset, $src, $src, 'Pixel', $attr)
  $g.Dispose(); return $b
}
$rgb = [System.Drawing.Imaging.PixelFormat]::Format24bppRgb
# Trim the pale 12 px rim of the felt tile.
$sq = New-Scaled $m 1024 12 $rgb
$sq.Save("$Out\icon-1024.png", [System.Drawing.Imaging.ImageFormat]::Png)
$s512 = New-Scaled $sq 512 0 $rgb; $s512.Save("$Out\icon-512.png", [System.Drawing.Imaging.ImageFormat]::Png)
# Android adaptive foreground: 108 dp = 432 px at xxxhdpi; the felt square is 78 dp (312 px), just larger than
# the 72 dp a launcher shows, so its edges never show and the owl stays as big as possible.
$fg = New-Object System.Drawing.Bitmap 432, 432, ([System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
$g = [System.Drawing.Graphics]::FromImage($fg); $g.Clear([System.Drawing.Color]::Transparent)
$g.InterpolationMode = 'HighQualityBicubic'; $g.PixelOffsetMode = 'HighQuality'
$g.DrawImage($sq, 60, 60, 312, 312); $g.Dispose()
$fg.Save("$Out\ic_launcher_foreground.png", [System.Drawing.Imaging.ImageFormat]::Png)
# Previews of what launchers show (the middle 72 dp = 288 px): circle (Pixel) and rounded square (Samsung).
foreach ($shape in 'circle', 'squircle') {
  $pv = New-Object System.Drawing.Bitmap 288, 288, ([System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
  $g = [System.Drawing.Graphics]::FromImage($pv); $g.Clear([System.Drawing.Color]::White); $g.SmoothingMode = 'AntiAlias'
  $path = New-Object System.Drawing.Drawing2D.GraphicsPath
  if ($shape -eq 'circle') { $path.AddEllipse(0, 0, 287, 287) } else { $rr = 86; $path.AddArc(0,0,$rr,$rr,180,90); $path.AddArc(287-$rr,0,$rr,$rr,270,90); $path.AddArc(287-$rr,287-$rr,$rr,$rr,0,90); $path.AddArc(0,287-$rr,$rr,$rr,90,90); $path.CloseFigure() }
  $g.SetClip($path); $g.Clear([System.Drawing.Color]::FromArgb(255,168,190,160)); $g.DrawImage($fg, -72, -72, 432, 432); $g.Dispose()
  $pv.Save("$Out\preview-$shape.png", [System.Drawing.Imaging.ImageFormat]::Png)
}
"done"

# Felt app icon, step 2: from icon-1024.png in -Work, the Android adaptive icon layers. The whole logo is shrunk to
# 64 dp of the 108 dp layer so round launchers (Pixel) and rounded squares (Samsung) show the ears and the ABC blocks;
# its edges fade into the felt green of ic_launcher_background.xml (#909C81, printed by this script). Also writes
# preview-circle.png and preview-squircle.png. Output ic_launcher_foreground.png -> app/src/androidMain/res/drawable-xxxhdpi/.
param([string]$Work, [int]$SquareDp = 64, [int]$Feather = 10)
Add-Type -AssemblyName System.Drawing
$sq = [System.Drawing.Bitmap]::FromFile("$Work\icon-1024.png")
$argb = [System.Drawing.Imaging.PixelFormat]::Format32bppArgb
# Background layer: an empty felt patch from the logo's left margin (no owl there), mirrored into a tile.
$bg = New-Object System.Drawing.Bitmap 432, 432, $argb
$g = [System.Drawing.Graphics]::FromImage($bg); $g.InterpolationMode = 'HighQualityBicubic'
$attr = New-Object System.Drawing.Imaging.ImageAttributes; $attr.SetWrapMode('TileFlipXY')
# Solid felt green: the average of an empty strip of felt in the logo's left margin.
$sum = @(0,0,0); $n = 0
for ($x = 20; $x -lt 110; $x += 2) { for ($y = 320; $y -lt 640; $y += 2) { $c = $sq.GetPixel($x, $y); $sum[0] += $c.R; $sum[1] += $c.G; $sum[2] += $c.B; $n++ } }
$felt = [System.Drawing.Color]::FromArgb(255, [int]($sum[0]/$n), [int]($sum[1]/$n), [int]($sum[2]/$n))
"felt colour #{0:X2}{1:X2}{2:X2}" -f $felt.R, $felt.G, $felt.B
$g.Clear($felt); $g.Dispose()
$bg.Save("$Work\ic_launcher_background.png", [System.Drawing.Imaging.ImageFormat]::Png)
# Foreground: the whole logo, small enough for round launchers, edges faded into the felt behind.
$px = $SquareDp * 4; $off = [int]((432 - $px) / 2)
$fg = New-Object System.Drawing.Bitmap 432, 432, $argb
$g = [System.Drawing.Graphics]::FromImage($fg); $g.Clear([System.Drawing.Color]::Transparent)
$g.InterpolationMode = 'HighQualityBicubic'; $g.PixelOffsetMode = 'HighQuality'
$g.DrawImage($sq, $off, $off, $px, $px); $g.Dispose()
for ($x = $off; $x -lt $off + $px; $x++) { for ($y = $off; $y -lt $off + $px; $y++) {
  $e = [Math]::Min([Math]::Min($x - $off, $off + $px - 1 - $x), [Math]::Min($y - $off, $off + $px - 1 - $y))
  if ($e -ge $Feather) { continue }
  $c = $fg.GetPixel($x, $y); $a = [int](255 * ($e + 0.5) / $Feather)
  $fg.SetPixel($x, $y, [System.Drawing.Color]::FromArgb($a, $c.R, $c.G, $c.B))
} }
$fg.Save("$Work\ic_launcher_foreground.png", [System.Drawing.Imaging.ImageFormat]::Png)
foreach ($shape in 'circle', 'squircle') {
  $pv = New-Object System.Drawing.Bitmap 288, 288, $argb
  $g = [System.Drawing.Graphics]::FromImage($pv); $g.Clear([System.Drawing.Color]::White); $g.SmoothingMode = 'AntiAlias'
  $path = New-Object System.Drawing.Drawing2D.GraphicsPath
  if ($shape -eq 'circle') { $path.AddEllipse(0, 0, 287, 287) } else { $rr = 86; $path.AddArc(0,0,$rr,$rr,180,90); $path.AddArc(287-$rr,0,$rr,$rr,270,90); $path.AddArc(287-$rr,287-$rr,$rr,$rr,0,90); $path.AddArc(0,287-$rr,$rr,$rr,90,90); $path.CloseFigure() }
  $g.SetClip($path); $g.DrawImage($bg, -72, -72, 432, 432); $g.DrawImage($fg, -72, -72, 432, 432); $g.Dispose()
  $pv.Save("$Work\preview-$shape.png", [System.Drawing.Imaging.ImageFormat]::Png)
}
"done"

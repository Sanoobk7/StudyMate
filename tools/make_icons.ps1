# Draws the StudyMate launcher icon (navy rounded square, white check mark, orange clock dot) at every density.
param([string]$ResDir = "$PSScriptRoot\..\app\src\main\res")
Add-Type -AssemblyName System.Drawing
$sizes = @{ 'mipmap-mdpi' = 48; 'mipmap-hdpi' = 72; 'mipmap-xhdpi' = 96; 'mipmap-xxhdpi' = 144 }
foreach ($k in $sizes.Keys) {
  $s = $sizes[$k]
  $bmp = New-Object System.Drawing.Bitmap $s, $s
  $g = [System.Drawing.Graphics]::FromImage($bmp)
  $g.SmoothingMode = 'AntiAlias'
  $g.Clear([System.Drawing.Color]::Transparent)
  $r = [int]($s * 0.22)
  $path = New-Object System.Drawing.Drawing2D.GraphicsPath
  $path.AddArc(0, 0, 2*$r, 2*$r, 180, 90); $path.AddArc($s-2*$r-1, 0, 2*$r, 2*$r, 270, 90)
  $path.AddArc($s-2*$r-1, $s-2*$r-1, 2*$r, 2*$r, 0, 90); $path.AddArc(0, $s-2*$r-1, 2*$r, 2*$r, 90, 90); $path.CloseFigure()
  $g.FillPath((New-Object System.Drawing.SolidBrush ([System.Drawing.ColorTranslator]::FromHtml('#1F4E79'))), $path)
  $pen = New-Object System.Drawing.Pen ([System.Drawing.Color]::White), ([float]($s * 0.11))
  $pen.StartCap = 'Round'; $pen.EndCap = 'Round'; $pen.LineJoin = 'Round'
  $pts = @((New-Object System.Drawing.PointF ($s*0.24), ($s*0.52)), (New-Object System.Drawing.PointF ($s*0.42), ($s*0.70)), (New-Object System.Drawing.PointF ($s*0.74), ($s*0.32)))
  $g.DrawLines($pen, [System.Drawing.PointF[]]$pts)
  $d = $s * 0.2
  $g.FillEllipse((New-Object System.Drawing.SolidBrush ([System.Drawing.ColorTranslator]::FromHtml('#F0882B'))), ($s*0.70), ($s*0.66), $d, $d)
  $out = Join-Path $ResDir "$k\ic_launcher.png"
  New-Item -ItemType Directory -Force (Split-Path $out) | Out-Null
  $bmp.Save($out, [System.Drawing.Imaging.ImageFormat]::Png)
  $g.Dispose(); $bmp.Dispose()
  "icon $k ${s}px"
}

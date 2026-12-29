# Generates File Manager+ launcher icons (legacy mipmap PNGs + previews).
# The adaptive icon layers are vector XML files in res/drawable and mirror the
# same 108x108 composition drawn here.
param(
  [string]$ResDir = (Join-Path $PSScriptRoot '..\app\src\main\res'),
  [string]$PreviewDir = (Join-Path $PSScriptRoot 'preview'),
  [switch]$SkipMipmaps
)

Add-Type -AssemblyName System.Drawing
$ErrorActionPreference = 'Stop'

function New-RoundedPath([single]$x, [single]$y, [single]$w, [single]$h, [single]$r) {
  $p = New-Object System.Drawing.Drawing2D.GraphicsPath
  $d = [single]($r * 2)
  $p.AddArc($x, $y, $d, $d, 180, 90)
  $p.AddArc([single]($x + $w - $d), $y, $d, $d, 270, 90)
  $p.AddArc([single]($x + $w - $d), [single]($y + $h - $d), $d, $d, 0, 90)
  $p.AddArc($x, [single]($y + $h - $d), $d, $d, 90, 90)
  $p.CloseFigure()
  return $p
}

function New-QualityGraphics([System.Drawing.Bitmap]$bmp) {
  $g = [System.Drawing.Graphics]::FromImage($bmp)
  $g.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::AntiAlias
  $g.PixelOffsetMode = [System.Drawing.Drawing2D.PixelOffsetMode]::HighQuality
  $g.CompositingQuality = [System.Drawing.Drawing2D.CompositingQuality]::HighQuality
  $g.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
  return $g
}

function New-C([int]$a, [int]$r, [int]$g, [int]$b) { return [System.Drawing.Color]::FromArgb($a, $r, $g, $b) }

# Draws the background gradient + emblem in 108x108 logical units.
function Draw-IconComposition([System.Drawing.Graphics]$g) {
  # ---- Background: teal diagonal gradient with soft glows -------------------
  $bgRect = New-Object System.Drawing.RectangleF(0, 0, 108, 108)
  $bg = New-Object System.Drawing.Drawing2D.LinearGradientBrush($bgRect, (New-C 255 23 185 168), (New-C 255 9 82 84), [single]45)
  $blend = New-Object System.Drawing.Drawing2D.ColorBlend(3)
  $blend.Colors = @((New-C 255 25 190 172), (New-C 255 16 142 134), (New-C 255 8 76 80))
  $blend.Positions = @([single]0.0, [single]0.48, [single]1.0)
  $bg.InterpolationColors = $blend
  $g.FillRectangle($bg, $bgRect)
  $bg.Dispose()

  $glow = New-Object System.Drawing.SolidBrush((New-C 16 255 255 255))
  $g.FillEllipse($glow, [single]-30, [single]-38, [single]88, [single]78)
  $glow.Dispose()
  $shade = New-Object System.Drawing.SolidBrush((New-C 28 0 20 22))
  $g.FillEllipse($shade, [single]56, [single]62, [single]84, [single]80)
  $shade.Dispose()

  # ---- Soft ground shadow under the folder ----------------------------------
  foreach ($layer in @(@(26.0, 4.4, 16), @(24.0, 3.7, 24), @(21.5, 3.0, 32))) {
    $b = New-Object System.Drawing.SolidBrush((New-C ([int]$layer[2]) 0 22 20))
    $g.FillEllipse($b, [single](54 - $layer[0]), [single](80.8 - $layer[1]), [single]($layer[0] * 2), [single]($layer[1] * 2))
    $b.Dispose()
  }

  # ---- Folder back panel with tab -------------------------------------------
  $back = New-Object System.Drawing.Drawing2D.GraphicsPath
  $back.AddArc([single]32, [single]37.8, [single]7, [single]7, [single]180, [single]90)   # (32,41.3) -> (35.5,37.8)
  $back.AddLine([single]35.5, [single]37.8, [single]44.2, [single]37.8)
  $back.AddLine([single]44.2, [single]37.8, [single]48.2, [single]42.4)
  $back.AddLine([single]48.2, [single]42.4, [single]72.5, [single]42.4)
  $back.AddArc([single]68.5, [single]42.4, [single]8, [single]8, [single]270, [single]90)  # -> (76.5,46.4)
  $back.AddLine([single]76.5, [single]46.4, [single]76.5, [single]74.0)
  $back.AddLine([single]76.5, [single]74.0, [single]32, [single]74.0)
  $back.CloseFigure()
  $backBrush = New-Object System.Drawing.Drawing2D.LinearGradientBrush(
    (New-Object System.Drawing.RectangleF(32, 37.8, 45, 36)), (New-C 255 228 150 28), (New-C 255 198 118 6), [single]90)
  $g.FillPath($backBrush, $back)
  $backBrush.Dispose()
  $back.Dispose()

  # ---- White document sheet peeking out -------------------------------------
  $sheet = New-RoundedPath 51 29.5 21 27 2.4
  $white = New-Object System.Drawing.SolidBrush((New-C 255 255 255 255))
  $g.FillPath($white, $sheet)
  $white.Dispose()
  $sheetEdge = New-Object System.Drawing.Pen((New-C 255 214 224 225), [single]0.8)
  $g.DrawPath($sheetEdge, $sheet)
  $sheetEdge.Dispose()
  $sheet.Dispose()

  $fold = New-Object System.Drawing.Drawing2D.GraphicsPath
  $fold.AddPolygon(@(
      (New-Object System.Drawing.PointF([single]66.6, [single]29.5)),
      (New-Object System.Drawing.PointF([single]72.0, [single]34.9)),
      (New-Object System.Drawing.PointF([single]66.6, [single]34.9))))
  $foldBrush = New-Object System.Drawing.SolidBrush((New-C 255 214 226 228))
  $g.FillPath($foldBrush, $fold)
  $foldBrush.Dispose()
  $fold.Dispose()

  $lineBrush = New-Object System.Drawing.SolidBrush((New-C 255 17 158 145))
  $g.FillRectangle($lineBrush, [single]56.2, [single]38.1, [single]10.4, [single]1.9)
  $g.FillRectangle($lineBrush, [single]56.2, [single]42.9, [single]7.0, [single]1.9)
  $lineBrush.Dispose()

  # ---- Folder front panel ----------------------------------------------------
  $front = New-RoundedPath 30 46.8 48 30.4 4.6
  $frontBrush = New-Object System.Drawing.Drawing2D.LinearGradientBrush(
    (New-Object System.Drawing.RectangleF(30, 46.8, 48, 30.4)), (New-C 255 255 216 115), (New-C 255 240 147 15), [single]90)
  $fb = New-Object System.Drawing.Drawing2D.ColorBlend(3)
  $fb.Colors = @((New-C 255 255 218 120), (New-C 255 250 177 52), (New-C 255 240 146 14))
  $fb.Positions = @([single]0.0, [single]0.55, [single]1.0)
  $frontBrush.InterpolationColors = $fb
  $g.FillPath($frontBrush, $front)
  $frontBrush.Dispose()
  $front.Dispose()

  $gloss = New-Object System.Drawing.Pen((New-C 150 255 255 255), [single]1.3)
  $gloss.StartCap = [System.Drawing.Drawing2D.LineCap]::Round
  $gloss.EndCap = [System.Drawing.Drawing2D.LineCap]::Round
  $g.DrawLine($gloss, [single]35.4, [single]49.9, [single]72.6, [single]49.9)
  $gloss.Dispose()

  # ---- Teal download badge ---------------------------------------------------
  $badgeRect = New-Object System.Drawing.RectangleF(29.4, 57.4, 19.2, 19.2)
  $badgeBrush = New-Object System.Drawing.Drawing2D.LinearGradientBrush(
    $badgeRect, (New-C 255 46 208 186), (New-C 255 9 124 114), [single]45)
  $g.FillEllipse($badgeBrush, $badgeRect)
  $badgeBrush.Dispose()
  $w2 = New-Object System.Drawing.SolidBrush((New-C 255 255 255 255))
  $g.FillEllipse($w2, [single]31.4, [single]59.4, [single]15.2, [single]15.2)
  $w2.Dispose()

  $arrow = New-Object System.Drawing.Pen((New-C 255 9 124 114), [single]2.2)
  $arrow.StartCap = [System.Drawing.Drawing2D.LineCap]::Round
  $arrow.EndCap = [System.Drawing.Drawing2D.LineCap]::Round
  $arrow.LineJoin = [System.Drawing.Drawing2D.LineJoin]::Round
  $g.DrawLine($arrow, [single]39, [single]62.6, [single]39, [single]70.6)
  $g.DrawLines($arrow, @(
      (New-Object System.Drawing.PointF([single]35.5, [single]67.2)),
      (New-Object System.Drawing.PointF([single]39.0, [single]70.9)),
      (New-Object System.Drawing.PointF([single]42.5, [single]67.2))))
  $arrow.Dispose()
}

# Renders the composition zoomed around the emblem onto a mask-shaped bitmap.
# zoom = 1.0 shows the whole 108 canvas; zoom = 1.5 mimics the adaptive crop (72/108).
function New-IconBitmap([int]$size, [string]$shape, [single]$zoom) {
  $ss = 4
  $w = $size * $ss
  $work = New-Object System.Drawing.Bitmap($w, $w, [System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
  $g = New-QualityGraphics $work
  $g.Clear([System.Drawing.Color]::Transparent)

  $s = [single]($w * $zoom / 108.0)
  $cy = 56.95   # visual centre of the emblem (folder + sheet + shadow)
  $tx = [single]($w / 2.0 - 54.0 * $s)
  $ty = [single]($w / 2.0 - $cy * $s)

  if ($shape -eq 'full') {
    $g.TranslateTransform($tx, $ty)
    $g.ScaleTransform($s, $s)
    Draw-IconComposition $g
  } else {
    $mask = New-Object System.Drawing.Drawing2D.GraphicsPath
    if ($shape -eq 'circle') {
      $mask.AddEllipse([single]0, [single]0, [single]$w, [single]$w)
    } else {
      $r = [single]($w * 0.225)
      $mask = New-RoundedPath 0 0 $w $w $r
    }
    $g.SetClip($mask)
    $g.TranslateTransform($tx, $ty)
    $g.ScaleTransform($s, $s)
    Draw-IconComposition $g
    $g.ResetClip()
    $mask.Dispose()
  }
  $g.Dispose()

  $out = New-Object System.Drawing.Bitmap($size, $size, [System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
  $og = New-QualityGraphics $out
  $og.Clear([System.Drawing.Color]::Transparent)
  $attrs = New-Object System.Drawing.Imaging.ImageAttributes
  $attrs.SetWrapMode([System.Drawing.Drawing2D.WrapMode]::TileFlipXY)
  $dest = New-Object System.Drawing.Rectangle(0, 0, $size, $size)
  $og.DrawImage($work, $dest, 0, 0, $w, $w, [System.Drawing.GraphicsUnit]::Pixel, $attrs)
  $og.Dispose()
  $attrs.Dispose()
  $work.Dispose()
  return $out
}

function Save-Png([System.Drawing.Bitmap]$bmp, [string]$path) {
  $dir = Split-Path -Parent $path
  if (!(Test-Path $dir)) { New-Item -ItemType Directory -Force -Path $dir | Out-Null }
  $bmp.Save($path, [System.Drawing.Imaging.ImageFormat]::Png)
}

# ---- Previews ---------------------------------------------------------------
New-Item -ItemType Directory -Force -Path $PreviewDir | Out-Null
foreach ($p in @(
    @('adaptive-full', 512, 'full', 1.0),
    @('adaptive-circle', 512, 'circle', 1.5),
    @('adaptive-rounded', 512, 'rounded', 1.5),
    @('legacy-rounded', 384, 'rounded', 1.38),
    @('legacy-circle', 384, 'circle', 1.38))) {
  $bmp = New-IconBitmap ([int]$p[1]) ([string]$p[2]) ([single]$p[3])
  Save-Png $bmp (Join-Path $PreviewDir ("{0}.png" -f $p[0]))
  $bmp.Dispose()
}

# ---- Legacy mipmaps -----------------------------------------------------------
if (-not $SkipMipmaps) {
  $densities = @{
    'mdpi'    = 48
    'hdpi'    = 72
    'xhdpi'   = 96
    'xxhdpi'  = 144
    'xxxhdpi' = 192
  }
  foreach ($d in $densities.Keys) {
    $size = [int]$densities[$d]
    $dir = Join-Path $ResDir ("mipmap-{0}" -f $d)
    $rounded = New-IconBitmap $size 'rounded' ([single]1.38)
    Save-Png $rounded (Join-Path $dir 'ic_launcher.png')
    $rounded.Dispose()
    $circle = New-IconBitmap $size 'circle' ([single]1.38)
    Save-Png $circle (Join-Path $dir 'ic_launcher_round.png')
    $circle.Dispose()
    Get-ChildItem $dir -Filter '*.webp' -ErrorAction SilentlyContinue | Remove-Item -Force
  }
  Write-Host 'Mipmap PNGs written.'
}
Write-Host 'Done.'

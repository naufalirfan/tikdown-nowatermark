Add-Type -AssemblyName System.Drawing

function Create-RoundedRectangle($x, $y, $w, $h, $radius) {
    $path = New-Object System.Drawing.Drawing2D.GraphicsPath
    $d = $radius * 2
    $path.AddArc($x, $y, $d, $d, 180, 90)
    $path.AddArc($x + $w - $d, $y, $d, $d, 270, 90)
    $path.AddArc($x + $w - $d, $y + $h - $d, $d, $d, 0, 90)
    $path.AddArc($x, $y + $h - $d, $d, $d, 90, 90)
    $path.CloseFigure()
    return $path
}

$baseDir = "d:\Naufal\AI\TikDown-Nowatermark-MVP\store-listing\graphics"
$iconPath = Join-Path $baseDir "icon-512.png"
$iconImg = if (Test-Path $iconPath) { [System.Drawing.Image]::FromFile($iconPath) } else { $null }

$screens = @(
    @{
        File = "screenshot-1-1080x1920.png"
        Badge = "FITUR UTAMA"
        Title = "Download Video TikTok`nTanpa Watermark"
        Subtitle = "Kualitas jernih HD hingga 4K tanpa watermark logo"
        CardTitle = "TikDown Downloader"
        ActionText = "Download HD (No Watermark)"
        AccentColor = [System.Drawing.Color]::FromArgb(254, 44, 85)
        DetailText = "Video terdeteksi otomatis dari clipboard`nUkuran: 18.4 MB | Durasi: 00:45 | Resolusi: 1080p"
    },
    @{
        File = "screenshot-2-1080x1920.png"
        Badge = "AUDIO MP3"
        Title = "Ekstrak Audio & Musik`nFormat MP3 Jernih"
        Subtitle = "Simpan sound viral & lagu favorit langsung ke HP"
        CardTitle = "Konverter Audio MP3"
        ActionText = "Simpan Audio MP3 (320kbps)"
        AccentColor = [System.Drawing.Color]::FromArgb(37, 244, 238)
        DetailText = "Sound Viral TikTok - Original Audio`nBitrate: 320 kbps | Format: MP3 Stereo"
    },
    @{
        File = "screenshot-3-1080x1920.png"
        Badge = "GALERI & OFFLINE"
        Title = "Riwayat Unduhan`n& Putar Kapan Saja"
        Subtitle = "Akses video tersimpan tanpa kuota internet"
        CardTitle = "Galeri Tersimpan"
        ActionText = "Buka Galeri & Bagikan"
        AccentColor = [System.Drawing.Color]::FromArgb(168, 85, 247)
        DetailText = "12 Video Tersimpan - 4 Audio MP3`nBagikan langsung ke WhatsApp & Instagram"
    },
    @{
        File = "screenshot-4-1080x1920.png"
        Badge = "SUPER CEPAT"
        Title = "Cepat, Gratis`n& Tanpa Login"
        Subtitle = "Cukup salin tautan video, unduh langsung instan"
        CardTitle = "Auto-Paste Terdeteksi"
        ActionText = "Mulai Unduh Sekarang"
        AccentColor = [System.Drawing.Color]::FromArgb(34, 197, 94)
        DetailText = "Tautan TikTok berhasil disalin ke clipboard`nMemproses tanpa perlu akun atau login"
    }
)

foreach ($s in $screens) {
    $bmp = New-Object System.Drawing.Bitmap(1080, 1920, [System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
    $g = [System.Drawing.Graphics]::FromImage($bmp)
    $g.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::HighQuality
    $g.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
    $g.PixelOffsetMode = [System.Drawing.Drawing2D.PixelOffsetMode]::HighQuality
    $g.TextRenderingHint = [System.Drawing.Text.TextRenderingHint]::ClearTypeGridFit

    # 1. Background gradient
    $bgBrush = New-Object System.Drawing.Drawing2D.LinearGradientBrush(
        (New-Object System.Drawing.Point(0, 0)),
        (New-Object System.Drawing.Point(1080, 1920)),
        [System.Drawing.Color]::FromArgb(15, 17, 26),
        [System.Drawing.Color]::FromArgb(24, 26, 36)
    )
    $g.FillRectangle($bgBrush, 0, 0, 1080, 1920)
    $bgBrush.Dispose()

    # 2. Glow
    $glowPath = New-Object System.Drawing.Drawing2D.GraphicsPath
    $glowPath.AddEllipse(140, 500, 800, 800)
    $pgb = New-Object System.Drawing.Drawing2D.PathGradientBrush($glowPath)
    $pgb.CenterColor = [System.Drawing.Color]::FromArgb(45, $s.AccentColor.R, $s.AccentColor.G, $s.AccentColor.B)
    $pgb.SurroundColors = @([System.Drawing.Color]::FromArgb(0, 15, 17, 26))
    $g.FillPath($pgb, $glowPath)
    $pgb.Dispose()
    $glowPath.Dispose()

    # 3. Badge
    $badgePath = Create-RoundedRectangle 90 90 240 52 26
    $badgeBg = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(40, $s.AccentColor.R, $s.AccentColor.G, $s.AccentColor.B))
    $badgePen = New-Object System.Drawing.Pen($s.AccentColor, 2)
    $g.FillPath($badgeBg, $badgePath)
    $g.DrawPath($badgePen, $badgePath)
    $badgeBg.Dispose()
    $badgePen.Dispose()
    $badgePath.Dispose()

    $badgeFont = New-Object System.Drawing.Font("Segoe UI", 16, [System.Drawing.FontStyle]::Bold)
    $badgeBrush = New-Object System.Drawing.SolidBrush($s.AccentColor)
    $sfCenter = New-Object System.Drawing.StringFormat
    $sfCenter.Alignment = [System.Drawing.StringAlignment]::Center
    $sfCenter.LineAlignment = [System.Drawing.StringAlignment]::Center
    $g.DrawString($s.Badge, $badgeFont, $badgeBrush, (New-Object System.Drawing.RectangleF(90, 90, 240, 52)), $sfCenter)
    $badgeFont.Dispose()
    $badgeBrush.Dispose()

    # 4. Title
    $titleFont = New-Object System.Drawing.Font("Segoe UI", 44, [System.Drawing.FontStyle]::Bold)
    $whiteBrush = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::White)
    $g.DrawString($s.Title, $titleFont, $whiteBrush, (New-Object System.Drawing.PointF(90, 170)))
    $titleFont.Dispose()

    # 5. Subtitle
    $subFont = New-Object System.Drawing.Font("Segoe UI", 24, [System.Drawing.FontStyle]::Regular)
    $mutedBrush = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(160, 174, 192))
    $g.DrawString($s.Subtitle, $subFont, $mutedBrush, (New-Object System.Drawing.PointF(90, 310)))
    $subFont.Dispose()

    # 6. Phone Card
    $phonePath = Create-RoundedRectangle 110 410 860 1420 48
    $phoneBg = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(26, 29, 44))
    $phonePen = New-Object System.Drawing.Pen([System.Drawing.Color]::FromArgb(55, 65, 81), 4)
    $g.FillPath($phoneBg, $phonePath)
    $g.DrawPath($phonePen, $phonePath)
    $phoneBg.Dispose()
    $phonePen.Dispose()
    $phonePath.Dispose()

    # Phone notch
    $notchPath = Create-RoundedRectangle 420 430 240 32 16
    $notchBg = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(15, 17, 26))
    $g.FillPath($notchBg, $notchPath)
    $notchBg.Dispose()
    $notchPath.Dispose()

    # App Icon & Title inside phone
    if ($iconImg) {
        $g.DrawImage($iconImg, 160, 500, 72, 72)
    }
    $appNameFont = New-Object System.Drawing.Font("Segoe UI", 26, [System.Drawing.FontStyle]::Bold)
    $g.DrawString("TikDown", $appNameFont, $whiteBrush, (New-Object System.Drawing.PointF(250, 510)))
    $appNameFont.Dispose()

    $appSubFont = New-Object System.Drawing.Font("Segoe UI", 16, [System.Drawing.FontStyle]::Regular)
    $g.DrawString("Video Downloader HD", $appSubFont, $mutedBrush, (New-Object System.Drawing.PointF(250, 545)))
    $appSubFont.Dispose()

    # Input Box inside phone
    $inPath = Create-RoundedRectangle 160 620 760 110 24
    $inBg = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(36, 41, 62))
    $inPen = New-Object System.Drawing.Pen([System.Drawing.Color]::FromArgb(71, 85, 105), 2)
    $g.FillPath($inBg, $inPath)
    $g.DrawPath($inPen, $inPath)
    $inBg.Dispose()
    $inPen.Dispose()
    $inPath.Dispose()

    $inFont = New-Object System.Drawing.Font("Segoe UI", 18, [System.Drawing.FontStyle]::Italic)
    $g.DrawString("https://www.tiktok.com/@creator/video/73829...", $inFont, $mutedBrush, (New-Object System.Drawing.PointF(190, 658)))
    $inFont.Dispose()

    # Action Button inside phone
    $btnRect = New-Object System.Drawing.Rectangle(160, 760, 760, 96)
    $btnPath = Create-RoundedRectangle 160 760 760 96 24
    $btnBrush = New-Object System.Drawing.Drawing2D.LinearGradientBrush(
        $btnRect,
        $s.AccentColor,
        [System.Drawing.Color]::FromArgb([Math]::Min(255, $s.AccentColor.R + 40), $s.AccentColor.G, $s.AccentColor.B),
        45.0
    )
    $g.FillPath($btnBrush, $btnPath)
    $btnBrush.Dispose()
    $btnPath.Dispose()

    $btnFont = New-Object System.Drawing.Font("Segoe UI", 22, [System.Drawing.FontStyle]::Bold)
    $g.DrawString($s.ActionText, $btnFont, $whiteBrush, (New-Object System.Drawing.RectangleF(160, 760, 760, 96)), $sfCenter)
    $btnFont.Dispose()

    # Content Card
    $cardPath = Create-RoundedRectangle 160 890 760 480 28
    $cardBg = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(33, 38, 57))
    $cardPen = New-Object System.Drawing.Pen([System.Drawing.Color]::FromArgb(51, 65, 85), 2)
    $g.FillPath($cardBg, $cardPath)
    $g.DrawPath($cardPen, $cardPath)
    $cardBg.Dispose()
    $cardPen.Dispose()
    $cardPath.Dispose()

    # Inner preview box
    $innerRect = New-Object System.Drawing.Rectangle(190, 920, 700, 260)
    $thumbPath = Create-RoundedRectangle 190 920 700 260 20
    $thumbBrush = New-Object System.Drawing.Drawing2D.LinearGradientBrush(
        $innerRect,
        [System.Drawing.Color]::FromArgb(20, 24, 38),
        [System.Drawing.Color]::FromArgb(45, 52, 78),
        135.0
    )
    $g.FillPath($thumbBrush, $thumbPath)
    $thumbBrush.Dispose()
    $thumbPath.Dispose()

    $thumbFont = New-Object System.Drawing.Font("Segoe UI", 28, [System.Drawing.FontStyle]::Bold)
    $lightBrush = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(226, 232, 240))
    $g.DrawString("PLAY: " + $s.CardTitle, $thumbFont, $lightBrush, (New-Object System.Drawing.RectangleF(190, 920, 700, 260)), $sfCenter)
    $thumbFont.Dispose()
    $lightBrush.Dispose()

    # Detail text
    $detFont = New-Object System.Drawing.Font("Segoe UI", 18, [System.Drawing.FontStyle]::Regular)
    $g.DrawString($s.DetailText, $detFont, $mutedBrush, (New-Object System.Drawing.PointF(190, 1210)))
    $detFont.Dispose()

    # Feature check pills
    $pills = @("Tanpa Login", "100% Gratis", "Kualitas HD")
    $px = 160
    $pFont = New-Object System.Drawing.Font("Segoe UI", 16, [System.Drawing.FontStyle]::Bold)
    $pillTextBrush = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(203, 213, 225))
    foreach ($p in $pills) {
        $pPath = Create-RoundedRectangle $px 1400 235 52 26
        $pBg = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(40, 48, 70))
        $g.FillPath($pBg, $pPath)
        $pBg.Dispose()
        $pPath.Dispose()

        $g.DrawString($p, $pFont, $pillTextBrush, (New-Object System.Drawing.RectangleF($px, 1400, 235, 52)), $sfCenter)
        $px += 260
    }
    $pFont.Dispose()
    $pillTextBrush.Dispose()

    # Cleanup
    $sfCenter.Dispose()
    $whiteBrush.Dispose()
    $mutedBrush.Dispose()
    $g.Dispose()

    $outPath = Join-Path $baseDir $s.File
    $bmp.Save($outPath, [System.Drawing.Imaging.ImageFormat]::Png)
    $bmp.Dispose()
    Write-Output "Saved: $outPath"
}

if ($iconImg) { $iconImg.Dispose() }
Write-Output "All screenshots generated successfully!"

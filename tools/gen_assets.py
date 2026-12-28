#!/usr/bin/env python3
"""초간단 큰글씨시계 런처 아이콘·스토어 에셋 생성 (PIL).

아이콘 원본: downloads/big-clock-icons/01-blue-big-clock.png
(파란 3D 라운드 타일 + 흰색 3D 아날로그 시계 — 사용자가 고른 1번 시안)
"""
import os
import numpy as np
from PIL import Image, ImageDraw, ImageFilter

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "app", "src", "main", "res")
OUT_STORE = "/workspace/downloads/big-clock-store-v1.0.0"
SRC = "/workspace/downloads/big-clock-icons/01-blue-big-clock.png"
PREVIEW_DIR = "/workspace/tmp/big-clock-icon-preview"

# 적응형 아이콘(108dp 캔버스)에서 시계 아트워크를 86dp 로 배치.
# → 시계 링 지름이 약 65dp 로 안전 영역(지름 66dp) 안에 들어온다.
ADAPTIVE_ART_DP = 86.0
ADAPTIVE_CANVAS_DP = 108.0

# 배경 파랑 (원본 실측: 좌상단 하이라이트 #6AA5F3 → 중앙 #3F8AEF → 우하단 #347AE5)
BG_START = "#5C9EF5"
BG_MID = "#3D88EE"
BG_END = "#3178E4"
BG_START_RGB = (92, 158, 245)
BG_MID_RGB = (61, 136, 238)
BG_END_RGB = (49, 120, 228)


def load_src():
    return Image.open(SRC).convert("RGB")


def rounded_mask(size, radius_frac=0.223, kind="rounded"):
    s4 = size * 4
    m = Image.new("L", (s4, s4), 0)
    d = ImageDraw.Draw(m)
    if kind == "circle":
        d.ellipse([0, 0, s4 - 1, s4 - 1], fill=255)
    else:
        d.rounded_rectangle([0, 0, s4 - 1, s4 - 1], radius=int(s4 * radius_frac), fill=255)
    return m.resize((size, size), Image.LANCZOS)


def make_full_icon(src, size, kind="rounded"):
    """원본의 파란 라운드 사각형만 남기고 모서리는 투명(또는 원형)으로."""
    img = src.resize((size, size), Image.LANCZOS).convert("RGBA")
    mask = rounded_mask(size, kind=kind)
    img.putalpha(mask)
    return img


def artwork_alpha(src, size):
    """원본에서 파란 배경을 뺀 ‘시계 링·눈금·바늘’ 실루엣 알파(0..255)."""
    im = src.resize((size, size), Image.LANCZOS).convert("RGB")
    a = np.asarray(im).astype(np.float32)
    R, G, B = a[..., 0], a[..., 1], a[..., 2]
    # 파란 배경은 B-G 가 크고(약 85~130), 흰색·회색 아트워크는 B-G 가 작다(약 -10~20).
    bgness = B - G
    alpha = np.clip((62.0 - bgness) / 42.0, 0.0, 1.0)
    # 아주 어두운 그림자(짙은 파랑)도 배경으로 본다.
    alpha[bgness > 70.0] = 0.0
    # 모서리의 흰 여백(라운드 바깥)은 투명 처리
    rmask = np.asarray(rounded_mask(size)).astype(np.float32) / 255.0
    alpha *= rmask
    al = Image.fromarray((alpha * 255.0 + 0.5).astype(np.uint8), "L")
    al = al.filter(ImageFilter.GaussianBlur(max(0.6, size / 600.0)))
    return al


def make_foreground(src, canvas_px):
    """108dp 캔버스 가운데에 시계 아트워크를 86dp 로 배치."""
    art_px = int(round(canvas_px * ADAPTIVE_ART_DP / ADAPTIVE_CANVAS_DP))
    art = src.resize((art_px, art_px), Image.LANCZOS).convert("RGBA")
    art.putalpha(artwork_alpha(src, art_px))
    out = Image.new("RGBA", (canvas_px, canvas_px), (0, 0, 0, 0))
    off = (canvas_px - art_px) // 2
    out.alpha_composite(art, (off, off))
    return out


def make_monochrome(src, canvas_px):
    """테마 아이콘용 모노크롬 글리프(흰색·투명)."""
    art_px = int(round(canvas_px * ADAPTIVE_ART_DP / ADAPTIVE_CANVAS_DP))
    alpha = artwork_alpha(src, art_px)
    glyph = Image.new("RGBA", (art_px, art_px), (255, 255, 255, 255))
    glyph.putalpha(alpha)
    out = Image.new("RGBA", (canvas_px, canvas_px), (0, 0, 0, 0))
    off = (canvas_px - art_px) // 2
    out.alpha_composite(glyph, (off, off))
    return out


def bg_gradient(size):
    """ic_launcher_background.xml 과 같은 대각선 그라디언트."""
    c0 = np.array(BG_START_RGB, dtype=np.float32)
    c1 = np.array(BG_MID_RGB, dtype=np.float32)
    c2 = np.array(BG_END_RGB, dtype=np.float32)
    yy, xx = np.mgrid[0:size, 0:size].astype(np.float32)
    t = (xx + yy) / (2.0 * (size - 1))
    arr = np.where((t < 0.5)[..., None], c0 + (c1 - c0) * (t / 0.5)[..., None],
                   c1 + (c2 - c1) * ((t - 0.5) / 0.5)[..., None])
    return Image.fromarray(arr.clip(0, 255).astype(np.uint8), "RGB").convert("RGBA")


def write_adaptive_xml():
    xml = """<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@drawable/ic_launcher_background" />
    <foreground android:drawable="@mipmap/ic_launcher_foreground" />
    <monochrome android:drawable="@mipmap/ic_launcher_monochrome" />
</adaptive-icon>
"""
    d = os.path.join(RES, "mipmap-anydpi-v26")
    os.makedirs(d, exist_ok=True)
    for name in ("ic_launcher.xml", "ic_launcher_round.xml"):
        with open(os.path.join(d, name), "w", encoding="utf-8") as f:
            f.write(xml)

    bg = f"""<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:aapt="http://schemas.android.com/aapt"
    android:width="108dp"
    android:height="108dp"
    android:viewportWidth="108"
    android:viewportHeight="108">
    <!-- 파란 그라디언트 (아이콘 원본 배경 실측: 좌상단 {BG_START} → 중앙 {BG_MID} → 우하단 {BG_END}) -->
    <path android:pathData="M0,0h108v108h-108z">
        <aapt:attr name="android:fillColor">
            <gradient
                android:type="linear"
                android:startX="0"
                android:startY="0"
                android:endX="108"
                android:endY="108"
                android:startColor="{BG_START}"
                android:centerColor="{BG_MID}"
                android:endColor="{BG_END}" />
        </aapt:attr>
    </path>
</vector>
"""
    dd = os.path.join(RES, "drawable")
    os.makedirs(dd, exist_ok=True)
    with open(os.path.join(dd, "ic_launcher_background.xml"), "w", encoding="utf-8") as f:
        f.write(bg)


def main():
    src = load_src()
    densities = {"mdpi": 1, "hdpi": 1.5, "xhdpi": 2, "xxhdpi": 3, "xxxhdpi": 4}
    for name, scale in densities.items():
        folder = os.path.join(RES, f"mipmap-{name}")
        os.makedirs(folder, exist_ok=True)
        legacy_size = int(round(48 * scale))
        fg_size = int(round(ADAPTIVE_CANVAS_DP * scale))
        make_full_icon(src, legacy_size, "rounded").save(os.path.join(folder, "ic_launcher.png"), optimize=True)
        make_full_icon(src, legacy_size, "circle").save(os.path.join(folder, "ic_launcher_round.png"), optimize=True)
        make_foreground(src, fg_size).save(os.path.join(folder, "ic_launcher_foreground.png"), optimize=True)
        make_monochrome(src, fg_size).save(os.path.join(folder, "ic_launcher_monochrome.png"), optimize=True)

    write_adaptive_xml()

    # Play 스토어 512 아이콘 — 모서리는 같은 파랑 그라디언트로 채운 정사각(RGB, 투명 없음)
    os.makedirs(OUT_STORE, exist_ok=True)
    bg512 = bg_gradient(512)
    icon = make_full_icon(src, 512, "rounded")
    icon512 = Image.alpha_composite(bg512, icon).convert("RGB")
    icon512.save(os.path.join(OUT_STORE, "icon-512.png"), optimize=True)
    docs_icon = os.path.join(ROOT, "docs", "icon-512.png")
    if os.path.isdir(os.path.dirname(docs_icon)):
        icon512.save(docs_icon, optimize=True)

    # 미리보기(원형·라운드·모노크롬)
    os.makedirs(PREVIEW_DIR, exist_ok=True)
    fg432 = make_foreground(src, 432)
    mono432 = make_monochrome(src, 432)
    bg432 = bg_gradient(432)
    comp = Image.alpha_composite(bg432, fg432)
    for kind in ("circle", "rounded"):
        m = rounded_mask(432, kind=kind)
        out = Image.new("RGBA", (432, 432), (242, 244, 246, 255))
        out.paste(comp, (0, 0), m)
        out.save(os.path.join(PREVIEW_DIR, f"preview_{kind}.png"))
    out = Image.new("RGBA", (432, 432), (24, 24, 28, 255))
    tint = Image.new("RGBA", (432, 432), (214, 232, 255, 255))
    tint.putalpha(mono432.split()[3])
    Image.alpha_composite(out, tint).save(os.path.join(PREVIEW_DIR, "preview_monochrome.png"))
    print("icons done")


if __name__ == "__main__":
    main()

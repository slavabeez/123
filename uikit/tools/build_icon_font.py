"""
Генератор иконочного шрифта MatuleIcons.ttf.

Иконки описаны как SVG (сетка 24x24, обводка 1.8). Скрипт переводит обводки
в заливки (picosvg), масштабирует в em-сетку и собирает TrueType-шрифт
(fontTools). Каждой иконке присваивается код из Private Use Area, начиная
с U+E000, в порядке объявления в ICONS. Тот же порядок зеркалится
в Kotlin-объекте ru.matule.uikit.icons.MatuleIcons.

Запуск:  pip install picosvg fonttools
         python3 build_icon_font.py ../uikit/src/main/res/font/matule_icons.ttf
"""
import sys
from fontTools.fontBuilder import FontBuilder
from fontTools.pens.ttGlyphPen import TTGlyphPen
from fontTools.pens.cu2quPen import Cu2QuPen
from fontTools.pens.transformPen import TransformPen
from fontTools.svgLib.path import parse_path
from picosvg.svg import SVG

S = 'fill="none" stroke="#000" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"'

ICONS = [
    ("back", f'<path {S} d="M15 5l-7 7 7 7"/>'),
    ("forward", f'<path {S} d="M9 5l7 7-7 7"/>'),
    ("chevron_down", f'<path {S} d="M6 9l6 6 6-6"/>'),
    ("close", f'<path {S} d="M6 6l12 12M18 6L6 18"/>'),
    ("search", f'<circle {S} cx="11" cy="11" r="6.5"/><path {S} d="M16 16l4.5 4.5"/>'),
    ("plus", f'<path {S} d="M12 4v16M4 12h16"/>'),
    ("minus", f'<path {S} d="M4 12h16"/>'),
    ("trash", f'<path {S} d="M4 7h16M9 7V4.5h6V7M6.5 7l1 13h9l1-13M10 11v5.5M14 11v5.5"/>'),
    ("eye", f'<path {S} d="M2.5 12S6 5.5 12 5.5 21.5 12 21.5 12 18 18.5 12 18.5 2.5 12 2.5 12z"/><circle {S} cx="12" cy="12" r="3"/>'),
    ("eye_off", f'<path {S} d="M2.5 12S6 5.5 12 5.5 21.5 12 21.5 12 18 18.5 12 18.5 2.5 12 2.5 12z"/><circle {S} cx="12" cy="12" r="3"/><path {S} d="M4 4l16 16"/>'),
    ("cart", f'<path {S} d="M3 4h2.5l2.2 10.5h10.6L20.5 7H6.6"/><circle {S} cx="9" cy="19" r="1.4"/><circle {S} cx="17" cy="19" r="1.4"/>'),
    ("home", f'<path {S} d="M3.5 11L12 4l8.5 7M5.5 9.5V20h13V9.5M10 20v-5h4v5"/>'),
    ("catalog", f'<path {S} d="M5 3.5h14v17H5zM8 7.5h3.5v3.5H8zM14 8h2.5M14 10.5h2.5M8 14.5h8.5M8 17h8.5"/>'),
    ("projects", f'<path {S} d="M4.5 3.5h9l3 3v6M4.5 3.5v17h7M7.5 8.5h2M7.5 12h2M7.5 15.5h2M12.5 14h7v6.5h-7z"/>'),
    ("profile", f'<circle {S} cx="12" cy="8" r="4"/><path {S} d="M4.5 20.5c0-4 3.4-6.5 7.5-6.5s7.5 2.5 7.5 6.5"/>'),
    ("filter", f'<path {S} d="M4 5h16l-6 7.5V19l-4 1.5v-8z"/>'),
    ("backspace", f'<path {S} d="M8.5 5.5H20.5v13H8.5L3 12zM11.5 9.5l5 5M16.5 9.5l-5 5"/>'),
    ("check", f'<path {S} d="M5 12.5l4.5 4.5L19 7.5"/>'),
    ("camera", f'<path {S} d="M3.5 8h4l1.5-2.5h6L16.5 8h4v11h-17z"/><circle {S} cx="12" cy="13.5" r="3.5"/>'),
    ("fingerprint", f'<path {S} d="M6.5 18c-.7-1.6-1-3.4-1-5.5a6.5 6.5 0 0 1 13 0c0 1.3-.1 2.5-.4 3.6M9.3 20.3c-.8-2.1-1.1-4.5-1.1-7.8a3.8 3.8 0 0 1 7.6 0c0 2.6-.3 5-1 7.3M12 12.5c0 3.1.3 5.6 1 7.8"/>'),
    ("gallery", f'<path {S} d="M3.5 5h17v14h-17z"/><circle {S} cx="9" cy="10" r="1.6"/><path {S} d="M3.5 17l5-4.5 4 3.5 3-2.5 5 4"/>'),
]

UPM = 1000
SCALE = UPM / 24.0


def glyph_from_svg(body):
    svg = SVG.fromstring(f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24">{body}</svg>').topicosvg()
    pen = TTGlyphPen(None)
    # SVG: y вниз; шрифт: y вверх. Базовая линия = низ сетки с поправкой на descent.
    tpen = TransformPen(Cu2QuPen(pen, max_err=1.0, reverse_direction=True),
                        (SCALE, 0, 0, -SCALE, 0, UPM * 0.8))
    for shape in svg.shapes():
        parse_path(shape.as_path().d, tpen)
    return pen.glyph()


def main(out):
    names = [".notdef"] + [n for n, _ in ICONS]
    glyphs = {".notdef": TTGlyphPen(None).glyph()}
    cmap = {}
    for i, (name, body) in enumerate(ICONS):
        glyphs[name] = glyph_from_svg(body)
        cmap[0xE000 + i] = name
    fb = FontBuilder(UPM, isTTF=True)
    fb.setupGlyphOrder(names)
    fb.setupCharacterMap(cmap)
    fb.setupGlyf(glyphs)
    fb.setupHorizontalMetrics({n: (UPM, 0) for n in names})
    fb.setupHorizontalHeader(ascent=800, descent=-200)
    fb.setupNameTable({"familyName": "MatuleIcons", "styleName": "Regular"})
    fb.setupOS2(sTypoAscender=800, sTypoDescender=-200, usWinAscent=800, usWinDescent=200)
    fb.setupPost()
    fb.save(out)
    print(f"{len(ICONS)} icons -> {out}")


if __name__ == "__main__":
    main(sys.argv[1] if len(sys.argv) > 1 else "matule_icons.ttf")

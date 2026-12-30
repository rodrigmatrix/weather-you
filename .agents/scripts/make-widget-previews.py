"""Makes the widget picker previews in app/src/main/res from the widgets themselves.

Android 12 and newer get a layout. The colors of the phone show most of the time and the sky look fades in over
them. Each color is its own white picture that the layout tints, so the preview follows the wallpaper and dark mode.
Older versions get one picture with both looks, the material one in front.

1. Install the Google Play debug build on an emulator and run
   adb shell am start -n com.rodrigmatrix.weatheryou.debug/com.rodrigmatrix.weatheryou.widgets.gallery.WidgetGalleryActivity --es scene day --es page layers
2. adb pull /sdcard/Android/data/com.rodrigmatrix.weatheryou.debug/files/layers <folder>
3. python make-widget-previews.py <folder>   (needs numpy and Pillow)
"""
import re
import sys
from pathlib import Path

import numpy as np
from PIL import Image, ImageDraw

GRADLE = Path(__file__).resolve().parents[2] / 'weather-you'
RES = GRADLE / 'app/src/main/res'
COLORS = GRADLE / 'features/widgets/src/main/res/values/colors.xml'
NAMES = ['forecast', 'rain', 'tomorrow', 'sun', 'wind', 'uv', 'moon', 'shape']
# Drawn from the bottom up. The colored parts (icons, white text) go on top.
LAYERS = ['bar', 'tile', 'current', 'cooler', 'accent', 'muted', 'content', 'on_cooler']
EXPORT_SCALE, LAYER_SCALE = 3, 2
HEADER = '<?xml version="1.0" encoding="utf-8"?>\n'
NOTE = '<!-- Made by .agents/scripts/make-widget-previews.py. -->\n'

source = Path(sys.argv[1])
sky = (source / 'sky.txt').read_text().split()
palette = dict(re.findall(r'name="widget_(\w+)">(#[0-9A-Fa-f]{6})<', COLORS.read_text(encoding='utf8')))


def rgb(color):
    return np.array([int(color[i:i + 2], 16) for i in (1, 3, 5)]) / 255


def load(name):
    """Red, green and blue multiplied by alpha, then alpha."""
    pixels = np.asarray(Image.open(source / f'{name}.png').convert('RGBA')) / 255
    return np.dstack([pixels[..., :3] * pixels[..., 3:], pixels[..., 3]])


def image(pixels):
    alpha = pixels[..., 3:].clip(0, 1)
    color = np.divide(pixels[..., :3], alpha, out=np.zeros_like(pixels[..., :3]), where=alpha > 0)
    return Image.fromarray((np.dstack([color, alpha]).clip(0, 1) * 255).round().astype('uint8'), 'RGBA')


def smaller(pixels):
    """Shrinks each channel on its own. They are multiplied by alpha, so edges stay clean."""
    size = [side * LAYER_SCALE // EXPORT_SCALE for side in (pixels.shape[1], pixels.shape[0])]
    channels = [Image.fromarray(pixels[..., i].astype('float32')).resize(size, Image.LANCZOS)
                for i in range(pixels.shape[2])]
    return np.dstack([np.asarray(channel) for channel in channels]).clip(0, 1)


def save(img, name, folder='drawable-nodpi'):
    path = RES / folder / f'{name}.webp'
    path.parent.mkdir(exist_ok=True)
    img.save(path, lossless=True, method=6)


def write(folder, name, text):
    path = RES / folder / f'{name}.xml'
    path.parent.mkdir(exist_ok=True)
    path.write_text(HEADER + NOTE + text, encoding='utf8', newline='\n')


def shares(name):
    """How much of each pixel belongs to each wallpaper color, and what is left: the parts with a fixed color."""
    none = load(f'{name}-none')
    result = {}
    for layer in LAYERS:
        share = (load(f'{name}-{layer}')[..., :3] - none[..., :3]).mean(axis=2)
        share[share < 2 / 255] = 0
        if share.any():
            result[layer] = share
    fixed = none.copy()
    fixed[..., 3] = (none[..., 3] - sum(result.values(), np.zeros(none.shape[:2]))).clip(0, 1)
    fixed[fixed[..., 3] < 2 / 255] = 0
    return result, fixed


def on(background, pixels):
    return pixels + background * (1 - pixels[..., 3:])


def rounded(width, height, fill):
    """fill has one color per row."""
    mask = Image.new('L', (width * 2, height * 2), 0)
    ImageDraw.Draw(mask).rounded_rectangle((0, 0, width * 2 - 1, height * 2 - 1), 28 * EXPORT_SCALE * 2, fill=255)
    return masked(np.asarray(mask.resize((width, height), Image.LANCZOS)) / 255, fill)


def masked(alpha, fill):
    return np.dstack([alpha[..., None] * fill[:, None, :], alpha])


def gradient(height):
    stops = np.array([rgb(color) for color in sky])
    at = np.linspace(0, 1, height)
    return np.stack([np.interp(at, np.linspace(0, 1, len(stops)), stops[:, i]) for i in range(3)], axis=1)


def pair(front, back):
    """Both looks in one picture, with a gap around the front one."""
    width, height = front.size
    w, h = int(width * 0.78), int(height * 0.78)
    front, back = (img.resize((w, h), Image.LANCZOS) for img in (front, back))
    result = Image.new('RGBA', (width, height))
    result.alpha_composite(back, (width - w, height - h))
    gap = 5 * EXPORT_SCALE
    hole = Image.new('L', (width, height))
    hole.paste(front.getchannel('A').resize((w + 2 * gap, h + 2 * gap), Image.LANCZOS), (-gap, -gap))
    result.putalpha(Image.composite(Image.new('L', (width, height)), result.getchannel('A'), hole))
    result.alpha_composite(front, (0, 0))
    return result


def picture(name, tint=None):
    line = f'\n        android:tint="@color/widget_{tint}"' if tint else ''
    return f'''
    <ImageView
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:importantForAccessibility="no"
        android:scaleType="fitCenter"
        android:src="@drawable/{name}"{line} />
'''


def indent(text, levels):
    return re.sub('^(?=.)', '    ' * levels, text, flags=re.M)


total = 0
for name in NAMES:
    base = f'widget_preview_{name}'
    parts, fixed = shares(name)
    sky_content = load(f'{name}-sky')
    height, width = fixed.shape[:2]
    if name == 'shape':
        outline = load('shape-outline')[..., 3]
        cards = {'material': masked(outline, np.tile(rgb(palette['background']), (height, 1))), 'sky': masked(outline, gradient(height))}
    else:
        cards = {'material': rounded(width, height, np.tile(rgb(palette['background']), (height, 1))), 'sky': rounded(width, height, gradient(height))}

    # Android 11 and older.
    material = fixed + sum(masked(share, np.tile(rgb(palette[layer]), (height, 1))) for layer, share in parts.items())
    pair(image(on(cards['material'], material)), image(on(cards['sky'], sky_content))).save(
        RES / 'drawable-nodpi' / f'{base}.png', optimize=True)

    # Android 12 and newer. What lies above a layer covers it, so it has to be stronger there to end up the same.
    pictures = []
    left = 1 - smaller(fixed)[..., 3]
    for layer in reversed([layer for layer in LAYERS if layer in parts]):
        share = smaller(parts[layer][..., None])[..., 0]
        alpha = np.divide(share, left, out=np.zeros_like(share), where=left > 1 / 255).clip(0, 1)
        left = left - share
        save(image(np.dstack([alpha] * 4)), f'{base}_{layer}', 'drawable-nodpi-v31')
        pictures.insert(0, picture(f'{base}_{layer}', layer))
    if fixed.any():
        save(image(smaller(fixed)), f'{base}_fixed', 'drawable-nodpi-v31')
        pictures.append(picture(f'{base}_fixed'))
    if name == 'shape':
        save(image(smaller(masked(outline, np.ones((height, 3))))), f'{base}_outline', 'drawable-nodpi-v31')
        pictures.insert(0, picture(f'{base}_outline', 'background'))
        save(image(smaller(on(cards['sky'], sky_content))), f'{base}_sky', 'drawable-nodpi-v31')
    else:
        save(image(smaller(sky_content)), f'{base}_sky', 'drawable-nodpi-v31')
    material_card = '' if name == 'shape' else '\n    android:background="@drawable/widget_preview_material"'
    sky_card = '' if name == 'shape' else '\n            android:background="@drawable/widget_preview_sky"'
    empty = '''
        <FrameLayout
            android:layout_width="match_parent"
            android:layout_height="match_parent" />
'''
    write('layout-v31', base, f'''<FrameLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"{material_card}>
{''.join(pictures)}
    <!-- The first two pages are empty, so the colors of the phone stay twice as long as the sky. -->
    <ViewFlipper
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:animateFirstView="false"
        android:autoStart="true"
        android:flipInterval="2500"
        android:inAnimation="@anim/widget_preview_in"
        android:outAnimation="@anim/widget_preview_out">
{empty}{empty}
        <FrameLayout
            android:layout_width="match_parent"
            android:layout_height="match_parent"{sky_card}>
{indent(picture(f'{base}_sky'), 2)}        </FrameLayout>
    </ViewFlipper>
</FrameLayout>
''')

for direction, start, end in (('in', 0, 1), ('out', 1, 0)):
    write('anim', f'widget_preview_{direction}', f'''<alpha xmlns:android="http://schemas.android.com/apk/res/android"
    android:duration="600"
    android:fromAlpha="{start}"
    android:interpolator="@android:interpolator/fast_out_slow_in"
    android:toAlpha="{end}" />
''')
card = '''<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <corners android:radius="@android:dimen/system_app_widget_background_radius" />
    {}
</shape>
'''
write('drawable-v31', 'widget_preview_material', card.format('<solid android:color="@color/widget_background" />'))
center = f'\n        android:centerColor="{sky[1]}"' if len(sky) == 3 else ''
write('drawable-v31', 'widget_preview_sky', card.format(f'''<gradient
        android:angle="270"{center}
        android:endColor="{sky[-1]}"
        android:startColor="{sky[0]}" />'''))

"""在项目根目录执行 python tools/material_assets.py。默认只补缺，--overwrite 才重绘。"""
import argparse
import json
from functools import lru_cache
import re
from pathlib import Path
from PIL import Image

ROOT = Path(__file__).resolve().parents[1] / 'src/main'
ASSETS = ROOT / 'resources/assets/mcbits'
CATALOG = ROOT / 'java/org/rexisli/mcbits/common/item/ElementCatalog.java'
FORMS = ('dust', 'ingot', 'liquid', 'gas', 'block')

@lru_cache(maxsize=1)
def sources(client):
    base = client / 'assets/minecraft/textures'
    images = {}
    for form, path in [('dust', 'item/redstone'), ('ingot', 'item/iron_ingot'),
                       ('liquid', 'block/water_still'), ('block', 'block/iron_block')]:
        with Image.open(base / (path + '.png')) as image:
            images[form] = image.convert('RGBA')
    meta = (base / 'block/water_still.png.mcmeta').read_bytes()
    if 'animation' not in json.loads(meta):
        raise ValueError('Missing water animation')
    return images, meta


def texture(form, rgb, client):
    images, _ = sources(client)
    source = images['liquid' if form == 'gas' else form]
    # 红石的明暗主要在红通道，按灰度直接转换会让粉末偏黑。
    shade = source.getchannel('R') if form == 'dust' else source.convert('L')
    def palette(channel):
        values = [round(channel * level / 255) for level in range(256)]
        if form == 'gas':
            values = [round(.65 * value + .35 * 220) for value in values]
        return values
    channels = [shade.point(palette(channel)) for channel in rgb]
    return Image.merge('RGBA', (*channels, source.getchannel('A')))


def model(name, form):
    if form != 'block':
        return {'parent':'minecraft:item/generated', 'textures':{'layer0':'mcbits:item/'+name}}
    faces = {side: {'texture':'#surface', 'uv':[0,0,16,16]}
             for side in ('up','down','north','south','east','west')}
    parts = [{'from':[0,0,0], 'to':[16,16,16], 'faces':faces}]
    return {'parent':'minecraft:block/block',
            'textures':{'surface':'mcbits:item/'+name, 'particle':'#surface'},
            'elements':parts,
            'render_type':'minecraft:solid',
            'display':{'firstperson_righthand':{'rotation':[0,45,0],'translation':[0,2,0],'scale':[.4]*3},
                       'thirdperson_righthand':{'rotation':[75,45,0],'translation':[0,4,0],'scale':[.375]*3}}}


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--overwrite', action='store_true')
    mode = parser.add_mutually_exclusive_group()
    mode.add_argument('--flat-only', action='store_true', help='保留现有材料块')
    mode.add_argument('--blocks-only', action='store_true', help='只更新材料块贴图')
    parser.add_argument('--client', type=Path, default=ROOT.parents[2] / 'client',
                        help='含 assets/minecraft 的源素材目录，默认使用项目同级 client')
    args = parser.parse_args()
    entries = re.findall(r'new Element\(\d+, "([a-z]+)", "[A-Za-z]+", \d+, 0x([0-9a-fA-F]{6})\)', CATALOG.read_text(encoding='utf-8'))
    if len(dict(entries)) != 118:
        raise ValueError('Expected 118 elements')
    forms = ('block',) if args.blocks_only else tuple(f for f in FORMS if not args.flat_only or f != 'block')
    for element, color in entries:
        for form in forms:
            name = element + '_' + form
            png = ASSETS / 'textures/item' / (name+'.png')
            path = ASSETS / 'models/item' / (name+'.json')
            if args.overwrite or not png.exists():
                texture(form, bytes.fromhex(color), args.client).save(png)
            if (args.overwrite and not args.blocks_only) or not path.exists():
                path.write_text(json.dumps(model(name, form), indent=2)+'\n', encoding='utf-8')
            meta = png.with_suffix('.png.mcmeta')
            if form in ('liquid','gas') and (args.overwrite or not meta.exists()):
                meta.write_bytes(sources(args.client)[1])
    print(len(entries)*len(forms), 'material assets checked')


if __name__ == '__main__':
    main()

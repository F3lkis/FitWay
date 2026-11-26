import os
import re
import sys
import xml.etree.ElementTree as ET

NS = '{http://www.w3.org/2000/svg}'
XL = '{http://www.w3.org/1999/xlink}href'

def num(v):
    return ('%.4f' % float(v)).rstrip('0').rstrip('.')

def color(c, opacity=None):
    if c is None or c == 'none':
        return None
    names = {'white': '#FFFFFF', 'black': '#000000'}
    c = names.get(c, c).upper()
    if len(c) == 4:
        c = '#' + ''.join(ch * 2 for ch in c[1:])
    a = 'FF' if opacity is None else '%02X' % round(float(opacity) * 255)
    return '#' + a + c[1:]

def circle_d(e):
    cx, cy, r = (float(e.get(k)) for k in ('cx', 'cy', 'r'))
    return (f'M{num(cx - r)},{num(cy)}A{num(r)},{num(r)} 0,1 1,{num(cx + r)},{num(cy)}'
            f'A{num(r)},{num(r)} 0,1 1,{num(cx - r)},{num(cy)}Z')

def shape_d(e):
    tag = e.tag.replace(NS, '')
    if tag == 'path':
        return e.get('d')
    if tag == 'circle':
        return circle_d(e)
    if tag == 'line':
        return f"M{num(e.get('x1'))},{num(e.get('y1'))}L{num(e.get('x2'))},{num(e.get('y2'))}"
    raise ValueError('unsupported ' + tag)

STYLE_KEYS = ('fill', 'stroke', 'stroke-width', 'stroke-linecap', 'stroke-linejoin',
              'fill-rule', 'stroke-opacity', 'fill-opacity')

def convert(src, dst, vw=None, vh=None, tx=0.0, ty=0.0, drop_masked=False):
    root = ET.parse(src).getroot()
    w, h = float(root.get('width')), float(root.get('height'))
    vw = w if vw is None else vw
    vh = h if vh is None else vh
    ids = {e.get('id'): e for e in root.iter() if e.get('id')}
    masks = {e.get('id'): e for e in root.iter(NS + 'mask')}
    out = []

    def attrs(e, inherited):
        st = dict(inherited)
        for k in STYLE_KEYS:
            if e.get(k) is not None:
                st[k] = e.get(k)
        return st

    def path_xml(d, st, indent):
        a = [f'android:pathData="{d}"']
        fc = color(st.get('fill'), st.get('fill-opacity'))
        if fc:
            a.append(f'android:fillColor="{fc}"')
            if st.get('fill-rule') == 'evenodd':
                a.append('android:fillType="evenOdd"')
        sc = color(st.get('stroke'), st.get('stroke-opacity'))
        if sc:
            a.append(f'android:strokeColor="{sc}"')
            a.append(f'android:strokeWidth="{num(st.get("stroke-width", 1))}"')
            if st.get('stroke-linecap') in ('round', 'square'):
                a.append(f'android:strokeLineCap="{st["stroke-linecap"]}"')
            if st.get('stroke-linejoin') in ('round', 'bevel'):
                a.append(f'android:strokeLineJoin="{st["stroke-linejoin"]}"')
        pad = ' ' * indent
        return pad + '<path\n' + '\n'.join(pad + '    ' + x for x in a) + ' />'

    def walk(e, inherited, indent):
        tag = e.tag.replace(NS, '')
        if tag in ('defs', 'mask'):
            return
        st = attrs(e, inherited)
        if tag in ('svg', 'g'):
            for c in e:
                walk(c, st, indent)
            return
        if tag == 'use':
            ref = ids[e.get(XL).lstrip('#')]
            st = attrs(ref, attrs(e, inherited))
            out.append(path_xml(ref.get('d'), st, indent))
            return
        d = shape_d(e)
        m = e.get('mask')
        if m:
            if drop_masked:
                return
            mel = masks[re.match(r'url\(#(.+)\)', m).group(1)]
            child = list(mel)[0]
            if child.tag == NS + 'use':
                clip = ids[child.get(XL).lstrip('#')].get('d')
            else:
                clip = shape_d(child)
            pad = ' ' * indent
            out.append(pad + '<group>')
            out.append(pad + f'    <clip-path android:pathData="{clip}" />')
            out.append(path_xml(d, st, indent + 4))
            out.append(pad + '</group>')
            return
        out.append(path_xml(d, st, indent))

    translated = bool(tx or ty)
    walk(root, {'fill': root.get('fill')}, 8 if translated else 4)
    lines = ['<?xml version="1.0" encoding="utf-8"?>',
             f'<!-- Gerado a partir do SVG exportado do Figma ({os.path.basename(src)}). -->',
             '<vector xmlns:android="http://schemas.android.com/apk/res/android"',
             f'    android:width="{num(vw)}dp"', f'    android:height="{num(vh)}dp"',
             f'    android:viewportWidth="{num(vw)}"', f'    android:viewportHeight="{num(vh)}">']
    if translated:
        lines.append(f'    <group android:translateX="{num(tx)}" android:translateY="{num(ty)}">')
        lines += out
        lines.append('    </group>')
    else:
        lines += out
    lines.append('</vector>')
    with open(dst, 'w', encoding='utf-8', newline='\n') as f:
        f.write('\n'.join(lines) + '\n')

JOBS = [
    ('ic_search', 'home_search.svg', 24, 24, 3.25, 3.25, False),
    ('ic_home', 'home_nav_home.svg', None, None, 0, 0, False),
    ('ic_profile', 'home_nav_profile.svg', None, None, 0, 0, False),
    ('ic_stats', 'home_nav_stats.svg', None, None, 0, 0, False),
    ('ic_stats_filled', 'act_nav_stats.svg', None, None, 0, 0, True),
    ('ic_back', 'wk_back.svg', None, None, 0, 0, False),
    ('ic_chevron_small', 'exp_chevron12.svg', None, None, 0, 0, False),
    ('ic_calendar_chevron', 'act_chevron_left.svg', None, None, 0, 0, False),
    ('ic_play', 'home_play.svg', None, None, 0, 0, False),
    ('ic_play_small', 'wk_play1.svg', None, None, 0, 0, False),
    ('ic_timer', 'wk_time.svg', 24, 24, 3.25, 2.25, False),
    ('ic_flame', 'wk_burn.svg', 24, 24, 3.25, 1.25, False),
    ('ic_water_drop', 'act_water_drop.svg', 19.2857, 20, 2.7083, 1.0417, False),
    ('ic_bottle', 'exp_bottle.svg', 72, 72, 18, 3.75, False),
    ('ic_running', 'exp_run.svg', 72, 72, 6.75, 9.75, False),
    ('shape_water_wave', 'act_water_wave.svg', None, None, 0, 0, False),
    ('shape_challenge_timer', 'ch_ellipse.svg', None, None, 0, 0, False),
]

if __name__ == '__main__':
    assets, dest = sys.argv[1], sys.argv[2]
    for name, src, vw, vh, tx, ty, drop in JOBS:
        convert(os.path.join(assets, src), os.path.join(dest, name + '.xml'), vw, vh, tx, ty, drop)
        print('ok', name)

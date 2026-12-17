"""Draws the icon idea previews. Run: python3 make_previews.py preview.png . (needs Pillow)."""
import math, sys
from PIL import Image, ImageDraw, ImageFont, ImageFilter
import pathlib
FONT=str(pathlib.Path(__file__).resolve().parents[3]/'app/src/main/res/font/bricolage_grotesque.ttf')
S=8  # pixels per icon unit; layer is 108 units
N=108*S
def font(size, weight=800):
    f=ImageFont.truetype(FONT, int(size*S))
    try: f.set_variation_by_axes([weight] + [] )
    except Exception:
        try: f.set_variation_by_name('ExtraBold')
        except Exception: pass
    return f
def hexc(h, a=255): h=h.lstrip('#'); return (int(h[0:2],16),int(h[2:4],16),int(h[4:6],16),a)
PAPER='#FFDCC2'; INK='#2B1610'; ACCENT='#C2410C'; WHITE='#FFFFFF'
APRICOT='#FFB98A'; CORAL='#FF9F8F'; HONEY='#FFD27F'; MINT='#BFE3D0'; ROSE='#C8326B'
def U(v): return int(round(v*S))
def layer(): return Image.new('RGBA',(N,N),(0,0,0,0))
def rotated(img, deg, center):
    return img.rotate(deg, resample=Image.BICUBIC, center=(U(center[0]),U(center[1])))
def dots(d, color, step=6, r=0.45):
    for y in range(0,109,step):
        for x in range(0,109,step):
            d.ellipse([U(x-r),U(y-r),U(x+r),U(y+r)], fill=hexc(color, 70))
def text_center(d, xy, s, f, fill):
    d.text((U(xy[0]),U(xy[1])), s, font=f, fill=hexc(fill), anchor='mm')

# A: the loop
def concept_a():
    bg=layer(); d=ImageDraw.Draw(bg)
    d.rectangle([0,0,N,N], fill=hexc(PAPER)); dots(d,'#5E3D2E')
    d.ellipse([U(64),U(-10),U(124),U(50)], fill=hexc(APRICOT))
    d.ellipse([U(-18),U(70),U(34),U(122)], fill=hexc(CORAL))
    fg=layer(); g=ImageDraw.Draw(fg)
    g.rounded_rectangle([U(29),U(35),U(79),U(73)], radius=U(5), fill=hexc(WHITE))
    rows=['AKLP','FOUR','SITE']; f=font(7.6)
    xs=[36.5,48.5,60.5,72.5]; ys=[43,54,65]
    # loops
    for row,color in ((1,ROSE),(2,ACCENT)):
        y=ys[row]
        g.rounded_rectangle([U(31.5),U(y-4.6),U(77.5),U(y+4.6)], radius=U(4.6), outline=hexc(color), width=U(1.4))
    for r,word in enumerate(rows):
        for c,ch in enumerate(word):
            text_center(g,(xs[c],ys[r]+0.4),ch,f,INK if r else '#8A6B5C')
    fg=rotated(fg,4,(54,54))
    return bg,fg

# B: four stickers with group shapes
def concept_b():
    bg=layer(); d=ImageDraw.Draw(bg)
    d.rectangle([0,0,N,N], fill=hexc(ACCENT))
    d.ellipse([U(70),U(70),U(130),U(130)], fill=hexc('#D4561F'))
    fg=layer()
    cards=[(HONEY,'#9A6A00',-6,(30,30)),(APRICOT,ACCENT,5,(56,30)),(CORAL,'#9C2F2F',4,(30,56)),(MINT,'#2F6B4F',-5,(56,56))]
    shapes=['circle','triangle','square','diamond']
    for (fill,edge,ang,(x,y)),shape in zip(cards,shapes):
        t=layer(); g=ImageDraw.Draw(t)
        g.rounded_rectangle([U(x+1.5),U(y+1.8),U(x+21.5),U(y+21.8)], radius=U(4), fill=hexc(INK))
        g.rounded_rectangle([U(x),U(y),U(x+20),U(y+20)], radius=U(4), fill=hexc(fill))
        cx,cy=x+10,y+10; r=4.2
        if shape=='circle': g.ellipse([U(cx-r),U(cy-r),U(cx+r),U(cy+r)], fill=hexc(INK))
        if shape=='square': g.rounded_rectangle([U(cx-r+0.4),U(cy-r+0.4),U(cx+r-0.4),U(cy+r-0.4)], radius=U(0.8), fill=hexc(INK))
        if shape=='triangle': g.polygon([(U(cx),U(cy-r-0.6)),(U(cx+r+0.6),U(cy+r-0.2)),(U(cx-r-0.6),U(cy+r-0.2))], fill=hexc(INK))
        if shape=='diamond': g.polygon([(U(cx),U(cy-r-0.8)),(U(cx+r+0.2),U(cy)),(U(cx),U(cy+r+0.8)),(U(cx-r-0.2),U(cy))], fill=hexc(INK))
        t=rotated(t,ang,(x+10,y+10)); fg=Image.alpha_composite(fg,t)
    return bg,fg

# C: a big 4 in a hand-drawn loop
def concept_c():
    bg=layer(); d=ImageDraw.Draw(bg)
    d.rectangle([0,0,N,N], fill=hexc(PAPER)); dots(d,'#5E3D2E')
    d.ellipse([U(31),U(32),U(77),U(78)], fill=hexc(HONEY))
    fg=layer(); g=ImageDraw.Draw(fg)
    text_center(g,(54,55.5),'4',font(44),INK)
    loop=layer(); l=ImageDraw.Draw(loop)
    l.ellipse([U(31),U(33),U(77),U(77)], outline=hexc(ROSE), width=U(3))
    loop=loop.resize((N,int(N*1.0))); loop=rotated(loop,-18,(54,55))
    # a second, offset stroke so it reads hand-drawn
    l2=layer(); m=ImageDraw.Draw(l2)
    m.arc([U(29.5),U(31.5),U(78.5),U(76.5)], start=200, end=330, fill=hexc(ROSE), width=U(2.2))
    fg=Image.alpha_composite(fg,loop); fg=Image.alpha_composite(fg,rotated(l2,-18,(54,55)))
    return bg,fg

def mask(shape, size):
    m=Image.new('L',(size,size),0); d=ImageDraw.Draw(m)
    if shape=='circle': d.ellipse([0,0,size-1,size-1], fill=255)
    else: d.rounded_rectangle([0,0,size-1,size-1], radius=int(size*0.28), fill=255)
    return m
def icon(bg,fg,shape,px):
    full=Image.alpha_composite(bg,fg)
    # the visible part of an adaptive icon is the middle 72 of 108 units
    crop=full.crop((U(18),U(18),U(90),U(90))).resize((px,px), Image.LANCZOS)
    out=Image.new('RGBA',(px,px),(0,0,0,0)); out.paste(crop,(0,0),mask(shape,px)); return out

concepts=[('A','The loop',concept_a()),('B','Four stickers',concept_b()),('C','Circled four',concept_c())]
W=1500; H=1050
sheet=Image.new('RGBA',(W,H),hexc('#FFF7F0'))
d=ImageDraw.Draw(sheet)
title=ImageFont.truetype(FONT,44); title.set_variation_by_axes([800])
body=ImageFont.truetype(FONT,26); body.set_variation_by_axes([500])
d.text((60,40),'FourSite icon ideas: first drafts to pick from',font=title,fill=hexc(INK))
d.text((60,100),'Each one at launcher size in a round and a rounded-square mask, on a light and a dark home screen.',font=body,fill=hexc('#5E3D2E'))
for i,(letter,name,(bg,fg)) in enumerate(concepts):
    x0=60+i*470; y0=170
    d.rounded_rectangle([x0,y0,x0+430,y0+330], radius=28, fill=hexc('#F3E4D8'))
    d.rounded_rectangle([x0,y0+350,x0+430,y0+680], radius=28, fill=hexc('#1E1A1D'))
    for j,shape in enumerate(('circle','square')):
        ic=icon(bg,fg,shape,170)
        sheet.alpha_composite(ic,(x0+35+j*195,y0+55))
        sheet.alpha_composite(ic,(x0+35+j*195,y0+405))
    small=icon(bg,fg,'circle',72)
    sheet.alpha_composite(small,(x0+35,y0+245)); sheet.alpha_composite(small,(x0+35,y0+595))
    d.text((x0+125,y0+265),'actual size, about 48 dp',font=body,fill=hexc('#5E3D2E'))
    d.text((x0+125,y0+615),'actual size, about 48 dp',font=body,fill=hexc('#E6D6CA'))
    d.text((x0,y0+710),f'{letter}. {name}',font=title,fill=hexc(INK))
notes={'A':'The grid card, with FOUR and SITE\nlooped like found words.','B':'Four solved-group stickers, each\nwith its accessibility shape.','C':'A bold 4 circled by hand,\non honey and peach paper.'}
for i,(letter,_,_) in enumerate(concepts):
    d.multiline_text((60+i*470,170+775),notes[letter],font=body,fill=hexc('#5E3D2E'),spacing=8)
sheet.convert('RGB').save(sys.argv[1])
for letter,name,(bg,fg) in concepts:
    icon(bg,fg,'circle',512).save(f'{sys.argv[2]}/concept-{letter.lower()}.png')

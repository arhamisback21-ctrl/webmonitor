from PIL import Image, ImageDraw, ImageFont
from pathlib import Path

out = Path(__file__).parent / "modrinth-assets"
out.mkdir(exist_ok=True)
navy=(13,20,31); cyan=(50,224,220); white=(240,248,252); muted=(152,177,196)

def font(n,b=False):
    p=r"C:\Windows\Fonts\segoeuib.ttf" if b else r"C:\Windows\Fonts\segoeui.ttf"
    try: return ImageFont.truetype(p,n)
    except OSError: return ImageFont.load_default()

def monitor(d, box):
    x0,y0,x1,y1=box; w=x1-x0; h=y1-y0
    d.rounded_rectangle(box,radius=int(w*.12),fill=(31,45,61),outline=(70,95,117),width=max(2,int(w*.02)))
    q=int(w*.105); a,b,c,e=x0+q,y0+q,x1-q,y1-int(h*.28)
    d.rounded_rectangle((a,b,c,e),radius=int(w*.06),fill=(5,14,23),outline=(80,112,130),width=max(2,int(w*.018)))
    hh=int((e-b)*.17)
    d.rounded_rectangle((a+3,b+3,c-3,b+hh),radius=max(2,int(w*.03)),fill=(25,42,56))
    dot=max(2,int(w*.018))
    for i,col in enumerate([(255,102,113),(252,195,86),cyan]):
        cx=a+int(w*.07)+i*dot*2; cy=b+int(hh*.5)
        d.ellipse((cx-dot,cy-dot,cx+dot,cy+dot),fill=col)
    top=b+hh+int(h*.025); bot=e-int(h*.035)
    d.rounded_rectangle((a+int(w*.07),top,c-int(w*.07),bot),radius=int(w*.03),fill=(14,31,44))
    l=a+int(w*.11); r=c-int(w*.11); t=top+int((bot-top)*.32); z=bot-int((bot-top)*.23)
    d.rounded_rectangle((l,t,r,z),radius=max(2,int(w*.025)),fill=(20,73,91))
    d.polygon([(l,z),(l+int((r-l)*.28),t+int((z-t)*.42)),(l+int((r-l)*.51),z-int((z-t)*.45)),(l+int((r-l)*.71),t+int((z-t)*.24)),(r,z)],fill=(32,139,145))
    d.ellipse((l+int((r-l)*.7),t+int((z-t)*.13),l+int((r-l)*.84),t+int((z-t)*.35)),fill=(104,226,204))
    yy=bot-int(h*.105)
    d.rounded_rectangle((a+int(w*.12),yy,a+int(w*.53),yy+max(2,int(h*.018))),radius=5,fill=(159,189,204))
    d.rounded_rectangle((a+int(w*.12),yy+int(h*.045),a+int(w*.72),yy+int(h*.058)),radius=5,fill=(73,104,125))
    neck=y1-int(h*.235)
    d.polygon([(x0+int(w*.39),e-int(h*.01)),(x0+int(w*.61),e-int(h*.01)),(x0+int(w*.57),neck+int(h*.075)),(x0+int(w*.43),neck+int(h*.075))],fill=(93,116,133))
    d.rounded_rectangle((x0+int(w*.27),neck+int(h*.055),x0+int(w*.73),y1-int(h*.09)),radius=int(w*.04),fill=(53,72,90))
    d.line((x0+int(w*.34),y1-int(h*.12),x0+int(w*.66),y1-int(h*.12)),fill=(85,113,133),width=max(2,int(w*.012)))

im=Image.new("RGB",(512,512),navy); d=ImageDraw.Draw(im)
d.rounded_rectangle((28,28,484,484),radius=104,fill=(17,28,42),outline=(44,68,86),width=4)
monitor(d,(112,72,400,388)); d.rounded_rectangle((176,422,336,438),radius=8,fill=cyan)
im.save(out/"webmonitor-icon.png",optimize=True)

W,H=1920,1080; im=Image.new("RGB",(W,H)); px=im.load()
for y in range(H):
    t=y/H; col=tuple(int(navy[i]*(1-t)+(17,32,47)[i]*t) for i in range(3))
    for x in range(W): px[x,y]=col
d=ImageDraw.Draw(im)
for x in range(60,W,96): d.line((x,0,x,H),fill=(20,32,45),width=1)
for y in range(46,H,96): d.line((0,y,W,y),fill=(20,32,45),width=1)
d.rounded_rectangle((110,112,410,153),radius=20,fill=(24,48,59),outline=(43,94,105),width=2)
d.ellipse((132,125,149,142),fill=cyan); d.text((165,118),"FABRIC MOD  •  1.21.11",font=font(20,True),fill=(181,220,226))
d.text((108,224),"WEB",font=font(91,True),fill=white); d.text((108,322),"MONITOR",font=font(91,True),fill=cyan)
d.text((114,459),"Your browser, built into",font=font(32),fill=(191,207,218)); d.text((114,506),"a screen in your world.",font=font(32),fill=(191,207,218))
for label,x in [("LIVE WEB PAGES",114),("MOUSE + KEYBOARD",378),("1×1 TO 100×100",710)]:
    tw=d.textbbox((0,0),label,font=font(18,True))[2]
    d.rounded_rectangle((x,601,x+tw+34,650),radius=18,fill=(22,37,51),outline=(47,70,89),width=2)
    d.text((x+17,614),label,font=font(18,True),fill=(177,203,216))
for r in (360,320,285): d.ellipse((1150-r,490-r,1150+r,490+r),fill=(17,39,53))
monitor(d,(895,151,1616,888))
for x,y,s,c in [(1638,250,25,cyan),(1702,330,15,(69,140,164)),(1660,707,20,(73,131,151)),(844,794,18,(72,127,148)),(1710,800,12,cyan)]:
    d.rounded_rectangle((x,y,x+s,y+s),radius=5,fill=c)
d.line((110,950,1810,950),fill=(47,64,80),width=2)
d.text((114,982),"OPEN A SITE  •  CLICK, SCROLL, TYPE",font=font(21,True),fill=muted)
d.text((1510,980),"WEBMONITOR",font=font(22,True),fill=(105,139,159))
im.save(out/"webmonitor-gallery.png",optimize=True)

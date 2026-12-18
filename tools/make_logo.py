import zlib, struct, sys, math
W=H=80
px=[[None]*W for _ in range(H)]
def hexc(h): h=h.lstrip('#'); return (int(h[0:2],16),int(h[2:4],16),int(h[4:6],16),255)
def put(x,y,c):
    if 0<=x<W and 0<=y<H: px[y][x]=c
BG1,BG2=hexc('#2b4a3a'),hexc('#1f3a2d')
for y in range(H):
    for x in range(W):
        d=math.hypot(x-39.5,y-39.5)
        px[y][x]=BG1 if d<34 else BG2
# frame ring
for y in range(H):
    for x in range(W):
        d=math.hypot(x-39.5,y-39.5)
        if 34<=d<36: px[y][x]=hexc('#6b8f4e')
def ellipse(cx,cy,rx,ry,fill,outline=None):
    for y in range(int(cy-ry)-1,int(cy+ry)+2):
        for x in range(int(cx-rx)-1,int(cx+rx)+2):
            v=((x+.5-cx)/rx)**2+((y+.5-cy)/ry)**2
            if v<=1:
                put(x,y,fill)
                if outline and v>0.80: put(x,y,outline)
def rect(x0,y0,x1,y1,c):
    for y in range(y0,y1+1):
        for x in range(x0,x1+1): put(x,y,c)
STONE,STONE_D,STONE_L,OUT=hexc('#9a958c'),hexc('#6e6a63'),hexc('#bdb8ae'),hexc('#3d3a36')
# lower millstone: side band + top
def disc(cx,top,rx,ry,h):
    for y in range(top, top+h):
        ellipse(cx,y+ry,rx,ry,STONE_D)
    ellipse(cx,top+h+ry-1,rx,ry,STONE_D,OUT)
    ellipse(cx,top+ry,rx,ry,STONE,OUT)
    ellipse(cx,top+ry,rx-4,ry-2,STONE_L)
    ellipse(cx,top+ry,rx-7,ry-3.5,STONE)
disc(36,44,22,8,7)
disc(36,30,22,8,7)
# grooves on top stone (radial)
for a in range(0,360,45):
    r=math.radians(a)
    for t in range(6,18):
        x=36+math.cos(r)*t; y=38+math.sin(r)*t*0.36
        put(int(x),int(y),STONE_D)
# central axle (bronze)
BR,BR_D,BR_L=hexc('#b07a3a'),hexc('#7a4f22'),hexc('#e0a85c')
rect(34,18,38,37,BR); rect(34,18,34,37,BR_L); rect(38,18,38,37,BR_D)
ellipse(36,18,2.6,1.4,BR_L,BR_D)
# flour pile bottom-left
FL,FL_D=hexc('#f1e7cf'),hexc('#cdbf9f')
for y in range(58,68):
    w=int((y-56)*1.6)
    for x in range(20-w,20+w+1):
        put(x,y,FL if (x+y)%7 else FL_D)
for x in range(4,37): 
    if px[68][x]==FL or px[67][x]==FL: pass
# wheat ear, right side
G,G_D,STEM=hexc('#e2b13c'),hexc('#a87a1c'),hexc('#c9a24a')
for y in range(26,70): put(64,y,STEM)
for i,y in enumerate(range(20,46,4)):
    for dx,side in ((-1,-1),(1,1)):
        for k in range(4):
            put(64+side*(1+k//2), y+k, G if k<3 else G_D)
            put(64+side*(2+k//2), y+k+1, G_D)
put(64,18,G); put(64,19,G)
# leaf (freshness)
LF,LF_D=hexc('#7fc15a'),hexc('#4d8a34')
for k in range(9):
    put(65+k,56-k//2,LF); put(65+k,57-k//2,LF_D if k>5 else LF)
out=[]
S=int(sys.argv[2]) if len(sys.argv)>2 else 5
for y in range(H):
    for _ in range(S):
        row=b'\x00'+b''.join(bytes(px[y][x])*S for x in range(W))
        out.append(row)
raw=b''.join(out)
def chunk(t,d): return struct.pack('>I',len(d))+t+d+struct.pack('>I',zlib.crc32(t+d)&0xffffffff)
png=b'\x89PNG\r\n\x1a\n'+chunk(b'IHDR',struct.pack('>IIBBBBB',W*S,H*S,8,6,0,0,0))+chunk(b'IDAT',zlib.compress(raw,9))+chunk(b'IEND',b'')
open(sys.argv[1],'wb').write(png)

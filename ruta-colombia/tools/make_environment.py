#!/usr/bin/env python3
"""Original analytic sky, linear Radiance RGBE. No external art dependencies."""
import math
from pathlib import Path
out=Path(__file__).resolve().parents[1]/'build/lighting/andes.hdr'
out.parent.mkdir(parents=True,exist_ok=True)
w,h=1024,512
with out.open('wb') as f:
    f.write(f'#?RADIANCE\nFORMAT=32-bit_rle_rgbe\n\n-Y {h} +X {w}\n'.encode())
    for y in range(h):
        v=(y+.5)/h
        # Uncompressed old RGBE scanlines are supported by cmgen's Radiance reader.
        for x in range(w):
            horizon=math.exp(-((v-.5)/.16)**2)
            cloud=max(0,math.sin(x*.018+math.sin(y*.04))*math.cos(y*.07+x*.003))**3
            if v<.5:
                rgb=[.14+.43*horizon,.29+.36*horizon,.55+.19*horizon]
                cloud*=math.sin(v*math.pi*2)**2*.23
                rgb=[c+cloud for c in rgb]
            else:
                rgb=[.16+.16*horizon,.18+.17*horizon,.10+.20*horizon]
            m=max(rgb)
            mantissa,exponent=math.frexp(m)
            scale=mantissa*256/m
            f.write(bytes([min(255,int(c*scale)) for c in rgb]+[exponent+128]))
print(out)

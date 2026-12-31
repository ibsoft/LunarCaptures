"""Synthetic test-only spatial pattern; never shipped in the production APK."""
from pathlib import Path
import math, subprocess, tempfile
root=Path(__file__).resolve().parents[1]
with tempfile.TemporaryDirectory() as folder:
    base=[]
    for y in range(64):
        for x in range(64):
            r=math.hypot(x-32,y-32)
            base.append(20 if r>27 else max(20,min(230,int(120+40*math.sin(x*.8)*math.cos(y*.55)+30*math.cos(r*.6)))))
    blur=[]
    weights=[1,4,6,4,1]
    for y in range(64):
        for x in range(64):
            blur.append(round(sum(weights[j+2]*weights[i+2]*base[max(0,min(63,y+j))*64+max(0,min(63,x+i))] for j in range(-2,3) for i in range(-2,3))/256))
    for n in range(12):
        Path(folder,f'{n:02d}.pgm').write_bytes(b'P5\n64 64\n255\n'+bytes(base if n<6 else blur))
    subprocess.run(['ffmpeg','-hide_banner','-loglevel','error','-y','-framerate','6','-i',folder+'/%02d.pgm','-c:v','libx264','-pix_fmt','yuv420p','-profile:v','high','-crf','10','-bf','2',str(root/'app/src/androidTest/assets/quality-fixture.mp4')],check=True)

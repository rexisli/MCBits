from pathlib import Path
import numpy as np
from PIL import Image, ImageFilter
rng=np.random.default_rng(731)
n=1024
y,x=np.mgrid[-1.1:1.1:1024j,-1.1:1.1:1024j]
r=x*x+y*y
z=np.sqrt(np.maximum(0,1-r))
def noise(size):
    return np.asarray(Image.fromarray(rng.standard_normal((size,size)).astype('f')).resize((n,n),Image.Resampling.BICUBIC))
def fbm(size):
    return sum(noise(size*2**i)*.68**i for i in range(6))
h=fbm(7)
c=fbm(14)+.48*np.sin(y*46+x*7+noise(6))
land=np.where((h>1.6)[...,None],[167,145,100],[68,119,83])
base=np.where((h>.3)[...,None],land,np.where((h>.12)[...,None],[38,148,178],[19,65,130]))
base=np.where((abs(y)>.86+.035*h)[...,None],[220,236,255],base)
cloud=np.clip((c-.45)*.52,0,.92)[...,None]
light=np.clip(.46*z-.55*x-.6*y+.2,.09,1)[...,None]
rgb=(base*(1-cloud)+cloud*255)*light+(1-z[...,None])**3*[69,125,194]
a=np.exp(-np.maximum(0,r-1)*36)*255
out=Path('src/main/resources/assets/mcbits/textures/environment/overworld.png')
out.parent.mkdir(parents=True,exist_ok=True)
Image.fromarray(np.clip(np.dstack((rgb,a)),0,255).astype('uint8')).filter(ImageFilter.GaussianBlur(3)).save(out)

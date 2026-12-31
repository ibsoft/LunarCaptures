"""Independent test verification; Astropy/Numpy are host-only, not app dependencies."""
from pathlib import Path
import sys
import numpy as np
from astropy.io import fits
paths=[Path(p) for p in sys.argv[1:]] or [Path(__file__).resolve().parents[1]/'app/build/test-fixtures/float-master.fits']
for path in paths:
    with fits.open(path) as hdus:
        hdus.verify('exception')
        image=hdus[0]
        assert image.header['BITPIX']==-32 and image.header['NAXIS']==2
        assert np.isfinite(image.data).all()
        assert image.header['NCOMBINE']>=2
        if path.name=='float-master.fits':
            np.testing.assert_array_equal(image.data,np.array([[1.25,2.5,3.75],[.125,127.5,255]],dtype=np.float32))
        print(f'{path.name}: valid float FITS, {image.data.shape}, {image.data.dtype}, {image.header["NCOMBINE"]} frames')

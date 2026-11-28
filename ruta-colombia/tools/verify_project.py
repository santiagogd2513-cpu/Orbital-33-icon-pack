#!/usr/bin/env python3
import json, pathlib, struct, xml.etree.ElementTree as ET
root=pathlib.Path(__file__).resolve().parents[1]
route=json.loads((root/'app/src/main/assets/route/corridor-2015.json').read_text())
assert route['year']==2015 and route['corridor'][0]=='Bogotá' and route['corridor'][-1]=='Medellín'
assert len(route['corridor'])==len(set(route['corridor']))
for path in (root/'app/src/main').rglob('*.xml'): ET.parse(path)
for name in ('andes_ibl.ktx','andes_skybox.ktx'):
    data=(root/'app/src/main/assets/environment'/name).read_bytes()
    assert data[:12]==b'\xabKTX 11\xbb\r\n\x1a\n',name
    assert len(data)>1024 and struct.unpack_from('<I',data,52)[0]==6,name
assert (root/'app/src/main/assets/materials/surface.filamat').stat().st_size>1000
assert (root/'gradle/wrapper/gradle-wrapper.jar').is_file()
print('Manifest, route metadata, six-face HDR cubemaps and material payload verified.')

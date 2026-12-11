from pathlib import Path
from zipfile import ZipFile
import struct,sys
apk=Path(sys.argv[1])
with ZipFile(apk) as z:
 assert z.testzip() is None
 names=set(z.namelist())
 assert 'AndroidManifest.xml' in names and 'classes.dex' in names
 natives=[n for n in names if n.startswith('lib/') and n.endswith('.so')]
 assert natives and all(n.startswith('lib/arm64-v8a/') for n in natives), 'Unexpected APK ABI'
 for name in ('lib/arm64-v8a/libfcl.so','lib/arm64-v8a/libpojavexec.so'):
  assert name in names, name
  with z.open(name) as f: header=f.read(20)
  assert header[0:5]==b'\x7fELF\x02' and struct.unpack('<H',header[18:20])[0]==183
 for java in (8,17,21,25):
  base=f'assets/app_runtime/java/jre{java}/'
  assert {base+'bin-arm64.tar.xz',base+'universal.tar.xz',base+'version'}<=names, f'Java {java} runtime'
 assert not any('bin-x86' in n or 'bin-arm.tar.xz' in n for n in names)
 print(f'APK integrity, {len(natives)} ARM64 native libraries, and Java 8/17/21/25 verified')

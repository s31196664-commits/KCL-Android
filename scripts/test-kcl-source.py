from pathlib import Path
import re
from xml.etree import ElementTree as X
p=Path(__file__).resolve().parents[1]
m=p/'FCL/src/main'
android='{http://schemas.android.com/apk/res/android}'
def xml(relative):return X.parse(m/relative)
manifest=xml('AndroidManifest.xml')
app=manifest.getroot().find('application')
g=(p/'FCL/build.gradle.kts').read_text(encoding='utf-8')
assert 'applicationId = "com.kcl.launcher"' in g, 'Independently installable KCL package ID'
assert 'versionCode = 101' in g and 'versionName = "1.0.1"' in g
assert (xml('res/values/strings.xml').getroot().find("string[@name='app_name']").text=='KCL'), 'KCL label'
assert app.attrib[android+'icon']=='@mipmap/ic_launcher','KCL launcher icon wired'
path=(m/'java/com/tungsten/fclauncher/utils/FCLPath.java').read_text(encoding='utf-8')
assert '/KCL/.minecraft' in path and '/FCL/' not in path,'Game storage remains separate from upstream'
main=xml('res/layout/activity_main.xml')
for name in ('home','manage','download','controller','setting','account','version_card','start','ui_layout'):
 assert any(e.attrib.get(android+'id')=='@+id/'+name for e in main.iter()),'Missing launcher action: '+name
order = list(main.getroot())
backdrop = next(i for i,e in enumerate(order) if e.tag.endswith('KclLandscapeView'))
assert backdrop < next(i for i,e in enumerate(order) if e.get(android+'id') == '@+id/right_menu')
for name in ('kcl_glass_panel', 'kcl_glass_rail'):
    gradient = next(xml(f'res/drawable/{name}.xml').iter('gradient'))
    assert all(int(gradient.attrib[android + stop][1:3],16) < 128
               for stop in ('startColor','centerColor','endColor')), f'{name} tint hides the backdrop'
code=(m/'java/com/tungsten/fcl/activity/MainActivity.kt').read_text(encoding='utf-8')
assert 'checkVulkanThenLaunch(selectedProfile, versionId)' in code,'Native launch chain retained'
assert 'QuarkPromo.interceptLaunch' not in code and 'UpdateChecker.getInstance().checkAuto' not in code,'KCL does not invoke upstream promotion or updater at launch'
assert (p/'LICENSE').is_file(), 'Upstream GPL retained'
old_brand = re.compile(r'\b(?:FCL(?:-Team)?|HMCL(?:Core)?)\b|Fold\s+Craft(?:\s+Launcher)?|FoldCraftLauncher|ফোল্ড ক্রাফট|فولد کرفت لانچر', re.I)
for resource in (m/'res').glob('values*/*.xml'):
    for string in X.parse(resource).getroot().iter('string'):
        assert not old_brand.search(''.join(string.itertext())), (resource, string.attrib['name'])
for document in (m/'assets/legal').glob('*/*.txt'):
    assert not old_brand.search(document.read_text(encoding='utf-8')), document
assert not (m/'java/com/tungsten/fcl/upgrade/UpdateChecker.java').exists()
assert 'docs.hmcl.net' not in (m/'java/com/tungsten/fcl/ui/multiplayer/MultiplayerUI.java').read_text(encoding='utf-8')
runtime = (m/'java/com/tungsten/fcl/util/RuntimeUtils.java').read_text(encoding='utf-8')
assert runtime.index('patchJava(context, targetDir)') < runtime.index('FileUtils.writeText(new File(targetDir, "version"), version)')
assert 'COPY_BUFFER_SIZE = 64 * 1024' in runtime
fragment = (m/'java/com/tungsten/fcl/fragment/RuntimeFragment.kt').read_text(encoding='utf-8')
assert 'limitedParallelism(2)' in fragment and 'finishInstallBatch' in fragment
splash = (m/'java/com/tungsten/fcl/activity/SplashActivity.kt').read_text(encoding='utf-8')
assert 'cleanDirectoryQuietly' not in splash
assert not any('com.tungsten.KCL' in f.read_text(encoding='utf-8')
               for f in (m/'java/com/tungsten/fcl').rglob('*')
               if f.suffix in {'.java', '.kt'}), 'JNI and Java namespace are not launcher branding'
print('KCL Android source checks passed')

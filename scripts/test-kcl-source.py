from pathlib import Path
from xml.etree import ElementTree as X
p=Path(__file__).resolve().parents[1]
m=p/'FCL/src/main'
android='{http://schemas.android.com/apk/res/android}'
def xml(relative):return X.parse(m/relative)
manifest=xml('AndroidManifest.xml')
app=manifest.getroot().find('application')
g=(p/'FCL/build.gradle.kts').read_text(encoding='utf-8')
assert 'applicationId = "com.kcl.launcher"' in g, 'Independently installable KCL package ID'
assert (xml('res/values/strings.xml').getroot().find("string[@name='app_name']").text=='KCL'), 'KCL label'
assert app.attrib[android+'icon']=='@mipmap/ic_launcher','KCL launcher icon wired'
path=(m/'java/com/tungsten/fclauncher/utils/FCLPath.java').read_text(encoding='utf-8')
assert '/KCL/.minecraft' in path and '/FCL/' not in path,'Game storage remains separate from upstream'
main=xml('res/layout/activity_main.xml')
for name in ('home','manage','download','controller','setting','account','version_card','start','ui_layout'):
 assert any(e.attrib.get(android+'id')=='@+id/'+name for e in main.iter()),'Missing launcher action: '+name
assert any(e.tag.endswith('KclLandscapeView') for e in xml('res/layout/ui_main.xml').iter()),'New native home panel'
code=(m/'java/com/tungsten/fcl/activity/MainActivity.kt').read_text(encoding='utf-8')
assert 'checkVulkanThenLaunch(selectedProfile, versionId)' in code,'Native launch chain retained'
assert 'QuarkPromo.interceptLaunch' not in code and 'UpdateChecker.getInstance().checkAuto' not in code,'KCL does not invoke upstream promotion or updater at launch'
assert (p/'LICENSE').is_file(), 'Upstream GPL retained'
print('KCL Android source checks passed')

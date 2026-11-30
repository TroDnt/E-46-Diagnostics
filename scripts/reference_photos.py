import pathlib, urllib.request, urllib.parse, html.parser, io, json
from PIL import Image
entries=json.loads("[[\"cabin\",\"салонный фильтр\",\"https://bmwrepairguide.com/bmw-e46-cabin-filter-replacement-2006-2013-3-series-all-models/\",[[\"locate the filter housing\",\"Расположение салонного фильтра\"],[\"remove cabin filter cover\",\"Снятие крышки\"]]],[\"fuel\",\"топливный фильтр\",\"https://bmwrepairguide.com/bmw-e46-fuel-filter-replacement/\",[[\"remove the filter cover\",\"Доступ к топливному фильтру\"],[\"install the mounting bracket\",\"Крепление фильтра\"]]],[\"injector\",\"топливная система\",\"https://bmwrepairguide.com/bmw-e46-fuel-injector-replacement/\",[[\"fuel rail mounting bolts can now be accessed\",\"Топливная рампа\"],[\"line up with the holes in the fuel rail\",\"Установка форсунок\"]]],[\"spark\",\"свечи|порядок цилиндров|пропуски зажигания\",\"https://bmwrepairguide.com/bmw-3-series-e46-tune-up/\",[[\"remove the spark plugs\",\"Свеча в головке блока\"],[\"remove the right engine cover\",\"Доступ к свечам\"]]],[\"intake\",\"бедная смесь|богатая смесь|электронная заслонка\",\"https://bmwrepairguide.com/e46-intake-manifold-gasket-repair/\",[[\"remove the engine cover caps\",\"Доступ к впускной системе\"]]]]")
out=pathlib.Path('app/src/main/assets/reference_photos')
out.mkdir(parents=True,exist_ok=True)
manifest=[]
def get(url,ref):
    with urllib.request.urlopen(urllib.request.Request(url,headers={'User-Agent':'Mozilla/5.0','Referer':ref}),timeout=15) as r:
        return r.read(8000000)
class Parser(html.parser.HTMLParser):
    def __init__(self):
        super().__init__(); self.images=[]
    def handle_starttag(self,tag,attrs):
        if tag=='img': self.images.append(dict(attrs))
entries.extend([
 ['cooling','охлаждение|термостат','https://www.rmeuropean.com/bmw-e46-cooling-system-overhaul',[
 ['expansion tank','Расширительный бачок'],['thermostat','Термостат'],['water pump','Водяной насос']]],
 ['belt','ремни и ролики','https://www.e46zone.com/forum/topic/46042-water-pump-replacement-m54-engine/',[
 ['20130522_163107','Доступ к приводу ремней'],['5c43c613','Натяжители приводных ремней']]],
 ['bleed','охлаждение — объём','https://www.e46zone.com/forum/topic/46042-water-pump-replacement-m54-engine/',[
 ['fsg_zps02af58de','Винт удаления воздуха'],['coolant_zpsd464c8ce','Слив охлаждающей жидкости']]]
])
entries.extend([
 ['disa','заслонка резонансного впуска','https://bmwrepairguide.com/bmw-e46-rough-idle-repair/',[['remove the electrical connector from the disa valve','Разъём DISA'],['remove the disa valve from the intake manifold','Снятие DISA']]],
 ['idle','клапан холостого хода','https://bmwrepairguide.com/bmw-e46-rough-idle-repair/',[['remove the intake boot from the idle control valve','Патрубок клапана холостого хода'],['remove the idle control valve from the engine','Снятый клапан']]],
 ['maf','расходомер воздуха','https://bmwrepairguide.com/bmw-e46-rough-idle-repair/',[['disconnect the mass air flow sensor','Разъём расходомера']]],
 ['throttle','электронная заслонка','https://bmwrepairguide.com/bmw-e46-rough-idle-repair/',[['disconnect the throttle body electrical connector','Разъём дроссельной заслонки'],['remove the lower throttle body mounting bolt','Крепление дроссельной заслонки']]],
 ['airbox','воздушный фильтр','https://bmwrepairguide.com/bmw-e46-rough-idle-repair/',[['remove the intake muffler (air box) mounting bolts','Крепление корпуса воздушного фильтра'],['remove the intake muffler (air box) from the engine compartment','Снятие корпуса воздушного фильтра']]]
])
entries.extend([
 ['headlamp','ближний и дальний','https://www.bmwman.ru/en/3er/E46_g/electrics/device/lampochki-naruzhnyh-svetovyh-priborov-zamena',[
 ['disconnect the electrical wiring connector from the back of the cartridge','Разъём галогенной лампы'],['squeeze the latches','Извлечение патрона']]],
 ['fog','противотуманки','https://www.bmwman.ru/en/3er/E46_g/electrics/device/lampochki-naruzhnyh-svetovyh-priborov-zamena',[
 ['starting from the inner corner','Демонтаж противотуманной фары седана'],['the lamp and the socket form a single whole','Лампа с патроном']]],
 ['turn','указатели поворота','https://www.bmwman.ru/en/3er/E46/electrics/light/zamena-lamp-nakalivaniya-naruzhnogo-osvescheniya',[
 ['remove the forward turn signal','Снятие переднего поворотника: дорестайлинг'],['side direction indicator','Боковой повторитель']]],
])
for key,topics,url,picks in entries:
    try:
        p=Parser(); p.feed(get(url,url).decode('utf-8',errors='replace'))
        for n,(needle,caption) in enumerate(picks):
            for a in p.images:
                if needle not in (a.get('alt','')+' '+a.get('src','')).lower(): continue
                try:
                    src=urllib.parse.urljoin(url,a.get('data-src') or a.get('data-lazy-src') or a['src'])
                    im=Image.open(io.BytesIO(get(src,url))).convert('RGB')
                    if min(im.size)<240: continue
                    im.thumbnail((1400,1400))
                    name=f'{key}_{n}.jpg'; im.save(out/name,quality=88)
                    manifest.append([topics,name,caption,url]); print('Verified',name,src); break
                except Exception as e: print('Image error',e)
    except Exception as e: print('Page error',url,e)
# Exact 320i M54 alternator service page; accept only decoded service images.
url='https://charm.li/BMW/2002/320i%20%28E46%29%20%28CANADA%29%20L6-2.2L%20M54/Repair%20and%20Diagnosis/Starting%20and%20Charging/Charging%20System/Alternator/Service%20and%20Repair/'
try:
    p=Parser(); p.feed(get(url,url).decode('utf-8',errors='replace'))
    count=0
    for a in p.images:
        src=urllib.parse.urljoin(url,a.get('data-src') or a.get('src',''))
        if not src.startswith('https://charm.li/') or any(x in src.lower() for x in ('logo','icon','bullet','arrow')): continue
        try:
            im=Image.open(io.BytesIO(get(src,url))).convert('RGB')
            if min(im.size)<240: continue
            im.thumbnail((1400,1400))
            name=f'alternator_{count}.jpg'; im.save(out/name,quality=88)
            manifest.append(['зарядка',name,'Генератор M54 — сервисная иллюстрация',url])
            count+=1
            if count>=3: break
        except Exception as e: print('Alternator image error',e)
except Exception as e: print('Alternator source error',e)
(out/'manifest.json').write_text(json.dumps(manifest,ensure_ascii=False),encoding='utf-8')
print('Verified photographs:',len(manifest))

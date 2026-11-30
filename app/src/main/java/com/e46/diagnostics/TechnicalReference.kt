package com.e46.diagnostics
import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.widget.*
import android.text.TextWatcher
import android.text.Editable
import android.net.Uri

class TechnicalReference(private val activity:Activity) {
 private data class Article(val title:String,val keys:String,val body:String)
 private val articles=listOf(
 Article("ТО • Заправочные объёмы","литры масло антифриз бак омыватель","Двигатель — 6,5 л с фильтром.\nОхлаждение — 8,4 л.\nМКПП Getrag S5D 250G — около 1,0 л при замене, 1,1 л первоначально.\nРедуктор 168K — около 0,9 л, 188K — около 1,0 л при первичной заправке. Сверить тип корпуса.\nБак — 63 л, включая резерв около 8 л.\nОмыватель — около 5,3 л по руководству BMW, зависит от комплектации."),
 Article("ТО • Масло заднего редуктора","редуктор дифференциал SAF-XO 75W90","Объём: 168K — около 0,9 л; 188K — около 1,0 л. Не определять тип только по двигателю.\nМасло: для штатного открытого редуктора спецификация BMW SAF-XO, синтетическое 75W-90 GL-5 с соответствием допуску.\nАвтомобиль горизонтально на подъёмнике или опорах. Сначала убедиться, что заливная пробка откручивается. Затем слить масло через нижнюю пробку, заменить уплотнения по исполнению, заправить до нижней кромки заливного отверстия. Проверить герметичность."),
 Article("ТО • Масло механической коробки","МКПП Getrag S5D 250G MTF LT2","Штатная коробка по каталогу 2001 года — S5D 250G. При замене около 1,0 л; первоначальная заправка 1,1 л. Спецификация MTF-LT-2 по актуальному каталогу BMW; сверить наклейку коробки.\nНа горизонтально установленной машине сначала открыть заливную пробку, потом сливную. После слива и установки пробки заполнить до нижней кромки заливного отверстия. Не использовать масло редуктора вместо MTF."),
 Article("ТО • Жидкость ГУР","гидроусилитель ATF Dexron III","Проверить надпись на крышке бачка: для штатной системы ATF — жидкость Dexron III соответствующей спецификации. Не смешивать с CHF. Точный объём зависит от способа замены; для частичного обновления измерять откачанное количество. Не запускать насос без жидкости. Осмотреть шланги и бачок на течи."),
 Article("ТО • Тормозная жидкость","DOT4 тормоза сцепление","Спецификация DOT 4, менять каждые два года по регламенту BMW. Для обслуживания обычно готовят 1 л, при необходимости больше. Общий бачок питает тормоза и гидропривод сцепления. Не допускать опустошения бачка; при попадании воздуха в DSC может потребоваться диагностическая прокачка. После работ проверить педаль и герметичность до движения."),
 Article("ТО • Ремни и ролики","ремень генератора кондиционера натяжитель","Два отдельных привода: основной вращает генератор, помпу и насос ГУР; отдельный — компрессор кондиционера. Перед снятием сфотографировать трассу. Тип натяжителя и длину ремня сверить по VIN. При снятом ремне проверить ролики на люфт и шум. Не запускать мотор без основного ремня."),

 Article("ТО • Воздушный фильтр","воздушный фильтр 13721730449","Где находится: чёрный короб рядом с расходомером под капотом.\n\nЧто купить: BMW 13721730449 (сверить VIN).\n\nЗамена: заглушить мотор, освободить воздуховод и фиксаторы крышки. При необходимости отсоединить разъём расходомера при выключенном зажигании. Поднять крышку, вынуть фильтр, очистить короб от мусора, установить новый элемент без перекоса уплотнения. Собрать и проверить соединения."),
 Article("ТО • Салонный фильтр","салонный микрофильтр печка 64319257504","Где находится: под капотом у основания лобового стекла.\n\nЧто купить: BMW 64319257504 (сверить VIN).\n\nЗамена: повернуть три фиксатора крышки, снять крышку, вынуть элемент, удалить листья. Установить новый фильтр по маркировке направления потока и закрыть крышку."),
 Article("ТО • Топливный фильтр","бензин топливный фильтр регулятор","Где находится: снизу автомобиля под защитой в районе водительского сиденья.\n\nВажно: в 2001 году менялось исполнение фильтра (граница май/июнь по каталогу MANN). Подбирать строго по VIN.\n\nРаботать на подъёмнике или надёжных опорах, без огня и искр. Сбросить давление топлива по сервисной процедуре, отключить АКБ. Снять защиту, отметить соединения, заменить фильтр и подходящие хомуты. Проверить направление потока и отсутствие утечек до установки защиты."),
 Article("ТО • Масло и масляный фильтр","замена масла 6.5 11427512300","Объём с фильтром — 6,5 л. Фильтр BMW 11427512300 (сверить VIN). Масло с допуском BMW Longlife-01.\n\nИнструмент: обычно головки 17 и 36 мм. Слить масло в ёмкость, заменить уплотнение пробки и картридж с уплотнительными кольцами. Для штатной крышки фильтра и пробки M12 — 25 Н·м; проверить исполнение. Заправить постепенно, проверить уровень щупом и герметичность."),
 Article("ТО • Свечи зажигания","свечи катушки 12120037607","Количество: 6. Каталожный номер BMW 12120037607 (сверить VIN и актуальную замену).\n\nНа холодном двигателе снять декоративную крышку, отключить разъёмы катушек при выключенном зажигании. Достать катушки, очистить свечные колодцы и заменить свечи. Наживлять вручную, затягивать по инструкции производителя конкретной свечи. Проверить работу двигателя."),

 Article("16. Электрика — ближний и дальний свет","H7 лампочка фара галоген","H7, 12 В, 55 Вт на каждую лампу ближнего и дальнего света. Цоколь PX26d. Источники: HELLA каталог E46; Philips Classic Car Lighting 2001 320i. Не касаться стекла пальцами.\n\nПрактическая проверка\nЕсли обе фары не работают, проверить питание и блок света, прежде чем покупать лампы."),
 Article("17. Электрика — габариты","W5W T10 лампочка габарит","Передние габариты W5W, 12 В, 5 Вт, бесцокольная клиновая лампа. Источник: HELLA E46.\n\nПрактическая проверка\nПри замене проверить патрон на окисление и следы перегрева."),
 Article("18. Электрика — противотуманки","HB4 H11 ПТФ лампа","До 09/2001 стандартный бампер: HB4 (9006), 12 В, 51 Вт по HELLA. С 09/2001: H11, 12 В, 55 Вт. M-пакет и заменённые фары могут отличаться. Проверить маркировку старой лампы. Источник: HELLA, каталог E46 Sedan.\n\nПрактическая проверка\nСначала сверить маркировку корпуса ПТФ: бамперы могли быть заменены."),
 Article("19. Электрика — указатели поворота","P21W PY21W поворотник","12 В, 21 Вт. P21W прозрачная, PY21W янтарная, отличаются расположением штифтов. Выбрать по установленному патрону и цвету рассеивателя. Источник: Philips Classic Car Lighting, 320i 2001.\n\nПрактическая проверка\nБыстрое мигание может указывать на неисправность лампы или контакта."),
 Article("20. Электрика — предохранители салона","предохранитель бардачок F43 F47 F54 F55 F48 F60 F68 F59 F50 прикуриватель бензонасос печка","Справочно Bentley, таблица d 2000–2001. Сверять с картой именно своей машины. F43 5 А — приборы и OBD; F47 15/20 А — розетка; F48 30 А — передние стеклоподъёмники; F50 40 А — вентилятор отопителя; F54 15 А — насос топлива; F55 15 А — сигнал; F59 30 А — омыватель; F60 25 А — центральный замок; F68 30 А — обогрев заднего стекла. Панель над бардачком, два поворотных фиксатора. Не повышать номинал.\n\nПрактическая проверка\nF5 5 А — управление сигналом. F7 5 А и F41 30 А — аудио. F38 10 А — ПТФ. F9 5 А — управление светом и выключатели. F54 15 А для MS43; F47 обычно 20 А после 03/1999. Сверить карту. Источник: fuseandrelay.com и руководство BMW."),
 Article("21. Электрика — блоки питания","E-box F108 предохранитель блок двигатель багажник","Три места: над бардачком, короб электроники в задней левой части моторного отсека, силовая вставка возле аккумулятора в багажнике. F108 200 А по Bentley 610-2. F5 в E-box не путать с F5 салона. Работы с силовыми цепями требуют обесточивания.\n\nПрактическая проверка\nРеле за бардачком: K2 сигнал, K47 ПТФ, K96 насос топлива. В E-box MS43: K6300 главное реле DME. Сверить исполнение и проводку."),
 Article("22. Электрика — зарядка и запуск","аккумулятор генератор стартер напряжение","При проблемах запуска проверить заряд АКБ, клеммы, массу двигателя и падение напряжения под нагрузкой. Проверять зарядку мультиметром на клеммах с потребителями и без. Не снимать клемму при работающем моторе. Диагностическая памятка, Bentley группа 121.\n\nПрактическая проверка\nПри медленном стартере проверить падение напряжения на плюсовой и массовой цепях во время прокрутки."),

 Article("09. Механика — компрессия","компрессия цилиндр троит","BMW TIS 11 00 M54 B22: минимальное давление компрессии 10–11 бар, значения по цилиндрам должны быть примерно одинаковыми. Степень сжатия 10,8:1 не равна давлению компрессии. При измерении сравнивать цилиндры в одинаковых условиях, отключив подачу топлива и зажигание по сервисной процедуре.\n\nПрактическая проверка\nПри низком результате измерить повторно и провести тест утечек цилиндра вместо немедленной разборки."),
 Article("10. Зажигание — порядок цилиндров","свечи катушки цилиндр банк P0301 P0302 P0303 P0304 P0305 P0306","Цилиндр 1 со стороны привода ГРМ. Порядок работы 1–5–3–6–2–4. Банк 1: цилиндры 1–3; банк 2: 4–6. Источники: технические данные BMW E46, Bentley, Ignition System. При отключении разъёмов выключать зажигание.\n\nПрактическая проверка\nПри пропуске одного цилиндра можно переставить катушку на другой цилиндр при выключенном зажигании и проверить, переместился ли код."),
 Article("11. Смазка — давление масла","масленка давление масла насос","Минимум на холостом ходу 0,5 бар, настройка редукционного клапана 4 бар (справочные данные BMW E46, bmwman.ru, технические данные шестицилиндровых двигателей). Проверять механическим манометром по сервисной процедуре; лампа давления не является измерителем. При красной лампе давления остановить двигатель.\n\nПрактическая проверка\nПроверять давление на прогретом двигателе. Уровень масла и давление — разные параметры."),
 Article("12. Впуск — клапан холостого хода","РХХ ICV плавают обороты P0505","Клапан холостого хода расположен под впускным коллектором. Проверить разъём, воздушные патрубки и отсутствие заедания. Источник расположения: Bentley, Electrical Component Locations, рис. 23. Диагностические рекомендации составлены отдельно.\n\nПрактическая проверка\nMS43 совместно управляет РХХ и электронным дросселем. Проверить патрубок к РХХ на трещины."),
 Article("13. Электронная заслонка и педаль","EDK дроссель адаптация P0120 P0220","У M54 нет механического троса заслонки. Для MS43 после замены заслонки или датчика педали предусмотрена процедура адаптации диагностическим оборудованием. Источник: Bentley, Fuel Injection. Обычный ELM327 не гарантирует выполнение адаптации.\n\nПрактическая проверка\nПри EML сохранить коды до сброса. Не принуждать заслонку двигаться при включённом питании."),
 Article("14. Датчики — расположение","ДПКВ ДПРВ детонация датчик коленвала","Датчик коленвала находится в задней части блока под впуском. Датчики детонации расположены под впуском, по группам цилиндров 1–3 и 4–6. Источник: Bentley, Electrical Component Locations, рис. 22–24.\n\nПрактическая проверка\nПри отсутствии запуска посмотреть обороты при прокрутке; отсутствие показаний — повод проверить сигнал ДПКВ и питание, но не доказательство его поломки."),
 Article("15. Диагностика — проверка электрики","мультиметр проводка генератор катушка","Для проверки цепей использовать цифровой мультиметр с высоким входным сопротивлением. Разъёмы зажигания подключать и отключать при выключенном зажигании. Не отсоединять аккумулятор при работающем двигателе. Источник: Bentley, Ignition System, меры предосторожности.\n\nПрактическая проверка\nПроверять предохранитель мультиметром, а не только визуально. Не измерять сопротивление под напряжением."),

 Article("01. Паспорт двигателя","M54B22 320i характеристики","2171 см³; 6 цилиндров, 24 клапана; диаметр 80 мм, ход 72 мм; степень сжатия 10,8:1; 125 кВт при 6100 об/мин; 210 Н·м при 3500 об/мин; максимально допустимые обороты 6500. Источники: BMW TIS 11 00 M54 B22; bmwman.ru, технические данные E46.\n\nПрактическая проверка\n125 кВт ≈ 170 метрических л.с. Блок управления MS43. Паспортные данные не являются показаниями на холостом ходу."),
 Article("02. Обслуживание — масло","масло фильтр объем","Заправочный объём с заменой фильтра: 6,5 л. После заправки проверяйте уровень щупом. Источник: Haynes, PDF стр. 23, семейство M54.\n\nПрактическая проверка\nПроверять уровень на ровной площадке после остановки двигателя. Осмотреть корпус масляного фильтра и клапанную крышку на утечки."),
 Article("03. Охлаждение — объём и обслуживание","антифриз ОЖ P0128","Номинальный объём 8,4 л. Смесь антифриза и дистиллированной воды 1:1. После заполнения удалить воздух и проверить уровень на холодном моторе. Не открывать горячую систему. Источники: Haynes PDF стр. 23; Bentley, Radiator and Cooling System (M54).\n\nПрактическая проверка\nПри перегреве остановиться. На холодном моторе осмотреть бачок, патрубки и радиатор; проверить работу вентилятора и помпы."),
 Article("04. ГРМ — двойной VANOS","VANOS фазы распредвал цепь","Фазы впускного и выпускного валов регулируются независимо гидравлическими исполнительными механизмами. Управление зависит от оборотов, нагрузки и температуры. При проверке фаз нужны специальные приспособления. Источник: Bentley, группы 100 и 117, общие данные M54.\n\nПрактическая проверка\nПри потере тяги и ошибках фаз сопоставить заданное и фактическое положение валов BMW-совместимым сканером. Проверить питание соленоидов и механические фазы."),
 Article("05. Управление двигателем — датчики","DME MS43 ДМРВ коленвал распредвал температура","Расходомер с нагреваемой плёнкой измеряет впускной воздух. Датчики положения валов обеспечивают синхронизацию, датчик ОЖ сообщает температуру блоку управления. Электронная заслонка управляется DME. Источник: Bentley, группа 100, семейство M54.\n\nПрактическая проверка\nMS43 получает температуру на выходе радиатора и управляет электрическим вентилятором и термостатом. Стандартный OBD показывает не все сигналы."),
 Article("06. Топливная система — принцип работы","форсунки насос регулятор P0171 P0174 P0172 P0175","Форсунки питаются от общей рампы; блок управления дозирует топливо длительностью импульса. Регулятор поддерживает давление. Номинальное давление 3,5 бар (BMW TIS, Fuel Supply System E46 320i M54). Измеряется манометром через сервисный штуцер рампы; топливо под давлением, исключить источники воспламенения. Не путать с показаниями универсального OBD. Источник: Bentley, группа 100.\n\nПрактическая проверка\nБак седловидный: насос справа, уровень измеряется с двух сторон. Регулятор встроен в узел топливного фильтра. Источник: BMW TIS, группа 16."),
 Article("07. Впуск — заслонка резонансного впуска","DISA впуск","Резонансная заслонка изменяет конфигурацию впускного тракта. Её управление предусмотрено блоком DME. Источник: Bentley, группа 100. Диагностическая подсказка: проверить состояние механизма и уплотнений при жалобах на впуск.\n\nПрактическая проверка\nПри дребезге снять и проверить заслонку на люфт и целостность крепления оси. Не оставлять ослабленные детали во впуске."),
 Article("08. Моменты затяжки — охлаждение","момент затяжки сливная пробка антифриз","Пробка слива ОЖ блока: 25 Н·м; сливная пробка радиатора: 2–3 Н·м; винт удаления воздуха: 2,5 Н·м. Источник: Bentley, Radiator and Cooling System. Сверить исполнение детали перед применением.\n\nПрактическая проверка\nПластиковые детали затягивать только по спецификации конкретного исполнения."),

 Article("Бедная смесь","P0171 P0174 впуск КВКГ ДМРВ","Проверьте герметичность впуска, вентиляцию картера, показания расходомера и давление топлива. Сравните коррекции обоих банков на прогретом двигателе. Код не доказывает неисправность конкретной детали.\n\nПрактическая проверка\nЕсли положительные коррекции выражены на холостом ходу и уменьшаются при повышении оборотов, подозревать подсос. Проверить дымогенератором впуск и КВКГ."),
 Article("Пропуски зажигания","P0300 P0301 P0302 P0303 P0304 P0305 P0306 P1343 P1347 свечи катушки","Проверьте свечи, катушки, форсунки и компрессию. При мигающем Check Engine прекратите нагрузку на двигатель: несгоревшее топливо может повредить катализатор.\n\nПрактическая проверка\nСохранить freeze frame. Отдельно проверить одиночный цилиндр и общие пропуски обоих банков."),
 Article("Расходомер воздуха","P0101 ДМРВ MAF","Проверьте разъём, проводку, герметичность впуска и правдоподобность показаний расхода воздуха. Не заменяйте датчик только по коду.\n\nПрактическая проверка\nСопоставить расход воздуха с оборотами и нагрузкой; отключение ДМРВ не доказывает его неисправность."),
 Article("Охлаждение и термостат","P0128 ОЖ помпа радиатор","Оцените кривую прогрева, уровень жидкости на холодном двигателе и показания датчика температуры. Не открывайте горячую систему охлаждения.\n\nПрактическая проверка\nНа холодном двигателе температура ОЖ должна быть близка к окружающей. Следить за прогревом без открытия бачка."),
 Article("Кислородные датчики и катализатор","P0160 P0161 P0420 P0430 лямбда","Проверьте проводку, утечки выхлопа, топливные коррекции и пропуски зажигания до вывода о неисправности катализатора.\n\nПрактическая проверка\nПередние датчики участвуют в коррекции смеси, задние контролируют катализатор. Проверить питание нагревателя."),
 Article("Богатая смесь","P0172 P0175 форсунки","Проверьте давление топлива, герметичность форсунок и правдоподобность показаний датчиков.\n\nПрактическая проверка\nОтрицательные коррекции обоих банков могут указывать на общую причину; одного банка — на локальную."),
 Article("Вентиляция топливного бака","P0442 P0455 EVAP","Проверьте крышку бака, уплотнения, трубопроводы и клапан продувки. Не используйте открытый огонь.\n\nПрактическая проверка\nЕвропейская версия может не иметь американского DMTL. Не заказывать насос диагностики утечек без проверки комплектации.")
 )
 private val prefs=activity.getSharedPreferences("reference",0)
 fun importBook(slot:Int){activity.startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT).apply{addCategory(Intent.CATEGORY_OPENABLE);type="application/pdf";addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)},70+slot)}
 fun accept(request:Int,data:Intent?){val uri=data?.data ?: return;try{activity.contentResolver.takePersistableUriPermission(uri,Intent.FLAG_GRANT_READ_URI_PERMISSION);prefs.edit().putString("book"+(request-70),uri.toString()).apply();Toast.makeText(activity,"Справочник подключён",Toast.LENGTH_SHORT).show()}catch(e:Exception){Toast.makeText(activity,"Не удалось сохранить доступ к PDF",Toast.LENGTH_LONG).show()}}
 private fun openBook(slot:Int){val value=prefs.getString("book"+slot,null);if(value==null){importBook(slot);return};try{activity.startActivity(Intent(Intent.ACTION_VIEW).setDataAndType(Uri.parse(value),"application/pdf").addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION))}catch(e:Exception){Toast.makeText(activity,"Нужна программа для чтения PDF или повторный импорт",Toast.LENGTH_LONG).show()}}
 private data class Illustration(val slot:Int,val page:Int,val caption:String)
 private fun illustrations(a:Article):List<Illustration> = emptyList()
 private fun renderPage(item:Illustration):android.graphics.Bitmap? {
 val uri=prefs.getString("book"+item.slot,null) ?: return null
 return try {
 val fd=activity.contentResolver.openFileDescriptor(Uri.parse(uri),"r") ?: return null
 android.graphics.pdf.PdfRenderer(fd).use { renderer ->
 if(item.page>renderer.pageCount)return null
 renderer.openPage(item.page-1).use { page ->
 val width=1400;val height=(width.toDouble()*page.height/page.width).toInt().coerceAtLeast(1)
 val bitmap=android.graphics.Bitmap.createBitmap(width,height,android.graphics.Bitmap.Config.ARGB_8888)
 bitmap.eraseColor(android.graphics.Color.WHITE)
 page.render(bitmap,null,null,android.graphics.pdf.PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
 bitmap
 }
 }
 }catch(e:Exception){null}
 }
 private fun electricalDrawing(a:Article):android.graphics.Bitmap? {
 val title=a.title
 val type=when {title.contains("ближний")->"H7";title.contains("габариты")->"W5W";title.contains("противотуманки")->"HB4 / H11";title.contains("поворота")->"P21W / PY21W";title.contains("предохранители салона")->"FUSE";else->return null}
 val b=android.graphics.Bitmap.createBitmap(900,340,android.graphics.Bitmap.Config.ARGB_8888)
 val c=android.graphics.Canvas(b);c.drawColor(android.graphics.Color.rgb(25,25,25))
 val p=android.graphics.Paint(3);p.color=android.graphics.Color.WHITE;p.textSize=28f
 c.drawText("Условный рисунок • "+type,24f,38f,p)
 if(type=="FUSE"){
 val amps=listOf("5","7.5","10","15","20","25","30","40")
 val colors=listOf(0xffc4a477,0xff835437,0xffd83737,0xff337bd0,0xffefd23b,0xffdddddd,0xff319854,0xffec912d)
 for(j in amps.indices){val x=25f+j*108f;p.color=0xffaaaaaa.toInt();c.drawRect(x+15,175f,x+31,255f,p);c.drawRect(x+57,175f,x+73,255f,p);p.color=colors[j].toInt();c.drawRoundRect(x,90f,x+88,187f,9f,9f,p);p.color=android.graphics.Color.BLACK;c.drawText(amps[j],x+12,145f,p)}
 }else{
 p.color=0xffb8d9e6.toInt();c.drawRoundRect(375f,65f,525f,205f,55f,55f,p)
 p.color=0xffa9a9a9.toInt();if(type=="W5W"){c.drawRect(410f,195f,490f,275f,p)}else{c.drawRect(340f,195f,560f,220f,p);c.drawRect(385f,220f,515f,275f,p)}
 p.color=0xffdedede.toInt();p.textSize=22f;c.drawText("Схема, не фотография; форму и цоколь сверять с оригиналом",25f,320f,p)
 };return b
 }
 private val amber=0xffffb54c.toInt()
 private val dark=0xff111111.toInt()
 private fun label(value:String,size:Float=17f,color:Int=0xfff2f2f2.toInt())=TextView(activity).apply{text=value;textSize=size;setTextColor(color);setPadding(16,12,16,12);setLineSpacing(4f,1.12f)}
 private fun tile(value:String,action:()->Unit)=TextView(activity).apply{text=value;textSize=17f;setTextColor(amber);setPadding(20,24,20,24);setBackgroundColor(0xff242424.toInt());setOnClickListener{action()}}
 private fun link(parent:LinearLayout,title:String,url:String){parent.addView(tile(title){try{activity.startActivity(Intent(Intent.ACTION_VIEW,Uri.parse(url)))}catch(e:Exception){Toast.makeText(activity,"Не удалось открыть ссылку",Toast.LENGTH_SHORT).show()}})}
 private data class Photo(val page:Int,val top:Float,val bottom:Float,val caption:String)
 private fun photos(a:Article):List<Photo>{
 val t=a.title.lowercase()
 return when{
 t.contains("предохранители салона")->listOf(Photo(978,103f,262f,"Блок над бардачком. Стрелки — поворотные фиксаторы; B — съёмник."))
 t.contains("блоки питания")->listOf(Photo(976,233f,427f,"Подкапотный E-box: фиксаторы блока предохранителей."),Photo(976,446f,636f,"Кассета предохранителей E-box."))
 t.contains("редуктора")->listOf(Photo(72,64f,205f,"Стрелка — заливная пробка заднего редуктора."))
 t.contains("механической коробки")->listOf(Photo(77,458f,650f,"Стрелка — заливная пробка МКПП."))
 t.contains("воздушный фильтр")->listOf(Photo(56,504f,645f,"Фиксаторы расходомера и корпуса воздушного фильтра."))
 t.contains("жидкость гур")->listOf(Photo(61,3f,186f,"Щуп бачка ГУР: MIN и MAX."))
 t.contains("свечи зажигания")->listOf(Photo(62,202f,344f,"Крепления и масса катушек."),Photo(62,358f,502f,"Снятие катушек."))
 t.contains("салонный фильтр")->listOf(Photo(63,342f,486f,"Фиксаторы крышки микрофильтра."),Photo(63,501f,661f,"Извлечение фильтра."))
 t.contains("топливный фильтр")->listOf(Photo(73,86f,247f,"Расположение фильтра под днищем. На фото исполнение M52TU, не M54."))
 t.contains("масло и масляный фильтр")->listOf(Photo(53,315f,455f,"Крышка корпуса масляного фильтра, головка 36 мм."),Photo(54,338f,536f,"Схема картриджа и уплотнений."))
 t.contains("обслуживание — масло")->listOf(Photo(52,244f,380f,"Щуп уровня масла."),Photo(52,471f,610f,"Маслозаливная горловина."))
 else->emptyList()
 }
 }
 private fun croppedPhoto(p:Photo):android.graphics.Bitmap?{
 val uri=prefs.getString("book0",null)?:return null
 return try{
 val fd=activity.contentResolver.openFileDescriptor(Uri.parse(uri),"r")?:return null
 android.graphics.pdf.PdfRenderer(fd).use{r->
 if(r.pageCount!=1258)return null
 r.openPage(p.page-1).use{page->
 val scale=3f
 val b=android.graphics.Bitmap.createBitmap(732,((p.bottom-p.top)*scale).toInt(),android.graphics.Bitmap.Config.ARGB_8888)
 b.eraseColor(android.graphics.Color.WHITE)
 val m=android.graphics.Matrix();m.setScale(scale,scale);m.postTranslate(-50f*scale,-p.top*scale)
 page.render(b,null,m,android.graphics.pdf.PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);b
 }
 }
 }catch(e:Exception){null}
 }
 private data class RemoteGuide(val url:String,val keyword:String,val caption:String)
 private fun remoteGuides(a:Article):List<RemoteGuide>{
 val t=a.title.lowercase()
 return when{
 t.contains("редуктора")->listOf(RemoteGuide("https://impee.co.uk/bmw_differential_oil.htm","Differential Drain Fill Plugs","Сливная и заливная пробки редуктора"))
 t.contains("масло и масляный")||t.contains("обслуживание — масло")->listOf(RemoteGuide("https://www.impee.co.uk/bmw_oil_service.htm","Oil Filter Remove","Снятие масляного фильтра"),RemoteGuide("https://www.impee.co.uk/bmw_oil_service.htm","Oil Filter Old","Старый фильтр"))
 else->emptyList()
 }
 }
 private fun downloadBytes(url:String,limit:Int):ByteArray{
 val conn=java.net.URL(url).openConnection() as java.net.HttpURLConnection
 conn.connectTimeout=12000;conn.readTimeout=15000
 conn.setRequestProperty("User-Agent","Mozilla/5.0")
 try{ return conn.inputStream.use{input->val out=java.io.ByteArrayOutputStream();val buf=ByteArray(8192);var n:Int;while(input.read(buf).also{n=it}!=-1){if(out.size()+n>limit)throw java.io.IOException("File too large");out.write(buf,0,n)};out.toByteArray()} }finally{conn.disconnect()}
 }
 private fun onlineBitmap(g:RemoteGuide):android.graphics.Bitmap{
 val key=java.security.MessageDigest.getInstance("SHA-256").digest((g.url+g.keyword).toByteArray()).joinToString(""){"%02x".format(it.toInt() and 255)}
 val dir=java.io.File(activity.cacheDir,"reference_photos").apply{mkdirs()}
 val file=java.io.File(dir,key+".img")
 if(file.exists())android.graphics.BitmapFactory.decodeFile(file.path)?.let{return it}
 val html=String(downloadBytes(g.url,2000000),Charsets.ISO_8859_1)
 val tags=Regex("<img\\b[^>]*>",RegexOption.IGNORE_CASE).findAll(html)
 fun attr(tag:String,name:String):String?=Regex("\\b"+name+"\\s*=\\s*[\"']([^\"']+)[\"']",RegexOption.IGNORE_CASE).find(tag)?.groupValues?.get(1)
 val tag=tags.firstOrNull{(attr(it.value,"alt")?:"").contains(g.keyword,true)}?.value?:throw java.io.IOException("Photo not found")
 val src=attr(tag,"src")?:throw java.io.IOException("No image URL")
 val url=java.net.URL(java.net.URL(g.url),src.replace("&amp;","&")).toString()
 if(!url.startsWith("https://"))throw java.io.IOException("HTTPS required")
 val bytes=downloadBytes(url,6000000)
 val opts=android.graphics.BitmapFactory.Options().apply{inJustDecodeBounds=true}
 android.graphics.BitmapFactory.decodeByteArray(bytes,0,bytes.size,opts)
 var sample=1;while(opts.outWidth/sample>1600||opts.outHeight/sample>1600)sample*=2
 val b=android.graphics.BitmapFactory.decodeByteArray(bytes,0,bytes.size,android.graphics.BitmapFactory.Options().apply{inSampleSize=sample})?:throw java.io.IOException("Invalid image")
 file.outputStream().use{b.compress(android.graphics.Bitmap.CompressFormat.JPEG,90,it)}
 return b
 }
 private fun addOnlinePhotos(panel:LinearLayout,a:Article):Boolean{
 val guides=remoteGuides(a);if(guides.isEmpty())return false
 panel.addView(label("Фотографии",20f,amber))
 for(g in guides){
 val status=label("Загрузка фотографии…",14f);panel.addView(status)
 val photo=ImageView(activity).apply{adjustViewBounds=true};panel.addView(photo)
 panel.addView(label(g.caption+" • Impee",14f))
 link(panel,"Источник фотографии",g.url)
 fun load(){status.text="Загрузка фотографии…";Thread{try{val b=onlineBitmap(g);activity.runOnUiThread{photo.setImageBitmap(b);status.visibility=android.view.View.GONE;photo.setOnClickListener{val zoom=ImageView(activity).apply{setImageBitmap(b);adjustViewBounds=true};AlertDialog.Builder(activity).setView(zoom).setPositiveButton("Закрыть",null).show()}}}catch(e:Exception){activity.runOnUiThread{status.text="Фото недоступно. Нажмите для повторной загрузки.";status.setOnClickListener{load()}}}}.start()}
 load()
 };return true
 }
 private fun addPhotos(panel:LinearLayout,a:Article){
 if(addOnlinePhotos(panel,a))return

 val list=photos(a);if(list.isEmpty())return
 panel.addView(label("Фотографии из Bentley",20f,amber))
 for(p in list){
 val b=croppedPhoto(p)
 if(b==null){panel.addView(tile("Подключить оригинальный Bentley (1258 страниц)"){importBook(0)});break}
 panel.addView(ImageView(activity).apply{setImageBitmap(b);adjustViewBounds=true;setOnClickListener{
 val image=ImageView(activity).apply{setImageBitmap(b);adjustViewBounds=true}
 AlertDialog.Builder(activity).setView(image).setPositiveButton("Закрыть",null).show()
 }})
 panel.addView(label(p.caption+" • Bentley, PDF "+p.page,14f))
 }
 }
 private fun showArticle(a:Article){
 val panel=LinearLayout(activity).apply{orientation=LinearLayout.VERTICAL;setBackgroundColor(dark);setPadding(12,12,12,12)}
 panel.addView(label(a.title,23f,amber))
 val body=a.body
 panel.addView(label(body))
 addPhotos(panel,a)
 if(a.title.contains("предохранители салона")){
 panel.addView(label("Карта блока • над бардачком",20f,amber))
 panel.addView(label("Сверяйте номера с оригинальной карточкой блока.",14f))
 link(panel,"Фото реального блока и схема →","https://fuseandrelay.com/bmw/e46.html")
 link(panel,"Таблица и фотографии →","https://www.bmwman.ru/en/3er/E46/electrics/device/specifikacii-bortovogo-elektrooborudovaniya")
 }
 if(a.title.contains("блоки питания"))link(panel,"Фото подкапотного блока и реле →","https://fuseandrelay.com/bmw/e46.html")
 if(a.title.contains("редуктора"))link(panel,"Каталог редуктора и схема деталей","https://bmwfans.info/parts-catalog/E46-Sedan/Europe/320i-M54/jun2001/browse/rear_axle/differential_drive_output")
 if(a.title.contains("механической коробки"))link(panel,"Каталог Getrag и схема деталей","https://bmwfans.info/parts-catalog/E46-Sedan/Europe/320i-M54/jun2001/browse/manual_transmission/manual_transmission_s5d_g/")
 if(a.title.contains("Заправочные"))link(panel,"Руководство BMW: объёмы","https://bimmertips.com/wp-content/uploads/BMWOwnersManuals/BMW-E46-Pre-LCI-320i-325i-325xi-330i-330xi-sedan-owners-manual.pdf")
 if(a.title.startsWith("ТО")){ link(panel,"Видео: полное ТО именно M54B22 →","https://www.youtube.com/watch?v=fThA_bDjSt8");link(panel,"Каталог деталей BMW 320i 05/2001 →","https://www.realoem.com/bmw/enUS/showparts?diagId=02_0057&id=EN12-EUR-05_2001_E46_BMW_320i");if(a.title.contains("Воздушный"))link(panel,"Пошаговая инструкция с фотографиями →","https://club.autodoc.co.uk/pdf-manuals/club/e-46/saloon/engine-air-filter/pdf/EN-how-to-change-air-filter-on-bmw-e46-replacement-guide.pdf") }
 if(!a.title.contains("Электрика")&&!a.title.startsWith("ТО"))link(panel,"Учебное руководство BMW M54 / MS43 →","https://bmwtuning.co/wp-content/uploads/2023/08/BMW-M54-Training-Doc.pdf")
 panel.addView(label("Справочная информация. Проверяйте исполнение и дату производства.",14f,0xffbbbbbb.toInt()))
 val scroll=ScrollView(activity);scroll.addView(panel)
 val dialog=AlertDialog.Builder(activity).setView(scroll).setPositiveButton("Назад",null).create();dialog.show();dialog.window?.setBackgroundDrawableResource(android.R.color.black);dialog.getButton(-1).setTextColor(amber);dialog.window?.setLayout(-1,-1)
 }
 fun show(query:String=""){
 val panel=LinearLayout(activity).apply{orientation=LinearLayout.VERTICAL;setBackgroundColor(dark);setPadding(12,12,12,12)}
 panel.addView(label("BMW 320i • M54B22",24f,amber))
 panel.addView(label("2001 • седан • МКПП • справочник",14f))
 val search=EditText(activity).apply{hint="Поиск по названию или коду";setTextColor(android.graphics.Color.WHITE);setHintTextColor(0xffaaaaaa.toInt());setText(query)};panel.addView(search)
 val categories= listOf("Все","ТО","Двигатель","Электрика","Ошибки","PDF")
 var selected="Все"
 val bar=LinearLayout(activity);val hs=HorizontalScrollView(activity);hs.addView(bar);panel.addView(hs)
 val results=LinearLayout(activity).apply{orientation=LinearLayout.VERTICAL};val scroll=ScrollView(activity);scroll.addView(results);panel.addView(scroll,LinearLayout.LayoutParams(-1,0,1f))
 fun refresh(){results.removeAllViews();val q=search.text.toString().trim();if(selected=="PDF"){for(i in 0..1){val name=if(i==0)"Bentley" else "Haynes";results.addView(tile("Открыть "+name){openBook(i)});results.addView(tile("Импорт "+name){importBook(i)})};return}
 val found=articles.filter{a->val cat=if(a.title.startsWith("ТО"))"ТО" else if(a.title.contains("Электрика"))"Электрика" else if(a.title.first().isDigit())"Двигатель" else "Ошибки";(selected=="Все"||selected==cat)&&(q.isEmpty()||(a.title+" "+a.keys+" "+a.body).contains(q,true))}
 for(a in found.sortedBy{it.title}){results.addView(tile(a.title){showArticle(a)});results.addView(android.view.View(activity).apply{setBackgroundColor(dark)},LinearLayout.LayoutParams(-1,5))}
 if(found.isEmpty())results.addView(label("Ничего не найдено"))
 }
 for(cat in categories)bar.addView(tile(cat){selected=cat;refresh()})
 search.addTextChangedListener(object:TextWatcher{override fun beforeTextChanged(s:CharSequence?,start:Int,count:Int,after:Int){};override fun onTextChanged(s:CharSequence?,start:Int,before:Int,count:Int){refresh()};override fun afterTextChanged(s:Editable?){}})
 refresh();val dialog=AlertDialog.Builder(activity).setView(panel).setPositiveButton("Закрыть",null).create();dialog.show();dialog.window?.setBackgroundDrawableResource(android.R.color.black);dialog.getButton(-1).setTextColor(amber);dialog.window?.setLayout(-1,-1)
 }
}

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
 private val amber=0xffffb54c.toInt()
 private val dark=0xff111111.toInt()
 private fun label(value:String,size:Float=17f,color:Int=0xfff2f2f2.toInt())=TextView(activity).apply{text=value;textSize=size;setTextColor(color);setPadding(16,12,16,12);setLineSpacing(4f,1.12f)}
 private fun tile(value:String,action:()->Unit)=TextView(activity).apply{text=value;textSize=17f;setTextColor(amber);setPadding(20,24,20,24);setBackgroundColor(0xff242424.toInt());setOnClickListener{action()}}
 private fun link(parent:LinearLayout,title:String,url:String){parent.addView(tile(title){try{activity.startActivity(Intent(Intent.ACTION_VIEW,Uri.parse(url)))}catch(e:Exception){Toast.makeText(activity,"Не удалось открыть ссылку",Toast.LENGTH_SHORT).show()}})}
 private data class RemoteGuide(val url:String,val keyword:String,val caption:String)
 private fun remoteGuides(a:Article):List<RemoteGuide>{
 val t=a.title.lowercase()
 return when{
 t.contains("редуктора")->listOf(RemoteGuide("https://impee.co.uk/bmw_differential_oil.htm","Differential Drain Fill Plugs","Сливная и заливная пробки редуктора"))
 t.contains("масло и масляный")||t.contains("обслуживание — масло")->listOf(RemoteGuide("https://www.impee.co.uk/bmw_oil_service.htm","Oil Filter Remove","Снятие масляного фильтра"),RemoteGuide("https://www.impee.co.uk/bmw_oil_service.htm","Oil Filter Old","Старый фильтр"))
 
 t.contains("предохранители салона")->listOf(RemoteGuide("https://bmwrepairguide.com/bmw-e46-fuel-pump-test-1998-2006-3-series-all-models/","thumb releases","Фиксаторы крышки блока над бардачком"),RemoteGuide("https://bmwrepairguide.com/bmw-e46-fuel-pump-test-1998-2006-3-series-all-models/","fuel pump fuse is #54","Предохранитель бензонасоса F54"))
 t.contains("блоки питания")->listOf(RemoteGuide("https://bmwrepairguide.com/bmw-e46-fuel-pump-test-1998-2006-3-series-all-models/","Remove the cover from the E-box","Крышка подкапотного E-box"),RemoteGuide("https://bmwrepairguide.com/bmw-e46-fuel-pump-test-1998-2006-3-series-all-models/","Slide the top of the fuse holder","Кассета предохранителей двигателя"))
 t.contains("топливная система")->listOf(RemoteGuide("https://bmwrepairguide.com/bmw-e46-fuel-pump-test-1998-2006-3-series-all-models/","fuel pump fuse is #54","Электропитание бензонасоса: F54"))
 else->emptyList()
 }
 }
 private val charmRoot="https://charm.li/BMW/2002/320i%20%28E46%29%20%28CANADA%29%20L6-2.2L%20M54/Repair%20and%20Diagnosis/"
 private val subjects=linkedMapOf(
 "заправочные" to listOf("Engine Oil","Coolant","Fluid - Differential"),
 "редуктора" to listOf("Fluid - Differential"),
 "механической коробки" to listOf("Fluid - M/T"),
 "жидкость гур" to listOf("Power Steering Fluid"),
 "тормозная жидкость" to listOf("Brake Fluid"),
 "ремни" to listOf("Drive Belt"),
 "воздушный фильтр" to listOf("Air Filter Element"),
 "салонный фильтр" to listOf("Cabin Air Filter / Purifier"),
 "топливный фильтр" to listOf("Fuel Filter"),
 "масло и масляный" to listOf("Oil Filter"),
 "свечи" to listOf("Spark Plug"),
 "ближний" to listOf("Headlamp"),
 "габариты" to listOf("Parking Lamp"),
 "противотуманки" to listOf("Fog/Driving Lamp"),
 "поворота" to listOf("Turn Signal Lamp"),
 "предохранители салона" to listOf("Fuse Block"),
 "блоки питания" to listOf("Relay Box","Central Electronics Box"),
 "зарядка" to listOf("Generator","Starter Motor"),
 "компрессия" to listOf("Compression Check"),
 "порядок цилиндров" to listOf("Firing Order","Spark Plug"),
 "давление масла" to listOf("Oil Pressure Sensor"),
 "холостого хода" to listOf("Idle Speed/Throttle Actuator - Electronic"),
 "заслонка и педаль" to listOf("Electronic Throttle Actuator","Accelerator Pedal"),
 "датчики — расположение" to listOf("Camshaft Position Sensor","Crankshaft Position Sensor"),
 "проверка электрики" to listOf("Data Link Connector","Fuse Block"),
 "паспорт двигателя" to listOf("Engine"),
 "обслуживание — масло" to listOf("Oil Filter"),
 "охлаждение — объём" to listOf("Coolant","Radiator"),
 "vanos" to listOf("Variable Valve Timing Actuator"),
 "управление двигателем" to listOf("Camshaft Position Sensor","Crankshaft Position Sensor","Knock Sensor"),
 "топливная система" to listOf("Fuel Injector","Fuel Pump"),
 "резонансного впуска" to listOf("Variable Induction Control Valve"),
 "моменты затяжки" to listOf("Water Pump","Thermostat"),
 "бедная смесь" to listOf("Air Flow Meter/Sensor","Intake Manifold"),
 "пропуски" to listOf("Ignition Coil","Spark Plug"),
 "расходомер" to listOf("Air Flow Meter/Sensor"),
 "охлаждение и термостат" to listOf("Thermostat"),
 "кислородные" to listOf("Oxygen Sensor","Catalytic Converter"),
 "богатая смесь" to listOf("Fuel Injector","Oxygen Sensor"),
 "вентиляция топливного" to listOf("Evaporative Emission Control")
 )
 private fun charmGuides(a:Article):List<RemoteGuide>{
 val topics=subjects.entries.firstOrNull{a.title.lowercase().contains(it.key)}?.value?:return emptyList()
 return topics.flatMap{topic->(0..2).map{n->RemoteGuide(charmRoot,"CHARM:"+topic+":"+n,"Иллюстрация: "+a.title+" ("+(n+1)+")")}}
 }
 private fun charmImage(g:RemoteGuide):String{
 val topic=g.keyword.substringAfter("CHARM:").substringBeforeLast(":")
 val index=g.keyword.substringAfterLast(":").toInt()
 fun links(url:String,html:String):List<Pair<String,String>> = Regex("<a\\b[^>]*href\\s*=\\s*[\"']([^\"']+)[\"'][^>]*>(.*?)</a>",setOf(RegexOption.IGNORE_CASE,RegexOption.DOT_MATCHES_ALL)).findAll(html).mapNotNull{m->try{val u=java.net.URL(java.net.URL(url),m.groupValues[1]).toString();if(!u.startsWith("https://charm.li/BMW/2002/")||u==url)null else u to m.groupValues[2].replace(Regex("<[^>]+>"),"").trim()}catch(e:Exception){null}}.toList()
 fun page(url:String)=String(downloadBytes(url,8000000),Charsets.UTF_8)
 val root=try{page(charmRoot)}catch(e:Exception){page(charmRoot.replace("%28","(").replace("%29",")"))}
 val rootLinks=links(charmRoot,root)
 val first=rootLinks.firstOrNull{it.second.equals(topic,true)}?.first?:rootLinks.firstOrNull{it.second.contains(topic,true)}?.first?:run{
 val categories=rootLinks.filter{it.second.contains(Regex("engine|maintenance|electrical|transmission|steering|brake|lighting|powertrain|body|heating|suspension|starting",RegexOption.IGNORE_CASE))}
 var found:String?=null
 for(c in categories.take(18)){try{val l=links(c.first,page(c.first));found=l.firstOrNull{it.second.equals(topic,true)}?.first?:l.firstOrNull{it.second.contains(topic,true)}?.first;if(found!=null)break}catch(e:Exception){}}
 found?:throw java.io.IOException("Topic not found: "+topic)
 }
 val queue=java.util.ArrayDeque<String>();queue.add(first)
 val seen=mutableSetOf<String>();val imgs=linkedSetOf<String>()
 while(queue.isNotEmpty()&&seen.size<12&&imgs.size<=index){
 val u=queue.removeFirst();if(!seen.add(u))continue
 val h=page(u)
 Regex("<img\\b[^>]*src\\s*=\\s*[\"']([^\"']+)[\"']",RegexOption.IGNORE_CASE).findAll(h).forEach{m->val raw=m.groupValues[1];if(raw.contains(Regex("\\.(jpg|jpeg|png|gif)(\\?|$)",RegexOption.IGNORE_CASE))&&!raw.contains(Regex("icon|logo|bullet|arrow",RegexOption.IGNORE_CASE))){val img=java.net.URL(java.net.URL(u),raw).toString();if(img.startsWith("https://charm.li/"))imgs.add(img)}}
 links(u,h).filter{it.first.startsWith(first)&&it.first!=first&&it.second.contains(Regex("service|repair|replac|remov|install|location|diagram|test|description",RegexOption.IGNORE_CASE))}.forEach{if(!seen.contains(it.first))queue.add(it.first)}
 }
 return imgs.elementAtOrNull(index)?:throw java.io.IOException("No illustration")
 }
 private fun downloadBytes(url:String,limit:Int):ByteArray{
 val conn=java.net.URL(url.replace("%28","(").replace("%29",")")).openConnection() as java.net.HttpURLConnection
 conn.connectTimeout=12000;conn.readTimeout=15000
 conn.setRequestProperty("User-Agent","Mozilla/5.0")
 try{ return conn.inputStream.use{input->val out=java.io.ByteArrayOutputStream();val buf=ByteArray(8192);var n:Int;while(input.read(buf).also{n=it}!=-1){if(out.size()+n>limit)throw java.io.IOException("File too large");out.write(buf,0,n)};out.toByteArray()} }finally{conn.disconnect()}
 }
 private fun onlineBitmap(g:RemoteGuide):android.graphics.Bitmap{
 val key=java.security.MessageDigest.getInstance("SHA-256").digest((g.url+g.keyword).toByteArray()).joinToString(""){"%02x".format(it.toInt() and 255)}
 val dir=java.io.File(activity.cacheDir,"reference_photos").apply{mkdirs()}
 val file=java.io.File(dir,key+".img")
 if(file.exists())android.graphics.BitmapFactory.decodeFile(file.path)?.let{return it}
 val url=if(g.keyword=="DIRECT") g.url else if(g.keyword.startsWith("CHARM:")) charmImage(g) else {
 val html=String(downloadBytes(g.url,2000000),Charsets.ISO_8859_1)
 val tags=Regex("<img\\b[^>]*>",RegexOption.IGNORE_CASE).findAll(html)
 fun attr(tag:String,name:String):String?=Regex("\\b"+name+"\\s*=\\s*[\"']([^\"']+)[\"']",RegexOption.IGNORE_CASE).find(tag)?.groupValues?.get(1)
 val tag=tags.firstOrNull{(attr(it.value,"alt")?:"").contains(g.keyword,true)}?.value?:throw java.io.IOException("Photo not found")
 val src=attr(tag,"data-src")?:attr(tag,"src")?:throw java.io.IOException("No image URL")
 java.net.URL(java.net.URL(g.url),src.replace("&amp;","&")).toString()
 }
 if(!url.startsWith("https://"))throw java.io.IOException("HTTPS required")
 val bytes=downloadBytes(url,6000000)
 val opts=android.graphics.BitmapFactory.Options().apply{inJustDecodeBounds=true}
 android.graphics.BitmapFactory.decodeByteArray(bytes,0,bytes.size,opts)
 var sample=1;while(opts.outWidth/sample>1600||opts.outHeight/sample>1600)sample*=2
 val b=android.graphics.BitmapFactory.decodeByteArray(bytes,0,bytes.size,android.graphics.BitmapFactory.Options().apply{inSampleSize=sample})?:throw java.io.IOException("Invalid image")
 file.outputStream().use{b.compress(android.graphics.Bitmap.CompressFormat.JPEG,90,it)}
 return b
 }
 private fun curated(a:Article):List<org.json.JSONArray>{
 return try{
 val arr=org.json.JSONArray(activity.assets.open("reference_photos/manifest.json").bufferedReader().use{it.readText()})
 (0 until arr.length()).map{arr.getJSONArray(it)}.filter{r->r.getString(0).split("|").any{a.title.contains(it,true)}}
 }catch(e:Exception){emptyList()}
 }
 private fun addOnlinePhotos(panel:LinearLayout,a:Article):Boolean{
 val selected=curated(a)
 if(selected.isNotEmpty()){
 section(panel,"Фотографии")
 for(r in selected){
 val bitmap=try{activity.assets.open("reference_photos/"+r.getString(1)).use{android.graphics.BitmapFactory.decodeStream(it)}}catch(e:Exception){null}?:continue
 panel.addView(ImageView(activity).apply{adjustViewBounds=true;setImageBitmap(bitmap)})
 panel.addView(label(r.getString(2),13f,0xffaaaaaa.toInt()))
 }
 return true
 }
 val guides=remoteGuides(a)
 val bundled=try{activity.assets.list("reference_photos")?.filter{it.startsWith("oil_") }?:emptyList()}catch(e:Exception){emptyList<String>()}
 if((a.title.contains("обслуживание — масло",true)||a.title.contains("масло и масляный",true))&&bundled.isNotEmpty()){
 section(panel,"Фотографии • замена масла")
 for(name in bundled.sorted()){
 val bitmap=activity.assets.open("reference_photos/"+name).use{android.graphics.BitmapFactory.decodeStream(it)}?:continue
 panel.addView(ImageView(activity).apply{adjustViewBounds=true;setImageBitmap(bitmap)})
 panel.addView(label(if(name.contains("remove"))"Снятие фильтра" else "Масляный фильтр",13f,0xffaaaaaa.toInt()))
 }
 return true
 }
 if(guides.isEmpty()){panel.addView(label("Проверенные фотографии пока не добавлены.",13f,0xffaaaaaa.toInt()));return false}
 panel.addView(label("Фотографии",20f,amber))
 for(g in guides){
 val status=label("Загрузка фотографии…",14f);panel.addView(status)
 val photo=ImageView(activity).apply{adjustViewBounds=true};panel.addView(photo)
 val caption=label(g.caption,13f,0xffaaaaaa.toInt());caption.visibility=android.view.View.GONE;panel.addView(caption)
 fun load(){status.visibility=android.view.View.VISIBLE;status.isEnabled=false;status.text="Загрузка фотографии…";Thread{try{val b=onlineBitmap(g);activity.runOnUiThread{photo.setImageBitmap(b);caption.visibility=android.view.View.VISIBLE;status.visibility=android.view.View.GONE;photo.setOnClickListener{val zoom=ImageView(activity).apply{setImageBitmap(b);adjustViewBounds=true};AlertDialog.Builder(activity).setView(zoom).setPositiveButton("Закрыть",null).show()}}}catch(e:Exception){activity.runOnUiThread{status.visibility=android.view.View.VISIBLE;status.text="Не удалось загрузить: "+g.caption+"\n"+(e.localizedMessage?:e.javaClass.simpleName)+"\nНажмите для повтора";status.isEnabled=true;android.util.Log.w("ReferencePhoto",g.keyword,e)}}}.start()}
 status.setOnClickListener{load()}
 load()
 };return true
 }
 private fun addPhotos(panel:LinearLayout,a:Article){addOnlinePhotos(panel,a)}
 private fun section(panel:LinearLayout,title:String){
 panel.addView(android.view.View(activity).apply{setBackgroundColor(0xff383838.toInt())},LinearLayout.LayoutParams(-1,1))
 panel.addView(label(title,18f,amber).apply{setTypeface(null,android.graphics.Typeface.BOLD)})
 }
 private fun articlePoint(panel:LinearLayout,value:String){
 val warning=value.startsWith("Не ")||value.startsWith("Важно")||value.startsWith("При перегреве")
 val t=label((if(warning)"⚠ " else "• ")+value,16f,if(warning)amber else 0xffeeeeee.toInt())
 val styled=android.text.SpannableString(t.text)
 Regex("[0-9]+(?:[,.][0-9]+)?(?:\\s*(?:л|мм|бар|В|Вт|Н·м|°C|Ом|кОм|об/мин))?|\\b(?:H7|H11|HB4|DOT 4|W5W|P21W|PY21W)\\b").findAll(styled).forEach{styled.setSpan(android.text.style.StyleSpan(android.graphics.Typeface.BOLD),it.range.first,it.range.last+1,33)}
 t.text=styled
 if(warning)t.setBackgroundColor(0xff302417.toInt())
 panel.addView(t)
 }
 private fun showArticle(a:Article){
 val panel=LinearLayout(activity).apply{orientation=LinearLayout.VERTICAL;setBackgroundColor(dark);setPadding(12,12,12,12)}
 panel.addView(label(a.title,23f,amber))
 val sources=mutableListOf<String>()
 val body=Regex("Источники?:\\s*(.*?)(?=\\.\\s+(?:[А-ЯЁ]|Не )|\\n|$)").replace(a.body){m->sources.add(m.groupValues[1]);""}
 section(panel,"Основные характеристики")
 for(line in body.split("\n").map{it.trim()}.filter{it.isNotEmpty()}){
 if(line=="Практическая проверка"){section(panel,line);continue}
 val heading=Regex("^(Где находится|Что купить|Замена|Важно|Инструмент|Количество|Объём|Масло):\\s*(.*)$").matchEntire(line)
 if(heading!=null){section(panel,heading.groupValues[1])}
 val value=heading?.groupValues?.get(2)?:line
 for(sentence in value.split(Regex("(?<=[.!?])\\s+(?=[А-ЯЁ])")).filter{it.isNotBlank()})articlePoint(panel,sentence)
 }
 
 addPhotos(panel,a)
 val urls=if(a.title.contains("обслуживание — масло",true)||a.title.contains("масло и масляный",true)) listOf("https://bimmerintel.com/guides/oil-change/") else remoteGuides(a).map{it.url}.distinct()
 val foot=label("Источник",12f,0xffaaaaaa.toInt())
 foot.setOnClickListener{
 val entries=(sources+urls+curated(a).map{it.getString(3)}).distinct()
 if(entries.isNotEmpty())AlertDialog.Builder(activity).setTitle("Источник").setItems(entries.toTypedArray()){_,i->if(entries[i].startsWith("https://"))activity.startActivity(Intent(Intent.ACTION_VIEW,Uri.parse(entries[i])))}.setPositiveButton("Закрыть",null).show()
 }
 if(sources.isNotEmpty()||urls.isNotEmpty()||curated(a).isNotEmpty())panel.addView(foot)
 val scroll=ScrollView(activity);scroll.addView(panel)
 val dialog=AlertDialog.Builder(activity).setView(scroll).setPositiveButton("Назад",null).create();dialog.show();dialog.window?.setBackgroundDrawableResource(android.R.color.black);dialog.getButton(-1).setTextColor(amber);dialog.window?.setLayout(-1,-1)
 }
 fun show(query:String=""){
 val panel=LinearLayout(activity).apply{orientation=LinearLayout.VERTICAL;setBackgroundColor(dark);setPadding(12,12,12,12)}
 panel.addView(label("BMW 320i • M54B22",24f,amber))
 panel.addView(label("2001 • седан • МКПП • справочник",14f))
 val search=EditText(activity).apply{hint="Поиск по названию или коду";setTextColor(android.graphics.Color.WHITE);setHintTextColor(0xffaaaaaa.toInt());setText(query)};panel.addView(search)
 val categories= listOf("Все","ТО","Двигатель","Электрика","Ошибки")
 var selected="Все"
 val bar=LinearLayout(activity);val hs=HorizontalScrollView(activity);hs.addView(bar);panel.addView(hs)
 val results=LinearLayout(activity).apply{orientation=LinearLayout.VERTICAL};val scroll=ScrollView(activity);scroll.addView(results);panel.addView(scroll,LinearLayout.LayoutParams(-1,0,1f))
 fun refresh(){results.removeAllViews();val q=search.text.toString().trim();
 val found=articles.filter{a->val cat=if(a.title.startsWith("ТО"))"ТО" else if(a.title.contains("Электрика"))"Электрика" else if(a.title.first().isDigit())"Двигатель" else "Ошибки";(selected=="Все"||selected==cat)&&(q.isEmpty()||(a.title+" "+a.keys+" "+a.body).contains(q,true))}
 for(a in found.sortedBy{it.title}){results.addView(tile(a.title){showArticle(a)});results.addView(android.view.View(activity).apply{setBackgroundColor(dark)},LinearLayout.LayoutParams(-1,5))}
 if(found.isEmpty())results.addView(label("Ничего не найдено"))
 }
 for(cat in categories)bar.addView(tile(cat){selected=cat;refresh()})
 search.addTextChangedListener(object:TextWatcher{override fun beforeTextChanged(s:CharSequence?,start:Int,count:Int,after:Int){};override fun onTextChanged(s:CharSequence?,start:Int,before:Int,count:Int){refresh()};override fun afterTextChanged(s:Editable?){}})
 refresh();val dialog=AlertDialog.Builder(activity).setView(panel).setPositiveButton("Закрыть",null).create();dialog.show();dialog.window?.setBackgroundDrawableResource(android.R.color.black);dialog.getButton(-1).setTextColor(amber);dialog.window?.setLayout(-1,-1)
 }
}

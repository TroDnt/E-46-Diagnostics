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
 Article("09. Механика — компрессия","компрессия цилиндр троит","BMW TIS 11 00 M54 B22: минимальное давление компрессии 10–11 бар, значения по цилиндрам должны быть примерно одинаковыми. Степень сжатия 10,8:1 не равна давлению компрессии. При измерении сравнивать цилиндры в одинаковых условиях, отключив подачу топлива и зажигание по сервисной процедуре."),
 Article("10. Зажигание — порядок цилиндров","свечи катушки цилиндр банк P0301 P0302 P0303 P0304 P0305 P0306","Цилиндр 1 со стороны привода ГРМ. Порядок работы 1–5–3–6–2–4. Банк 1: цилиндры 1–3; банк 2: 4–6. Источники: технические данные BMW E46, Bentley, Ignition System. При отключении разъёмов выключать зажигание."),
 Article("11. Смазка — давление масла","масленка давление масла насос","Минимум на холостом ходу 0,5 бар, настройка редукционного клапана 4 бар (справочные данные BMW E46, bmwman.ru, технические данные шестицилиндровых двигателей). Проверять механическим манометром по сервисной процедуре; лампа давления не является измерителем. При красной лампе давления остановить двигатель."),
 Article("12. Впуск — клапан холостого хода","РХХ ICV плавают обороты P0505","Клапан холостого хода расположен под впускным коллектором. Проверить разъём, воздушные патрубки и отсутствие заедания. Источник расположения: Bentley, Electrical Component Locations, рис. 23. Диагностические рекомендации составлены отдельно."),
 Article("13. Электронная заслонка и педаль","EDK дроссель адаптация P0120 P0220","У M54 нет механического троса заслонки. Для MS43 после замены заслонки или датчика педали предусмотрена процедура адаптации диагностическим оборудованием. Источник: Bentley, Fuel Injection. Обычный ELM327 не гарантирует выполнение адаптации."),
 Article("14. Датчики — расположение","ДПКВ ДПРВ детонация датчик коленвала","Датчик коленвала находится в задней части блока под впуском. Датчики детонации расположены под впуском, по группам цилиндров 1–3 и 4–6. Источник: Bentley, Electrical Component Locations, рис. 22–24."),
 Article("15. Диагностика — проверка электрики","мультиметр проводка генератор катушка","Для проверки цепей использовать цифровой мультиметр с высоким входным сопротивлением. Разъёмы зажигания подключать и отключать при выключенном зажигании. Не отсоединять аккумулятор при работающем двигателе. Источник: Bentley, Ignition System, меры предосторожности."),

 Article("01. Паспорт двигателя","M54B22 320i характеристики","2171 см³; 6 цилиндров, 24 клапана; диаметр 80 мм, ход 72 мм; степень сжатия 10,8:1; 125 кВт при 6100 об/мин; 210 Н·м при 3500 об/мин; максимально допустимые обороты 6500. Источники: BMW TIS 11 00 M54 B22; bmwman.ru, технические данные E46."),
 Article("02. Обслуживание — масло","масло фильтр объем","Заправочный объём с заменой фильтра: 6,5 л. После заправки проверяйте уровень щупом. Источник: Haynes, PDF стр. 23, семейство M54."),
 Article("03. Охлаждение — объём и обслуживание","антифриз ОЖ P0128","Номинальный объём 8,4 л. Смесь антифриза и дистиллированной воды 1:1. После заполнения удалить воздух и проверить уровень на холодном моторе. Не открывать горячую систему. Источники: Haynes PDF стр. 23; Bentley, Radiator and Cooling System (M54)."),
 Article("04. ГРМ — двойной VANOS","VANOS фазы распредвал цепь","Фазы впускного и выпускного валов регулируются независимо гидравлическими исполнительными механизмами. Управление зависит от оборотов, нагрузки и температуры. При проверке фаз нужны специальные приспособления. Источник: Bentley, группы 100 и 117, общие данные M54."),
 Article("05. Управление двигателем — датчики","DME MS43 ДМРВ коленвал распредвал температура","Расходомер с нагреваемой плёнкой измеряет впускной воздух. Датчики положения валов обеспечивают синхронизацию, датчик ОЖ сообщает температуру блоку управления. Электронная заслонка управляется DME. Источник: Bentley, группа 100, семейство M54."),
 Article("06. Топливная система — принцип работы","форсунки насос регулятор P0171 P0174 P0172 P0175","Форсунки питаются от общей рампы; блок управления дозирует топливо длительностью импульса. Регулятор поддерживает давление. Номинальное давление 3,5 бар (BMW TIS, Fuel Supply System E46 320i M54). Измеряется манометром через сервисный штуцер рампы; топливо под давлением, исключить источники воспламенения. Не путать с показаниями универсального OBD. Источник: Bentley, группа 100."),
 Article("07. Впуск — заслонка резонансного впуска","DISA впуск","Резонансная заслонка изменяет конфигурацию впускного тракта. Её управление предусмотрено блоком DME. Источник: Bentley, группа 100. Диагностическая подсказка: проверить состояние механизма и уплотнений при жалобах на впуск."),
 Article("08. Моменты затяжки — охлаждение","момент затяжки сливная пробка антифриз","Пробка слива ОЖ блока: 25 Н·м; сливная пробка радиатора: 2–3 Н·м; винт удаления воздуха: 2,5 Н·м. Источник: Bentley, Radiator and Cooling System. Сверить исполнение детали перед применением."),

 Article("Бедная смесь","P0171 P0174 впуск КВКГ ДМРВ","Проверьте герметичность впуска, вентиляцию картера, показания расходомера и давление топлива. Сравните коррекции обоих банков на прогретом двигателе. Код не доказывает неисправность конкретной детали."),
 Article("Пропуски зажигания","P0300 P0301 P0302 P0303 P0304 P0305 P0306 P1343 P1347 свечи катушки","Проверьте свечи, катушки, форсунки и компрессию. При мигающем Check Engine прекратите нагрузку на двигатель: несгоревшее топливо может повредить катализатор."),
 Article("Расходомер воздуха","P0101 ДМРВ MAF","Проверьте разъём, проводку, герметичность впуска и правдоподобность показаний расхода воздуха. Не заменяйте датчик только по коду."),
 Article("Охлаждение и термостат","P0128 ОЖ помпа радиатор","Оцените кривую прогрева, уровень жидкости на холодном двигателе и показания датчика температуры. Не открывайте горячую систему охлаждения."),
 Article("Кислородные датчики и катализатор","P0160 P0161 P0420 P0430 лямбда","Проверьте проводку, утечки выхлопа, топливные коррекции и пропуски зажигания до вывода о неисправности катализатора."),
 Article("Богатая смесь","P0172 P0175 форсунки","Проверьте давление топлива, герметичность форсунок и правдоподобность показаний датчиков."),
 Article("Вентиляция топливного бака","P0442 P0455 EVAP","Проверьте крышку бака, уплотнения, трубопроводы и клапан продувки. Не используйте открытый огонь.")
 )
 private val prefs=activity.getSharedPreferences("reference",0)
 fun importBook(slot:Int){activity.startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT).apply{addCategory(Intent.CATEGORY_OPENABLE);type="application/pdf";addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)},70+slot)}
 fun accept(request:Int,data:Intent?){val uri=data?.data ?: return;try{activity.contentResolver.takePersistableUriPermission(uri,Intent.FLAG_GRANT_READ_URI_PERMISSION);prefs.edit().putString("book"+(request-70),uri.toString()).apply();Toast.makeText(activity,"Справочник подключён",Toast.LENGTH_SHORT).show()}catch(e:Exception){Toast.makeText(activity,"Не удалось сохранить доступ к PDF",Toast.LENGTH_LONG).show()}}
 private fun openBook(slot:Int){val value=prefs.getString("book"+slot,null);if(value==null){importBook(slot);return};try{activity.startActivity(Intent(Intent.ACTION_VIEW).setDataAndType(Uri.parse(value),"application/pdf").addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION))}catch(e:Exception){Toast.makeText(activity,"Нужна программа для чтения PDF или повторный импорт",Toast.LENGTH_LONG).show()}}
 private data class Illustration(val slot:Int,val page:Int,val caption:String)
 private fun illustrations(a:Article):List<Illustration>{
 val h=Illustration(1,25,"Haynes: расположение компонентов M54 (показан 2,5 л)")
 val v=Illustration(0,124,"Bentley: устройство VANOS")
 val i=Illustration(0,1018,"Bentley: датчики и компоненты под впуском")
 return when {
 a.title.contains("VANOS")->listOf(v)
 a.title.contains("зажиган",true)->listOf(Illustration(0,314,"Bentley: порядок работы цилиндров"),i)
 a.title.contains("Охлаждение",true)->listOf(Illustration(0,379,"Bentley: охлаждение и удаление воздуха"),h)
 a.title.contains("масло",true)->listOf(Illustration(1,14,"Haynes: проверка уровня масла"),h)
 a.title.contains("Датчики",true)||a.title.contains("холостого",true)||a.title.contains("заслонка",true)||a.title.contains("ДМРВ",true)||a.title.contains("смесь",true)->listOf(h,i)
 else->emptyList()
 }
 }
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
 private fun showArticle(a:Article){
 val panel=LinearLayout(activity).apply{orientation=LinearLayout.VERTICAL;setPadding(20,12,20,12)}
 panel.addView(TextView(activity).apply{text=a.body+"\n\nКраткая диагностическая памятка, не заводская процедура ремонта.";textSize=16f})
 for(item in illustrations(a)){
 panel.addView(TextView(activity).apply{text="\n"+item.caption+" • PDF стр. "+item.page})
 val bitmap=renderPage(item)
 if(bitmap==null){panel.addView(Button(activity).apply{text="Подключить руководство";setOnClickListener{importBook(item.slot)}})}
 else panel.addView(ImageView(activity).apply{setImageBitmap(bitmap);adjustViewBounds=true;setOnClickListener{
 val zoom=ImageView(activity).apply{setImageBitmap(bitmap);adjustViewBounds=true}
 val horizontal=HorizontalScrollView(activity);val vertical=ScrollView(activity);horizontal.addView(zoom,android.view.ViewGroup.LayoutParams(bitmap.width*2,bitmap.height*2));vertical.addView(horizontal)
 AlertDialog.Builder(activity).setTitle(item.caption).setView(vertical).setPositiveButton("Закрыть",null).show()
 }})
 }
 val scroll=ScrollView(activity);scroll.addView(panel)
 AlertDialog.Builder(activity).setTitle(a.title).setView(scroll).setPositiveButton("Закрыть",null).show()
 }
 fun show(query:String=""){
 val panel=LinearLayout(activity).apply{orientation=LinearLayout.VERTICAL;setPadding(20,12,20,12)}
 val search=EditText(activity).apply{hint="Поиск: VANOS, масло, P0171…";setText(query)};panel.addView(search)
 val results=LinearLayout(activity).apply{orientation=LinearLayout.VERTICAL};val scroll=ScrollView(activity);scroll.addView(results);panel.addView(scroll,LinearLayout.LayoutParams(-1,0,1f))
 fun add(parent:LinearLayout,title:String,action:()->Unit){parent.addView(Button(activity).apply{text=title;isAllCaps=false;setOnClickListener{action()}})}
 fun refresh(){results.removeAllViews();val q=search.text.toString().trim();val found=articles.filter{q.isEmpty()||(it.title+" "+it.keys+" "+it.body).contains(q,true)};if(found.isEmpty())results.addView(TextView(activity).apply{text="Статья пока отсутствует"});for(a in found.sortedBy{it.title})add(results,a.title){showArticle(a)}}
 search.addTextChangedListener(object:TextWatcher{override fun beforeTextChanged(s:CharSequence?,start:Int,count:Int,after:Int){};override fun onTextChanged(s:CharSequence?,start:Int,before:Int,count:Int){refresh()};override fun afterTextChanged(s:Editable?){}})
 add(panel,"Bentley — открыть PDF"){openBook(0)};add(panel,"Haynes — открыть PDF"){openBook(1)};add(panel,"Импорт / замена Bentley"){importBook(0)};add(panel,"Импорт / замена Haynes"){importBook(1)}
 refresh();val dialog=AlertDialog.Builder(activity).setTitle("Справочник M54B22 • 320i").setView(panel).setPositiveButton("Закрыть",null).create();dialog.show();dialog.window?.setLayout(-1,(activity.resources.displayMetrics.heightPixels*0.85).toInt())
 }
}

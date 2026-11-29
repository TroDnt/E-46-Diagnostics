package com.e46.diagnostics
import android.Manifest
import android.app.*
import android.bluetooth.*
import android.content.*
import android.content.pm.PackageManager
import android.os.*
import android.widget.*
import android.view.View
import android.view.WindowInsets
import android.graphics.drawable.GradientDrawable
import android.graphics.Typeface
import android.view.Gravity
import java.util.UUID
import java.util.concurrent.Executors
class MainActivity : Activity() {
 private val worker = Executors.newSingleThreadExecutor()
 @Volatile private var socket: BluetoothSocket? = null
 private lateinit var log: TextView
 private lateinit var status: TextView
 private lateinit var protocolStatus: TextView
 private val journal = StringBuilder()
 private val tiles=mutableMapOf<String,TextView>()
 private val correctionTiles=mutableSetOf<String>()
 private lateinit var cockpitView: CockpitView
 private var secondaryIndex=0
 @Volatile private var supportedPids:Set<String>?=null
 private fun discoverPids(){val found=linkedSetOf<String>();val raw=cmd("0100");for(line in raw.uppercase().lines()){val clean=line.replace(" ","").trim();if(!clean.startsWith("4100") || clean.length<12)continue;val mask=clean.substring(4,12).toLongOrNull(16) ?: continue;for(i in 1..32)if(mask and (1L shl (32-i)) != 0L)found.add(String.format(java.util.Locale.US,"%02X",i))};supportedPids=if(found.isEmpty())null else found;secondaryIndex=0;append("Поддерживаемые PID: "+(supportedPids?.joinToString(", ") ?: "не определены"))}
 private var voltageTick=0
 @Volatile private var protocolDescription=""
 private lateinit var count: TextView
 private lateinit var connectButton: TextView
 private val handler=Handler(Looper.getMainLooper())
 private var active=false
 @Volatile private var pollingEnabled=true
 private val poll=object:Runnable { override fun run(){ if(active && pollingEnabled && ready && !busy.get()) task { sample() }; if(active) handler.postDelayed(this,250) } }
 private lateinit var faults: TextView
 @Volatile private var live = false
 @Volatile private var ready = false
 private val busy = java.util.concurrent.atomic.AtomicBoolean(false)
 private val uuid = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")
 private fun dp(n:Int)=(n*resources.displayMetrics.density).toInt()
 private fun label(t:String,size:Float=16f,color:Int=0xffffdfb0.toInt())=TextView(this).apply{text=t;textSize=size;setTextColor(color);setPadding(dp(8),dp(8),dp(8),dp(8))}
 private fun panel()=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL}
 private fun surface(fill:Int=0xff17100a.toInt(),stroke:Int=0xff6a3916.toInt(),radius:Int=14)=GradientDrawable().apply{setColor(fill);cornerRadius=dp(radius).toFloat();setStroke(dp(1),stroke)}
 private fun space(n:Int)=View(this).apply{layoutParams=LinearLayout.LayoutParams(1,dp(n))}
 private fun button(p:LinearLayout,t:String,action:()->Unit){p.addView(Button(this).apply{text=t;isAllCaps=false;setTextColor(-1);backgroundTintList=android.content.res.ColorStateList.valueOf(0xff57300e.toInt());setOnClickListener{action()}})}
 override fun onCreate(savedInstanceState:Bundle?){
 super.onCreate(savedInstanceState)
 window.statusBarColor=0xff050403.toInt();window.navigationBarColor=0xff050403.toInt()
 val root=panel().apply{setBackgroundColor(0xff050403.toInt());setPadding(dp(10),dp(6),dp(10),dp(6))}
 setContentView(root)
 window.decorView.systemUiVisibility=View.SYSTEM_UI_FLAG_LAYOUT_STABLE or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
 root.setOnApplyWindowInsetsListener { view, insets ->
  val topInset=if(Build.VERSION.SDK_INT>=30) insets.getInsets(WindowInsets.Type.statusBars() or WindowInsets.Type.displayCutout()).top else insets.systemWindowInsetTop
  val navBottom=if(Build.VERSION.SDK_INT>=30) insets.getInsets(WindowInsets.Type.navigationBars()).bottom else insets.systemWindowInsetBottom
  view.setPadding(dp(10),topInset+dp(8),dp(10),navBottom+dp(2))
  insets
 }
 val header=LinearLayout(this).apply{gravity=Gravity.CENTER_VERTICAL}
 val logo=RoundelView(this)
 header.addView(logo,LinearLayout.LayoutParams(dp(51),dp(51)).apply{setMargins(0,0,dp(10),0)})
 val heading=panel();heading.addView(label("BMW E46",27f,0xffffe4c4.toInt()).apply{setTypeface(Typeface.create("sans-serif-condensed",Typeface.BOLD_ITALIC));setPadding(0,0,0,0)});heading.addView(label("320i (M54B22)",15f,0xffc49a6d.toInt()).apply{setPadding(0,dp(3),0,0)});header.addView(heading,LinearLayout.LayoutParams(0,-2,1f));header.addView(E46FrontView(this),LinearLayout.LayoutParams(dp(136),dp(65)));root.addView(header,LinearLayout.LayoutParams(-1,dp(65)))
 // Reference layout: green connection state on the left, OBD icon and
 // actual negotiated protocol on the right, inside one bronze outlined bar.
 val statusBar=LinearLayout(this).apply{
  orientation=LinearLayout.HORIZONTAL;gravity=Gravity.CENTER_VERTICAL
  background=surface(0xff090706.toInt(),0xff754626.toInt(),12)
  setPadding(dp(7),0,dp(8),0)
 }
 status=label("●  Адаптер не подключён",13f,0xffb3a18c.toInt()).apply{
  setPadding(dp(3),0,0,0);gravity=Gravity.CENTER_VERTICAL;maxLines=1
  ellipsize=android.text.TextUtils.TruncateAt.END
 }
 statusBar.addView(status,LinearLayout.LayoutParams(0,dp(30),1f))
 protocolStatus=label("▦  —",11f,0xffeac7a1.toInt()).apply{
  setPadding(dp(4),0,0,0);gravity=Gravity.CENTER_VERTICAL
  maxLines=1;ellipsize=android.text.TextUtils.TruncateAt.END
 }
 statusBar.addView(protocolStatus,LinearLayout.LayoutParams(-2,dp(30)))
 root.addView(statusBar,LinearLayout.LayoutParams(-1,dp(32)).apply{setMargins(0,dp(3),0,dp(3))})
 connectButton=TextView(this).apply{text="⌁  ПОДКЛЮЧИТЬ ELM327";gravity=Gravity.CENTER;textSize=13f;setTextColor(0xffffbd73.toInt());background=surface(0xff241408.toInt(),0xff8c4d1a.toInt(),12);setOnClickListener{choose()}};root.addView(connectButton,LinearLayout.LayoutParams(-1,dp(28)).apply{setMargins(0,dp(4),0,dp(3))})
 val scroll=ScrollView(this);root.addView(scroll,LinearLayout.LayoutParams(-1,0,1f))
 val pages=panel();scroll.addView(pages)
 val dash=panel();val errors=panel();val blocks=panel();val settings=panel()
 val graphs=panel();val screens=listOf(dash,errors,blocks,settings)
 screens.forEach{pages.addView(it);it.visibility=android.view.View.GONE};dash.visibility=android.view.View.VISIBLE
 // All visible dashboard instruments are rendered in one responsive custom Canvas.
 cockpitView=CockpitView(this)
 dash.addView(cockpitView,LinearLayout.LayoutParams(-1,-2))
 count=label("Ошибки двигателя: не прочитаны",14f).apply{background=surface()};dash.addView(count)
 val exchange=label("Обмен с ЭБУ: ожидание",13f).apply{background=surface()};dash.addView(exchange)
 cockpitView.onActivity={val next=if(it) "Обмен с ЭБУ: получены данные" else "Обмен с ЭБУ: нет свежих данных";if(exchange.text.toString()!=next)exchange.text=next}
 button(dash,"Графики всех показателей"){cockpitView.showGraphs()}
 faults=label("Ещё не прочитаны",17f);errors.addView(faults)
 button(errors,"Прочитать ошибки"){pollingEnabled=false;task(true){requireReady();decodeErrors(cmd("03"))}}
 button(errors,"Ожидающие ошибки (Mode 07)"){task(true){requireReady();val result=decodePending(cmd("07"));runOnUiThread{AlertDialog.Builder(this).setTitle("Ожидающие ошибки").setMessage(result).setPositiveButton("Закрыть",null).show()}}}
 button(errors,"Готовность систем (Mode 01)"){task(true){requireReady();val result=readiness();runOnUiThread{AlertDialog.Builder(this).setTitle("Готовность систем").setMessage(result).setPositiveButton("Закрыть",null).show()}}}
 button(errors,"Стоп-кадр (Mode 02)"){task(true){requireReady();val result=freezeFrame();runOnUiThread{AlertDialog.Builder(this).setTitle("Стоп-кадр 0").setMessage(result).setPositiveButton("Закрыть",null).show()}}}
 button(errors,"Сброс ошибок двигателя"){pollingEnabled=false;AlertDialog.Builder(this).setTitle("Сброс OBD-II").setMessage("Заглушите мотор, оставьте зажигание включённым. Будут удалены ошибки, стоп-кадры и готовность экологических тестов.").setNegativeButton("Отмена",null).setPositiveButton("Сбросить"){_,_->pollingEnabled=false;task(true){requireReady();val rpm=pid("0C");check(rpm!=null && rpm.size>=2 && rpm[0]==0 && rpm[1]==0){"ЭБУ показывает работающий двигатель или не отвечает. Заглушите двигатель, оставьте зажигание включённым и повторите."};append("Отправляю OBD Mode 04");val response=cmd("04");check(Regex("(?m)^\\s*44(?:\\s|$|[0-9A-F]{2})").containsMatchIn(response.uppercase())){"ЭБУ не подтвердил сброс"};runOnUiThread{Toast.makeText(this,"ЭБУ подтвердил сброс",Toast.LENGTH_LONG).show()};decodeErrors(cmd("03"))}}.show()}
 blocks.addView(label("Модули BMW E46",22f));button(blocks,"Информация об ЭБУ и VIN"){task(true){requireReady();val result=ecuInfo();runOnUiThread{AlertDialog.Builder(this).setTitle("Информация об ЭБУ").setMessage(result).setPositiveButton("Закрыть",null).show()}}};blocks.addView(label("DME: связь проверяется через стандартный OBD-II; текущий протокол указан на главном экране после подключения.\nASC/ABS, SRS, IHKA, LCM и KOMBI: протокол и доступ пока не подтверждены. Обычный ELM327 может не поддерживать адресный обмен BMW.\n\nНиже только безопасная проверка возможностей адаптера. Это НЕ сканирование ошибок других блоков."));button(blocks,"Электронная проверка связи"){pollingEnabled=false;task(true){requireReady();append("=== Диагностический тест E46 (только чтение) ===");val lines=mutableListOf<String>();for(c in listOf("ATI","ATDP","ATDPN","ATKW","ATIGN","0100","0900","0902","090A")){val response=cmd(c).replace("\r"," ").replace("\n"," ").trim();lines.add(c+" → "+response.take(250))};lines.add("ABS/SRS/IHKA/LCM/KOMBI: НЕ ПРОВЕРЕНЫ. Для их адресного опроса нужен подтверждённый BMW-протокол и доступ к линии диагностики.");append(lines.joinToString("\n"));runOnUiThread{AlertDialog.Builder(this).setTitle("Результат электронного теста").setMessage(lines.joinToString("\n\n")).setPositiveButton("Закрыть",null).show()}}};
 button(blocks,"Проверить интерфейс K-Line"){task{check(socket!=null){"Подключите адаптер"};val responses=mutableListOf<String>();for(c in listOf("ATI","ATDP","ATDPN","ATKW","ATIGN")){responses.add(c+": "+cmd(c).replace("\r"," ").replace("\n"," "))};append("Проверка интерфейса завершена");runOnUiThread{AlertDialog.Builder(this).setTitle("Результат проверки K-Line").setMessage(responses.joinToString("\n")+"\n\nЭто сведения об адаптере, а не подтверждение связи с ABS/SRS.").setPositiveButton("ОК",null).show()}}}
 button(settings,"ДЕМО: электронный механик"){showDemo()}
 button(settings,"Выбрать другой адаптер"){choose(false)}
 button(settings,"Отключиться"){ready=false;try{socket?.close()}catch(_:Exception){};socket=null;status.text="● Адаптер не подключён";protocolStatus.text="▦  —";status.setTextColor(0xffb3a18c.toInt());connectButton.visibility=View.VISIBLE;cockpitView.clear();count.text="Ошибки двигателя: не прочитаны"}
 button(settings,"Поделиться журналом"){startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply{type="text/plain";putExtra(Intent.EXTRA_TEXT,journal.toString())},"Журнал диагностики"))}
 button(settings,"Сохранить журнал"){startActivityForResult(Intent(Intent.ACTION_CREATE_DOCUMENT).apply{addCategory(Intent.CATEGORY_OPENABLE);type="text/plain";putExtra(Intent.EXTRA_TITLE,"e46-log.txt")},22)}
 log=label("",12f);log.setTextIsSelectable(true);settings.addView(log)
 val nav=ClassicTabs(this){i->
  pollingEnabled=(i==0)
  screens.forEachIndexed{j,v->v.visibility=if(i==j)View.VISIBLE else View.GONE}
  if(i==3)log.text=journal.toString()
  scroll.scrollTo(0,0)
 }
 root.addView(nav,LinearLayout.LayoutParams(-1,dp(65)))
 if(getPreferences(0).contains("adapter")) choose()
 }
 override fun onStart(){super.onStart();active=true;handler.post(poll)}
 override fun onStop(){active=false;handler.removeCallbacks(poll);super.onStop()}
 private fun append(s:String) { runOnUiThread { journal.append(s).append('\n'); if(journal.length>120000) journal.delete(0,journal.length-100000); if(log.isShown) log.text=journal.toString() } }
 private fun task(priority:Boolean=false,action:()->Unit){if(!priority && !busy.compareAndSet(false,true))return;worker.execute{busy.set(true);try{action()}catch(e:Exception){append("Ошибка: "+e.message);runOnUiThread{Toast.makeText(this,e.message ?: "Ошибка связи",Toast.LENGTH_LONG).show();if(!ready)status.text="Нет связи";if(!ready)connectButton.visibility=View.VISIBLE;if(!ready)cockpitView.clear()}}finally{busy.set(false)}}}
 private fun choose(useSaved:Boolean=true){
 if(Build.VERSION.SDK_INT>=31 && checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT)!=PackageManager.PERMISSION_GRANTED){requestPermissions(arrayOf(Manifest.permission.BLUETOOTH_CONNECT),11);return}
 try{val adapter=getSystemService(BluetoothManager::class.java).adapter;check(adapter!=null && adapter.isEnabled){"Включите Bluetooth"};val devices=adapter.bondedDevices.toList();check(devices.isNotEmpty()){"Сначала сопрягите ELM327 в настройках Bluetooth"}
 val saved=devices.firstOrNull{it.address==getPreferences(0).getString("adapter","")}
 if(useSaved && saved!=null){connect(saved);return}
 AlertDialog.Builder(this).setTitle("Выберите адаптер").setItems(devices.map{(it.name ?: "Bluetooth")+" ("+it.address+")"}.toTypedArray()){_,n->connect(devices[n])}.show()
 }catch(e:Exception){Toast.makeText(this,e.message,Toast.LENGTH_LONG).show()}
 }
 private fun connect(device:BluetoothDevice){protocolDescription="";ready=false;status.text="Подключение…";protocolStatus.text="▦  Определение";status.setTextColor(0xffffc078.toInt());connectButton.visibility=View.VISIBLE;cockpitView.clear();task{ready=false;runOnUiThread{cockpitView.clear()};socket?.close();val s=device.createRfcommSocketToServiceRecord(uuid);socket=s;try{s.connect();for(c in listOf("ATZ","ATE0","ATL0","ATS1","ATH0","ATI","ATSP0","0100","ATDP","ATDPN")){val response=cmd(c);if(c=="ATDP")protocolDescription=response.lines().firstOrNull{it.isNotBlank() && !it.contains("ATDP",true)}?.trim().orEmpty().take(28);if(c=="0100")check(Regex("41\\s*00|4100").containsMatchIn(response.uppercase())){"Нет ответа двигателя"}};discoverPids();ready=true;runOnUiThread{getPreferences(0).edit().putString("adapter",device.address).apply();status.text="● ELM327 подключён";protocolStatus.text="▦  "+(protocolDescription.ifBlank{"Протокол неизвестен"});status.setTextColor(0xff80e044.toInt());connectButton.visibility=View.GONE;cockpitView.connection(true)};decodeErrors(cmd("03"))}catch(e:Exception){ready=false;s.close();socket=null;throw e}}}
 private fun cmd(c:String):String { val s=socket ?: error("Сначала подключите адаптер"); append("> "+c); s.outputStream.write((c+"\r").toByteArray(Charsets.US_ASCII)); s.outputStream.flush(); val input=s.inputStream; val result=StringBuilder(); val deadline=SystemClock.elapsedRealtime()+30000; while(SystemClock.elapsedRealtime()<deadline){ if(input.available()>0){ val b=input.read(); if(b<0) error("Соединение закрыто"); if(b==62){ val r=result.toString().trim(); append(r); return r }; result.append(b.toChar()) } else Thread.sleep(20) }; s.close(); socket=null; ready=false; live=false; runOnUiThread { status.text="Соединение прервано";protocolStatus.text="▦  —";connectButton.visibility=View.VISIBLE;cockpitView.clear() }; error("Тайм-аут: "+c+"; "+result) }
 private fun requireReady(){check(ready){"Сначала выполните проверку двигателя"}}
 private fun pid(code:String):List<Int>? {
  val raw=cmd("01"+code).uppercase(java.util.Locale.US)
  // ELM clones return spaced bytes, compact hex, or an echoed command.
  // Match a complete 41 xx response, not incidental text elsewhere.
  val normalized=raw.lines().map { line ->
   line.replace(Regex("^\\s*[0-9A-F]{1,3}:\\s*"),"")
    .replace(Regex("[^0-9A-F]"),"")
  }
  val needed=when(code){"0C","10"->2;else->1}
  for(line in normalized){
   val match=Regex("41"+code+"([0-9A-F]{"+(needed*2)+",})").find(line) ?: continue
   val payload=match.groupValues[1]
   if(payload.length<needed*2)continue
   return (0 until needed).map{payload.substring(it*2,it*2+2).toInt(16)}
  }
  return null
 }
 private fun sample(){
  if(!ready || !pollingEnabled)return
  // Always request RPM first; only one secondary PID per cycle, avoiding long refresh gaps.
  val rpmBytes=if(supportedPids?.contains("0C")!=false)pid("0C") else null
  val rpm=if(rpmBytes!=null && rpmBytes.size>=2)(rpmBytes[0]*256+rpmBytes[1])/4f else null
  runOnUiThread{if(rpm!=null)cockpitView.rpm(rpm)}
  if(!ready || !pollingEnabled)return
  val secondary=listOf("05" to "ОЖ","0D" to "Скорость","06" to "Краткосрочная 1–3","07" to "Долгосрочная 1–3","08" to "Краткосрочная 4–6","09" to "Долгосрочная 4–6","0F" to "Воздух","0B" to "Давление","10" to "ДМРВ","11" to "Дроссель","14" to "Лямбда B1S1 (В)","18" to "Лямбда B2S1 (В)").filter{supportedPids?.contains(it.first)!=false}
  if(secondary.isEmpty()){if(voltageTick++ % 9==0){val voltage=cmd("ATRV");runOnUiThread{cockpitView.metric("Напряжение",voltage)}};return}
  val (p,label)=secondary[secondaryIndex++ % secondary.size]
  val v=pid(p);val a=v?.getOrNull(0);val b=v?.getOrNull(1)
  val result=if(a==null)"—" else when(p){"05","0F"->(a-40).toString()+" °C";"0D"->a.toString()+" км/ч";"0B"->a.toString()+" кПа";"10"->if(b!=null)String.format(java.util.Locale.US,"%.2f г/с",(a*256+b)/100.0) else "—";"14","18"->String.format(java.util.Locale.US,"%.3f В",a/200.0);"11"->String.format(java.util.Locale.US,"%.1f %%",a*100.0/255);else->String.format(java.util.Locale.US,"%+.1f %%",(a-128)*100.0/128)}
  runOnUiThread{cockpitView.metric(label,result);if(label in correctionTiles){val pct=if(a==null)null else (a-128)*100.0/128;}}
  if(ready && pollingEnabled && voltageTick++ % 9==0){val voltage=cmd("ATRV");runOnUiThread{cockpitView.metric("Напряжение",voltage)}}
 }
 private data class EngineSnapshot(val rpm:Int,val coolant:Int,val voltage:Double,val trim1:Double,val trim2:Double,val maf:Double)
 private fun assessEngine(s:EngineSnapshot):String {
  val findings=mutableListOf<String>()
  if(s.rpm in 550..1000 && s.trim1>12 && s.trim2>12)findings.add("Оба банка обеднены: проверить герметичность впуска, КВКГ, ДМРВ и подачу топлива. Для различения причин сравнить коррекции при 2500 об/мин.")
  else if(kotlin.math.abs(s.trim1-s.trim2)>10)findings.add("Разница коррекций банков: проверить локальные утечки, форсунки и кислородные датчики.")
  if(s.rpm>500 && s.voltage<12.5)findings.add("Низкое напряжение при работающем моторе: проверить зарядку и измерить напряжение мультиметром.")
  if(s.coolant>110)findings.add("Высокая температура: проверить систему охлаждения.")
  if(s.coolant<80)findings.add("Двигатель недостаточно прогрет. Термостат оценивается только по кривой прогрева.")
  if(s.rpm in 550..1000 && s.maf<1.5)findings.add("Низкий расход воздуха на холостом ходу: проверить достоверность показаний ДМРВ.")
  return if(findings.isEmpty())"По этим параметрам явных отклонений не обнаружено. Это не подтверждает исправность двигателя." else findings.joinToString("\n\n")
 }
 private fun showDemo(){
  val names=arrayOf("Исправный двигатель","Обеднение обоих банков","Низкая зарядка","Непрогретый двигатель","Низкий расход воздуха","Разница банков")
  val samples=listOf(EngineSnapshot(700,94,14.1,2.0,3.0,3.5),EngineSnapshot(720,94,14.1,18.0,17.0,3.2),EngineSnapshot(700,94,11.9,2.0,3.0,3.5),EngineSnapshot(700,65,14.1,2.0,3.0,3.5),EngineSnapshot(700,94,14.1,5.0,6.0,0.9),EngineSnapshot(700,94,14.1,18.0,1.0,3.5))
  AlertDialog.Builder(this).setTitle("ДЕМО — искусственные данные").setItems(names){_,i->
   val s=samples[i]
   val report="ДЕМО: не данные автомобиля\n\nОбороты: ${s.rpm}\nОЖ: ${s.coolant} °C\nНапряжение: ${s.voltage} В\nКоррекции: ${s.trim1}% / ${s.trim2}%\nДМРВ: ${s.maf} г/с\n\n"+assessEngine(s)
   AlertDialog.Builder(this).setTitle("ДЕМО — "+names[i]).setMessage(report).setPositiveButton("Закрыть",null).show()
  }.setNegativeButton("Отмена",null).show()
 }
 private fun readiness():String {
  val raw=cmd("0101");val hex=raw.uppercase().lines().map{it.replace(" ","").trim()}.firstOrNull{it.startsWith("4101") && it.length>=12 && it.matches(Regex("[0-9A-F]+"))} ?: return "Нет подтверждённого ответа PID 01"
  val a=hex.substring(4,6).toInt(16);val b=hex.substring(6,8).toInt(16);val c=hex.substring(8,10).toInt(16);val d=hex.substring(10,12).toInt(16)
  val out=mutableListOf("Check Engine: "+if(a and 128 !=0)"включён" else "выключен","Количество кодов: "+(a and 127))
  fun monitor(name:String,supported:Boolean,incomplete:Boolean){out.add(name+": "+if(!supported)"не поддерживается" else if(incomplete)"не завершён" else "завершён")}
  listOf("Пропуски зажигания","Топливная система","Компоненты").forEachIndexed{i,n->monitor(n,b and (1 shl i)!=0,b and (1 shl (i+4))!=0)}
  if(b and 8==0){listOf("Катализатор","Подогрев катализатора","EVAP","Вторичный воздух","Хладагент кондиционера","Кислородные датчики","Подогрев кислородных датчиков","EGR/VVT").forEachIndexed{i,n->monitor(n,c and (1 shl i)!=0,d and (1 shl i)!=0)}}else out.add("Дизельные мониторы пока не расшифровываются")
  return out.joinToString("\n")
 }
 private fun ecuInfo():String {
  val out=mutableListOf("Протокол: "+protocolDescription,"Адаптер: "+cmd("ATI"))
  for((pid,name) in listOf("02" to "VIN","04" to "Калибровка","0A" to "Имя ЭБУ")){
   val raw=cmd("09"+pid);val prefix="49"+pid
   val chunks=raw.uppercase().lines().map{it.replace(" ","").trim()}.filter{it.startsWith(prefix)&&it.length>=6&&it.matches(Regex("[0-9A-F]+"))}.sortedBy{it.substring(4,6)}
   val decoded=chunks.joinToString(""){line->line.drop(6).chunked(2).mapNotNull{it.toIntOrNull(16)}.filter{it in 32..126}.map{it.toChar()}.joinToString("")}.trim()
   out.add(name+": "+if(pid=="02" && !decoded.matches(Regex("[A-HJ-NPR-Z0-9]{17}")) || decoded.isBlank())"не получено / не поддерживается" else decoded)
  };return out.joinToString("\n")
 }
 private fun decodePending(raw:String):String {
  val codes=linkedSetOf<String>();var valid=false
  for(line in raw.uppercase().lines()){val clean=line.replace(" ","").trim();if(!clean.startsWith("47") || !clean.matches(Regex("[0-9A-F]+")) || clean.length%2!=0)continue;valid=true;val bytes=clean.drop(2).chunked(2).mapNotNull{it.toIntOrNull(16)};for(i in 0 until bytes.size-1 step 2){val a=bytes[i];val b=bytes[i+1];if(a==0 && b==0)continue;codes.add("PCBU"[a shr 6].toString()+((a shr 4) and 3).toString()+(a and 15).toString(16).uppercase()+b.toString(16).padStart(2,'0').uppercase())}}
  return if(!valid)"Нет подтверждённого ответа Mode 07" else if(codes.isEmpty())"Ожидающих кодов нет" else codes.joinToString("\n")
 }
 private fun freezeFrame():String {
  val lines=mutableListOf<String>()
  for((code,name) in listOf("05" to "Температура ОЖ","0C" to "Обороты","0D" to "Скорость","04" to "Нагрузка","06" to "STFT банк 1","07" to "LTFT банк 1","08" to "STFT банк 2","09" to "LTFT банк 2")){
   val raw=cmd("02"+code+"00");val prefix="42"+code+"00";val payload=raw.uppercase().lines().map{it.replace(" ","").trim()}.firstOrNull{it.startsWith(prefix) && it.matches(Regex("[0-9A-F]+"))}?.drop(prefix.length)
   val a=payload?.take(2)?.toIntOrNull(16);val b=payload?.drop(2)?.take(2)?.toIntOrNull(16)
   if(a!=null){val value=when(code){"05"->"${a-40} °C";"0C"->if(b!=null)"${(a*256+b)/4} об/мин" else "—";"0D"->"$a км/ч";"04"->String.format(java.util.Locale.US,"%.1f %%",a*100.0/255);else->String.format(java.util.Locale.US,"%+.1f %%",(a-128)*100.0/128)};lines.add("$name: $value")}
  };return if(lines.isEmpty())"Стоп-кадр не получен или не поддерживается" else lines.joinToString("\n")
 }
 private fun decodeErrors(r:String){ val codes=linkedSetOf<String>(); var valid=false; for(line in r.uppercase().lines()){ val clean=line.trim().replace(" ",""); if(!clean.startsWith("43") || !clean.matches(Regex("[0-9A-F]+")) || clean.length%2!=0) continue; valid=true; val bytes=clean.drop(2).chunked(2).mapNotNull{it.toIntOrNull(16)}; for(i in 0 until bytes.size-1 step 2){val a=bytes[i]; val b=bytes[i+1]; if(a==0 && b==0) continue; codes.add("PCBU"[a shr 6].toString()+((a shr 4) and 3).toString()+(a and 15).toString(16).uppercase()+b.toString(16).padStart(2,'0').uppercase()) } }; val dict=mapOf("P0300" to "Множественные пропуски зажигания","P0301" to "Пропуски цилиндра 1","P0302" to "Пропуски цилиндра 2","P0303" to "Пропуски цилиндра 3","P0304" to "Пропуски цилиндра 4","P0305" to "Пропуски цилиндра 5","P0306" to "Пропуски цилиндра 6","P0101" to "Диапазон сигнала ДМРВ","P0128" to "Температура ниже регулируемой термостатом","P0420" to "Эффективность катализатора, банк 1","P0430" to "Эффективность катализатора, банк 2","P0172" to "Богатая смесь, банк 1","P0175" to "Богатая смесь, банк 2","P0442" to "Малая утечка EVAP","P0455" to "Большая утечка EVAP","P1347" to "Пропуски цилиндра 3 с отключением топлива (BMW)","P1343" to "Пропуски цилиндра 1 с отключением топлива (BMW)","P0171" to "Бедная смесь, банк 1","P0174" to "Бедная смесь, банк 2","P0160" to "Нет активности датчика кислорода, банк 2 датчик 2","P0161" to "Цепь нагревателя, банк 2 датчик 2"); val result=if(!valid) "Нет подтверждённого ответа ECU" else if(codes.isEmpty()) "Сохранённых кодов OBD-II нет" else codes.joinToString("\n\n"){it+" — "+(dict[it] ?: "Расшифровка пока отсутствует")}; append(result); runOnUiThread{faults.text=result;count.text=if(valid) "Ошибки двигателя: "+codes.size else "Ошибки: нет ответа"} }
 override fun onActivityResult(requestCode:Int,resultCode:Int,data:Intent?){super.onActivityResult(requestCode,resultCode,data); if(requestCode==22 && resultCode==RESULT_OK){try{data?.data?.let{contentResolver.openOutputStream(it)?.use{out->out.write(journal.toString().toByteArray())}}}catch(e:Exception){append("Ошибка сохранения: "+e.message)}}}
 override fun onDestroy(){live=false; ready=false; try{socket?.close()}catch(_:Exception){}; worker.shutdownNow(); super.onDestroy()}
}
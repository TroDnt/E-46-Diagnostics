package com.e46.diagnostics
import android.Manifest
import android.app.*
import android.bluetooth.*
import android.hardware.usb.UsbManager
import android.hardware.usb.UsbDevice
import com.hoho.android.usbserial.driver.FtdiSerialDriver
import com.hoho.android.usbserial.driver.UsbSerialProber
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
 private val poll=object:Runnable { override fun run(){ if(active && pollingEnabled && ready && busy.get()==0) task { sample() }; if(active) handler.postDelayed(this,250) } }
 private val reference by lazy { TechnicalReference(this) }
 private lateinit var faults: TextView
 @Volatile private var live = false
 @Volatile private var ready = false
 private val busy = java.util.concurrent.atomic.AtomicInteger(0)
 @Volatile private var scanning=false
 @Volatile private var reconnectAllowed=false
 @Volatile private var lastDevice:BluetoothDevice?=null
 private val retryConnection=Runnable{if(active && reconnectAllowed && !ready && !scanning){lastDevice?.let{connect(it,true)}}}
 private val usbPermissionAction="com.e46.diagnostics.USB_PERMISSION"
 private var pendingUsb:UsbDevice?=null
 private var usbReceiverRegistered=false
 private val usbReceiver=object:BroadcastReceiver(){override fun onReceive(context:Context,intent:Intent){
  if(intent.action!=usbPermissionAction)return
  val device=pendingUsb?:return;pendingUsb=null
  val manager=getSystemService(UsbManager::class.java)
  if(manager.hasPermission(device))startUsbModuleScan(device) else Toast.makeText(this@MainActivity,"Доступ к USB не предоставлен",Toast.LENGTH_LONG).show()
 }}
 private lateinit var moduleButton:Button
 private lateinit var scanProgress:ProgressBar
 private lateinit var scanText:TextView
 private lateinit var scanTrace:TextView
 private val moduleRows=linkedMapOf<String,TextView>()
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
 if(Build.VERSION.SDK_INT>=33)registerReceiver(usbReceiver,IntentFilter(usbPermissionAction),Context.RECEIVER_NOT_EXPORTED) else registerReceiver(usbReceiver,IntentFilter(usbPermissionAction))
 usbReceiverRegistered=true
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
 button(dash,"Справочник BMW E46"){reference.show()}
 button(errors,"Статьи по найденным ошибкам"){val codes=Regex("[PCBU][0-9A-F]{4}").findAll(faults.text).map{it.value}.distinct().toList();if(codes.isEmpty())reference.show() else AlertDialog.Builder(this).setTitle("Выберите код").setItems(codes.toTypedArray()){_,i->reference.show(codes[i])}.show()}
 button(errors,"Прочитать ошибки"){pollingEnabled=false;task(true){requireReady();decodeErrors(cmd("03"))}}
 button(errors,"Ожидающие ошибки (Mode 07)"){task(true){requireReady();val result=decodePending(cmd("07"));runOnUiThread{AlertDialog.Builder(this).setTitle("Ожидающие ошибки").setMessage(result).setPositiveButton("Закрыть",null).show()}}}
 button(errors,"Готовность систем (Mode 01)"){task(true){requireReady();val result=readiness();runOnUiThread{AlertDialog.Builder(this).setTitle("Готовность систем").setMessage(result).setPositiveButton("Закрыть",null).show()}}}
 button(errors,"Стоп-кадр (Mode 02)"){task(true){requireReady();val result=freezeFrame();runOnUiThread{AlertDialog.Builder(this).setTitle("Стоп-кадр 0").setMessage(result).setPositiveButton("Закрыть",null).show()}}}
 button(errors,"Сброс ошибок двигателя"){pollingEnabled=false;AlertDialog.Builder(this).setTitle("Сброс OBD-II").setMessage("Заглушите мотор, оставьте зажигание включённым. Будут удалены ошибки, стоп-кадры и готовность экологических тестов.").setNegativeButton("Отмена",null).setPositiveButton("Сбросить"){_,_->pollingEnabled=false;task(true){requireReady();val rpm=pid("0C");check(rpm!=null && rpm.size>=2 && rpm[0]==0 && rpm[1]==0){"ЭБУ показывает работающий двигатель или не отвечает. Заглушите двигатель, оставьте зажигание включённым и повторите."};append("Отправляю OBD Mode 04");val response=cmd("04");check(Regex("(?m)^\\s*44(?:\\s|$|[0-9A-F]{2})").containsMatchIn(response.uppercase())){"ЭБУ не подтвердил сброс"};runOnUiThread{Toast.makeText(this,"ЭБУ подтвердил сброс",Toast.LENGTH_LONG).show()};decodeErrors(cmd("03"))}}.show()}
 buildModulesPage(blocks)
 button(settings,"Выбрать другой адаптер"){choose(false)}
 button(settings,"Отключиться"){reconnectAllowed=false;handler.removeCallbacks(retryConnection);ready=false;try{socket?.close()}catch(_:Exception){};socket=null;status.text="● Адаптер не подключён";protocolStatus.text="▦  —";status.setTextColor(0xffb3a18c.toInt());connectButton.visibility=View.VISIBLE;cockpitView.clear();count.text="Ошибки двигателя: не прочитаны"}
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
 override fun onStop(){active=false;handler.removeCallbacks(poll);handler.removeCallbacks(retryConnection);super.onStop()}
 private fun append(s:String) { runOnUiThread { journal.append(s).append('\n'); if(journal.length>120000) journal.delete(0,journal.length-100000); if(log.isShown) log.text=journal.toString() } }
 private fun task(priority:Boolean=false,action:()->Unit){if(priority)busy.incrementAndGet() else if(!busy.compareAndSet(0,1))return;worker.execute{try{action()}catch(e:Exception){append("Ошибка: "+e.message);runOnUiThread{Toast.makeText(this,e.message ?: "Ошибка связи",Toast.LENGTH_LONG).show();if(!ready)status.text="Нет связи";if(!ready)connectButton.visibility=View.VISIBLE;if(!ready)cockpitView.clear()}}finally{busy.decrementAndGet()}}}
 private fun choose(useSaved:Boolean=true){
 if(Build.VERSION.SDK_INT>=31 && checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT)!=PackageManager.PERMISSION_GRANTED){requestPermissions(arrayOf(Manifest.permission.BLUETOOTH_CONNECT),11);return}
 try{val adapter=getSystemService(BluetoothManager::class.java).adapter;check(adapter!=null && adapter.isEnabled){"Включите Bluetooth"};val devices=adapter.bondedDevices.toList();check(devices.isNotEmpty()){"Сначала сопрягите ELM327 в настройках Bluetooth"}
 val saved=devices.firstOrNull{it.address==getPreferences(0).getString("adapter","")}
 if(useSaved && saved!=null){connect(saved);return}
 AlertDialog.Builder(this).setTitle("Выберите адаптер").setItems(devices.map{(it.name ?: "Bluetooth")+" ("+it.address+")"}.toTypedArray()){_,n->connect(devices[n])}.show()
 }catch(e:Exception){Toast.makeText(this,e.message,Toast.LENGTH_LONG).show()}
 }
 private fun connect(device:BluetoothDevice,retry:Boolean=false){if(scanning)return;handler.removeCallbacks(retryConnection);lastDevice=device;reconnectAllowed=true;protocolDescription="";ready=false;status.text="Подключение…";protocolStatus.text="▦  Определение";status.setTextColor(0xffffc078.toInt());connectButton.visibility=View.VISIBLE;cockpitView.clear();task(true){ready=false;runOnUiThread{cockpitView.clear()};socket?.close();val s=device.createRfcommSocketToServiceRecord(uuid);socket=s;try{s.connect();for(c in listOf("ATZ","ATE0","ATL0","ATS1","ATH0","ATI","ATSP0","0100","ATDP","ATDPN")){val response=cmd(c);if(c=="ATDP")protocolDescription=response.lines().firstOrNull{it.isNotBlank() && !it.contains("ATDP",true)}?.trim().orEmpty().take(28);if(c=="0100")check(Regex("41\\s*00|4100").containsMatchIn(response.uppercase())){"Нет ответа двигателя"}};discoverPids();ready=true;runOnUiThread{getPreferences(0).edit().putString("adapter",device.address).apply();status.text="● ELM327 подключён";protocolStatus.text="▦  "+(protocolDescription.ifBlank{"Протокол неизвестен"});status.setTextColor(0xff80e044.toInt());connectButton.visibility=View.GONE;cockpitView.connection(true)};decodeErrors(cmd("03"))}catch(e:Exception){ready=false;reconnectAllowed=false;s.close();socket=null;throw e}}}
 private fun cmd(c:String,timeoutMs:Long=12000L):String {
  val link=socket ?: error("Сначала подключите адаптер")
  append("> "+c)
  try{
   val input=link.inputStream
   // Drop orphan bytes only before a NEW command; log them rather than
   // attributing a late Mode 09 frame to the following request.
   val stray=StringBuilder()
   val drainEnd=SystemClock.elapsedRealtime()+150L
   while(input.available()>0 && SystemClock.elapsedRealtime()<drainEnd){val v=input.read();if(v<0)break;stray.append(v.toChar())}
   if(stray.isNotBlank())append("Поздний ответ (не используется): "+stray)
   link.outputStream.write((c+"\r").toByteArray(Charsets.US_ASCII));link.outputStream.flush()
   val result=StringBuilder();val deadline=SystemClock.elapsedRealtime()+timeoutMs
   while(SystemClock.elapsedRealtime()<deadline){
    if(input.available()>0){
     val v=input.read();if(v<0)error("Соединение закрыто")
     if(v==62){val response=result.toString().trim();append(response);return response}
     result.append(v.toChar())
    }else Thread.sleep(10)
   }
   error("Тайм-аут: "+c+"; "+result)
  }catch(e:Exception){
   val wasReady=ready;ready=false;live=false
   try{link.close()}catch(_:Exception){}
   if(socket===link)socket=null
   runOnUiThread{
    status.text="Соединение прервано";status.setTextColor(0xffffb05a.toInt());protocolStatus.text="▦  —"
    connectButton.visibility=View.VISIBLE;cockpitView.clear()
    if(wasReady && reconnectAllowed && !scanning && active){handler.removeCallbacks(retryConnection);handler.postDelayed(retryConnection,1800)}
   }
   throw e
  }
 }
 private fun requireReady(){check(ready){"Сначала подключите ELM327 к двигателю"}}
 private fun pid(code:String):List<Int>? {
  val raw=cmd("01"+code).uppercase(java.util.Locale.US)
  // ELM clones return spaced bytes, compact hex, or an echoed command.
  // Match a complete 41 xx response, not incidental text elsewhere.
  val needed=when(code){"0C","10","14","18"->2;else->1}
  for(line in raw.lines()){
   val hex=line.trim().replace(Regex("^\\s*[0-9A-F]{1,3}:\\s*"),"").replace(Regex("\\s+"),"")
   if(!hex.matches(Regex("[0-9A-F]+")) || hex.length%2!=0 || !hex.startsWith("41"+code) || hex.length<4+needed*2)continue
   return (0 until needed).map{hex.substring(4+it*2,6+it*2).toInt(16)}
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
 private fun buildModulesPage(blocks:LinearLayout){
  blocks.addView(label("Диагностика блоков BMW",22f).apply{setTypeface(null,Typeface.BOLD)})
  blocks.addView(label("Включите зажигание, двигатель заглушите. Только чтение. Bluetooth ELM327 — OBD-II и эксперимент ABS; USB K+DCAN (FTDI) — BMW DS2.",13f))
  moduleButton=Button(this).apply{text="Проверить блоки";isAllCaps=false;setTextColor(-1);backgroundTintList=android.content.res.ColorStateList.valueOf(0xff784615.toInt());setOnClickListener{startModuleScan()}}
  blocks.addView(moduleButton)
  scanProgress=ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal).apply{max=4;progress=0;progressTintList=android.content.res.ColorStateList.valueOf(0xffffa43b.toInt())}
  blocks.addView(scanProgress,LinearLayout.LayoutParams(-1,dp(9)))
  scanText=label("Готов к проверке",14f);blocks.addView(scanText)
  for((id,name) in listOf("ELM" to "Интерфейс • ELM327 / K+DCAN","DME" to "DME • двигатель","ABS" to "ABS / DSC • тормоза","SRS" to "MRS / SRS • подушки","KOMBI" to "KOMBI • приборная панель","IHKA" to "IHKA • климат","LCM" to "LCM / LSZ • свет","GM" to "GM / ZKE • кузов","EWS" to "EWS • иммобилайзер")){
   val tile=panel().apply{background=surface(0xff0d0906.toInt(),0xff67401e.toInt(),10)}
   tile.addView(label(name,16f,0xffffc079.toInt()).apply{setTypeface(null,Typeface.BOLD);setPadding(dp(10),dp(7),dp(10),0)})
   val state=label("○ Не проверено",13f,0xffbca58a.toInt()).apply{setPadding(dp(10),dp(4),dp(10),dp(8))}
   tile.addView(state);moduleRows[id]=state
   blocks.addView(tile,LinearLayout.LayoutParams(-1,-2).apply{setMargins(0,dp(4),0,dp(3))})
  }
  blocks.addView(label("Журнал проверки",16f))
  scanTrace=label("Команды и ответы появятся здесь.",11f).apply{setTextIsSelectable(true);background=surface()}
  blocks.addView(scanTrace)
 }
 private fun moduleState(id:String,message:String,color:Int=0xffffc079.toInt()){
  append("Блок "+id+": "+message)
  runOnUiThread{moduleRows[id]?.apply{text=message;setTextColor(color)}}
 }
 private fun scanStep(step:Int,message:String){runOnUiThread{scanProgress.progress=step;scanText.text=message}}
 private fun scanCommand(c:String,ms:Long=4500L):String{
  runOnUiThread{scanText.text="Запрос: "+c;scanTrace.append("\n> "+c)}
  val result=cmd(c,ms)
  runOnUiThread{scanTrace.append("\n"+result.take(1200))}
  return result
 }
 private fun startModuleScan(){
  if(scanning)return
  if(!ready){
   val manager=getSystemService(UsbManager::class.java)
   val cable=UsbSerialProber.getDefaultProber().findAllDrivers(manager).firstOrNull{it is FtdiSerialDriver && it.device.vendorId==0x0403}
   if(cable==null){Toast.makeText(this,"Подключите ELM327 или USB K+DCAN (FTDI) через OTG",Toast.LENGTH_LONG).show();return}
   AlertDialog.Builder(this).setTitle("BMW DS2 через USB").setMessage("Убедитесь, что это автомобильный кабель K+DCAN/KKL с поддержкой обеих диагностических K-линий E46, зажигание включено, двигатель заглушен. Только чтение идентификации и памяти неисправностей.").setNegativeButton("Отмена",null).setPositiveButton("Проверить"){_,_->
    if(manager.hasPermission(cable.device))startUsbModuleScan(cable.device) else {
     pendingUsb=cable.device
     manager.requestPermission(cable.device,PendingIntent.getBroadcast(this,0,Intent(usbPermissionAction).setPackage(packageName),PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE))
    }
   }.show();return
  }
  scanProgress.max=4
  scanning=true;moduleButton.isEnabled=false;moduleButton.text="Проверка выполняется…"
  scanProgress.progress=0;scanTrace.text="Начало проверки (только чтение)"
  moduleRows.values.forEach{it.text="○ Ожидание";it.setTextColor(0xffbca58a.toInt())}
  task(true){
   var changedProtocol=false
   try{
    scanStep(0,"Проверка зажигания и двигателя")
    val rpm=pid("0C")
    check(rpm!=null && rpm.size>=2 && rpm[0]==0 && rpm[1]==0){"Заглушите двигатель, оставьте зажигание включённым"}
    val version=scanCommand("ATI");val protocol=scanCommand("ATDP");val ignition=scanCommand("ATIGN")
    moduleState("ELM","✓ "+version+" • "+protocol+" • зажигание "+ignition,0xff7ade58.toInt())
    scanStep(1,"Чтение двигателя")
    val raw=scanCommand("03");decodeErrors(raw)
    val stored=dtcCodes(raw,"43")
    val pendingRaw=scanCommand("07");val pending=decodePending(pendingRaw)
    val info=ecuInfo()
    moduleState("DME",if(stored==null)"Нет подтверждённого ответа Mode 03" else "✓ Ответ получен. Сохранённые: "+stored.size+"\n"+stored.joinToString("\n"){it+" — "+dtcDescription(it)}+"\nОжидающие: "+pending+"\n"+info,if(stored==null)0xffffa55c.toInt() else 0xff7ade58.toInt())
    scanStep(2,"Проверка адресного доступа ABS / DSC")
    // The E46 MK60 uses a BMW-specific KWP frame B8 29 F1 02 1A 80.
    // ELM ISO-9141 mode preserves the fixed three-byte header and adds
    // the additive checksum. This is an EXPERIMENTAL read-identification
    // probe, not DS2 or a confirmed fault memory read.
    moduleState("ABS","… Настройка адресного запроса MK60 (эксперимент)")
    changedProtocol=true;ready=false
    val setup=listOf("ATPC","ATTP3","ATIB96","ATSW00","ATH1","ATAL","ATSHB829F1","ATSRF1","ATST96","ATBI")
    val failed=setup.firstOrNull{!scanCommand(it).lines().any{line->line.trim().equals("OK",true)}}
    if(failed!=null){
     moduleState("ABS","! Не отправлено: адаптер не принял "+failed,0xffffa55c.toInt())
    }else{
     moduleState("ABS","… Отправка запроса идентификации 1A 80, адрес 29")
     val answer=scanCommand("021A80",6500L)
     val frames=answer.uppercase().lines().map{it.trim().replace(Regex("\\s+"),"")}.filter{it.matches(Regex("[0-9A-F]+"))&&it.length%2==0}.map{it.chunked(2).map{b->b.toInt(16)}}
     // Require actual addressed frame + length + additive checksum.
     val matched=frames.firstOrNull{f->f.size>=6 && f[0]==0xB8 && f[1]==0xF1 && f[2]==0x29 && f[3]+5==f.size && (f.dropLast(1).sum() and 255)==f.last() && (f[4]==0x5A || (f[4]==0x7F && f.getOrNull(5)==0x1A))}
     if(matched!=null){
      val confirmed=matched[4]==0x5A && matched.getOrNull(5)==0x80
      moduleState("ABS",if(confirmed)"✓ Блок ответил на идентификацию. Ошибки пока не прочитаны.\n"+answer else "! Адресный ответ получен, идентификация не подтверждена.\n"+answer,if(confirmed)0xff7ade58.toInt() else 0xffffa55c.toInt())
     }else moduleState("ABS","! Запрос отправлен, достоверного ответа блока нет.\n"+answer.take(300),0xffffa55c.toInt())
    }
    scanStep(3,"Проверка возможности DS2")
    for(id in listOf("SRS","KOMBI","IHKA","LCM","GM","EWS"))moduleState(id,"○ Не опрошен: стандартный ELM327 не передаёт BMW DS2. Нужен совместимый K-Line интерфейс.",0xffbca58a.toInt())
   }catch(e:Exception){
    append("Проверка прервана: "+e.message)
    runOnUiThread{scanTrace.append("\nПроверка прервана: "+e.message);moduleRows.values.filter{it.text.toString().startsWith("○ Ожидание")||it.text.toString().startsWith("…")}.forEach{it.text="○ Не проверено: проверка прервана"}}
   }finally{
    if(changedProtocol && socket!=null){
     scanStep(3,"Восстановление стандартного OBD-II")
     try{
      for(c in listOf("ATZ","ATE0","ATL0","ATS1","ATH0","ATSP0"))scanCommand(c,8000L)
      val reply=scanCommand("0100",20000L)
      check(reply.uppercase().lines().any{it.replace(" ","").trim().startsWith("4100")}){"Двигатель не ответил после восстановления"}
      protocolDescription=scanCommand("ATDP").lines().firstOrNull{it.isNotBlank()}.orEmpty()
      discoverPids();ready=true
      runOnUiThread{status.text="● ELM327 подключён";status.setTextColor(0xff80e044.toInt());protocolStatus.text="▦  "+protocolDescription;connectButton.visibility=View.GONE;cockpitView.connection(true)}
     }catch(e:Exception){ready=false;try{socket?.close()}catch(_:Exception){};socket=null;append("Ошибка восстановления OBD-II: "+e.message)}
    }
    scanning=false
    runOnUiThread{
     if(!ready){status.text="Нет связи";connectButton.visibility=View.VISIBLE;cockpitView.clear()}
     scanProgress.progress=4;scanText.text=if(ready)"Проверка завершена. Результаты ниже." else "Проверка завершена / связь потеряна. Подключите ELM327 снова."
     moduleButton.isEnabled=true;moduleButton.text="Проверить блоки"
    }
   }
  }
 }
 private fun startUsbModuleScan(device:UsbDevice){
  if(scanning||ready)return
  reconnectAllowed=false;handler.removeCallbacks(retryConnection)
  scanning=true;moduleButton.isEnabled=false;moduleButton.text="Проверка DS2…";scanProgress.max=9;scanProgress.progress=0
  scanTrace.text="USB DS2 • 9600, 8E1, только чтение"
  moduleRows.values.forEach{it.text="○ Ожидание";it.setTextColor(0xffbca58a.toInt())}
  task(true){
   var completed=0
   try{
    val manager=getSystemService(UsbManager::class.java)
    val driver=UsbSerialProber.getDefaultProber().probeDevice(device) as? FtdiSerialDriver ?: error("Не найден FTDI")
    val port=driver.ports.firstOrNull()?:error("Нет последовательного порта")
    val connection=manager.openDevice(device)?:error("Нет доступа к USB")
    try{
     port.open(connection)
     port.setParameters(9600,8,com.hoho.android.usbserial.driver.UsbSerialPort.STOPBITS_1,com.hoho.android.usbserial.driver.UsbSerialPort.PARITY_EVEN)
     val ds2=Ds2Reader(port){line->append(line);runOnUiThread{scanTrace.append("\n"+line)}}
     moduleState("ELM","✓ USB FTDI открыт. BMW DS2, 9600 8E1",0xff7ade58.toInt())
     completed=1;scanStep(completed,"Интерфейс открыт")
     for((id,address) in listOf("DME" to 0x12,"ABS" to 0x56,"SRS" to 0xA4,"KOMBI" to 0x80,"IHKA" to 0x5B,"LCM" to 0xD0,"GM" to 0x00,"EWS" to 0x44)){
      val hex=String.format(java.util.Locale.US,"%02X",address)
      moduleState(id,"… Запрос DS2 IDENT, адрес "+hex)
      scanStep(completed,"Чтение "+id+" ("+hex+")")
      val ident=ds2.request(address,0x00)
      if(ident==null){
       moduleState(id,"! Отправлено, ответа DS2 нет. Возможен другой протокол или недоступная линия.",0xffffa55c.toInt())
      }else if(ident[2].toInt() and 255 !=0xA0){
       moduleState(id,"! Блок ответил, IDENT отклонён. "+ds2.hex(ident),0xffffa55c.toInt())
      }else{
       moduleState(id,"✓ Идентификация: "+ds2.hex(ident)+"\n… Чтение памяти неисправностей")
       val memory=ds2.request(address,0x04)
       if(memory!=null && (memory[2].toInt() and 255)==0xA0){
        moduleState(id,"✓ Идентификация: "+ds2.hex(ident)+"\nПамять ошибок получена (сырые BMW-данные, расшифровка зависит от версии блока):\n"+ds2.hex(memory),0xff7ade58.toInt())
       }else moduleState(id,"✓ IDENT: "+ds2.hex(ident)+"\nПамять ошибок не подтверждена: "+(memory?.let{ds2.hex(it)}?:"нет ответа"),0xffffa55c.toInt())
      }
      completed++;scanStep(completed,"Проверено "+completed+" из 9")
     }
    }finally{try{port.close()}catch(_:Exception){};connection.close()}
   }catch(e:Exception){
    append("USB DS2: "+e.message);runOnUiThread{scanTrace.append("\nОшибка USB: "+e.message);moduleRows.values.filter{it.text.toString().startsWith("○ Ожидание")||it.text.toString().startsWith("…")}.forEach{it.text="○ Проверка прервана"}}
   }finally{
    scanning=false
    runOnUiThread{moduleButton.isEnabled=true;moduleButton.text="Проверить блоки";scanText.text=if(completed==9)"DS2: проверка завершена" else "DS2: проверка прервана ("+completed+"/9)"}
   }
  }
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
  val capability=cmd("0900")
  val mask=capability.uppercase().lines().map{it.replace(" ","").trim()}.firstOrNull{it.startsWith("490001") && it.length>=14}?.substring(6,14)?.toLongOrNull(16)
  for((pid,name) in listOf("02" to "VIN","04" to "Калибровка","0A" to "Имя ЭБУ")){
   val number=pid.toInt(16)
   if(mask!=null && mask and (1L shl (32-number))==0L){out.add(name+": не заявлено в Mode 09");continue}
   val raw=cmd("09"+pid);val prefix="49"+pid
   val chunks=raw.uppercase().lines().map{it.replace(" ","").trim()}.filter{it.startsWith(prefix)&&it.length>=6&&it.length%2==0&&it.matches(Regex("[0-9A-F]+"))}.distinct().sortedBy{it.substring(4,6)}
   // Calibration IDs can contain several NUL-delimited strings.
   val decoded=chunks.joinToString(""){line->line.drop(6).chunked(2).mapNotNull{it.toIntOrNull(16)}.map{if(it==0)' ' else if(it in 32..126)it.toChar() else ' '}.joinToString("")}.trim().replace(Regex(" +")," ")
   out.add(name+": "+if((pid=="02" && !decoded.matches(Regex("[A-HJ-NPR-Z0-9]{17}"))) || decoded.isBlank())"не получено / не поддерживается" else decoded)
  };return out.joinToString("\n")
 }
 private fun dtcCodes(raw:String,service:String):Set<String>?{
  val codes=linkedSetOf<String>();var valid=false
  for(line in raw.uppercase().lines()){
   val clean=line.trim().replace(Regex("\\s+"),"")
   if(!clean.startsWith(service)||!clean.matches(Regex("[0-9A-F]+"))||(clean.length-2)%4!=0)continue
   valid=true
   val bytes=clean.drop(2).chunked(2).map{it.toInt(16)}
   for(i in 0 until bytes.size-1 step 2){
    val a=bytes[i];val b=bytes[i+1];if(a==0&&b==0)continue
    codes.add("PCBU"[a shr 6].toString()+((a shr 4) and 3)+(a and 15).toString(16).uppercase()+b.toString(16).padStart(2,'0').uppercase())
   }
  }
  return if(valid)codes else null
 }
 private fun decodePending(raw:String):String {
  val codes=dtcCodes(raw,"47")
  val result=if(codes==null)"Нет подтверждённого ответа Mode 07" else if(codes.isEmpty())"Ожидающих кодов нет" else codes.joinToString("\n"){it+" — "+dtcDescription(it)}
  append(result);return result
 }
 private fun freezeFrame():String {
  val lines=mutableListOf<String>()
  for((code,name) in listOf("05" to "Температура ОЖ","0C" to "Обороты","0D" to "Скорость","04" to "Нагрузка","06" to "STFT банк 1","07" to "LTFT банк 1","08" to "STFT банк 2","09" to "LTFT банк 2")){
   val raw=cmd("02"+code+"00");val prefix="42"+code+"00";val payload=raw.uppercase().lines().map{it.replace(" ","").trim()}.firstOrNull{it.startsWith(prefix) && it.matches(Regex("[0-9A-F]+"))}?.drop(prefix.length)
   val a=payload?.take(2)?.toIntOrNull(16);val b=payload?.drop(2)?.take(2)?.toIntOrNull(16)
   if(a!=null){val value=when(code){"05"->"${a-40} °C";"0C"->if(b!=null)"${(a*256+b)/4} об/мин" else "—";"0D"->"$a км/ч";"04"->String.format(java.util.Locale.US,"%.1f %%",a*100.0/255);else->String.format(java.util.Locale.US,"%+.1f %%",(a-128)*100.0/128)};lines.add("$name: $value")}
  };return if(lines.isEmpty())"Стоп-кадр не получен или не поддерживается" else lines.joinToString("\n")
 }
 private val dtcDictionary=mapOf("P0300" to "Множественные пропуски зажигания","P0301" to "Пропуски цилиндра 1","P0302" to "Пропуски цилиндра 2","P0303" to "Пропуски цилиндра 3","P0304" to "Пропуски цилиндра 4","P0305" to "Пропуски цилиндра 5","P0306" to "Пропуски цилиндра 6","P0101" to "Диапазон сигнала ДМРВ","P0128" to "Температура ниже регулируемой термостатом","P0420" to "Эффективность катализатора, банк 1","P0430" to "Эффективность катализатора, банк 2","P0172" to "Богатая смесь, банк 1","P0175" to "Богатая смесь, банк 2","P0442" to "Малая утечка EVAP","P0455" to "Большая утечка EVAP","P1347" to "Пропуски цилиндра 3 с отключением топлива (BMW)","P1343" to "Пропуски цилиндра 1 с отключением топлива (BMW)","P0171" to "Бедная смесь, банк 1","P0174" to "Бедная смесь, банк 2","P0160" to "Нет активности датчика кислорода, банк 2 датчик 2","P0161" to "Цепь нагревателя, банк 2 датчик 2")
 private fun dtcDescription(code:String)=dtcDictionary[code] ?: "Расшифровка пока отсутствует"
 private fun decodeErrors(r:String){
  val codes=dtcCodes(r,"43")
  val result=if(codes==null)"Нет подтверждённого ответа ECU" else if(codes.isEmpty())"Сохранённых кодов OBD-II нет" else codes.joinToString("\n\n"){it+" — "+dtcDescription(it)}
  append(result);runOnUiThread{faults.text=result;count.text=if(codes!=null)"Ошибки двигателя: "+codes.size else "Ошибки: нет ответа"}
 }
 override fun onActivityResult(requestCode:Int,resultCode:Int,data:Intent?){super.onActivityResult(requestCode,resultCode,data); if(requestCode==22 && resultCode==RESULT_OK){try{data?.data?.let{contentResolver.openOutputStream(it)?.use{out->out.write(journal.toString().toByteArray())}}}catch(e:Exception){append("Ошибка сохранения: "+e.message)}}}
 override fun onDestroy(){if(usbReceiverRegistered){try{unregisterReceiver(usbReceiver)}catch(_:Exception){};usbReceiverRegistered=false};reconnectAllowed=false;handler.removeCallbacks(retryConnection);live=false; ready=false; try{socket?.close()}catch(_:Exception){}; worker.shutdownNow(); super.onDestroy()}
}
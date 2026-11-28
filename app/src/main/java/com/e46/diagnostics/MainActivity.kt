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
 private val journal = StringBuilder()
 private val tiles=mutableMapOf<String,TextView>()
 private val correctionTiles=mutableSetOf<String>()
 private lateinit var tach: AmberTachometer
 private var secondaryIndex=0
 private var voltageTick=0
 private lateinit var count: TextView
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
 val root=panel().apply{setBackgroundColor(0xff050403.toInt());setPadding(dp(12),dp(12),dp(12),dp(8))}
 setContentView(root)
 root.setOnApplyWindowInsetsListener { view, insets -> val navBottom=if(Build.VERSION.SDK_INT>=30) insets.getInsets(WindowInsets.Type.navigationBars()).bottom else insets.systemWindowInsetBottom;view.setPadding(dp(12),dp(12),dp(12),navBottom+dp(12));insets }
 val header=LinearLayout(this).apply{gravity=Gravity.CENTER_VERTICAL}
 val logo=ImageView(this).apply{setImageResource(R.drawable.e46_beautiful_icon);scaleType=ImageView.ScaleType.CENTER_CROP;background=surface(radius=12)}
 header.addView(logo,LinearLayout.LayoutParams(dp(45),dp(45)).apply{setMargins(0,0,dp(10),0)})
 val heading=panel();heading.addView(label("BMW E46",21f,0xffffd6a1.toInt()).apply{setTypeface(null,Typeface.BOLD)});heading.addView(label("320i  •  M54B22",11f,0xffc49a6d.toInt()));header.addView(heading,LinearLayout.LayoutParams(0,-2,1f));root.addView(header)
 status=label("●  Адаптер не подключён",14f,0xffb3a18c.toInt()).apply{background=surface(0xff100c08.toInt(),0xff48301c.toInt(),10)};root.addView(status)
 val connectButton=TextView(this).apply{text="⌁  Подключить ELM327";gravity=Gravity.CENTER;textSize=13f;setTextColor(0xffffbd73.toInt());background=surface(0xff241408.toInt(),0xff8c4d1a.toInt(),12);setOnClickListener{choose()}};root.addView(connectButton,LinearLayout.LayoutParams(-1,dp(38)).apply{setMargins(0,dp(4),0,dp(3))})
 val scroll=ScrollView(this);root.addView(scroll,LinearLayout.LayoutParams(-1,0,1f))
 val pages=panel();scroll.addView(pages)
 val dash=panel();val errors=panel();val blocks=panel();val settings=panel()
 val screens=listOf(dash,errors,blocks,settings)
 screens.forEach{pages.addView(it);it.visibility=android.view.View.GONE};dash.visibility=android.view.View.VISIBLE
 // BMW E46 amber cockpit: proportions follow the approved reference.
 val cockpit=panel().apply{setPadding(dp(2),dp(3),dp(2),dp(2))}
 dash.addView(cockpit)
 val hero=LinearLayout(this).apply{gravity=Gravity.CENTER_VERTICAL}
 cockpit.addView(hero)
 val tachWrap=panel()
 hero.addView(tachWrap,LinearLayout.LayoutParams(0,-2,1.85f))
 tach=AmberTachometer(this)
 tachWrap.addView(tach,LinearLayout.LayoutParams(-1,-2))
 val right=panel()
 hero.addView(right,LinearLayout.LayoutParams(0,-1,1f).apply{setMargins(dp(5),0,0,0)})
 fun card(parent:LinearLayout,icon:String,name:String,key:String,height:Int=78):TextView{
   val row=LinearLayout(this).apply{gravity=Gravity.CENTER_VERTICAL;setPadding(dp(9),dp(5),dp(8),dp(5));background=surface(0xff120c07.toInt(),0xff97531d.toInt(),15)}
   parent.addView(row,LinearLayout.LayoutParams(-1,dp(height)).apply{setMargins(dp(2),dp(3),dp(2),dp(3))})
   row.addView(label(icon,23f,0xffffa13a.toInt()).apply{setPadding(dp(2),0,dp(7),0)})
   val texts=panel();row.addView(texts,LinearLayout.LayoutParams(0,-2,1f))
   texts.addView(label(name,12f,0xffead3b5.toInt()).apply{setPadding(0,0,0,0)})
   val value=label("—",24f,0xffff992c.toInt()).apply{setTypeface(null,Typeface.BOLD);setPadding(0,0,0,0)}
   texts.addView(value);tiles[key]=value
   return value
 }
 card(right,"➤","Скорость","Скорость",72)
 card(right,"♧","Расход воздуха","ДМРВ",72)
 val mainRow=LinearLayout(this)
 cockpit.addView(mainRow)
 for((symbol,name,key) in listOf(Triple("♨","ОЖ","ОЖ"),Triple("▣","Напряжение","Напряжение"),Triple("◉","Дроссель","Дроссель"))){
   val cell=panel();mainRow.addView(cell,LinearLayout.LayoutParams(0,-2,1f))
   card(cell,symbol,name,key,87)
 }
 val bottomRow=LinearLayout(this)
 cockpit.addView(bottomRow)
 val airCell=panel();bottomRow.addView(airCell,LinearLayout.LayoutParams(0,-2,1f))
 card(airCell,"≋","Темп. воздуха","Воздух",76)
 val engineCell=panel();bottomRow.addView(engineCell,LinearLayout.LayoutParams(0,-2,1f))
 card(engineCell,"◴","Протокол","Протокол",76)
 val fuel=panel().apply{background=surface(0xff100a05.toInt(),0xffa65c20.toInt(),14);setPadding(dp(6),dp(5),dp(6),dp(5))}
 cockpit.addView(fuel,LinearLayout.LayoutParams(-1,-2).apply{setMargins(dp(2),dp(7),dp(2),dp(5))})
 fuel.addView(label("⛽  Топливные коррекции",17f,0xffffa43e.toInt()).apply{setTypeface(null,Typeface.BOLD);setPadding(dp(6),dp(4),0,dp(5))})
 for((group,keys) in listOf("Цилиндры 1–3" to listOf("Краткосрочная 1–3","Долгосрочная 1–3"),"Цилиндры 4–6" to listOf("Краткосрочная 4–6","Долгосрочная 4–6"))){
   val row=LinearLayout(this).apply{gravity=Gravity.CENTER_VERTICAL;background=surface(0xff1a1008.toInt(),0xff45280f.toInt(),8)}
   fuel.addView(row,LinearLayout.LayoutParams(-1,dp(55)).apply{setMargins(0,dp(2),0,dp(2))})
   row.addView(label(group,12f,0xffffae56.toInt()).apply{setTypeface(null,Typeface.BOLD);setPadding(dp(5),0,0,0)},LinearLayout.LayoutParams(0,-2,1.15f))
   for(key in keys){
     val cell=panel().apply{gravity=Gravity.CENTER}
     row.addView(cell,LinearLayout.LayoutParams(0,-2,1f))
     cell.addView(label(if(key.startsWith("Крат"))"STFT" else "LTFT",11f,0xffc5a98a.toInt()).apply{gravity=Gravity.CENTER;setPadding(0,0,0,0)})
     val v=label("—",19f,0xffffa03b.toInt()).apply{gravity=Gravity.CENTER;setTypeface(null,Typeface.BOLD);setPadding(0,0,0,0)}
     cell.addView(v);tiles[key]=v;correctionTiles.add(key)
   }
 }
 count=label("Ошибки: ещё не прочитаны",13f,0xffc49a6d.toInt());cockpit.addView(count)
 faults=label("Ещё не прочитаны",17f);errors.addView(faults)
 button(errors,"Прочитать ошибки"){pollingEnabled=false;task(true){requireReady();decodeErrors(cmd("03"))}}
 button(errors,"Сброс ошибок двигателя"){pollingEnabled=false;AlertDialog.Builder(this).setTitle("Сброс OBD-II").setMessage("Заглушите мотор, оставьте зажигание включённым. Будут удалены ошибки, стоп-кадры и готовность экологических тестов.").setNegativeButton("Отмена",null).setPositiveButton("Сбросить"){_,_->pollingEnabled=false;task(true){requireReady();val rpm=pid("0C");check(rpm!=null && rpm.size>=2 && rpm[0]==0 && rpm[1]==0){"ЭБУ показывает работающий двигатель или не отвечает. Заглушите двигатель, оставьте зажигание включённым и повторите."};append("Отправляю OBD Mode 04");val response=cmd("04");check(Regex("(?m)^\\s*44(?:\\s|$)").containsMatchIn(response)){"ЭБУ не подтвердил сброс"};runOnUiThread{Toast.makeText(this,"ЭБУ подтвердил сброс",Toast.LENGTH_LONG).show()};decodeErrors(cmd("03"))}}.show()}
 blocks.addView(label("Модули BMW E46",22f));blocks.addView(label("DME: связь подтверждена по ISO 9141-2.\nASC/ABS, SRS, IHKA, LCM и KOMBI: протокол и доступ пока не подтверждены. Обычный ELM327 может не поддерживать адресный обмен BMW.\n\nНиже только безопасная проверка возможностей адаптера. Это НЕ сканирование ошибок других блоков."));button(blocks,"Электронная проверка связи"){pollingEnabled=false;task(true){requireReady();append("=== Диагностический тест E46 (только чтение) ===");val lines=mutableListOf<String>();for(c in listOf("ATI","ATDP","ATDPN","ATKW","ATIGN","0100","0900","0902","090A")){val response=cmd(c).replace("\r"," ").replace("\n"," ").trim();lines.add(c+" → "+response.take(250))};lines.add("ABS/SRS/IHKA/LCM/KOMBI: НЕ ПРОВЕРЕНЫ. Для их адресного опроса нужен подтверждённый BMW-протокол и доступ к линии диагностики.");append(lines.joinToString("\n"));runOnUiThread{AlertDialog.Builder(this).setTitle("Результат электронного теста").setMessage(lines.joinToString("\n\n")).setPositiveButton("Закрыть",null).show()}}};
 button(blocks,"Проверить интерфейс K-Line"){task{check(socket!=null){"Подключите адаптер"};val responses=mutableListOf<String>();for(c in listOf("ATI","ATDP","ATDPN","ATKW","ATIGN")){responses.add(c+": "+cmd(c).replace("\r"," ").replace("\n"," "))};append("Проверка интерфейса завершена");runOnUiThread{AlertDialog.Builder(this).setTitle("Результат проверки K-Line").setMessage(responses.joinToString("\n")+"\n\nЭто сведения об адаптере, а не подтверждение связи с ABS/SRS.").setPositiveButton("ОК",null).show()}}}
 button(settings,"Выбрать другой адаптер"){choose(false)}
 button(settings,"Отключиться"){ready=false;try{socket?.close()}catch(_:Exception){};socket=null;status.text="Не подключено";tiles.values.forEach{it.text="—"};tach.clear()}
 button(settings,"Поделиться журналом"){startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply{type="text/plain";putExtra(Intent.EXTRA_TEXT,journal.toString())},"Журнал диагностики"))}
 button(settings,"Сохранить журнал"){startActivityForResult(Intent(Intent.ACTION_CREATE_DOCUMENT).apply{addCategory(Intent.CATEGORY_OPENABLE);type="text/plain";putExtra(Intent.EXTRA_TITLE,"e46-log.txt")},22)}
 log=label("",12f);log.setTextIsSelectable(true);settings.addView(log)
 val nav=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;setPadding(dp(2),dp(5),dp(2),dp(5));background=surface(0xff100b07.toInt(),0xff613617.toInt(),14)};root.addView(nav)
 val tabs=listOf("◴" to "Приборы","⚠" to "Ошибки","▦" to "Блоки","⚙" to "Настройки")
 val tabViews=mutableListOf<TextView>()
 tabs.forEachIndexed{i,(symbol,title)->
  val tab=TextView(this).apply{gravity=Gravity.CENTER;text="$symbol\n$title";textSize=12f;setLineSpacing(dp(3).toFloat(),1f);setTextColor(if(i==0)0xffffa43e.toInt() else 0xffc9b5a0.toInt());background=surface(if(i==0)0xff34200f.toInt() else 0xff100b07.toInt(),if(i==0)0xffa45b19.toInt() else 0xff100b07.toInt(),10);setOnClickListener{pollingEnabled=(i==0);screens.forEachIndexed{j,v->v.visibility=if(i==j)View.VISIBLE else View.GONE};tabViews.forEachIndexed{j,b->b.setTextColor(if(j==i)0xffffa43e.toInt() else 0xffc9b5a0.toInt());b.background=surface(if(j==i)0xff34200f.toInt() else 0xff100b07.toInt(),if(j==i)0xffa45b19.toInt() else 0xff100b07.toInt(),10)};if(i==3)log.text=journal.toString();scroll.scrollTo(0,0)}}
  nav.addView(tab,LinearLayout.LayoutParams(0,dp(58),1f).apply{setMargins(dp(1),0,dp(1),0)});tabViews.add(tab)
 }
 if(getPreferences(0).contains("adapter")) choose()
 }
 override fun onStart(){super.onStart();active=true;handler.post(poll)}
 override fun onStop(){active=false;handler.removeCallbacks(poll);super.onStop()}
 private fun append(s:String) { runOnUiThread { journal.append(s).append('\n'); if(journal.length>120000) journal.delete(0,journal.length-100000); if(log.isShown) log.text=journal.toString() } }
 private fun task(priority:Boolean=false,action:()->Unit){if(!priority && !busy.compareAndSet(false,true))return;worker.execute{busy.set(true);try{action()}catch(e:Exception){append("Ошибка: "+e.message);runOnUiThread{Toast.makeText(this,e.message ?: "Ошибка связи",Toast.LENGTH_LONG).show();if(!ready)status.text="Нет связи"}}finally{busy.set(false)}}}
 private fun choose(useSaved:Boolean=true){
 if(Build.VERSION.SDK_INT>=31 && checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT)!=PackageManager.PERMISSION_GRANTED){requestPermissions(arrayOf(Manifest.permission.BLUETOOTH_CONNECT),11);return}
 try{val adapter=getSystemService(BluetoothManager::class.java).adapter;check(adapter!=null && adapter.isEnabled){"Включите Bluetooth"};val devices=adapter.bondedDevices.toList();check(devices.isNotEmpty()){"Сначала сопрягите ELM327 в настройках Bluetooth"}
 val saved=devices.firstOrNull{it.address==getPreferences(0).getString("adapter","")}
 if(useSaved && saved!=null){connect(saved);return}
 AlertDialog.Builder(this).setTitle("Выберите адаптер").setItems(devices.map{(it.name ?: "Bluetooth")+" ("+it.address+")"}.toTypedArray()){_,n->connect(devices[n])}.show()
 }catch(e:Exception){Toast.makeText(this,e.message,Toast.LENGTH_LONG).show()}
 }
 private fun connect(device:BluetoothDevice){ready=false;status.text="Подключение…";task{ready=false;runOnUiThread{tach.clear()};socket?.close();val s=device.createRfcommSocketToServiceRecord(uuid);socket=s;try{s.connect();for(c in listOf("ATZ","ATE0","ATL0","ATS1","ATH0","ATI","ATSP3","0100","ATDP","ATDPN")){val response=cmd(c);if(c=="0100")check(Regex("41\\s*00").containsMatchIn(response.uppercase())){"Нет ответа двигателя"}};ready=true;runOnUiThread{getPreferences(0).edit().putString("adapter",device.address).apply();status.text="● Двигатель на связи";tiles["Протокол"]?.text="ISO 9141-2"};decodeErrors(cmd("03"))}catch(e:Exception){ready=false;s.close();socket=null;throw e}}}
 private fun cmd(c:String):String { val s=socket ?: error("Сначала подключите адаптер"); append("> "+c); s.outputStream.write((c+"\r").toByteArray(Charsets.US_ASCII)); s.outputStream.flush(); val input=s.inputStream; val result=StringBuilder(); val deadline=SystemClock.elapsedRealtime()+30000; while(SystemClock.elapsedRealtime()<deadline){ if(input.available()>0){ val b=input.read(); if(b<0) error("Соединение закрыто"); if(b==62){ val r=result.toString().trim(); append(r); return r }; result.append(b.toChar()) } else Thread.sleep(20) }; s.close(); socket=null; ready=false; live=false; runOnUiThread { status.text="Соединение прервано" }; error("Тайм-аут: "+c+"; "+result) }
 private fun requireReady(){check(ready){"Сначала выполните проверку двигателя"}}
 private fun pid(p:String):List<Int>? { val r=cmd("01"+p); val m=Regex("41\\s*"+p+"\\s*([0-9A-F]{2})(?:\\s*([0-9A-F]{2}))?").find(r.uppercase()) ?: return null; return m.groupValues.drop(1).mapNotNull{it.toIntOrNull(16)} }
 private fun sample(){
  if(!ready || !pollingEnabled)return
  // Always request RPM first; only one secondary PID per cycle, avoiding long refresh gaps.
  val rpmBytes=pid("0C")
  val rpm=if(rpmBytes!=null && rpmBytes.size>=2)(rpmBytes[0]*256+rpmBytes[1])/4f else null
  runOnUiThread{if(rpm!=null)tach.setRpm(rpm)}
  if(!ready || !pollingEnabled)return
  val secondary=listOf("05" to "ОЖ","0D" to "Скорость","06" to "Краткосрочная 1–3","07" to "Долгосрочная 1–3","08" to "Краткосрочная 4–6","09" to "Долгосрочная 4–6","0F" to "Воздух","10" to "ДМРВ","11" to "Дроссель")
  val (p,label)=secondary[secondaryIndex++ % secondary.size]
  val v=pid(p);val a=v?.getOrNull(0);val b=v?.getOrNull(1)
  val result=if(a==null)"—" else when(p){"05","0F"->(a-40).toString()+" °C";"0D"->a.toString()+" км/ч";"10"->if(b!=null)String.format(java.util.Locale.US,"%.2f г/с",(a*256+b)/100.0) else "—";"11"->String.format(java.util.Locale.US,"%.1f %%",a*100.0/255);else->String.format(java.util.Locale.US,"%+.1f %%",(a-128)*100.0/128)}
  runOnUiThread{tiles[label]?.text=result;if(label in correctionTiles){val pct=if(a==null)null else (a-128)*100.0/128;tiles[label]?.setTextColor(if(pct==null)0xffff9b26.toInt() else if(kotlin.math.abs(pct)>15)0xffff6655.toInt() else if(kotlin.math.abs(pct)>8)0xffffce6a.toInt() else 0xff80dcae.toInt())}}
  if(ready && pollingEnabled && voltageTick++ % 9==0){val voltage=cmd("ATRV");runOnUiThread{tiles["Напряжение"]?.text=voltage}}
 }
 private fun decodeErrors(r:String){ val codes=linkedSetOf<String>(); var valid=false; for(line in r.uppercase().lines()){ val clean=line.trim().replace(" ",""); if(!clean.startsWith("43") || !clean.matches(Regex("[0-9A-F]+")) || clean.length%2!=0) continue; valid=true; val bytes=clean.drop(2).chunked(2).mapNotNull{it.toIntOrNull(16)}; for(i in 0 until bytes.size-1 step 2){val a=bytes[i]; val b=bytes[i+1]; if(a==0 && b==0) continue; codes.add("PCBU"[a shr 6].toString()+((a shr 4) and 3).toString()+(a and 15).toString(16).uppercase()+b.toString(16).padStart(2,'0').uppercase()) } }; val dict=mapOf("P0300" to "Множественные пропуски зажигания","P1347" to "Пропуски цилиндра 3 с отключением топлива (BMW)","P1343" to "Пропуски цилиндра 1 с отключением топлива (BMW)","P0171" to "Бедная смесь, банк 1","P0174" to "Бедная смесь, банк 2","P0160" to "Нет активности датчика кислорода, банк 2 датчик 2","P0161" to "Цепь нагревателя, банк 2 датчик 2"); val result=if(!valid) "Нет подтверждённого ответа ECU" else if(codes.isEmpty()) "Сохранённых кодов OBD-II нет" else codes.joinToString("\n\n"){it+" — "+(dict[it] ?: "Расшифровка пока отсутствует")}; append(result); runOnUiThread{faults.text=result;count.text=if(valid) "Ошибки двигателя: "+codes.size else "Ошибки: нет ответа"} }
 override fun onActivityResult(requestCode:Int,resultCode:Int,data:Intent?){super.onActivityResult(requestCode,resultCode,data); if(requestCode==22 && resultCode==RESULT_OK){try{data?.data?.let{contentResolver.openOutputStream(it)?.use{out->out.write(journal.toString().toByteArray())}}}catch(e:Exception){append("Ошибка сохранения: "+e.message)}}}
 override fun onDestroy(){live=false; ready=false; try{socket?.close()}catch(_:Exception){}; worker.shutdownNow(); super.onDestroy()}
}
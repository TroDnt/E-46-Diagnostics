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
 fun show(query:String=""){
 val panel=LinearLayout(activity).apply{orientation=LinearLayout.VERTICAL;setPadding(20,12,20,12)}
 val search=EditText(activity).apply{hint="Код ошибки, деталь, симптом";setText(query)};panel.addView(search)
 val results=LinearLayout(activity).apply{orientation=LinearLayout.VERTICAL};val scroll=ScrollView(activity);scroll.addView(results);panel.addView(scroll,LinearLayout.LayoutParams(-1,0,1f))
 fun add(parent:LinearLayout,title:String,action:()->Unit){parent.addView(Button(activity).apply{text=title;isAllCaps=false;setOnClickListener{action()}})}
 fun refresh(){results.removeAllViews();val q=search.text.toString().trim();val found=articles.filter{q.isEmpty()||(it.title+" "+it.keys+" "+it.body).contains(q,true)};if(found.isEmpty())results.addView(TextView(activity).apply{text="Статья пока отсутствует"});for(a in found)add(results,a.title){AlertDialog.Builder(activity).setTitle(a.title).setMessage(a.body+"\n\nКраткая диагностическая памятка, не заводская процедура ремонта.").setPositiveButton("Закрыть",null).show()}}
 search.addTextChangedListener(object:TextWatcher{override fun beforeTextChanged(s:CharSequence?,start:Int,count:Int,after:Int){};override fun onTextChanged(s:CharSequence?,start:Int,before:Int,count:Int){refresh()};override fun afterTextChanged(s:Editable?){}})
 add(panel,"Bentley — открыть PDF"){openBook(0)};add(panel,"Haynes — открыть PDF"){openBook(1)};add(panel,"Импорт / замена Bentley"){importBook(0)};add(panel,"Импорт / замена Haynes"){importBook(1)}
 refresh();val dialog=AlertDialog.Builder(activity).setTitle("Справочник BMW E46").setView(panel).setPositiveButton("Закрыть",null).create();dialog.show();dialog.window?.setLayout(-1,(activity.resources.displayMetrics.heightPixels*0.85).toInt())
 }
}

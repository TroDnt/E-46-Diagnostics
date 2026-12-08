package com.e46.diagnostics

import android.content.Context
import android.graphics.*
import android.os.SystemClock
import android.view.View
import kotlin.math.*

/** Scalable, entirely custom-painted classic BMW cockpit. No placeholder values are faked. */
class CockpitView(context: Context): View(context) {
 private val p=Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
 init { setLayerType(View.LAYER_TYPE_SOFTWARE,null) }
 var onActivity:((Boolean)->Unit)?=null
 private val history=mutableMapOf<String,MutableList<Pair<Long,Float>>>()
 private fun record(key:String,n:Float){val list=history.getOrPut(key){mutableListOf()};list.add(SystemClock.uptimeMillis() to n);if(list.size>180)list.removeAt(0)}
 private val values=mutableMapOf<String,String>()
 private val ink=Color.rgb(255,161,52)
 private val soft=Color.rgb(242,203,164)
 private val green=Color.rgb(112,225,58)
 private val red=Color.rgb(244,65,35)
 private var rpm=0f
 private var from=0f
 private var target=0f
 private var tick=0L
 private var received=0L
 private var connected=false
 private val W=360f
 private val H=492f
 private val metricUpdated=mutableMapOf<String,Long>()
 private fun trimColor(v:String):Int { val n=v.replace("%","").replace(",",".").trim().toFloatOrNull() ?: return ink;return when { kotlin.math.abs(n)>=15f -> red; kotlin.math.abs(n)>=8f -> 0xffffc15b.toInt();else -> green } }
 fun metric(key:String,value:String){values[key]=value;Regex("-?\\d+(?:[.,]\\d+)?").find(value)?.value?.replace(",",".")?.toFloatOrNull()?.let{record(key,it)};metricUpdated[key]=SystemClock.uptimeMillis();invalidate()}
 fun connection(value:Boolean){connected=value;if(!value){values.clear();history.clear();onActivity?.invoke(false);metricUpdated.clear();received=0L;rpm=0f;target=0f};invalidate()}
 fun rpm(value:Float){if(!value.isFinite())return;updateNeedle();from=rpm;target=value.coerceIn(0f,7000f);tick=SystemClock.uptimeMillis();received=tick;record("Обороты",value);onActivity?.invoke(true);invalidate()}
 fun clear(){connection(false)}
 private fun updateNeedle(){val t=((SystemClock.uptimeMillis()-tick)/420f).coerceIn(0f,1f);rpm=from+(target-from)*t*t*(3f-2f*t)}
 override fun onMeasure(w:Int,h:Int){val width=MeasureSpec.getSize(w);setMeasuredDimension(width,(width*H/W).roundToInt())}
 private fun color(c:Int,alpha:Int=255){p.color=c;p.alpha=alpha;p.shader=null;p.style=Paint.Style.FILL;p.strokeWidth=1f;p.clearShadowLayer();p.typeface=Typeface.DEFAULT}
 private fun text(c:Canvas,s:String,x:Float,y:Float,size:Float,col:Int=soft,bold:Boolean=false,center:Boolean=false){
  color(col);p.textSize=size;p.typeface=Typeface.create("sans-serif-condensed",if(bold)Typeface.BOLD else Typeface.NORMAL);p.textAlign=if(center)Paint.Align.CENTER else Paint.Align.LEFT;c.drawText(s,x,y,p)
 }
 private fun rr(c:Canvas,x:Float,y:Float,w:Float,h:Float,r:Float=12f){
  // Glossy smoked glass, with a continuous bronze-to-amber reflection.
  c.save()
  val shape=Path().apply{addRoundRect(RectF(x,y,x+w,y+h),r,r,Path.Direction.CW)}
  c.clipPath(shape)
  color(Color.WHITE)
  p.shader=LinearGradient(x,y,x+w*.40f,y+h,
   intArrayOf(0xff211b15.toInt(),0xff090706.toInt(),0xff030302.toInt()),
   floatArrayOf(0f,.40f,1f),Shader.TileMode.CLAMP)
  c.drawRect(x,y,x+w,y+h,p);p.shader=null
  // Soft glossy reflection: strongest upper left, fades into black.
  color(Color.WHITE)
  p.shader=LinearGradient(x,y,x+w*.72f,y+h*.75f,
   intArrayOf(0x183f3020,0x080f0804,0x00000000),
   floatArrayOf(0f,.48f,1f),Shader.TileMode.CLAMP)
  c.drawRect(x,y,x+w,y+h,p);p.shader=null
  // Large radial amber reflection under the bottom edge, not a solid stripe.
  color(Color.WHITE)
  p.shader=RadialGradient(x+w*.48f,y+h+8f,max(w*.66f,h*.65f),
   intArrayOf(0x28ff8a16,0x08ff7d10,0x00ff7d10),
   floatArrayOf(0f,.50f,1f),Shader.TileMode.CLAMP)
  c.drawRect(x,y,x+w,y+h,p);p.shader=null
  // Thin edge highlight and a restrained luminous bottom rim.
  color(0xffdca06d.toInt(),125);p.style=Paint.Style.STROKE;p.strokeWidth=1.15f
  c.drawRoundRect(x+.7f,y+.7f,x+w-.7f,y+h-.7f,r,r,p)
  p.style=Paint.Style.FILL
  color(0xffff9b2c.toInt(),160);p.setShadowLayer(3f,0f,-1f,0xffff8619.toInt())
  c.drawRoundRect(x+11f,y+h-2.4f,x+w-11f,y+h-1.4f,1f,1f,p)
  p.clearShadowLayer()
  c.restore()
 }
 private fun line(c:Canvas,x:Float,y:Float,xx:Float,yy:Float,col:Int=ink,weight:Float=2f){
  color(col);p.style=Paint.Style.STROKE;p.strokeCap=Paint.Cap.ROUND;p.strokeWidth=weight;c.drawLine(x,y,xx,yy,p);p.style=Paint.Style.FILL
 }
 private fun arc(c:Canvas,cx:Float,cy:Float,r:Float,start:Float,sweep:Float,col:Int,stroke:Float){
  color(col);p.style=Paint.Style.STROKE;p.strokeCap=Paint.Cap.ROUND;p.strokeWidth=stroke;c.drawArc(cx-r,cy-r,cx+r,cy+r,start,sweep,false,p);p.style=Paint.Style.FILL
 }
 private fun glyph(c:Canvas,kind:String,x:Float,y:Float,size:Float=23f){
  c.save();c.translate(x,y);c.scale(size/24f,size/24f)
  when(kind){
   "speed"->{line(c,2f,22f,8f,2f);line(c,22f,22f,16f,2f);for(i in 0..2){val y=3f+i*7f;line(c,12f,y,12f,y+3f)}}
   "maf"->{arc(c,7f,13f,6f,0f,360f,ink,2f);arc(c,7f,13f,3f,0f,360f,ink,1f);line(c,7f,7f,19f,4f);line(c,7f,19f,19f,16f);arc(c,19f,10f,6f,-90f,180f,ink,2f);line(c,12f,5f,12f,1f);line(c,12f,1f,19f,1f);line(c,19f,1f,19f,4f)}
   "engine"->{color(ink);p.style=Paint.Style.STROKE;p.strokeWidth=2f;val path=Path().apply{moveTo(3f,8f);lineTo(7f,8f);lineTo(7f,5f);lineTo(16f,5f);lineTo(18f,8f);lineTo(22f,8f);lineTo(22f,18f);lineTo(19f,18f);lineTo(17f,21f);lineTo(7f,21f);lineTo(5f,18f);lineTo(3f,18f);close()};c.drawPath(path,p);p.style=Paint.Style.FILL}
   "temp"->{arc(c,11f,17f,4f,0f,360f,ink,2f);line(c,11f,16f,11f,3f);arc(c,11f,4f,2f,180f,180f,ink,2f);for(i in 0..3){val x=2f+i*5f;line(c,x,23f,x+2.5f,21f,ink,1.5f);line(c,x+2.5f,21f,x+5f,23f,ink,1.5f)}}
   "battery"->{color(ink);p.style=Paint.Style.STROKE;p.strokeWidth=2f;c.drawRoundRect(2f,6f,22f,20f,2f,2f,p);p.style=Paint.Style.FILL;line(c,7f,3f,10f,3f);line(c,15f,3f,18f,3f);line(c,6f,12f,12f,12f);line(c,9f,9f,9f,15f);line(c,16f,12f,20f,12f)}
   "throttle"->{arc(c,12f,12f,10f,0f,360f,ink,2f);line(c,5f,19f,19f,5f,ink,2.5f);arc(c,12f,12f,2f,0f,360f,ink,2f)}
   "air"->{for(i in 0..2){val yy=6f+i*6;arc(c,8f,yy,5f,200f,160f,ink,1.7f);line(c,12f,yy,21f,yy,ink,1.7f)}}
   "lambda"->{line(c,3f,18f,7f,18f);line(c,7f,18f,10f,5f);line(c,10f,5f,14f,21f);line(c,14f,21f,17f,8f);line(c,17f,8f,21f,8f)}
   "pressure"->{arc(c,12f,13f,9f,185f,170f,ink,2f);line(c,12f,13f,17f,8f,ink,2f);arc(c,12f,13f,2f,0f,360f,ink,2f)}
   "fuel"->{color(ink);p.style=Paint.Style.STROKE;p.strokeWidth=2f;c.drawRect(4f,4f,14f,22f,p);p.style=Paint.Style.FILL;line(c,4f,8f,14f,8f);line(c,14f,10f,20f,13f);line(c,20f,13f,20f,20f)}
  }
  c.restore()
 }
 private fun fittedText(c:Canvas,value:String,x:Float,y:Float,maxWidth:Float,desiredSize:Float,col:Int,bold:Boolean=false){
  color(col);p.typeface=Typeface.create("sans-serif-condensed",if(bold)Typeface.BOLD else Typeface.NORMAL)
  var size=desiredSize
  p.textSize=size
  while(size>9f && p.measureText(value)>maxWidth){size-=0.6f;p.textSize=size}
  p.textAlign=Paint.Align.LEFT;c.drawText(value,x,y,p)
 }
 private fun card(c:Canvas,x:Float,y:Float,w:Float,h:Float,key:String,title:String,kind:String,large:Boolean=false){
  rr(c,x,y,w,h,11f)
  val compact=w<132f
  val value=if(connected && SystemClock.uptimeMillis()-(metricUpdated[key]?:0L)<30000L) values[key] ?: "—" else "—"
  if(compact && !large){
   // Reference: the speedometer is a giant digit at the right, not a
   // generic label/value tile. MAF uses a separate engine-icon layout.
   if(kind=="speed"){
    glyph(c,kind,x+11f,y+19f,30f)
    val number=value.substringBefore(" ").trim()
    color(ink);p.typeface=Typeface.create("sans-serif-condensed",Typeface.BOLD);p.textSize=40f
    while(p.textSize>19f && p.measureText(number)>48f)p.textSize-=1f
    p.textAlign=Paint.Align.RIGHT;c.drawText(number,x+w-37f,y+47f,p)
    text(c,"км/ч",x+w-34f,y+55f,11f,ink)
   }else{
    glyph(c,kind,x+9f,y+21f,29f)
    fittedText(c,title,x+44f,y+29f,w-50f,12f,soft)
    fittedText(c,value,x+44f,y+53f,w-50f,24f,ink,true)
   }
  }else if(large){
   // Reference: prominent icon, label and number, illuminated progress rail.
   glyph(c,kind,x+10f,y+11f,29f)
   fittedText(c,title,x+44f,y+23f,w-49f,12f,soft)
   fittedText(c,value,x+44f,y+51f,w-49f,25f,ink,true)
  }else{
   glyph(c,kind,x+13f,y+12f,29f)
   fittedText(c,title,x+56f,y+23f,w-62f,12f,soft)
   fittedText(c,value,x+58f,y+49f,w-62f,26f,ink,true)
  }
  if(large){
   color(0xff56301a.toInt());c.drawRoundRect(x+13f,y+h-13f,x+w-13f,y+h-7f,4f,4f,p)
   val n=Regex("-?\\d+(?:[.,]\\d+)?").find(value)?.value?.replace(",",".")?.toFloatOrNull()
   if(n!=null){
    val fraction=when(key){"ОЖ"->(n+40f)/170f;"Напряжение"->n/18f;else->n/100f}.coerceIn(0f,1f)
    color(ink);c.drawRoundRect(x+13f,y+h-13f,x+13f+(w-26f)*fraction,y+h-7f,4f,4f,p)
   }
  }
 }
 private fun tach(c:Canvas){
  // One continuous half-dial, designed for the 229 x 174 reference area.
  // The glow is confined to the rim, never painted as a huge blurry band.
  val cx=113f;val cy=112f;val r=108f
  c.save();c.translate(0f,cy);c.scale(1f,.94f);c.translate(0f,-cy)
  val left=cx-r;val top=cy-r;val right=cx+r
  color(0xff070504.toInt())
  p.shader=RadialGradient(cx,cy-16f,r,
   intArrayOf(0xff1a0e08.toInt(),0xff0c0705.toInt(),0xff050403.toInt()),
   floatArrayOf(0f,.65f,1f),Shader.TileMode.CLAMP)
  c.drawArc(left,top,right,cy+r,180f,180f,true,p);p.shader=null
  // Thin outer bronze ring and restrained amber rim illumination.
  color(0xffffa13a.toInt(),55);p.style=Paint.Style.STROKE;p.strokeWidth=5f
  p.setShadowLayer(1.5f,0f,0f,0xffff7c17.toInt())
  c.drawArc(left,top,right,cy+r,180f,180f,false,p)
  p.clearShadowLayer();p.style=Paint.Style.FILL
  arc(c,cx,cy,r,180f,180f,ink,4.2f)
  arc(c,cx,cy,r-5f,180f,180f,0xff6d3a19.toInt(),.85f)
  // Redline starts at roughly 6, like the reference, with no oversized glow.
  arc(c,cx,cy,r,180f+180f*6f/7f,180f/7f,red,3.4f)
  for(i in 0..35){
   val angle=Math.PI+Math.PI*i/35.0
   val major=i%5==0
   val middle=false
   val inner=if(major)r-21f else if(middle)r-15f else r-11f
   val outer=r-5f
   val x1=cx+cos(angle).toFloat()*inner
   val y1=cy+sin(angle).toFloat()*inner
   val x2=cx+cos(angle).toFloat()*outer
   val y2=cy+sin(angle).toFloat()*outer
   line(c,x1,y1,x2,y2,if(i>=30)red else ink,if(major)2.5f else if(middle)1.6f else .9f)
  }
  // The numerals follow the inner arc, rather than a horizontal row.
  for(i in 0..7){
   val angle=Math.PI+Math.PI*i/7.0
   val x=cx+cos(angle).toFloat()*(r-28f)
   val y=cy+sin(angle).toFloat()*(r-28f)+4.5f
   text(c,i.toString(),x,y,15f,if(i==7)red else ink,true,true)
  }
  val fresh=connected && received>0L && SystemClock.uptimeMillis()-received<5000L
  onActivity?.invoke(fresh)
  val shown=if(fresh)rpm else 0f
  // Tapered needle with a short counterweight, drawn before the digital readout.
  val angle=Math.PI+Math.PI*shown/7000.0
  val dx=cos(angle).toFloat();val dy=sin(angle).toFloat()
  val px=-dy;val py=dx
  val pivotY=cy-2f
  val needle=Path().apply{
   moveTo(cx+px*2.5f, pivotY+py*2.5f)
   lineTo(cx+dx*(r-10f),pivotY+dy*(r-10f))
   lineTo(cx-px*2.5f,pivotY-py*2.5f)
   lineTo(cx-dx*13f,pivotY-dy*13f)
   close()
  }
  if(fresh){
   color(0xffffa62e.toInt(),100);p.setShadowLayer(6f,0f,0f,ink)
   c.drawPath(needle,p);p.clearShadowLayer()
   p.shader=LinearGradient(cx-px*3f,pivotY-py*3f,cx+px*3f,pivotY+py*3f,
    0xffffd060.toInt(),0xffe96d0d.toInt(),Shader.TileMode.CLAMP)
   c.drawPath(needle,p);p.shader=null
  }
  c.restore()
  // Digital readout: an inset black circular cap, not a second semicircle.
  // The dial sits high like the reference, while the digital pod is lower.
  val cap=RectF(cx-61f,cy-34f,cx+61f,cy+65f)
  color(0xff090605.toInt())
  c.drawOval(cap,p)
  color(0xff95501f.toInt(),135);p.style=Paint.Style.STROKE;p.strokeWidth=1.15f
  c.drawArc(cap,200f,140f,false,p);p.style=Paint.Style.FILL
  text(c,"×1000 об/мин",cx,cy-47f,10f,0xffd79b65.toInt(),false,true)
  val value=if(fresh)rpm.roundToInt().toString() else "—"
  text(c,value,cx,cy+9f,43f,ink,true,true)
  text(c,"об/мин",cx,cy+25f,11f,soft,false,true)
  if(connected)postInvalidateDelayed(if(received>0L && SystemClock.uptimeMillis()-tick<440L)16L else 1000L)
 }
 fun showGraphs(){
  val keys=history.keys.sorted().toTypedArray()
  if(keys.isEmpty()){android.widget.Toast.makeText(context,"Нет данных для графика",android.widget.Toast.LENGTH_SHORT).show();return}
  android.app.AlertDialog.Builder(context).setTitle("Выберите показатель").setItems(keys){_,i->showGraph(keys[i])}.show()
 }
 private fun showGraph(key:String){
  val graph=object:View(context){
   private val brush=Paint(Paint.ANTI_ALIAS_FLAG)
   override fun onDraw(canvas:Canvas){
    super.onDraw(canvas);canvas.drawColor(0xff100a07.toInt());val data=history[key].orEmpty().toList();brush.color=ink;brush.textSize=32f
    canvas.drawText(key,20f,42f,brush)
    if(data.isNotEmpty()){
     val lo=data.minOf{it.second};val hi=data.maxOf{it.second};val span=max(hi-lo,0.01f);val duration=max(1L,data.last().first-data.first().first).toFloat()
     canvas.drawText(String.format(java.util.Locale.US,"%.2f",data.last().second),20f,82f,brush)
     brush.strokeWidth=3f;for(i in 1 until data.size){val a=data[i-1];val b=data[i];canvas.drawLine(20f+(width-40f)*(a.first-data.first().first)/duration,height-45f-(height-150f)*(a.second-lo)/span,20f+(width-40f)*(b.first-data.first().first)/duration,height-45f-(height-150f)*(b.second-lo)/span,brush)}
     brush.textSize=22f;canvas.drawText("min: $lo   max: $hi",20f,height-12f,brush)
    };postInvalidateDelayed(500L)
   }
  };graph.minimumHeight=(300*resources.displayMetrics.density).toInt();android.app.AlertDialog.Builder(context).setView(graph).setPositiveButton("Закрыть",null).show()
 }
 override fun onTouchEvent(e:android.view.MotionEvent):Boolean{
  if(e.action==android.view.MotionEvent.ACTION_DOWN)return true
  if(e.action==android.view.MotionEvent.ACTION_UP){val x=e.x*W/width;val y=e.y*W/width;val key=when{y<166f->if(x<229f)"Обороты" else if(y<77f)"Скорость" else "ДМРВ";y in 172f..250f->if(x<120f)"ОЖ" else if(x<240f)"Напряжение" else "Дроссель";y in 257f..327f->if(x<180f)"Воздух" else if(x<289f)"Лямбда B1S1 (В)" else "Лямбда B2S1 (В)";else->null};if(key!=null){if(history[key].isNullOrEmpty())android.widget.Toast.makeText(context,"Нет данных: "+key,android.widget.Toast.LENGTH_SHORT).show() else showGraph(key)}else if(y in 334f..375f){android.app.AlertDialog.Builder(context).setTitle("Топливные коррекции").setMessage("STFT — текущая коррекция смеси. LTFT — накопленная адаптация. Положительные значения означают добавление топлива, отрицательные — уменьшение. Оценивать следует на прогретом двигателе в замкнутом контуре.").setPositiveButton("Закрыть",null).show()};performClick();return true};return true
 }
 override fun performClick():Boolean{super.performClick();return true}
 override fun onDraw(c:Canvas){
  super.onDraw(c);updateNeedle();onActivity?.invoke(connected && received>0L && SystemClock.uptimeMillis()-received<5000L);val sx=width/W;c.save();c.scale(sx,sx)
  // Hero: 2:1 tachometer and twin right-side instruments.
  tach(c)
  card(c,231f,5f,127f,68f,"Скорость","Скорость","speed")
  card(c,231f,81f,127f,72f,"ДМРВ","Расход воздуха","engine")
  card(c,2f,172f,114f,78f,"ОЖ","ОЖ","temp",true)
  card(c,123f,172f,114f,78f,"Напряжение","Напряжение","battery",true)
  card(c,244f,172f,114f,78f,"Дроссель","Дроссель","throttle",true)
  card(c,2f,257f,175f,70f,"Воздух","Темп. воздуха","air")
  rr(c,184f,257f,174f,70f,11f)
  glyph(c,"lambda",195f,271f,27f)
  fittedText(c,"Лямбды до кат. (В)",230f,273f,121f,12f,soft)
  val lambdaKeys=listOf("Лямбда B1S1 (В)","Лямбда B2S1 (В)")
  for(i in 0..1){
   val key=lambdaKeys[i]
   val v=if(connected && SystemClock.uptimeMillis()-(metricUpdated[key]?:0L)<30000L)values[key]?:"—" else "—"
   val x=230f+i*63f
   fittedText(c,if(i==0)"B1S1" else "B2S1",x,290f,59f,10f,soft)
   fittedText(c,v.replace(" В",""),x,310f,59f,18f,ink,true)
  }
  // Reference-style fuel trims: independent framed table beneath its title.
  rr(c,2f,334f,356f,154f,13f)
  glyph(c,"fuel",14f,342f,26f)
  fittedText(c,"Топливные коррекции",47f,365f,273f,19f,ink,true)
  arc(c,337f,355f,10f,0f,360f,ink,1.5f)
  text(c,"i",337f,360f,13f,ink,true,true)
  // Inset black panel, fine bronze columns, no competing bright orange blocks.
  color(0xff070504.toInt());c.drawRoundRect(4f,375f,356f,486f,10f,10f,p)
  color(0xff704020.toInt());p.style=Paint.Style.STROKE;p.strokeWidth=0.9f
  c.drawRoundRect(4.5f,375.5f,355.5f,486f,10f,10f,p);p.style=Paint.Style.FILL
  line(c,12f,431f,348f,431f,0xff75401d.toInt(),0.9f)
  for(i in 0..1){
   val y=377f+i*54f
   val group=if(i==0)"1–3" else "4–6"
   fittedText(c,"Цилиндры "+group,17f,y+34f,102f,14f,ink,true)
   line(c,120f,y+5f,120f,y+57f,0xff63391e.toInt(),0.8f)
   line(c,239f,y+5f,239f,y+57f,0xff63391e.toInt(),0.8f)
   for(j in 0..1){
    val key=(if(j==0)"Краткосрочная " else "Долгосрочная ")+group
    val v=if(connected && SystemClock.uptimeMillis()-(metricUpdated[key]?:0L)<30000L) values[key] ?: "—" else "—"
    val x=if(j==0)179f else 298f
    val caption=if(j==0)"Краткосрочная (STFT)" else "Долгосрочная (LTFT)"
    color(soft);p.typeface=Typeface.create("sans-serif-condensed",Typeface.NORMAL);p.textSize=10f
    while(p.textSize>7f && p.measureText(caption)>109f)p.textSize-=0.5f
    p.textAlign=Paint.Align.CENTER;c.drawText(caption,x,y+18f,p)
    color(if(v=="—")ink else trimColor(v));p.typeface=Typeface.create("sans-serif-condensed",Typeface.BOLD);p.textSize=21f
    while(p.textSize>12f && p.measureText(v)>109f)p.textSize-=0.5f
    p.textAlign=Paint.Align.CENTER;c.drawText(v,x,y+40f,p)
   }
  }
  c.restore()
 }
}

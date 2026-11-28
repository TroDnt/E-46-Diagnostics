package com.e46.diagnostics

import android.content.Context
import android.graphics.*
import android.os.SystemClock
import android.view.View
import kotlin.math.*

/** Scalable, entirely custom-painted classic BMW cockpit. No placeholder values are faked. */
class CockpitView(context: Context): View(context) {
 private val p=Paint(3)
 private val values=mutableMapOf<String,String>()
 private val ink=Color.rgb(255,161,52)
 private val soft=Color.rgb(233,193,146)
 private val green=Color.rgb(112,225,58)
 private val red=Color.rgb(244,65,35)
 private var rpm=0f
 private var from=0f
 private var target=0f
 private var tick=0L
 private var received=0L
 private var connected=false
 private val W=360f
 private val H=638f
 fun metric(key:String,value:String){values[key]=value;invalidate()}
 fun connection(value:Boolean){connected=value;if(!value){values.clear();received=0L;rpm=0f;target=0f};invalidate()}
 fun rpm(value:Float){if(!value.isFinite())return;updateNeedle();from=rpm;target=value.coerceIn(0f,7000f);tick=SystemClock.uptimeMillis();received=tick;invalidate()}
 fun clear(){connection(false)}
 private fun updateNeedle(){val t=((SystemClock.uptimeMillis()-tick)/220f).coerceIn(0f,1f);rpm=from+(target-from)*t*t*(3f-2f*t)}
 override fun onMeasure(w:Int,h:Int){val width=MeasureSpec.getSize(w);setMeasuredDimension(width,(width*H/W).roundToInt())}
 private fun color(c:Int,alpha:Int=255){p.color=c;p.alpha=alpha;p.shader=null;p.style=Paint.Style.FILL;p.strokeWidth=1f;p.setShadowLayer(0f,0f,0f,0);p.typeface=Typeface.DEFAULT}
 private fun text(c:Canvas,s:String,x:Float,y:Float,size:Float,col:Int=soft,bold:Boolean=false,center:Boolean=false){
  color(col);p.textSize=size;p.typeface=Typeface.create("sans-serif",if(bold)Typeface.BOLD else Typeface.NORMAL);p.textAlign=if(center)Paint.Align.CENTER else Paint.Align.LEFT;c.drawText(s,x,y,p)
 }
 private fun rr(c:Canvas,x:Float,y:Float,w:Float,h:Float,r:Float=12f){
  color(0xff100b07.toInt());p.shader=LinearGradient(x,y,x,y+h,intArrayOf(0xff292016.toInt(),0xff120c08.toInt(),0xff080605.toInt()),null,Shader.TileMode.CLAMP)
  c.drawRoundRect(x,y,x+w,y+h,r,r,p);p.shader=null
  color(0xff9d602d.toInt(),195);p.style=Paint.Style.STROKE;p.strokeWidth=0.9f;c.drawRoundRect(x+.5f,y+.5f,x+w-.5f,y+h-.5f,r,r,p);p.style=Paint.Style.FILL
  color(ink,25);p.style=Paint.Style.STROKE;p.strokeWidth=3f;c.drawLine(x+12,y+h-2,x+w-12,y+h-2,p);p.style=Paint.Style.FILL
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
   "speed"->{line(c,3f,20f,9f,4f);line(c,9f,4f,15f,20f);line(c,15f,20f,21f,4f);line(c,7f,14f,17f,14f)}
   "engine"->{color(ink);p.style=Paint.Style.STROKE;p.strokeWidth=2f;val path=Path().apply{moveTo(3f,8f);lineTo(7f,8f);lineTo(7f,5f);lineTo(16f,5f);lineTo(18f,8f);lineTo(22f,8f);lineTo(22f,18f);lineTo(19f,18f);lineTo(17f,21f);lineTo(7f,21f);lineTo(5f,18f);lineTo(3f,18f);close()};c.drawPath(path,p);p.style=Paint.Style.FILL}
   "temp"->{arc(c,11f,17f,4f,0f,360f,ink,2f);line(c,11f,16f,11f,3f);arc(c,11f,4f,2f,180f,180f,ink,2f);line(c,2f,23f,22f,23f,ink,1.5f)}
   "battery"->{color(ink);p.style=Paint.Style.STROKE;p.strokeWidth=2f;c.drawRoundRect(2f,6f,22f,20f,2f,2f,p);p.style=Paint.Style.FILL;line(c,7f,3f,10f,3f);line(c,15f,3f,18f,3f);line(c,6f,12f,12f,12f);line(c,9f,9f,9f,15f);line(c,16f,12f,20f,12f)}
   "throttle"->{arc(c,12f,12f,10f,0f,360f,ink,2f);line(c,5f,19f,19f,5f,ink,2.5f);arc(c,12f,12f,2f,0f,360f,ink,2f)}
   "air"->{for(i in 0..2){val yy=6f+i*6;arc(c,8f,yy,5f,200f,160f,ink,1.7f);line(c,12f,yy,21f,yy,ink,1.7f)}}
   "pressure"->{arc(c,12f,13f,9f,185f,170f,ink,2f);line(c,12f,13f,17f,8f,ink,2f);arc(c,12f,13f,2f,0f,360f,ink,2f)}
   "fuel"->{color(ink);p.style=Paint.Style.STROKE;p.strokeWidth=2f;c.drawRect(4f,4f,14f,22f,p);p.style=Paint.Style.FILL;line(c,4f,8f,14f,8f);line(c,14f,10f,20f,13f);line(c,20f,13f,20f,20f)}
  }
  c.restore()
 }
 private fun card(c:Canvas,x:Float,y:Float,w:Float,h:Float,key:String,title:String,kind:String,large:Boolean=false){
  rr(c,x,y,w,h,11f);glyph(c,kind,x+9,y+h*.36f,large.then(28f,21f))
  text(c,title,x+(if(large)45f else 34f),y+22f,if(w<120)10f else 12f)
  val value=values[key] ?: "—"
  text(c,value,x+(if(large)45f else 34f),y+(if(large)55f else 48f),if(w<120)19f else 24f,ink,true)
  if(large){color(0xff533117.toInt());c.drawRoundRect(x+10,y+h-12,x+w-10,y+h-7,4f,4f,p)
   if(value!="—"){color(ink);c.drawRoundRect(x+10,y+h-12,x+w*.60f,y+h-7,4f,4f,p)}}
 }
 private fun Boolean.then(a:Float,b:Float)=if(this)a else b
 private fun tach(c:Canvas){
  val cx=114f;val cy=190f;val r=109f
  arc(c,cx,cy,r,180f,180f,0xff79441e.toInt(),8f)
  arc(c,cx,cy,r,180f,154f,ink,3.2f)
  arc(c,cx,cy,r,334f,26f,red,6f)
  for(i in 0..35){val angle=Math.PI+(Math.PI*i/35);val r1=if(i%5==0)89f else 97f;val x1=cx+cos(angle).toFloat()*r1;val y1=cy+sin(angle).toFloat()*r1;val x2=cx+cos(angle).toFloat()*104f;val y2=cy+sin(angle).toFloat()*104f;line(c,x1,y1,x2,y2,if(i>=30)red else ink,if(i%5==0)2.6f else 1.1f)}
  for(i in 0..7){val a=Math.PI+Math.PI*i/7;val x=cx+cos(a).toFloat()*77f;val y=cy+sin(a).toFloat()*77f;text(c,i.toString(),x,y+4,17f,ink,true,true)}
  val fresh=connected && received>0 && SystemClock.uptimeMillis()-received<2500
  val value=if(fresh)rpm.roundToInt().toString() else "—"
  text(c,"×1000 об/мин",cx,111f,10f,soft,false,true)
  text(c,value,cx,167f,39f,ink,true,true)
  text(c,"об/мин",cx,185f,12f,soft,false,true)
  if(fresh){val a=Math.PI+Math.PI*rpm/7000f;line(c,cx,cy,cx+cos(a).toFloat()*92f,cy+sin(a).toFloat()*92f,ink,3.5f);arc(c,cx,cy,4f,0f,360f,ink,2f)}
  if(fresh)postInvalidateDelayed(40L)
 }
 override fun onDraw(c:Canvas){
  super.onDraw(c);updateNeedle();val sx=width/W;c.save();c.scale(sx,sx)
  // Hero: 2:1 tachometer and twin right-side instruments.
  tach(c)
  card(c,230f,10f,128f,86f,"Скорость","Скорость","speed")
  card(c,230f,104f,128f,86f,"ДМРВ","Расход воздуха","engine")
  card(c,2f,207f,114f,90f,"ОЖ","ОЖ","temp",true)
  card(c,123f,207f,114f,90f,"Напряжение","Напряжение","battery",true)
  card(c,244f,207f,114f,90f,"Дроссель","Дроссель","throttle",true)
  card(c,2f,305f,175f,77f,"Воздух","Темп. воздуха","air")
  card(c,184f,305f,174f,77f,"Давление","Давление во впуске","pressure")
  rr(c,2f,392f,356f,191f,13f)
  glyph(c,"fuel",14f,406f,25f)
  text(c,"Топливные коррекции",47f,425f,19f,ink,true)
  line(c,10f,440f,349f,440f,0xff6c3e1a.toInt(),1f)
  for(i in 0..1){val y=446f+i*65f;val group=if(i==0)"1–3" else "4–6"
   text(c,"Цилиндры "+group,12f,y+36f,14f,ink,true)
   line(c,123f,y+7f,123f,y+57f,0xff5b361b.toInt(),1f)
   line(c,237f,y+7f,237f,y+57f,0xff5b361b.toInt(),1f)
   for(j in 0..1){val key=(if(j==0)"Краткосрочная " else "Долгосрочная ")+group;val v=values[key] ?: "—";val x=if(j==0)180f else 295f
    text(c,if(j==0)"STFT" else "LTFT",x,y+20f,12f,soft,false,true)
    text(c,v,x,y+44f,20f,if(v=="—")ink else if(v.startsWith("+")||v.startsWith("-"))green else ink,true,true)
   }
   if(i==0)line(c,10f,510f,350f,510f,0xff5b361b.toInt(),1f)
  }
  text(c,if(connected)"●  ЭБУ подключён" else "●  Ожидание подключения ELM327",12f,606f,13f,if(connected)green else soft)
  c.restore()
 }
}

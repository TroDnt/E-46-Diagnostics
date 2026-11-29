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
 private val H=543f
 private val metricUpdated=mutableMapOf<String,Long>()
 private fun trimColor(v:String):Int { val n=v.replace("%","").replace(",",".").trim().toFloatOrNull() ?: return ink;return when { kotlin.math.abs(n)>=15f -> red; kotlin.math.abs(n)>=8f -> 0xffffc15b.toInt();else -> green } }
 fun metric(key:String,value:String){values[key]=value;metricUpdated[key]=SystemClock.uptimeMillis();invalidate()}
 fun connection(value:Boolean){connected=value;if(!value){values.clear();metricUpdated.clear();received=0L;rpm=0f;target=0f};invalidate()}
 fun rpm(value:Float){if(!value.isFinite())return;updateNeedle();from=rpm;target=value.coerceIn(0f,7000f);tick=SystemClock.uptimeMillis();received=tick;invalidate()}
 fun clear(){connection(false)}
 private fun updateNeedle(){val t=((SystemClock.uptimeMillis()-tick)/420f).coerceIn(0f,1f);rpm=from+(target-from)*t*t*(3f-2f*t)}
 override fun onMeasure(w:Int,h:Int){val width=MeasureSpec.getSize(w);setMeasuredDimension(width,(width*H/W).roundToInt())}
 private fun color(c:Int,alpha:Int=255){p.color=c;p.alpha=alpha;p.shader=null;p.style=Paint.Style.FILL;p.strokeWidth=1f;p.clearShadowLayer();p.typeface=Typeface.DEFAULT}
 private fun text(c:Canvas,s:String,x:Float,y:Float,size:Float,col:Int=soft,bold:Boolean=false,center:Boolean=false){
  color(col);p.textSize=size;p.typeface=Typeface.create("sans-serif",if(bold)Typeface.BOLD else Typeface.NORMAL);p.textAlign=if(center)Paint.Align.CENTER else Paint.Align.LEFT;c.drawText(s,x,y,p)
 }
 private fun rr(c:Canvas,x:Float,y:Float,w:Float,h:Float,r:Float=12f){
  color(0xff110b07.toInt())
  p.shader=LinearGradient(x,y,x+w*.58f,y+h,intArrayOf(0xff4a2c1b.toInt(),0xff26170f.toInt(),0xff090606.toInt()),null,Shader.TileMode.CLAMP)
  c.drawRoundRect(x,y,x+w,y+h,r,r,p);p.shader=null
  color(0xffff9d37.toInt(),85);p.style=Paint.Style.STROKE;p.strokeWidth=1.1f
  c.drawRoundRect(x+.6f,y+.6f,x+w-.6f,y+h-.6f,r,r,p)
  p.style=Paint.Style.FILL
  // Warm light is reflected in the panel surface, with a concentrated
  // amber highlight at the bottom (instead of a flat painted rectangle).
  color(0xffe67919.toInt(),140)
  p.shader=LinearGradient(x,y+h-36f,x,y+h,
   intArrayOf(0x00ff922b,0x18ff922b,0x4dff8a1d,0xa0ff9b32.toInt()),null,Shader.TileMode.CLAMP)
  c.drawRoundRect(x+2f,y+3f,x+w-2f,y+h-2f,r,r,p);p.shader=null
  color(0xffffa047.toInt(),90);p.style=Paint.Style.STROKE;p.strokeWidth=.9f
  c.drawArc(x+3f,y+2f,x+w-3f,y+19f,192f,153f,false,p);p.style=Paint.Style.FILL
  color(0xffff9a29.toInt(),180);p.setShadowLayer(8f,0f,-2f,0xffff7114.toInt())
  c.drawRoundRect(x+13f,y+h-3.2f,x+w-13f,y+h-2f,2f,2f,p);p.clearShadowLayer()
  // Soft top-left reflection to reproduce the glossy inset card surface.
  p.shader=LinearGradient(x,y,x+w*.65f,y+h*.65f,
   intArrayOf(0x223e2618,0x0c25170d,0x0025170d),null,Shader.TileMode.CLAMP)
  c.drawRoundRect(x+2f,y+2f,x+w-2f,y+h-3f,r,r,p);p.shader=null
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
 private fun fittedText(c:Canvas,value:String,x:Float,y:Float,maxWidth:Float,desiredSize:Float,col:Int,bold:Boolean=false){
  color(col);p.typeface=Typeface.create("sans-serif",if(bold)Typeface.BOLD else Typeface.NORMAL)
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
    glyph(c,kind,x+11f,y+22f,30f)
    val number=value.substringBefore(" ").trim()
    color(ink);p.typeface=Typeface.create("sans-serif",Typeface.BOLD);p.textSize=40f
    while(p.textSize>19f && p.measureText(number)>48f)p.textSize-=1f
    p.textAlign=Paint.Align.RIGHT;c.drawText(number,x+w-37f,y+55f,p)
    text(c,"км/ч",x+w-34f,y+55f,11f,ink)
   }else{
    glyph(c,kind,x+9f,y+21f,29f)
    fittedText(c,title,x+44f,y+29f,w-50f,12f,soft)
    fittedText(c,value,x+44f,y+60f,w-50f,24f,ink,true)
   }
  }else if(large){
   // Reference: prominent icon, label and number, illuminated progress rail.
   glyph(c,kind,x+12f,y+12f,29f)
   fittedText(c,title,x+47f,y+28f,w-52f,13f,soft)
   fittedText(c,value,x+47f,y+66f,w-53f,25f,ink,true)
  }else{
   glyph(c,kind,x+15f,y+18f,31f)
   fittedText(c,title,x+66f,y+29f,w-73f,13f,soft)
   fittedText(c,value,x+66f,y+61f,w-73f,26f,ink,true)
  }
  if(large){
   color(0xff56301a.toInt());c.drawRoundRect(x+13f,y+h-13f,x+w-13f,y+h-7f,4f,4f,p)
   if(value!="—"){
    color(ink);p.shader=LinearGradient(x+13f,y,x+w*.75f,y,0xffffae34.toInt(),0xffa64d0c.toInt(),Shader.TileMode.CLAMP)
    c.drawRoundRect(x+13f,y+h-13f,x+w*.75f,y+h-7f,4f,4f,p);p.shader=null
   }
  }
 }
 private fun tach(c:Canvas){
  val cx=113f;val cy=117f;val r=109f
  // A recessed dial face makes the scale readable against the black dashboard.
  color(0xff080503.toInt());p.shader=RadialGradient(cx,cy-26f,r, intArrayOf(0xff26150a.toInt(),0xff100905.toInt(),0xff050403.toInt()),null,Shader.TileMode.CLAMP)
  c.drawArc(cx-r+5f,cy-r+5f,cx+r-5f,cy+r-5f,180f,180f,true,p);p.shader=null
  // Tight instrument bezel: subtle halo, sharp scale and short redline.
  color(ink,32);p.style=Paint.Style.STROKE;p.strokeWidth=8f
  p.setShadowLayer(5f,0f,0f,ink)
  c.drawArc(cx-r,cy-r,cx+r,cy+r,180f,180f,false,p)
  p.clearShadowLayer();p.style=Paint.Style.FILL
  arc(c,cx,cy,r,180f,180f,0xffb46a2b.toInt(),2.2f)
  arc(c,cx,cy,r-6f,180f,180f,0x553f200d,1f)
  arc(c,cx,cy,r,334f,26f,red,3.7f)
  for(i in 0..35){
   val angle=Math.PI+Math.PI*i/35.0
   val major=i%5==0
   val inner=if(major)88f else 97f
   line(c,cx+cos(angle).toFloat()*inner,cy+sin(angle).toFloat()*inner,
     cx+cos(angle).toFloat()*103f,cy+sin(angle).toFloat()*103f,
     if(i>=30)red else ink,if(major)2.8f else 1.05f)
  }
  for(i in 0..7){
   val a=Math.PI+Math.PI*i/7.0
   val nx=cx+cos(a).toFloat()*77f
   val ny=cy+sin(a).toFloat()*77f+5f
   text(c,i.toString(),nx,ny,14f,if(i>=6)0xffff7045.toInt() else ink,true,true)
  }
  // Small luminous center hub and needle live underneath the digital panel.
  color(0xffb76a2b.toInt());p.setShadowLayer(7f,0f,0f,ink);c.drawCircle(cx,cy,5f,p);p.clearShadowLayer()
  // The needle lives beneath an opaque center pod, never over the digits.
  val fresh=connected && received>0 && SystemClock.uptimeMillis()-received<5000
  if(fresh){
   val a=Math.PI+Math.PI*rpm/7000.0
   val nx=cx+cos(a).toFloat()*95f;val ny=cy+sin(a).toFloat()*95f
   color(ink,85);p.style=Paint.Style.STROKE;p.strokeWidth=9f;p.strokeCap=Paint.Cap.ROUND
   p.setShadowLayer(9f,0f,0f,ink);c.drawLine(cx,cy,nx,ny,p);p.clearShadowLayer()
   line(c,cx,cy,nx,ny,0xffffb344.toInt(),3f)
  }
  // The original image has an open semicircle and a separate dark
  // digital pod BELOW the spindle, not a panel covering the upper scale.
  val podY=149f
  color(0xff070403.toInt())
  c.drawRoundRect(cx-54f,podY-25f,cx+54f,podY+23f,25f,25f,p)
  // Fine top arch only; the full semicircle looked like a second broken gauge.
  color(0xff9c5526.toInt(),135);p.style=Paint.Style.STROKE;p.strokeWidth=1.1f
  c.drawArc(cx-54f,podY-25f,cx+54f,podY+54f,193f,154f,false,p);p.style=Paint.Style.FILL
  text(c,"×1000 об/мин",cx,108f,10.5f,soft,false,true)
  val value=if(fresh)rpm.roundToInt().toString() else "—"
  text(c,value,cx,157f,40f,ink,true,true)
  text(c,"об/мин",cx,173f,11f,soft,false,true)
  if(connected)postInvalidateDelayed(if(received>0 && SystemClock.uptimeMillis()-tick<440)16L else 1000L)
 }
 override fun onDraw(c:Canvas){
  super.onDraw(c);updateNeedle();val sx=width/W;c.save();c.scale(sx,sx)
  // Hero: 2:1 tachometer and twin right-side instruments.
  tach(c)
  card(c,231f,2f,127f,78f,"Скорость","Скорость","speed")
  card(c,231f,88f,127f,78f,"ДМРВ","Расход воздуха","engine")
  card(c,2f,177f,114f,87f,"ОЖ","ОЖ","temp",true)
  card(c,123f,177f,114f,87f,"Напряжение","Напряжение","battery",true)
  card(c,244f,177f,114f,87f,"Дроссель","Дроссель","throttle",true)
  card(c,2f,272f,175f,79f,"Воздух","Темп. воздуха","air")
  card(c,184f,272f,174f,79f,"Давление","Давление во впуске","pressure")
  // Reference-style fuel trims: independent framed table beneath its title.
  rr(c,2f,359f,356f,180f,13f)
  glyph(c,"fuel",14f,372f,26f)
  fittedText(c,"Топливные коррекции",47f,392f,273f,19f,ink,true)
  arc(c,337f,382f,10f,0f,360f,ink,1.5f)
  text(c,"i",337f,387f,13f,ink,true,true)
  // Inset black panel, fine bronze columns, no competing bright orange blocks.
  color(0xff070504.toInt());c.drawRoundRect(4f,406f,356f,535f,10f,10f,p)
  color(0xff704020.toInt());p.style=Paint.Style.STROKE;p.strokeWidth=0.9f
  c.drawRoundRect(4.5f,406.5f,355.5f,535f,10f,10f,p);p.style=Paint.Style.FILL
  line(c,12f,471f,348f,471f,0xff75401d.toInt(),0.9f)
  for(i in 0..1){
   val y=409f+i*64f
   val group=if(i==0)"1–3" else "4–6"
   fittedText(c,"Цилиндры "+group,17f,y+41f,102f,14f,ink,true)
   line(c,120f,y+5f,120f,y+57f,0xff63391e.toInt(),0.8f)
   line(c,239f,y+5f,239f,y+57f,0xff63391e.toInt(),0.8f)
   for(j in 0..1){
    val key=(if(j==0)"Краткосрочная " else "Долгосрочная ")+group
    val v=if(connected && SystemClock.uptimeMillis()-(metricUpdated[key]?:0L)<30000L) values[key] ?: "—" else "—"
    val x=if(j==0)179f else 298f
    val caption=if(j==0)"Краткосрочная (STFT)" else "Долгосрочная (LTFT)"
    color(soft);p.typeface=Typeface.create("sans-serif",Typeface.NORMAL);p.textSize=10f
    while(p.textSize>7f && p.measureText(caption)>109f)p.textSize-=0.5f
    p.textAlign=Paint.Align.CENTER;c.drawText(caption,x,y+20f,p)
    color(if(v=="—")ink else trimColor(v));p.typeface=Typeface.create("sans-serif",Typeface.BOLD);p.textSize=21f
    while(p.textSize>12f && p.measureText(v)>109f)p.textSize-=0.5f
    p.textAlign=Paint.Align.CENTER;c.drawText(v,x,y+45f,p)
   }
  }
  c.restore()
 }
}

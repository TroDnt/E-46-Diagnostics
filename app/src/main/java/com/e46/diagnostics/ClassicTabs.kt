package com.e46.diagnostics
import android.content.Context
import android.graphics.*
import android.view.MotionEvent
import android.view.View
import kotlin.math.roundToInt

/** Fully drawn, softly illuminated tab bar with vector automotive symbols. */
class ClassicTabs(context:Context,private val onSelect:(Int)->Unit):View(context){
 private val paint=Paint(3)
 private var selected=0
 private val amber=0xffffa33e.toInt()
 private val cream=0xffffd8ad.toInt()
 private val path=Path()
 fun select(index:Int){selected=index.coerceIn(0,4);invalidate()}
 override fun onMeasure(widthMeasureSpec:Int,heightMeasureSpec:Int){
  setMeasuredDimension(MeasureSpec.getSize(widthMeasureSpec),(80*resources.displayMetrics.density).roundToInt())
 }
 private fun stroke(c:Canvas,x:Float,y:Float,x2:Float,y2:Float){
  paint.style=Paint.Style.STROKE;paint.strokeWidth=2.4f;paint.strokeCap=Paint.Cap.ROUND;c.drawLine(x,y,x2,y2,paint);paint.style=Paint.Style.FILL
 }
 override fun onDraw(c:Canvas){
  super.onDraw(c)
  val d=resources.displayMetrics.density
  c.save();c.scale(width/360f,height/80f)
  paint.color=0xff100a07.toInt();paint.shader=LinearGradient(0f,0f,0f,80f,0xff24170f.toInt(),0xff070504.toInt(),Shader.TileMode.CLAMP)
  c.drawRoundRect(1f,1f,359f,79f,14f,14f,paint);paint.shader=null
  paint.color=0xff76421e.toInt();paint.style=Paint.Style.STROKE;paint.strokeWidth=1f;c.drawRoundRect(1f,1f,359f,79f,14f,14f,paint);paint.style=Paint.Style.FILL
  val labels=listOf("Показатели","Ошибки","Графики","Блоки","Настройки")
  for(i in 0..4){
   val x=i*72f
   if(i==selected){
    paint.color=0xff3d240f.toInt();paint.shader=LinearGradient(x,0f,x,80f,0xff5a3415.toInt(),0xff241006.toInt(),Shader.TileMode.CLAMP)
    c.drawRoundRect(x+3f,4f,x+69f,76f,12f,12f,paint);paint.shader=null
    paint.color=amber;paint.alpha=150;paint.style=Paint.Style.STROKE;paint.strokeWidth=1f;c.drawRoundRect(x+3f,4f,x+69f,76f,12f,12f,paint);paint.style=Paint.Style.FILL;paint.alpha=255
    paint.color=amber;paint.setShadowLayer(10f,0f,0f,amber);c.drawRoundRect(x+12f,73f,x+60f,77f,2f,2f,paint);paint.clearShadowLayer()
    paint.shader=LinearGradient(x,0f,x,80f,intArrayOf(0x00ff9a2a,0x16ff9a2a,0x55ff9a2a),null,Shader.TileMode.CLAMP)
    c.drawRoundRect(x+4f,47f,x+68f,76f,10f,10f,paint);paint.shader=null
   }else if(i>0){paint.color=0xff493121.toInt();c.drawRect(x,14f,x+.6f,65f,paint)}
   c.save();c.translate(x+36f,27f)
   if(i==selected)paint.setShadowLayer(5f,0f,0f,amber)
   paint.color=if(i==selected)amber else cream
   paint.style=Paint.Style.STROKE;paint.strokeWidth=2.3f;paint.strokeCap=Paint.Cap.ROUND;paint.strokeJoin=Paint.Join.ROUND
   when(i){
    2->{c.drawLine(-15f,13f,-15f,-13f,paint);c.drawLine(-15f,13f,16f,13f,paint);path.reset();path.moveTo(-12f,7f);path.lineTo(-5f,-3f);path.lineTo(2f,3f);path.lineTo(13f,-10f);c.drawPath(path,paint)}
    0->{c.drawArc(-17f,-15f,17f,19f,200f,140f,false,paint);c.drawLine(0f,3f,9f,-7f,paint);c.drawCircle(0f,3f,2f,paint)}
    1->{path.reset();path.moveTo(-13f,-7f);path.lineTo(-7f,-7f);path.lineTo(-4f,-11f);path.lineTo(8f,-11f);path.lineTo(12f,-6f);path.lineTo(17f,-6f);path.lineTo(17f,9f);path.lineTo(10f,9f);path.lineTo(7f,13f);path.lineTo(-7f,13f);path.lineTo(-13f,7f);path.close();c.drawPath(path,paint);c.drawLine(-17f,-3f,-17f,8f,paint);c.drawLine(-17f,2f,-13f,2f,paint);c.drawLine(0f,-11f,0f,-15f,paint);c.drawLine(-5f,-15f,5f,-15f,paint)}
    3->{c.drawRoundRect(-12f,-12f,12f,12f,2f,2f,paint);for(j in -2..2){val a=j*4f;c.drawLine(a,-12f,a,-17f,paint);c.drawLine(a,12f,a,17f,paint);c.drawLine(-12f,a,-17f,a,paint);c.drawLine(12f,a,17f,a,paint)};paint.style=Paint.Style.FILL;paint.textSize=9f;paint.textAlign=Paint.Align.CENTER;c.drawText("ЭБУ",0f,3f,paint)}
    4->{c.drawCircle(0f,0f,11f,paint);c.drawCircle(0f,0f,4f,paint);for(j in 0..7){val a=j*Math.PI/4;val dx=kotlin.math.cos(a).toFloat();val dy=kotlin.math.sin(a).toFloat();c.drawLine(dx*11f,dy*11f,dx*17f,dy*17f,paint)}}
   }
   paint.style=Paint.Style.FILL
   paint.clearShadowLayer()
   c.restore()
   paint.textAlign=Paint.Align.CENTER;paint.typeface=Typeface.create("sans-serif",Typeface.NORMAL);paint.textSize=if(i==0)10.5f else 12f;paint.color=if(i==selected)amber else cream
   c.drawText(labels[i],x+36f,66f,paint)
  }
  c.restore()
 }
 override fun onTouchEvent(e:MotionEvent):Boolean{
  if(e.action==MotionEvent.ACTION_UP){val index=(e.x/(width/5f)).toInt().coerceIn(0,4);select(index);onSelect(index);performClick();return true}
  return true
 }
 override fun performClick():Boolean{super.performClick();return true}
}

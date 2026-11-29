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
 fun select(index:Int){selected=index.coerceIn(0,3);invalidate()}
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
  val labels=listOf("Показатели","Ошибки","Блоки","Настройки")
  for(i in 0..3){
   val x=i*90f
   if(i==selected){
    paint.color=0xff3d240f.toInt();paint.shader=LinearGradient(x,0f,x,80f,0xff24180e.toInt(),0xff100805.toInt(),Shader.TileMode.CLAMP)
    c.drawRoundRect(x+3f,4f,x+87f,76f,12f,12f,paint);paint.shader=null
    paint.color=amber;paint.alpha=150;paint.style=Paint.Style.STROKE;paint.strokeWidth=1f;c.drawRoundRect(x+3f,4f,x+87f,76f,12f,12f,paint);paint.style=Paint.Style.FILL;paint.alpha=255
    paint.color=amber;paint.setShadowLayer(10f,0f,0f,amber);c.drawRoundRect(x+12f,73f,x+78f,77f,2f,2f,paint);paint.clearShadowLayer()
    paint.shader=LinearGradient(x,0f,x,80f,intArrayOf(0x00ff9a2a,0x16ff9a2a,0x55ff9a2a),null,Shader.TileMode.CLAMP)
    c.drawRoundRect(x+4f,4f,x+86f,76f,10f,10f,paint);paint.shader=null
   }else if(i>0){paint.color=0xff493121.toInt();c.drawRect(x,14f,x+.6f,65f,paint)}
   c.save();c.translate(x+45f,27f)
   if(i==selected)paint.setShadowLayer(5f,0f,0f,amber)
   paint.color=if(i==selected)amber else cream
   paint.style=Paint.Style.STROKE;paint.strokeWidth=2.3f;paint.strokeCap=Paint.Cap.ROUND;paint.strokeJoin=Paint.Join.ROUND
   when(i){
    2->{for(a in 0..1)for(b in 0..1){val x=-14f+a*16f;val y=-14f+b*16f;c.drawRoundRect(x,y,x+12f,y+12f,3f,3f,paint)}}
    0->{c.drawArc(-17f,-15f,17f,19f,200f,140f,false,paint);c.drawLine(0f,3f,9f,-7f,paint);c.drawCircle(0f,3f,2f,paint)}
    1->{path.reset();path.moveTo(-13f,-7f);path.lineTo(-7f,-7f);path.lineTo(-4f,-11f);path.lineTo(8f,-11f);path.lineTo(12f,-6f);path.lineTo(17f,-6f);path.lineTo(17f,9f);path.lineTo(10f,9f);path.lineTo(7f,13f);path.lineTo(-7f,13f);path.lineTo(-13f,7f);path.close();c.drawPath(path,paint);c.drawLine(-17f,-3f,-17f,8f,paint);c.drawLine(-17f,2f,-13f,2f,paint);c.drawLine(0f,-11f,0f,-15f,paint);c.drawLine(-5f,-15f,5f,-15f,paint)}
    3->{path.reset();for(j in 0..31){val a=j*Math.PI/16;val r=if(j%4==0 || j%4==3)17f else 13f;val x=kotlin.math.cos(a).toFloat()*r;val y=kotlin.math.sin(a).toFloat()*r;if(j==0)path.moveTo(x,y) else path.lineTo(x,y)};path.close();c.drawPath(path,paint);c.drawCircle(0f,0f,6f,paint)}
   }
   paint.style=Paint.Style.FILL
   paint.clearShadowLayer()
   c.restore()
   paint.textAlign=Paint.Align.CENTER;paint.typeface=Typeface.create("sans-serif-condensed",Typeface.NORMAL);paint.textSize=14f;paint.color=if(i==selected)amber else cream
   c.drawText(labels[i],x+45f,66f,paint)
  }
  c.restore()
 }
 override fun onTouchEvent(e:MotionEvent):Boolean{
  if(e.action==MotionEvent.ACTION_UP){val index=(e.x/(width/4f)).toInt().coerceIn(0,3);select(index);onSelect(index);performClick();return true}
  return true
 }
 override fun performClick():Boolean{super.performClick();return true}
}

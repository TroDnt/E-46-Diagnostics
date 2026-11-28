package com.e46.diagnostics
import android.content.Context
import android.graphics.*
import android.view.View

/** Crisp, scalable BMW-style roundel for dashboard header. */
class RoundelView(context:Context):View(context){
 private val p=Paint(3)
 override fun onDraw(c:Canvas){
  super.onDraw(c)
  val d=kotlin.math.min(width,height).toFloat()
  c.save();c.translate((width-d)/2f,(height-d)/2f);c.scale(d/100f,d/100f)
  p.style=Paint.Style.FILL;p.color=0xff0b0b0d.toInt();c.drawCircle(50f,50f,47f,p)
  p.color=0xffbdafa1.toInt();p.style=Paint.Style.STROKE;p.strokeWidth=2.3f;c.drawCircle(50f,50f,47f,p);p.style=Paint.Style.FILL
  p.color=0xffededed.toInt();c.drawCircle(50f,50f,30f,p)
  p.color=0xff121315.toInt();c.drawCircle(50f,50f,28f,p)
  val rect=RectF(26f,26f,74f,74f)
  p.color=0xfff0f0ef.toInt();c.drawArc(rect,0f,90f,true,p);c.drawArc(rect,180f,90f,true,p)
  p.color=0xff1677b7.toInt();c.drawArc(rect,90f,90f,true,p);c.drawArc(rect,270f,90f,true,p)
  p.color=0xffd5d5d5.toInt();p.style=Paint.Style.STROKE;p.strokeWidth=1.2f;c.drawCircle(50f,50f,24f,p);p.style=Paint.Style.FILL
  p.color=0xfff3f3f3.toInt();p.typeface=Typeface.create("sans-serif",Typeface.BOLD);p.textAlign=Paint.Align.CENTER;p.textSize=12f
  c.save();c.rotate(-44f,50f,50f);c.drawText("B",50f,15f,p);c.restore()
  c.drawText("M",50f,15f,p)
  c.save();c.rotate(44f,50f,50f);c.drawText("W",50f,15f,p);c.restore()
  c.restore()
 }
}

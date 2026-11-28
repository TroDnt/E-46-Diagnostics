package com.e46.diagnostics
import android.content.Context
import android.graphics.*
import android.view.View

/** Vector E46 front with classic illuminated angel eyes; decorative, not a vehicle-status indicator. */
class E46FrontView(context:Context):View(context){
 private val p=Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
 init { setLayerType(View.LAYER_TYPE_SOFTWARE,null) }
 override fun onMeasure(w:Int,h:Int){setMeasuredDimension(MeasureSpec.getSize(w),MeasureSpec.getSize(h))}
 override fun onDraw(canvas:Canvas){
  val c=canvas
  c.save();c.scale(width/150f,height/72f)
  p.style=Paint.Style.FILL;p.shader=LinearGradient(0f,0f,0f,72f,intArrayOf(0xff080808.toInt(),0xff1a1b1d.toInt(),0xff030303.toInt()),null,Shader.TileMode.CLAMP)
  val body=Path().apply{moveTo(8f,61f);lineTo(13f,30f);quadTo(20f,23f,39f,20f);lineTo(51f,7f);quadTo(75f,-1f,99f,7f);lineTo(111f,20f);quadTo(130f,23f,137f,30f);lineTo(142f,61f);quadTo(75f,70f,8f,61f);close()}
  c.drawPath(body,p);p.shader=null
  p.color=0xff46474a.toInt();p.style=Paint.Style.STROKE;p.strokeWidth=1.2f;c.drawPath(body,p)
  p.style=Paint.Style.FILL;p.color=0xff090b0e.toInt()
  val wind=Path().apply{moveTo(49f,12f);quadTo(75f,5f,101f,12f);lineTo(111f,27f);lineTo(39f,27f);close()}
  c.drawPath(wind,p)
  // Hood contour, front grille and warm halos with actual diffused light.
  p.style=Paint.Style.STROKE;p.strokeWidth=1.6f;p.color=0xff75634f.toInt()
  c.drawLine(41f,23f,63f,30f,p);c.drawLine(109f,23f,87f,30f,p)
  for(x in listOf(30f,44f,106f,120f)){
   p.style=Paint.Style.STROKE;p.strokeWidth=7f;p.color=0x66ff7e12;p.setShadowLayer(12f,0f,0f,0xffff7918.toInt());c.drawCircle(x,42f,9f,p);p.clearShadowLayer()
   p.strokeWidth=3.2f;p.color=0xffff9d2e.toInt();c.drawCircle(x,42f,9f,p)
   p.strokeWidth=1.2f;p.color=0xffffd89a.toInt();c.drawCircle(x,42f,10f,p)
  }
  p.style=Paint.Style.FILL;p.color=0xff050505.toInt()
  c.drawRoundRect(61f,36f,72f,57f,4f,4f,p);c.drawRoundRect(78f,36f,89f,57f,4f,4f,p)
  p.color=0xffadadad.toInt();p.style=Paint.Style.STROKE;p.strokeWidth=1.1f;c.drawRoundRect(61f,36f,72f,57f,4f,4f,p);c.drawRoundRect(78f,36f,89f,57f,4f,4f,p)
  p.style=Paint.Style.FILL;p.color=0xff0064a5.toInt();c.drawCircle(75f,29f,3.5f,p)
  // Subtle hood reflections and the lower intake make the silhouette less schematic.
  p.color=0xff574f47.toInt();p.style=Paint.Style.STROKE;p.strokeWidth=1.2f
  c.drawArc(23f,51f,127f,67f,7f,166f,false,p)
  p.color=0xff29292b.toInt();p.style=Paint.Style.FILL
  c.drawRoundRect(47f,61f,103f,65f,2f,2f,p)
  c.restore()
 }
}

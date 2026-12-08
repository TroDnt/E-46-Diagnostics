package com.e46.diagnostics

import android.os.SystemClock
import com.hoho.android.usbserial.driver.UsbSerialPort

/**
 * Read-only BMW DS2 over a USB automotive K-Line interface.
 * DS2: address, total frame length, payload, XOR checksum. 9600 baud 8E1.
 * IDENT (00) and read fault memory (04) only. No writes, actuator tests or clears.
 */
class Ds2Reader(private val port:UsbSerialPort,private val log:(String)->Unit){
 fun hex(bytes:ByteArray)=bytes.joinToString(" "){String.format(java.util.Locale.US,"%02X",it.toInt() and 255)}
 private fun checksum(bytes:List<Int>)=bytes.fold(0){a,b->a xor b}
 fun request(address:Int,service:Int):ByteArray?{
  require(address in 0..254 && address!=0xBF)
  require(service==0x00||service==0x04)
  // Explicitly reset the input between requests and wait for bus idle.
  Thread.sleep(40)
  val chunk=ByteArray(512)
  val drainUntil=SystemClock.elapsedRealtime()+120L
  while(SystemClock.elapsedRealtime()<drainUntil){if(port.read(chunk,20)<=0)break}
  val data=listOf(address,4,service)
  val frame=(data+checksum(data)).map{it.toByte()}.toByteArray()
  log("DS2 > "+hex(frame));port.write(frame,1000)
  val received=mutableListOf<Int>()
  val deadline=SystemClock.elapsedRealtime()+1800L
  while(SystemClock.elapsedRealtime()<deadline){
   val count=port.read(chunk,75)
   if(count<=0)continue
   for(i in 0 until count)received.add(chunk[i].toInt() and 255)
   // Scan by address, length, checksum, and response status. Reject our echo.
   var offset=0
   while(offset+3<received.size){
    if(received[offset]!=address){offset++;continue}
    val length=received[offset+1]
    if(length<4){offset++;continue}
    if(offset+length>received.size){offset++;continue}
    val candidate=received.subList(offset,offset+length).toList()
    if(checksum(candidate)==0 && candidate[2] in listOf(0xA0,0xA1,0xA2,0xFF)){
     val answer=candidate.map{it.toByte()}.toByteArray()
     if(!answer.contentEquals(frame)){log("DS2 < "+hex(answer));return answer}
    }
    offset++
   }
   if(received.size>4096)received.subList(0,received.size-512).clear()
  }
  if(received.isNotEmpty())log("DS2 непроверенные байты: "+hex(received.map{it.toByte()}.toByteArray()))
  log("DS2 < нет подтверждённого ответа")
  return null
 }
}

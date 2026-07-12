package cl.csa.gps
data class StopSign(val name:String,val latitude:Double,val longitude:Double,val alertRadiusMeters:Float=120f)
object StopSigns { val all=listOf(
StopSign("PARE 1",0.0,0.0),StopSign("PARE 2",0.0,0.0),StopSign("PARE 3",0.0,0.0),StopSign("PARE 4",0.0,0.0),StopSign("PARE 5",0.0,0.0)
) }

package cl.csa.gps
import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Color
import android.location.Location
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import cl.csa.gps.databinding.ActivityMainBinding
import com.google.android.gms.location.*
class MainActivity:AppCompatActivity(){
private lateinit var b:ActivityMainBinding; private lateinit var client:FusedLocationProviderClient; private var tracking=false; private var maxSpeed=60; private var lastStop:String?=null
private val permissionLauncher=registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()){r->if(r[Manifest.permission.ACCESS_FINE_LOCATION]==true||r[Manifest.permission.ACCESS_COARSE_LOCATION]==true)startGps()else b.statusText.text="Permiso rechazado"}
private val cb=object:LocationCallback(){override fun onLocationResult(r:LocationResult){r.lastLocation?.let{updateSpeed(it);checkStops(it)}}}
override fun onCreate(s:Bundle?){super.onCreate(s);b=ActivityMainBinding.inflate(layoutInflater);setContentView(b.root);client=LocationServices.getFusedLocationProviderClient(this);val p=getSharedPreferences("gps_csa",MODE_PRIVATE);maxSpeed=p.getInt("max_speed",60);b.maxSpeedInput.setText(maxSpeed.toString());b.saveButton.setOnClickListener{val v=b.maxSpeedInput.text.toString().toIntOrNull();if(v!=null&&v in 10..200){maxSpeed=v;p.edit().putInt("max_speed",v).apply();b.statusText.text="Límite guardado: $v km/h"}else b.statusText.text="Velocidad inválida"};b.startButton.setOnClickListener{if(tracking)stopGps()else requestStart()}}
private fun requestStart(){if(ContextCompat.checkSelfPermission(this,Manifest.permission.ACCESS_FINE_LOCATION)==PackageManager.PERMISSION_GRANTED)startGps()else permissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION,Manifest.permission.ACCESS_COARSE_LOCATION))}
private fun startGps(){if(ContextCompat.checkSelfPermission(this,Manifest.permission.ACCESS_FINE_LOCATION)!=PackageManager.PERMISSION_GRANTED)return;val req=LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY,1000L).setMinUpdateIntervalMillis(500L).build();client.requestLocationUpdates(req,cb,mainLooper);tracking=true;b.startButton.text="DETENER GPS";b.startButton.setBackgroundColor(Color.rgb(160,35,35));b.statusText.text="GPS activo"}
private fun stopGps(){client.removeLocationUpdates(cb);tracking=false;b.startButton.text="INICIAR GPS";b.startButton.setBackgroundColor(Color.rgb(21,153,87));b.statusText.text="GPS detenido";b.speedText.text="0"}
private fun updateSpeed(l:Location){val kmh=(if(l.hasSpeed())l.speed*3.6f else 0f).toInt().coerceAtLeast(0);b.speedText.text=kmh.toString();if(kmh>maxSpeed){b.alertText.text="¡BAJE LA VELOCIDAD!\nMáximo: $maxSpeed km/h";b.alertText.setTextColor(Color.rgb(150,20,20));b.alertText.setBackgroundResource(R.drawable.stop_box);vibrate()}else{b.alertText.text="Velocidad correcta";b.alertText.setTextColor(Color.rgb(11,109,60));b.alertText.setBackgroundResource(R.drawable.alert_ok)}}
private fun checkStops(l:Location){var nearest:StopSign?=null;var dist=Float.MAX_VALUE;for(s in StopSigns.all.filter{it.latitude!=0.0||it.longitude!=0.0}){val a=FloatArray(1);Location.distanceBetween(l.latitude,l.longitude,s.latitude,s.longitude,a);if(a[0]<dist){dist=a[0];nearest=s}};if(nearest!=null&&dist<=nearest.alertRadiusMeters){b.stopAlertText.text="¡SEÑAL PARE A ${dist.toInt()} m!\n${nearest.name}";if(lastStop!=nearest.name){vibrate();lastStop=nearest.name}}else{b.stopAlertText.text="Sin señal PARE cercana";if(dist>250f)lastStop=null}}
private fun vibrate(){(getSystemService(Context.VIBRATOR_SERVICE)as Vibrator).vibrate(VibrationEffect.createOneShot(600,VibrationEffect.DEFAULT_AMPLITUDE))}
override fun onDestroy(){super.onDestroy();client.removeLocationUpdates(cb)}
}

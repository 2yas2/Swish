package fr.cyu.swish;

import android.app.Activity;
import android.content.SharedPreferences;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.os.SystemClock;
import android.util.Log;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;


public class PresentationActivity extends Activity implements SensorEventListener{

    private SensorManager sensorManager;
    private Sensor gyroscope;
    private boolean laserAllume = false;
    private float laserX = 50, laserY = 50;
    private long dernierEnvoiLaserMs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d("SWISH","PresentationActivity onCreate");
        setContentView(R.layout.activity_presentation);
        //garde le telephone allumé pour changer de diapo meme sans toucher l'ecran pendant plusieur minute
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        sensorManager = getSystemService(SensorManager.class);
        gyroscope = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE);
        Button boutonSuivant = findViewById(R.id.bouton_suivant);
        boutonSuivant.setOnClickListener((vue)->{
            Liaison.envoyer("KEY NEXT");
        });
        Button boutonPrecedent = findViewById(R.id.bouton_precedent);
        boutonPrecedent.setOnClickListener((vue)->{
            Liaison.envoyer("KEY PREV");
        });
        Button boutonLancer = findViewById(R.id.bouton_lancer);
        boutonLancer.setOnClickListener((vue)->{
            Liaison.envoyer("KEY F5");
        });
        Button boutonQuitter = findViewById(R.id.bouton_quitter);
        boutonQuitter.setOnClickListener((vue)->{
            Liaison.envoyer("KEY ESC");
        });
        Button boutonLaser = findViewById(R.id.bouton_laser);
        boutonLaser.setEnabled(gyroscope != null);
        boutonLaser.setOnTouchListener(this::gererToucherLaser);
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d("SWISH" , "PresentationActivity onPause");
        //si on quitte la presentation ou que l'on eteint le telephone,on arrete l'ecoute du gyroscope et eteins le laser s'il est allumer
        sensorManager.unregisterListener(this);
        eteindreLaser();
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d("SWISH","PresentationActivity onResume");
        if(gyroscope != null){
            sensorManager.registerListener(this,gyroscope,SensorManager.SENSOR_DELAY_GAME);
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        Log.d("SWISH","PresentationActivity onStart");
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d("SWISH","PresentationActivity onStop");
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        Log.d("SWISH","PresentationActivity onRestart");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d("SWISH","PresentationActivity onDestroy");
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        //Volume+ avance d'un diapo,Volume- recule d'un diapo,renvoie true pour concerver le son de base
        if(keyCode == KeyEvent.KEYCODE_VOLUME_UP){
            Liaison.envoyer("KEY NEXT");
            return true;
        }
        if(keyCode == KeyEvent.KEYCODE_VOLUME_DOWN){
            Liaison.envoyer("KEY PREV");
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    private void eteindreLaser(){
        if(laserAllume){
            Liaison.envoyer("LASER OFF");
            laserAllume = false;
        }
    }

    private void allumerLaser(){
        //pour chaque appui on replace le pointeur au milieu de l'ecran,les coordonnées sont en %
        laserX = 50;
        laserY = 50;
        laserAllume = true;
        Liaison.envoyer("LASER ON");
        Liaison.envoyer("LASER 500 500");
        dernierEnvoiLaserMs = SystemClock.elapsedRealtime();
    }

    private boolean gererToucherLaser(View vue, MotionEvent evenement){
        int action = evenement.getActionMasked();
        //le laser reste allumé tant que le doigt reste sur le bouton,le laser s'eteint si le doigt se leve ou Android annule le gest
        if(action == MotionEvent.ACTION_DOWN){
            allumerLaser();
        }else if(action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL){
            eteindreLaser();
        }
        return true;
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {

    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if(!laserAllume){
            return;
        }
        laserX -= event.values[2]*2;
        laserY -= event.values[0]*2;
        if(laserX < 0){
            laserX = 0;
        }else if(laserX > 100){
            laserX = 100;
        }
        if(laserY < 0){
            laserY = 0;
        }else if(laserY > 100){
            laserY = 100;
        }
        long maintenant = SystemClock.elapsedRealtime();
        //calcul la position de chaque mesure et attend au moins 30ms avant un renvoi
        if((maintenant - dernierEnvoiLaserMs) < 30){
            return;
        }
        int x = Math.round(laserX*10), y = Math.round(laserY*10);
        Liaison.envoyer("LASER " + x + " " + y);
        dernierEnvoiLaserMs = maintenant;
    }
}

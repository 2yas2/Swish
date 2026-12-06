package fr.cyu.swish;

import android.app.Activity;
import android.app.Presentation;
import android.content.Intent;
import android.content.SharedPreferences;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.os.SystemClock;
import android.util.Log;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

public class SourisActivity extends Activity implements SensorEventListener{

    private SensorManager sensorManager;
    private Sensor gyroscope;
    private boolean boutonBougerAppuye = false;
    private boolean inverserAxes = false;
    private int sensibilite = 25;
    private float cumulX = 0,cumulY = 0;
    private float dernierYScroll;
    private long dernierEnvoiMs = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_souris);
        View zoneHaut = findViewById(R.id.zone_scroll_haut),
                zoneBas = findViewById(R.id.zone_scroll_bas);
        zoneHaut.setOnTouchListener(this::gererScroll);
        zoneBas.setOnTouchListener(this::gererScroll);

        Log.d("SWISH","onCreate");

        sensorManager = getSystemService(SensorManager.class);
        gyroscope = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE);
        if(gyroscope == null){
            Toast.makeText(this,"Gyroscope indisponible",Toast.LENGTH_SHORT)
            .show();
        }
        Button boutonBouger = findViewById(R.id.bouton_bouger);
        configurerBoutonBouger(boutonBouger);

        Button clicG = findViewById(R.id.bouton_clic_g);
        configurerClicG(clicG);

        Button clicD = findViewById(R.id.bouton_clic_d);
        clicD.setOnClickListener(this::gererClicD);

        Button boutonPresentation = findViewById(R.id.bouton_presentation);
        boutonPresentation.setOnClickListener((vue)->{
            Intent intention = new Intent(this,PresentationActivity.class);
            startActivity(intention);
        });

        Button boutonReglages = findViewById(R.id.bouton_reglages);
        boutonReglages.setOnClickListener((vue)->{
            Intent intention = new Intent(this,ReglagesActivity.class);
            startActivity(intention);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d("SWISH","onResume");
        //lie les reglages a chaque retour a l'ecran et applique les changement de sensibilité et inversion d'axes
        SharedPreferences prefs = getSharedPreferences("swish_prefs",MODE_PRIVATE);
        sensibilite = prefs.getInt("sensibilite",25);
        inverserAxes = prefs.getBoolean("inverser_axes",false);
        if(gyroscope != null){
            sensorManager.registerListener(this,gyroscope,SensorManager.SENSOR_DELAY_GAME);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d("SWISH","onPause");
        //arret de l'ecoute du gyroscope et du mouvemennt en cours pour eviter d'avoir la souris en arriere plan
        sensorManager.unregisterListener(this);
        arreterMouvement();
    }

    @Override
    protected void onStart() {
        super.onStart();
        Log.d("SWISH","onStart");
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d("SWISH","onStop");
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        Log.d("SWISH","onRestart");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d("SWISH","onDestroy");
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {

    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if(!boutonBougerAppuye) {
            return;
        }
        //dx pour le deplacement horizontal et dy pour le vertical, la sensibilité gere l'amplitude du mouvement
        float dx = -event.values[2]*sensibilite,
                dy = -event.values[0]*sensibilite;
        if(inverserAxes){
            dx = -dx;
            dy = -dy;
        }
        //conserve les fractions de pixel pour que les petits mouvement finissent par deplacer le curseur
        cumulX += dx;
        cumulY += dy;
        long maintenant = SystemClock.elapsedRealtime();
        //attente de 20 ms minimum entre deux commande MOVE,pendant ce delai les deplacements s'accumule
        if((maintenant - dernierEnvoiMs) < 20){
            return;
        }
        int pixelsX = (int) cumulX, pixelsY = (int) cumulY;
        if(pixelsX == 0 && pixelsY == 0){
            return;
        }
        Liaison.envoyer("MOVE " + pixelsX + " " + pixelsY);
        cumulX -= pixelsX;
        cumulY -= pixelsY;
        dernierEnvoiMs = maintenant;
    }

    private void arreterMouvement(){
        boutonBougerAppuye = false;
        cumulX =0;
        cumulY = 0;
    }

    private boolean gererToucherBouger(View vue, MotionEvent evenement){
        int action = evenement.getActionMasked();
        //le curseur bouge quand on appuie,si le doigt se lève ou Android annule le geste ,le mouvement s'arrete
        if(action == MotionEvent.ACTION_DOWN){
            boutonBougerAppuye = true;
        }else if(action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL){
            arreterMouvement();
        }
        return true;
    }

    private void configurerBoutonBouger(Button bouton){
        bouton.setEnabled(gyroscope != null);
        bouton.setOnTouchListener(this::gererToucherBouger);
    }

    private boolean gererScroll(View vue,MotionEvent evenement){
        int action = evenement.getActionMasked();
        if(action == MotionEvent.ACTION_DOWN){
            dernierYScroll = evenement.getY();
        }else if(action == MotionEvent.ACTION_MOVE){
            float deplacement = dernierYScroll - evenement.getY();
            int crans = (int) (deplacement/20);
            if(crans != 0){
                Liaison.envoyer("SCROLL " + crans);
                //retire les pixels convertis en crans pour conserver le reste pour le prochain mouvement
                dernierYScroll -= crans*20;
            }
        }
        return true;
    }

    private void gererClicD(View vue){
        Liaison.envoyer("CLICK R");
    }

    private void gererClicG(View vue){
        Liaison.envoyer("CLICK L");
    }

    private void configurerClicG(Button bouton){
        bouton.setOnClickListener(this::gererClicG);
        GestureDetector.SimpleOnGestureListener gestes = new GestureDetector.SimpleOnGestureListener(){
            //attente de confirmation de l'appui simple pour eviter de clicer en plus du double clic
            @Override
            public boolean onSingleTapConfirmed(MotionEvent e) {
                bouton.performClick();
                return true;
            }

            @Override
            public boolean onDoubleTap(MotionEvent e) {
                Liaison.envoyer("CLICK DOUBLE");
                return true;
            }

            @Override
            public boolean onDown(MotionEvent e) {
                return true;
            }
        };
        GestureDetector detecteur = new GestureDetector(this,gestes);
        bouton.setOnTouchListener((vue,evenement)->{
            detecteur.onTouchEvent(evenement);
            return true;
        });
    }
}

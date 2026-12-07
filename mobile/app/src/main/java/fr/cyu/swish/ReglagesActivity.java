package fr.cyu.swish;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;

public class ReglagesActivity extends Activity{

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reglages);
        SharedPreferences prefs = getSharedPreferences("swish_prefs",MODE_PRIVATE);
        int sensibilite = prefs.getInt("sensibilite",25);
        boolean inverserAxes = prefs.getBoolean("inverser_axes",false);
        SeekBar curseurSensibilite = findViewById(R.id.curseur_sensibilite);
        //replace le curseur sur la sensibilité enregistrée,a l'ouverture de l'application
        curseurSensibilite.setProgress(sensibilite);
        TextView valeurSensibilite = findViewById(R.id.valeur_sensibilite);
        valeurSensibilite.setText(String.valueOf(sensibilite));
        Switch interrupteurAxes = findViewById(R.id.interrupteur_axes);
        interrupteurAxes.setChecked(inverserAxes);
        interrupteurAxes.setOnCheckedChangeListener((bouton,estCoche)->{
            prefs.edit().putBoolean("inverser_axes",estCoche).apply();
        });
        curseurSensibilite.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                //affiche la nouvelle valeur a chaque deplacement du curseur et la sauvegarde le deplacement
                valeurSensibilite.setText(String.valueOf(progress));
                prefs.edit().putInt("sensibilite",progress).apply();
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {

            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {

            }
        });
    }
}

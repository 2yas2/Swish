package fr.cyu.swish;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.Nullable;

public class ConnexionActivity extends Activity {

    private static final String TAG = "CONNEXION";
    private EditText champIp;
    private Button button;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_connexion);
        champIp = findViewById(R.id.champ_ip);
        button = findViewById(R.id.button_connect);
        SharedPreferences prefs = getSharedPreferences("swish_prefs", MODE_PRIVATE);
        String ip = prefs.getString("ip", "");
        champIp.setText(ip);
        button.setOnClickListener(new EcouteurConnecter());
        Liaison.setEcouteur(new EcouteurReponse());
        Log.d(TAG,"onCreate");
    }

    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG,"onStart");
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG,"onResume");
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG,"onPause");
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG,"onStop");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG,"onDestroy");
        Liaison.setEcouteur(null); // the activity is destroyed, Liaison must not keep it
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        Log.d(TAG,"onRestart");
        Liaison.deconnecter();
    }

    private class EcouteurConnecter implements View.OnClickListener{

        @Override
        public void onClick(View v) {
            String ip = champIp.getText().toString().trim();
            if(ip.isEmpty()){
                Toast.makeText(ConnexionActivity.this, "Entrez l'IP ", Toast.LENGTH_SHORT).show();
                return;
            }
            getSharedPreferences("swish_prefs",MODE_PRIVATE).edit().putString("ip",ip).apply();
            Liaison.init(ConnexionActivity.this);
            Liaison.demarrer(ip,5050);
            // we wait the answer of the server before opening the mouse screen
            button.setEnabled(false);
            button.setText("Connexion...");
        }
    }

    // answer of the server to HELLO, given by Liaison in the main thread
    private class EcouteurReponse implements Liaison.EcouteurConnexion{

        @Override
        public void connecte() {
            button.setEnabled(true);
            button.setText("Se connecter");
            Intent intent = new Intent(ConnexionActivity.this, SourisActivity.class);
            startActivity(intent);
        }

        @Override
        public void refuse(String motif) {
            button.setEnabled(true);
            button.setText("Se connecter");
            Toast.makeText(ConnexionActivity.this, "Connexion refusée : " + motif, Toast.LENGTH_LONG).show();
        }
    }


}

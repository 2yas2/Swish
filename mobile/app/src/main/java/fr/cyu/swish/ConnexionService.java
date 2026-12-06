package fr.cyu.swish;

import static androidx.fragment.app.FragmentManager.TAG;

import static fr.cyu.swish.Liaison.envoyer;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.util.Log;

import androidx.fragment.app.strictmode.FragmentStrictMode;

import java.io.PrintWriter;
import java.net.Socket;

public class ConnexionService extends Service {

    public static final String ACTION_CONNECTER = "CONNECTER";
    public static final String ACTION_ENVOYER = "ENVOYER";
    public static final String ACTION_DECONNECTER = "DECONNECTER";
    public static final String EXTRA_COMMANDE = "COMMANDE";
    public static final String EXTRA_IP = "ip";
    public static final String EXTRA_PORT = "port" ;
    private static final String TAG = "Connexion";

    private volatile boolean enCours = false;
    private Thread threadPing;
    private Thread threadConnex;
    private Socket socket;
    private PrintWriter printWriter;


    @Override
    public void onCreate(){
        super.onCreate();
        Log.d(TAG,"service crée");
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId){
        if(intent==null) return START_NOT_STICKY;
        if(ACTION_CONNECTER.equals(intent.getAction())){
            String ip = intent.getStringExtra(EXTRA_IP);
            int port = intent.getIntExtra(EXTRA_PORT,5050);
            connecter(ip,port);
        }
        else if(ACTION_ENVOYER.equals(intent.getAction())){
            String commande = intent.getStringExtra(EXTRA_COMMANDE);
            envoyer(commande);
        }
        else if(ACTION_DECONNECTER.equals(intent.getAction())) stopSelf();
        return START_NOT_STICKY;
    }

    private void connecter(String ip,int port){

        Log.d(TAG,"connecté à :" + ip + " port : "+ port);
    }

    private void envoyer(String commande){
        Log.d(TAG,"commande : " + commande);
    }

    @Override
    public void onDestroy(){
        enCours = false;
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

}
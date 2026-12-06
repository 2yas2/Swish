package fr.cyu.swish;

import android.app.Service;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;

import java.io.IOException;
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
    private Socket socket;
    private PrintWriter out;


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
        if(threadPing==null || !threadPing.isAlive()){
            TacheService ts = new TacheService(ip,port);
            threadPing = new Thread(ts);
            threadPing.start();
        }
        Log.d(TAG,"connecté demandé");
    }

    private void envoyer(String commande){
        TacheEnvoi tc = new TacheEnvoi(commande);
        Thread thread = new Thread(tc);
        thread.start();
    }

    @Override
    public void onDestroy(){
        enCours = false;
        if(threadPing != null){
            threadPing.interrupt();
        }
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private class TacheService implements Runnable{

        private String ip;
        private int port;
        public TacheService(String ip,int port){
            this.ip = ip;
            this.port = port;
        }

        @Override
        public void run(){
            try{
                socket = new Socket(ip,port);
                socket.setSoTimeout(15000);
                out = new PrintWriter(socket.getOutputStream(),true);
                String model = Build.MODEL.replace(" ","_");
                out.println("HELLO "+ model);
                enCours = true;
                while(enCours){
                    Thread.sleep(5000);
                    out.println("PING");
                }
            }
            catch(IOException e){
                Log.e(TAG ,"Connexion échoué : " + e.getMessage());
            }
            catch(InterruptedException e){
                Log.e(TAG,"Socket fermé, connexion interrompu : " + e.getMessage() );
            }
            finally{
                enCours = false;
                try {
                    if(out!=null){
                        out.println("BYE");
                    }
                    if(socket!=null){
                        socket.close();
                    }
                } catch (IOException e) {
                    Log.e(TAG,"Impossible de fermer le socket : " + e.getMessage());
                }
            }
        }

    }

    private class TacheEnvoi implements Runnable{
        private String commande;

        public TacheEnvoi(String commande){
            this.commande = commande;
        }

        @Override
        public void run(){
            if(enCours && out!=null){
                out.println(commande);
            }
            else{
                Log.w(TAG,"Commande non envoyé : Non connecté");
            }
        }
    }


}
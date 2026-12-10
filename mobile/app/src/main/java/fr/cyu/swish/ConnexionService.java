package fr.cyu.swish;

import android.app.Service;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetSocketAddress;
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
                socket = new Socket();
                socket.connect(new InetSocketAddress(ip,port),5000); // 5s max, if not a wrong ip block the thread a long time
                socket.setSoTimeout(15000);
                out = new PrintWriter(socket.getOutputStream(),true);
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                String model = Build.MODEL.replace(" ","_");
                enCours = true;
                // the reading thread is started before HELLO so we don't miss the answer
                Thread threadLecture = new Thread(new TacheLecture(in));
                threadLecture.start();
                out.println("HELLO "+ model);
                while(enCours){
                    Thread.sleep(5000);
                    out.println("PING");
                }
            }
            catch(IOException e){
                Log.e(TAG ,"Connexion échoué : " + e.getMessage());
                Liaison.signalerRefus("serveur injoignable");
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

    // stop the session from the reading thread, the ping thread leave his loop and send BYE in finally
    private void arreter(){
        enCours = false;
        if(threadPing != null){
            threadPing.interrupt();
        }
    }

    // read the answers of the server, the first one say if the connexion is accepted (OK) or not (REFUSED motif=...)
    private class TacheLecture implements Runnable{

        private BufferedReader in;
        private boolean premiereReponse = true;

        public TacheLecture(BufferedReader in){
            this.in = in;
        }

        @Override
        public void run(){
            try{
                String ligne;
                while((ligne = in.readLine()) != null){
                    if(premiereReponse){
                        premiereReponse = false;
                        if(ligne.equals("OK")){
                            Log.d(TAG,"Connexion acceptée par le serveur");
                            Liaison.signalerConnecte();
                        }
                        else{
                            Log.w(TAG,"Connexion refusée : " + ligne);
                            Liaison.signalerRefus(lireMotif(ligne));
                            arreter();
                            return;
                        }
                    }
                    else if(ligne.startsWith("REFUSED")){
                        // after the connexion a REFUSED is for one command only, the session continue
                        Log.w(TAG,"Commande refusée : " + ligne);
                    }
                }
                if(premiereReponse){
                    Liaison.signalerRefus("connexion fermée par le serveur");
                    arreter();
                }
                Log.w(TAG,"Le serveur a fermé la connexion");
            }
            catch(IOException e){
                // if enCours is false it's us who closed the socket, so it's not an error to show
                if(premiereReponse && enCours){
                    Liaison.signalerRefus("le serveur ne répond pas");
                    arreter();
                }
                Log.e(TAG,"Lecture interrompue : " + e.getMessage());
            }
        }

        // "REFUSED motif=Phone is not defined" give "Phone is not defined"
        private String lireMotif(String ligne){
            int i = ligne.indexOf("motif=");
            if(i == -1){
                return ligne;
            }
            return ligne.substring(i + 6);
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
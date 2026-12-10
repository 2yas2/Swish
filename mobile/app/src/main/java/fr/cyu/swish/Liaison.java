package fr.cyu.swish;

import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

// this class is the link between the screens and ConnexionService, the activities just call Liaison.envoyer("...") and they don't need to know the network part
// all is static so we can call it without doing a new
public class Liaison {

    private final static String TAG = "LIAISON";
    private static Context contexte; // we keep the context of the app and not the activity, if not there is a memory leak when the screen rotate
    private static EcouteurConnexion ecouteur; // the screen who wait the answer of the server (ConnexionActivity)
    private static final Handler handler = new Handler(Looper.getMainLooper()); // the answer arrive in a thread of the service but a Toast or a startActivity need the main thread

    // implemented by ConnexionActivity, called when the server answer to HELLO
    public interface EcouteurConnexion{
        void connecte();
        void refuse(String motif);
    }

    public static void setEcouteur(EcouteurConnexion e){
        ecouteur = e;
    }

    // called by the reading thread of the service when the server send OK
    static void signalerConnecte(){
        handler.post(() -> {
            if(ecouteur!=null){
                ecouteur.connecte();
            }
        });
    }

    // called when the server send REFUSED or when we can't reach it
    static void signalerRefus(String motif){
        handler.post(() -> {
            if(ecouteur!=null){
                ecouteur.refuse(motif);
            }
        });
    }

    // save the context, need to be call one time in ConnexionActivity before the others methods
    public static void init(Context c){
        contexte = c.getApplicationContext(); // the app context live all the time, the activity can be destroy
    }

    // ask to the service to open the connexion with the pc server, the real network is done in the thread of the service
    public static void demarrer(String ip,int port){
        if(contexte==null){ // init was not call so we do nothing, if not new Intent crash
            Log.w(TAG,"Init n'a pas été appelé");
            return;
        }
        Intent intent = new Intent(contexte,ConnexionService.class); // explicit intent, we target directly the service
        intent.setAction(ConnexionService.ACTION_CONNECTER);
        intent.putExtra(ConnexionService.EXTRA_IP,ip);
        intent.putExtra(ConnexionService.EXTRA_PORT,port); // port is an int so the service read it with getIntExtra
        contexte.startService(intent); // first call create the service, after it only call onStartCommand
    }

    // send one line of the protocol to the pc like "MOVE 3 -2", it's call a lot of time per second for the moves
    public static void envoyer(String commande){
        if(contexte==null){
            Log.w(TAG,"init manquant");
            return;
        }
        Intent intent = new Intent(contexte,ConnexionService.class);
        intent.setAction(ConnexionService.ACTION_ENVOYER);
        intent.putExtra(ConnexionService.EXTRA_COMMANDE,commande); // need the same key than the service, if not he get null and send "null" to the server
        contexte.startService(intent);
    }

    // request to the service to stop the session, the service send BYE and close the socket in onDestroy
    public static void deconnecter(){
        if(contexte==null){
            Log.w(TAG,"init manquant");
            return;
        }
        Intent intent = new Intent(contexte,ConnexionService.class);
        intent.setAction(ConnexionService.ACTION_DECONNECTER); // no extra here, the action is enough
        contexte.startService(intent);
    }





}
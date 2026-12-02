import java.io.IOException;
import java.net.BindException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.logging.Logger;

public class Server{

    private static final Logger log = Logger.getLogger("Server");

    public static void main(String[] args) throws IOException {

        if(args.length>1){
            log.severe("Usage: java Server <port>");
            System.exit(1);
        }

        int port = 5050;
        if(args.length==1){
            try {
                port =  Integer.parseInt(args[0].trim());
            }
            catch (NumberFormatException e) {
                log.severe("Invalid port type");
                System.exit(1);
            }
            if(port <1 || port > 65535){
                log.severe("Invalid port number");
                System.exit(1);
            }
        }
        try{
            ServerSocket serverSocket = new ServerSocket(port);
            log.info("Server Started");
            while(true){
                Socket s=null;
                try {
                    s = serverSocket.accept();
                    log.info("Accepted connection from " + s.getInetAddress().getHostName());
                    s.setSoTimeout(15000);
                    ServerSession session = new ServerSession(s);
                    session.run();
                }catch (IOException e){
                    log.severe("Declined connection : " + e.getMessage());
                    System.exit(1);
                }
                s.close();
            }
        }catch(BindException e){
            log.severe("Already taken port : " + e.getMessage());
            System.exit(1);
        }

    }
}

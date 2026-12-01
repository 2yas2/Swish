import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.logging.Logger;


public class ServerSession implements Runnable {


    private final Logger log = Logger.getLogger("Server");
    private final Socket socket;
    private String phone;


    public ServerSession(Socket s) {
        this.socket = s;
    }

    private String lireLigne(BufferedReader in) throws ProtocoleException,IOException{
        StringBuilder builder = new StringBuilder();
        int c = in.read();
        if(c == -1){
            return null;
        }
        while(c!=-1 && (char)c!='\n'){
            if(builder.length() == 256){
                while((char)c != '\n'){
                    c = in.read();
                }
                throw new ProtocoleException("Line too long");
            }
            if((char)c != '\r'){
                builder.append((char)c);
            }
            c = in.read();
        }
        return builder.toString();
    }

    public void run() {
        try{
            BufferedReader in= new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            while (true) {
                try{
                    String line = lireLigne(in);
                    if(line== null) {
                        log.warning("Connection closed");
                        break;
                    }
                    else{
                        Message msg = new Message(line);
                        log.info("Command received : " + msg.getCommand());
                        switch (msg.getCommand()){
                            case "PING":
                                if(msg.size()>0){
                                    throw new ProtocoleException("Too much arguments");
                                }
                                out.println("PONG");
                                log.info("Return : PONG");
                                break;
                            case "HELLO" :
                                if(msg.size()>1 || msg.size()<=0){
                                    throw new ProtocoleException("Too much/few arguments");
                                }
                                phone = msg.getValueByIndex(0);
                                out.println("OK");
                                log.info("Phone : " + phone + "\nReturned OK");
                                break;
                            default :
                                throw new ProtocoleException("Unknown command");
                        }
                    }
                }catch(ProtocoleException e) {
                    log.warning(e.getMessage());
                }
            }

        } catch(IOException e){
            log.warning("Error : " + e.getMessage());
        }
    }
}

import java.awt.*;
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
            if((char)c != '\r'){
                if(builder.length() == 256){
                    while(c!=-1 && (char)c != '\n'){
                        c = in.read();
                    }
                    throw new ProtocoleException("Line too long");
                }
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
            Simulation s = new Simulation();
            log.info("Robot ready ");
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
                            case "MOVE" :
                                if(msg.size()!=2){
                                    throw new ProtocoleException("Too much/few arguments");
                                }
                                if(phone==null){
                                    throw new ProtocoleException("Phone is not defined");
                                }
                                try {
                                    s.move(Integer.parseInt(msg.getValueByIndex(0)),Integer.parseInt(msg.getValueByIndex(1)));
                                    break;
                                }
                                catch(NumberFormatException e){
                                    throw new ProtocoleException("Illegal type");
                                }
                            case "CLICK" :
                                if(msg.size()!=0){
                                    throw new ProtocoleException("Too much/few arguments");
                                }
                                if(phone==null){
                                    throw new ProtocoleException("Phone is not defined");
                                }
                                s.click();
                                break;
                            case "KEY" :
                                if(msg.size()!=1){
                                    throw new ProtocoleException("Too much/few arguments");
                                }
                                if(phone==null){
                                    throw new ProtocoleException("Phone is not defined");
                                }
                                s.pressKey(msg.getValueByIndex(0));
                                break;
                            case "SCROLL" :
                                if(msg.size()!=1){
                                    throw new ProtocoleException("Too much/few arguments");
                                }
                                if(phone==null){
                                    throw new ProtocoleException("Phone is not defined");
                                }
                                try {
                                    s.scroll(Integer.parseInt(msg.getValueByIndex(0)));
                                    break;
                                }
                                catch(NumberFormatException e){
                                    throw new ProtocoleException("Illegal type");
                                }
                            case "BYE" :
                                if(msg.size()!=0){
                                    throw new ProtocoleException("BYE expects no arguments");
                                }
                                log.info("Client want to disconnect");
                                return;
                            default :
                                throw new ProtocoleException("Unknown command");
                        }
                    }
                }catch(ProtocoleException e) {
                    log.warning(e.getMessage());
                }
            }

        } catch(IOException | AWTException e){
            log.warning("Error : " + e.getMessage());
        }
    }
}

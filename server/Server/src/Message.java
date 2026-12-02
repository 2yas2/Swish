import java.util.ArrayList;

public class Message {

    private final String message;
    private final String command;
    ArrayList<String> list;

    public Message(String message){
        this.message = message;
        String[] split = message.split(" ");
        this.command = split[0];
        list = new ArrayList<>();
        for(int i = 1; i < split.length; i++){
            if(!split[i].isBlank()){
                list.add(split[i]);
            }
        }
    }

    public String getValueByIndex(int i) throws IndexOutOfBoundsException{
        if(i>=list.size()){
            throw new IndexOutOfBoundsException();
        }
        return list.get(i);
    }

    public int size(){
        return list.size();
    }


    public String getCommand(){
        return command;
    }


}

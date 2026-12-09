package shelter;

public class IdGenerator {

    // eager initialization:
//    private static final IdGenerator INSTANCE = new IdGenerator();
//
//    private int count = 0;
//
//    private IdGenerator(){}
//
//    public static IdGenerator getInstance(){
//        return INSTANCE;
//    }
//
//    public int nextId(){
//        return ++count;
//    }

    // lazy initialization:
//    private static final IdGenerator INSTANCE = new IdGenerator(); //do we need final?
    private INSTANCE = null;

    private int count = 0;
    private IdGenerator(){}

    public static IdGenerator getInstance(){
        if (INSTANCE = null){
            IdGenerator INSTANCE = new IdGenerator();
        } else {
            return INSTANCE;
        }

    }


}

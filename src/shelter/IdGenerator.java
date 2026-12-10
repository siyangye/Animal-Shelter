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
    private static IdGenerator instance; // static member belong to a class, not an object.
    private int count = 0;
    private IdGenerator(){}

    // synchronized：同一时间只允许一个线程进入这个方法，其他线程排队等待。
    public static synchronized IdGenerator getInstance(){
        if (instance == null){
            instance = new IdGenerator();
        }
        return instance;
    }

    public int nextId(){
        return ++count;
    }

}

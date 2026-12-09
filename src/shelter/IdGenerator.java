package shelter;

public class IdGenerator {

    // 第 1 题：在这里写
    private int count = 0;

    private static final IdGenerator INSTANCE = new IdGenerator();

    private IdGenerator(){}

    public static IdGenerator getInstance(){
        return INSTANCE;
    }

    public int nextId(){
        return ++count;
    }

}

package shelter;

/**
 * A dog that is both a Pet and a Guardian. (Lesson 1)
 *
 * Interview Q: "What is the Diamond Problem? How does Java resolve it?"  (Notion section 6)
 *
 * Pet and Guardian BOTH have a default method greet(). GuardDog implements both,
 * so Java does not know which greet() to use. Java forces GuardDog to override greet().
 *
 * EXPERIMENT: delete the whole greet() method below and look at the red error in IntelliJ.
 *             Then press Cmd + Z to bring it back.
 */
public class GuardDog extends Dog implements Pet, Guardian {

    public GuardDog(String name, int age) {
        super(name, age);
    }

    // TODO(you) 1c: 两个接口的 greet() 结果都要返回，Pet 的在前面：
    //     "wags tail, then barks at strangers"
    //   调用某个接口自己的 default 方法，语法是：  Pet.super.greet()   和   Guardian.super.greet()
    //   中间用  + ", then " +  连接起来。   约 1 行
    @Override
    public String greet() {
        throw new UnsupportedOperationException("TODO 1c: GuardDog.greet()");
    }
}

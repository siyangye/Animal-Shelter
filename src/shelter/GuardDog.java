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

    // TODO(you) 1c: return BOTH greetings, Pet first:   "wags tail, then barks at strangers"
    //   Call each interface's version with:   Pet.super.greet()   and   Guardian.super.greet()
    //   Join them with  + ", then " +
    @Override
    public String greet() {
        throw new UnsupportedOperationException("TODO 1c: GuardDog.greet()");
    }
}

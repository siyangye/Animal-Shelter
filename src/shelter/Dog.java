package shelter;

/**
 * A dog: it IS an Animal and it CAN do tricks.
 * Look at Cat.java as the example.
 */
public class Dog extends Animal implements Trainable {

    public Dog(String name, int age) {
        super(name, age);
    }

    // TODO(you) 1a: implement sound(). A dog says "woof".
    //   Copy the pattern from Cat.java: @Override, public, return type String.
    @Override
    public String sound() {
        throw new UnsupportedOperationException("TODO 1a: Dog.sound()");
    }

    // TODO(you) 1b: implement doTrick() from the Trainable interface.
    //   Return the dog's name + " rolls over".   Example: "Buddy rolls over"
    //   Hint: the field `name` is PRIVATE in Animal, so you cannot write `name` here.
    //         Which public method of Animal gives you the name?
    @Override
    public String doTrick() {
        throw new UnsupportedOperationException("TODO 1b: Dog.doTrick()");
    }
}

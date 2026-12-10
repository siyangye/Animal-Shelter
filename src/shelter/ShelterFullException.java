package shelter;

/**
 * A CHECKED exception (extends Exception, NOT RuntimeException).
 *
 * Thrown when the shelter has no more space. This is not a bug: it can happen
 * at any time in normal use, and the caller CAN do something (send the animal
 * to another shelter). So we make it checked: the compiler forces the caller
 * to handle it.
 *
 * Compare with AnimalNotFoundException.java (unchecked).
 */
public class ShelterFullException extends Exception {

    public ShelterFullException(String message) {
        // TODO 6a: 把 message 传给父类 Exception 的构造器（1 行，必须是第一行），然后删掉下面的 throw
        // 照着 AnimalNotFoundException 写：super(...)
        super(message);
    }
}

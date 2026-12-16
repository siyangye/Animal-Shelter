package com.siyang.animalshelter.javabasics.shelter;

/**
 * A dog: it IS an Animal and it CAN do tricks.
 * Look at Cat.java as the example.
 */
public class Dog extends Animal implements Trainable {

    public Dog(String name, int age) {
        super(name, age); // construct from the parent class.
    }

    @Override
    public String sound() {
        return "woof";
    }

    // TODO(you) 1b: 实现 Trainable interface 里的 doTrick() 方法。
    @Override
    public String doTrick() {
        return this.getName() + " rolls over";
    }
}

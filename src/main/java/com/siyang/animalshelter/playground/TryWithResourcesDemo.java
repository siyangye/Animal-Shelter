package com.siyang.animalshelter.playground;

/**
 * 独立的练习 class：演示 try-with-resources。
 * 场景：笼舍的门 (KennelDoor) 打开后必须关上，否则动物会跑出去。
 */
public class TryWithResourcesDemo {

    /** 要放进 try ( ... ) 里的资源，必须实现 AutoCloseable。 */
    static class KennelDoor implements AutoCloseable {
        private final String name;
        private final boolean brokenLock;

        KennelDoor(String name, boolean brokenLock) {
            this.name = name;
            this.brokenLock = brokenLock;
            System.out.println("open  " + name);
        }

        void feed(String food) {
            System.out.println("feed " + food + " in " + name);
            if (food.equals("rock")) {
                throw new IllegalArgumentException("cannot eat rock");
            }
        }

        @Override
        public void close() {      // 离开 try 时自动调用
            System.out.println("close " + name);
            if (brokenLock) {
                throw new IllegalStateException("lock of " + name + " is broken");
            }
        }
    }

    public static void main(String[] args) {
        normalDemo();
        exceptionDemo();
        reverseOrderDemo();
        suppressedDemo();
    }

    private static void normalDemo() {
        System.out.println("== 1. normal ==");
        try (KennelDoor door = new KennelDoor("cat room", false)) {
            door.feed("fish");
        }   // 不用写 finally，door.close() 自动执行
    }

    private static void exceptionDemo() {
        System.out.println("== 2. exception inside try ==");
        try (KennelDoor door = new KennelDoor("dog room", false)) {
            door.feed("rock");
        } catch (IllegalArgumentException e) {
            System.out.println("caught: " + e.getMessage());   // 门已经先关好了
        }
    }

    private static void reverseOrderDemo() {
        System.out.println("== 3. two resources ==");
        try (KennelDoor outer = new KennelDoor("outer gate", false);
             KennelDoor inner = new KennelDoor("inner gate", false)) {
            inner.feed("meat");
        }   // 后打开的先关
    }

    private static void suppressedDemo() {
        System.out.println("== 4. suppressed exception ==");
        try (KennelDoor door = new KennelDoor("old room", true)) {
            door.feed("rock");                 // 第一个 exception
        }                                      // close() 又抛一个
        catch (RuntimeException e) {
            System.out.println("main error: " + e.getMessage());
            for (Throwable s : e.getSuppressed()) {
                System.out.println("suppressed: " + s.getMessage());
            }
        }
    }
}

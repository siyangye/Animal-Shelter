package com.siyang.animalshelter.javabasics.shelter;

import java.util.concurrent.atomic.AtomicInteger;

public class IdGenerator {

    // ===== 版本 1：eager initialization（class 加载时创建；JVM 保证线程安全）=====
//    private static final IdGenerator INSTANCE = new IdGenerator();
//
//    private int count = 0;
//
//    private IdGenerator(){}
//
//    public static IdGenerator getInstance(){
//        return INSTANCE;
//    }

    // ===== 版本 2：lazy + synchronized 方法（线程安全，但每次调用都要排队拿锁）=====
//    private static IdGenerator instance;
//
//    public static synchronized IdGenerator getInstance(){
//        if (instance == null){
//            instance = new IdGenerator();
//        }
//        return instance;
//    }

    // ===== 版本 3：double-checked locking（线程安全，而且创建以后不再拿锁）=====

    // volatile：禁止指令重排序，并保证一个线程写入的值，其他线程马上能看到。
    // 没有 volatile 的话，另一个线程可能拿到一个"已经赋值、但还没初始化完"的对象。
    private static volatile IdGenerator instance;

    // AtomicInteger：nextId() 会被多个线程同时调用。int 的 ++count 是 3 步（读 -> 加 1 -> 写），
    // 会丢失更新、产生重复的 id；incrementAndGet() 用 CAS 把这 3 步变成一个原子操作。
    private final AtomicInteger count = new AtomicInteger(0);

    private IdGenerator(){}

    public static IdGenerator getInstance(){
        if (instance == null) {                      // 第 1 次检查：已经创建过 -> 直接 return，不拿锁（快）
            synchronized (IdGenerator.class) {       // 只有还没创建时，才加锁
                if (instance == null) {              // 第 2 次检查：可能有别的线程刚刚在我等锁时创建了
                    instance = new IdGenerator();
                }
            }
        }
        return instance;
    }

    public int nextId(){
        return count.incrementAndGet();   // 原子操作，读写必须同步。避免了两个线程同时读到count并同时进行修改，得到同一个ID的情况。
    }

}

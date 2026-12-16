package com.siyang.animalshelter.javabasics.shelter;

import java.util.Objects;

/**
 * A person who wants to adopt an animal. (Lesson 3)
 *
 * Interview Q: "What is the contract between equals() and hashCode()?"  (Notion section 7)
 *
 *   Every class extends Object. Object already has equals() and hashCode(), but:
 *     Object.equals(o)   ->  this == o           (same object in memory?)
 *     Object.hashCode()  ->  a number from the object's identity, not from its fields
 *
 *   For Adopter we want: two Adopter objects with the SAME name AND phone are EQUAL,
 *   even if they are two different objects. So we override BOTH methods.
 *
 *   The contract:
 *     1. If a.equals(b) is true, then a.hashCode() == b.hashCode() MUST be true.
 *     2. If the hash codes are equal, equals() can still be false (a "collision"). That is OK.
 *     3. Use the SAME fields in equals() and in hashCode().
 */
public class Adopter {

    private final String name;
    private final String phone;

    public Adopter(String name, String phone) {
        this.name = name;
        this.phone = phone;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    /**
     * TODO(you) 3a: 两个 Adopter 的 name 相同【并且】phone 也相同时，才算相等。
     *
     * 标准的 4 个步骤（面试官喜欢看到这个结构）：
     *   1. 如果 `o` 和 `this` 是同一个对象，返回 true。          （用 == 比较）
     *   2. 如果 `o` 是 null，或者它的 class 和我们不一样，返回 false。
     *        提示：getClass() != o.getClass()
     *   3. 把 `o` 强制转换 (cast) 成 Adopter，这样才能读它的字段：
     *        Adopter other = (Adopter) o;
     *   4. 只有 name 相等【并且】phone 相等时，才返回 true。
     *        比较 String 要用 .equals() 或 Objects.equals(a, b)，不能用 ==。
     *        （字段是 null 的时候，Objects.equals 也不会报错。）
     *
     * 注意：参数类型是 Object，不是 Adopter。如果写成 equals(Adopter o)，
     *   就变成了一个新方法（重载 overloading），而不是重写 (overriding)。
     *   有 @Override 的话，编译器会帮你发现这个错误。
     *   约 6 行
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Adopter other = (Adopter) o;
        return Objects.equals(name, other.name) && Objects.equals(phone, other.phone);
    }

    /**
     * TODO(you) 3b: 返回一个 hash code，用的字段必须和 equals() 用的【完全相同】。
     *
     * 提示：java.util.Objects 有一个 static 方法，可以传入任意多个值，
     *       把它们的 hash code 合成一个 int。   约 1 行
     */
    @Override
    public int hashCode() {
        return Objects.hash(name, phone);
    }

    /** EXAMPLE: toString() is the third Object method that you often override. */
    @Override
    public String toString() {
        return "Adopter(" + name + ", " + phone + ")";
    }
}

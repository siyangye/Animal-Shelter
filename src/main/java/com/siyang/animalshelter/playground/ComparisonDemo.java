package com.siyang.animalshelter.playground;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 独立的练习 class：演示 Comparable 和 Comparator。
 * 用自己的 Pet record，不影响项目里的 Animal entity。
 */
public class ComparisonDemo {

    /** Comparable：class 自己规定「默认顺序」。这里按 age 从小到大。 */
    record Pet(String name, int age) implements Comparable<Pet> {
        @Override
        public int compareTo(Pet other) {
            return Integer.compare(this.age, other.age);
        }
    }

    public static void main(String[] args) {
        List<Pet> pets = new ArrayList<>(List.of(
                new Pet("Tom", 5),
                new Pet("Kitty", 2),
                new Pet("Bob", 5)));

        // 1. Comparable：不传参数，用 compareTo
        pets.sort(null); //comparable中的compareTo会被自动调用。
        System.out.println("by age (Comparable): " + pets);

        // 2. Comparator：在 class 外面另外规定顺序
        Comparator<Pet> byName = Comparator.comparing(Pet::name); //比较规则；
        pets.sort(byName);
        System.out.println("by name: " + pets);

        // 3. 组合：age 从大到小，age 相同再按 name
        pets.sort(Comparator.comparingInt(Pet::age).reversed()
                .thenComparing(Pet::name));
        System.out.println("oldest first, then name: " + pets);

        // 4. Comparator 也是 functional interface，可以直接写 lambda
        pets.sort((a, b) -> Integer.compare(a.name().length(), b.name().length()));
        System.out.println("by name length: " + pets);
    }
}

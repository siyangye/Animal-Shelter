package com.siyang.animalshelter.playground;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 独立的练习 class：演示常用的 Stream API。
 * 用自己的 Pet record，不影响项目里的 Animal entity。
 */
// 运行：java src/main/java/com/siyang/animalshelter/playground/StreamDemo.java
public class StreamDemo {

    record Pet(String name, String species, int age, List<String> vaccines) {}

    public static void main(String[] args) {
        List<Pet> pets = List.of(
                new Pet("Milo", "Cat", 2, List.of("Rabies", "FVRCP")),
                new Pet("Rex", "Dog", 5, List.of("Rabies", "DHPP")),
                new Pet("Luna", "Cat", 4, List.of("Rabies")),
                new Pet("Buddy", "Dog", 1, List.of()));

        // 1. filter + map + collect：选出、转换、收集
        List<String> olderPets = pets.stream()
                .filter(p -> p.age() >= 4)
                .map(Pet::name)
                .collect(Collectors.toList());
        System.out.println("1. age >= 4:     " + olderPets);

        // 2. reduce：把多个值合并成一个，0 是初始值
        int totalAge = pets.stream()
                .map(Pet::age)
                .reduce(0, Integer::sum);
        System.out.println("2. total age:    " + totalAge);

        // 3. findFirst：返回 Optional，因为可能找不到
        String firstDog = pets.stream()
                .filter(p -> p.species().equals("Dog"))
                .map(Pet::name)
                .findFirst()
                .orElse("none");
        System.out.println("3. first dog:    " + firstDog);

        // 4. groupingBy：分组。它是传给 collect() 的 Collector
        Map<String, List<String>> namesBySpecies = pets.stream()
                .collect(Collectors.groupingBy(
                        Pet::species,                                         // key
                        Collectors.mapping(Pet::name, Collectors.toList()))); // value
        System.out.println("4. by species:   " + namesBySpecies);

        // 5. map 和 flatMap：map 保留里面的 list，flatMap 把它们展开
        List<List<String>> nested = pets.stream()
                .map(Pet::vaccines)
                .collect(Collectors.toList());
        List<String> flat = pets.stream()
                .flatMap(p -> p.vaccines().stream())
                .distinct()
                .collect(Collectors.toList());
        System.out.println("5. map:          " + nested);
        System.out.println("   flatMap:      " + flat);
    }
}

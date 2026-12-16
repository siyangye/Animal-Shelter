package com.siyang.animalshelter.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

import java.util.ArrayList;
import java.util.List;

/** One shelter has many animals. */
@Entity
@Table(name = "shelters")
public class Shelter {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private int capacity;

    // TODO(you) 2a: 把 @Transient（意思是"不要存这个字段"）换成正确的关系注解。
    //   - 一个 shelter 有很多 animal，应该用哪个注解？
    //   - 外键在 animals 表里，所以这一边不是 owner：用 mappedBy 指向 Animal 里的字段名
    //   - 保存 shelter 时，希望里面新的 animal 也一起被保存：cascade = {CascadeType.PERSIST, CascadeType.MERGE}
    @Transient
    private List<Animal> animals = new ArrayList<>();

    /** JPA needs a constructor with no arguments. */
    protected Shelter() {
    }

    public Shelter(String name, int capacity) {
        this.name = name;
        this.capacity = capacity;
    }

    /**
     * TODO(you) 2b: 把 animal 放进这个 shelter。  2 行
     *   双向关系 (bidirectional) 要两边都更新：
     *   1. 把 animal 加进我的 list
     *   2. 告诉 animal：你的 shelter 是我 (this)
     */
    public void addAnimal(Animal animal) {
        throw new UnsupportedOperationException("TODO 2b");
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getCapacity() {
        return capacity;
    }

    public List<Animal> getAnimals() {
        return animals;
    }
}

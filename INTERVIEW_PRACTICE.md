# epicJava：面试题练习索引（纯 Java）

这个项目只练 **Java Fundamentals**（题库第 2 部分），不使用 Spring。
Spring、数据库和 Kafka 的题目在 `photo-gallery` 项目里练（见那边的 `INTERVIEW_PRACTICE.md`）。

来源：`marked-Java FS Question Bank(2026-06).pdf` 中用绿色、粉色标记的题目。

## 运行方式

- IntelliJ：运行 `src/AnimalShelterApplication.java`，或 `src/lessons/` 下的某个 Lesson
- 命令行：

```bash
javac -encoding UTF-8 -d out $(find src -name '*.java') && java -cp out AnimalShelterApplication
```

## ✅ 已完成

| 题目 | 代码位置 |
|---|---|
| Singleton（eager / synchronized / DCL + volatile） | `src/shelter/IdGenerator.java`、`src/lessons/Lesson10_Singleton.java` |
| Checked vs Unchecked Exceptions | `src/shelter/AnimalNotFoundException.java`、`Shelter.getByName()` |
| Functional Interface + Lambda | `Shelter.countWhere(Predicate<Animal>)`，在 `AnimalShelter.java` 中调用 |
| Marker interface（自定义 + Serializable） | `src/vaccinated/` |
| Comparator vs Comparable | `Animal.compareTo()`（按 id）、`src/comparison/ComparableDemo.java`、`Shelter.sortedNames()` / `sortedNamesBy(Comparator)` |
| Interface vs Abstract class | `src/shelter/Animal.java`、`Pet.java`、`Trainable.java`、`src/lessons/Lesson01_Oop.java` |
| equals / hashCode | `src/shelter/Adopter.java`、`src/lessons/Lesson03_EqualsHashCode.java` |
| Collections、fail-fast | `src/lessons/Lesson02_Collections.java` |

## ⬜ 待练习（建议按顺序）

### 1. 多线程与线程池 ⭐（PDF 上标了 "TODO: code example"）
代码在 `src/concurrency/`，从 `AnimalShelterApplication` 运行。

- [x] **Thread pool**：用 `ExecutorService` 提交多个任务，说明好处：线程复用、限制并发数量、减少开销 → `ThreadPoolDemo`
- [x] **Race condition**：多个线程同时修改一个共享计数器，重现结果出错 → `RaceConditionDemo`
- [x] 修复 race condition：`synchronized`（monitor lock）和 `AtomicInteger`（CAS）→ `RaceConditionDemo`
- [x] **Deadlock**：两个线程按相反顺序获取两把锁，故意制造一次死锁；再按相同顺序获取锁来修复 → `DeadlockDemo`
- [x] `IdGenerator.nextId()` 的 `++count` 不是线程安全的（DCL 只保证 `getInstance()` 安全）→ 已改用 `AtomicInteger`
- [ ] `volatile` 与 happens-before（可以复用 `IdGenerator` 的 DCL 来讲）
- [ ] Thread vs Process：概念题，在 chat 里讲清楚即可，不一定要写代码

### 2. 并发集合
- [ ] **ConcurrentHashMap vs SynchronizedMap**：多线程同时写入；比较 `null` key、遍历时修改、锁的粒度

### 3. CompletableFuture → `src/concurrency/CompletableFutureDemo.java`
- [x] 模拟两个慢操作（`Thread.sleep`），对比串行执行（约 400 ms）和 `thenCombine` 并行执行（约 200 ms）的耗时
- [x] `supplyAsync`、`thenApply`、`thenCompose`、`exceptionally`、`join`
- [x] 传入自己的 `ExecutorService`

### 4. 小型 Java 题目（每个 10–20 行，可以穿插着做）
- [x] **Null 与 Optional**：`of` / `ofNullable` / `empty`、`orElse` vs `orElseGet`、`orElseThrow` → `Shelter.findAnimal()` 返回 `Optional<Animal>`，`src/optional/OptionalDemo.java`
- [x] **try-with-resources**：写一个实现 `AutoCloseable` 的资源类，观察 `close()` 的调用顺序和 suppressed exception → `src/resources/`
- [ ] **Immutable class + deep copy**：例如一个不可变的 `AdoptionRecord`；对比 shallow copy 和 deep copy
- [ ] **String Pool**：字面量 vs `new String()`、`==` vs `equals()`、`intern()`

### 5. Coding 题
- [ ] **Stream API**：用 Shelter 的数据练 `filter`、`map`、`collect`、`reduce`、`findFirst`、`Collectors.groupingBy`、`flatMap`
- [ ] **OOP 设计题**：例如停车场（Parking Lot），放在单独的 package 里；或者把 Shelter 当作设计题，用"澄清需求 → 找类 → 找方法 → 确定关系"的步骤讲一遍
- [x] Singleton（已完成，见上表）

## 和 photo-gallery 的衔接

这里的线程池和 CompletableFuture 是 photo-gallery 中 `@Async`、`ThreadPoolTaskExecutor` 和 Kafka consumer 的基础。建议先完成上面第 1 节，再去做 photo-gallery 的异步部分。

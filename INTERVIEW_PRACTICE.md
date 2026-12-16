# AnimalShelter：面试题练习索引（Java + Spring Boot）

这个项目原来只练纯 Java。现在把它改造成一个 **Spring Boot** 应用，在原有的 OOP 设计上继续开发。
主要练 **Spring Core / API Design**（题库第 1 部分）、**Database**（第 3 部分），以及之后的 **Kafka / 分布式**（第 4 部分）。
Java Fundamentals（第 2 部分）的进度和代码保留在本文件最后。

来源：`marked-Java FS Question Bank(2026-06).pdf` 中用绿色、粉色标记的题目（黄色标记的关键词也包含在对应题目里）。
Spring 部分从 `photo-gallery` 项目的 `INTERVIEW_PRACTICE.md` 迁移过来，例子改成了动物收容所。

**技术栈**：Java 17 · Spring Boot 4.2 · Maven Wrapper · H2（之后加 PostgreSQL）

## 怎么用这个文件

- 按阶段 ⓪ → ⑪ 顺序做。一个阶段完成后，打勾，然后 git commit。
- 每个阶段：先讲概念（配一个类比）→ 搭好骨架 → 核心代码留 `TODO(you)` 给自己写 → 用测试验证。
- 从阶段 ① 开始边写边测。

## 设计：原来的 OOP 类怎么变成 Spring 应用

类比：原来的项目是一个人用笔记本管理收容所（全部在内存里，程序结束就忘了）。
Spring Boot 版本是一个有分工的收容所：前台（Controller）接待客人，管理员（Service）决定规则，档案室（Repository + Database）保存记录。

| 现在的代码 | Spring Boot 版本 | 说明 |
|---|---|---|
| `Animal`（abstract）、`Cat` / `Dog` / `GuardDog` | `@Entity` + `@Inheritance(SINGLE_TABLE)` + `@DiscriminatorColumn` | 继承和多态保留；一张 `animals` 表，用一列区分类型。JPA 需要无参构造器，字段不能是 `final` |
| `Shelter`（自己持有 `List` / `Map`） | `Shelter` entity + `AnimalRepository` + `ShelterService` | 数据交给数据库，业务规则（`capacity`、waitlist）放在 Service |
| `Adopter`（`equals` / `hashCode`） | `Adopter` entity | name + phone 作为 business key（unique constraint） |
| `IdGenerator`（Singleton） | `@GeneratedValue` | 数据库生成 id。可以对比：GoF Singleton vs Spring singleton bean |
| `AnimalNotFoundException` | 同一个类 → HTTP 404 | 阶段 ④ |
| `countWhere(Predicate)`、`sortedNamesBy(Comparator)` | 查询参数 + `Sort` / Stream API | 例如 `GET /api/animals?species=Cat&sort=age` |
| `Trainable`、`Pet`、`Guardian` | 保留为 interface | 多态和 Diamond Problem 不变 |
| `Vaccinated`（marker interface） | 保留；另外加 `Vaccine` entity（阶段 ①） | 一个记录"类型的标签"，一个记录"打过哪些疫苗" |
| `AnimalShelterApplication`（`main` 里跑 demo） | `@SpringBootApplication` 启动类 | 原来的 demo 移到 `javabasics` package，仍然可以单独运行 |

实体关系：

```
Shelter 1 ── N Animal N ── M Vaccine
                 │
                 1
                 │
                 N
          AdoptionApplication N ── 1 Adopter
```

目标目录结构：

```
src/main/java/com/siyang/animalshelter/
├── AnimalShelterApplication.java
├── controller/     REST API
├── service/        业务规则
├── repository/     Spring Data JPA
├── domain/         JPA entity（旧的纯 Java 类在 javabasics/shelter/）
├── dto/            request / response
├── exception/      自定义异常 + global handler
├── config/         配置类
└── javabasics/     原来的纯 Java demo 和 lessons
src/main/resources/ application.yml
src/test/java/      测试
```

---

## 阶段 ⓪ 项目骨架 ✅
- [x] 提交之前未提交的改动（`src/resources/` 的 try-with-resources）
- [x] 改成 Maven 项目：`pom.xml`、Maven Wrapper、`src/main/java`（用 `git mv` 保留历史）
- [x] 原来的 `resources` package 改名为 `javabasics.trywithresources`（避免和 `src/main/resources` 混淆）
- [x] 依赖：`spring-boot-starter-webmvc`、`starter-data-jpa`、`starter-validation`、H2、`spring-boot-h2console`、对应的 test starter
- [x] 加一个 `GET /api/health`，确认可以启动
- [x] 完成标准：`./mvnw test` 通过；`./mvnw spring-boot:run` 可以启动；原来的 Java demo 还能运行

**常用命令**

```bash
./mvnw test              # 运行所有测试
./mvnw spring-boot:run   # 启动 app，地址 http://localhost:8080
```

- 数据库网页：http://localhost:8080/h2-console （JDBC URL 填 `jdbc:h2:mem:shelter`，用户名 `sa`，密码留空）
- 在 IntelliJ 里：以 Maven 项目重新 import（右键 `pom.xml` → Add as Maven Project），然后运行 `AnimalShelterApplication`

## 阶段 ① REST + JPA
- [ ] **Connect Spring Boot to a database**：`application.yml`、`spring.datasource.url / username / password`、dialect、DataSource
- [ ] **Build a REST API in Spring Boot (CRUD)**：Controller → Service → Repository、DTO
  - `POST / GET / PUT / DELETE /api/animals`
  - `POST / GET /api/shelters`
  - 请求里的 `species` 字段决定创建 `Cat`、`Dog` 还是 `GuardDog`（polymorphism）
- [ ] **JPA entity 关系**：`Shelter` 1:N `Animal`（`@OneToMany` / `@ManyToOne` / `@JoinColumn`、`CascadeType`）
- [ ] **Many-to-many**：`Animal` N:M `Vaccine`（`@ManyToMany`、`@JoinTable`、中间表、两个外键）
- [ ] **N+1 问题**：打开 SQL 日志，列出所有 animal 和它的疫苗，先看到 N+1，再用 `JOIN FETCH` 修复
- [ ] **FetchType.LAZY vs EAGER**：重现一次 `LazyInitializationException`
- [ ] **SQL JOIN**：INNER / LEFT / RIGHT JOIN、`GROUP BY`、`HAVING`（例如：每个 species 有几只、哪个 shelter 超过 N 只）。在 H2 console 里写，或写成 JPQL / native query

## 阶段 ② Spring Core
- [ ] **创建 bean 的方式**：`@Component`（component scanning）vs `@Configuration` + `@Bean`
- [ ] **DI 的 3 种方式**：constructor（推荐）/ setter / field injection，对比 immutability、testability、NPE
- [ ] **Dependency ambiguity**：写一个 `NotificationService` 接口和两个实现（email / SMS，用日志模拟），制造冲突，再用 `@Primary`、`@Qualifier`、`ObjectProvider` 解决
- [ ] **Bean lifecycle**：instantiation → DI → `BeanPostProcessor` → `@PostConstruct` → `@PreDestroy`，用日志打印每一步

## 阶段 ③ 配置
- [ ] **`@Profile`**：dev 用 H2，另一个 profile 用 Docker 里的 PostgreSQL（`application-{env}.yml`、`spring.profiles.active`）
- [ ] **`@ConfigurationProperties` vs `@Value`**：例如 `shelter.default-capacity`（原来写死的 100）、`shelter.waitlist-limit`
- [ ] Connection pool：`spring.datasource.hikari.*`，把连接池调小，观察排队（可选）

## 阶段 ④ 错误处理与校验
- [ ] **Global Exception Handler**：`@RestControllerAdvice` + `@ExceptionHandler`、统一的 `ErrorResponse`、自定义异常、HTTP 状态码
  - `AnimalNotFoundException` → 404
  - 新增 `ShelterFullException`（超过 `capacity`）→ 409
- [ ] **Spring Validation**：`@Valid` vs `@Validated`、`@NotBlank`、`@NotNull`、`@Size`、`@Min`、`BindingResult` / `ConstraintViolation`

## 阶段 ⑤ 测试（建议从阶段 ① 开始边写边测）
- [ ] **JUnit 5 注解**：`@Test`、`@BeforeEach`、`@AfterEach`、`@BeforeAll`、`@AfterAll`、`@Disabled`、`@ExtendWith`
- [ ] **Service 层单元测试**：`@ExtendWith(MockitoExtension.class)`、`@Mock`、`@InjectMocks`，不启动 Spring context
- [ ] **Controller 层测试**：`@WebMvcTest`、`MockMvc`、用 `@MockitoBean` mock Service（旧的 `@MockBean` 在 Boot 4 已删除）、断言 HTTP 状态码和响应体
- [ ] **Mock vs Spy**；`doReturn()` vs `when().thenReturn()`

## 阶段 ⑥ 横切关注点
- [ ] **AOP + Proxy Design Pattern**：写一个记录方法耗时 / 日志的 aspect（`@Aspect`、`@Pointcut`、`@Before`、`@After`、`@Around`）
- [ ] **`@Transactional`**：批准领养 = 改 `AdoptionApplication` 状态 + 改 `Animal` 状态 + 拒绝同一只动物的其他申请
  - commit / rollback、checked vs unchecked 异常的回滚区别
  - self-invocation 问题（private 方法和同类内部调用不生效）

## 阶段 ⑦ 安全
- [ ] **JWT authentication**：`AuthenticationManager`、`AuthenticationProvider`、`UserDetailsService`、`UserDetails`、生成 JWT
- [ ] **JWT authorization**：`SecurityFilterChain`、`OncePerRequestFilter`（JwtFilter）、`@PreAuthorize`
  - `STAFF`：接收动物、批准领养
  - `ADOPTER`：浏览、提交领养申请
- [ ] JWT 的 3 个部分（header / payload / signature）
- [ ] 过期时间和 refresh token

## 阶段 ⑧ 异步（基础见下面的多线程部分）
- [ ] **Thread pool（Spring 版）**：`@Async` + `ThreadPoolTaskExecutor`，批准领养后在后台发送通知
- [ ] **CompletableFuture**：在 Service 中并行执行 `vetCheck` 和 `homeCheck`（来自 `CompletableFutureDemo`）
- [ ] 把"发布事件"定义成接口 `AdoptionEventPublisher`，第一个实现用 `@Async` 或 `ApplicationEventPublisher`（为阶段 ⑩ 做准备）

## 阶段 ⑨ 容错
- [ ] **`@CircuitBreaker`（Resilience4j）**：包装一个会随机失败的"外部兽医服务"调用，观察 open / half-open / closed 状态、fallback 方法、threshold
  - 加依赖前先确认 Resilience4j 版本支持 Spring Boot 4

## 阶段 ⑩ Kafka
Kafka 用 Docker 运行单节点 broker（KRaft 模式）。

1. [ ] 新写 `KafkaAdoptionEventPublisher` 实现 `AdoptionEventPublisher`，用 `@Profile("kafka")` 切换；业务代码不用改（同时练到 DI、`@Profile`、Open/Closed 原则）
2. [ ] Producer / consumer、topic；**key → partition**：同一只动物的事件用相同的 key（animalId），保证顺序
3. [ ] 启动 2 个 consumer 实例：观察 **consumer group** 和 **rebalance**；consumer 数量多于 partition 时多出来的会空闲
4. [ ] **Offset**、手动 commit、at-least-once
5. [ ] **幂等 consumer**：用一张去重表处理重复消息（`enable.idempotence`、idempotency key）
6. [ ] Kafka vs RabbitMQ、ack 级别、retention：概念题，结合上面的代码讲

## 阶段 ⑪ 分布式事务
- [ ] 拆出第二个服务（notification-service）
- [ ] **Outbox pattern**
- [ ] **SAGA**：choreography / orchestration、补偿操作（compensating transactions）
  - 例子：预留动物 → 收领养费（模拟）→ 发通知；收费失败时释放动物

## 本地做不了、只需要讲清楚的内容
autoscaling、ALB / NLB、ECS / EKS、真实的高并发压测数据。题库里这些题目没有被标记，面试时讲清楚原理即可。

---

# Java Fundamentals（题库第 2 部分）

下面表格里的路径是**改造前**的位置。改造后的对应关系（前缀 `src/main/java/com/siyang/animalshelter/`）：

| 改造前 | 改造后 |
|---|---|
| `src/shelter/*`、`src/vaccinated/Vaccinated.java` | `javabasics/shelter/`（`domain/` 里是新的 JPA entity） |
| `src/AnimalShelterApplication.java`（原来的 `main`） | `javabasics/JavaBasicsDemo.java` |
| `src/lessons`、`concurrency`、`comparison`、`optional`、`util` | `javabasics/` 下同名 package |
| `src/vaccinated/*Demo.java` | `javabasics/vaccinated/` |
| `src/resources/` | `javabasics/trywithresources/` |

## 运行原来的 Java demo

- IntelliJ：运行 `javabasics/JavaBasicsDemo.java`，或 `javabasics/lessons/` 下的某个 Lesson
- 命令行（先 `./mvnw compile`）：

```bash
java -cp target/classes com.siyang.animalshelter.javabasics.JavaBasicsDemo
```

## ✅ 已完成

| 题目 | 代码位置 |
|---|---|
| Singleton（eager / synchronized / DCL + volatile） | `src/shelter/IdGenerator.java`、`src/lessons/Lesson10_Singleton.java` |
| Checked vs Unchecked Exceptions | `src/shelter/AnimalNotFoundException.java`、`Shelter.getByName()` |
| Functional Interface + Lambda | `Shelter.countWhere(Predicate<Animal>)`，在 `JavaBasicsDemo.java` 中调用 |
| Marker interface（自定义 + Serializable） | `src/vaccinated/` |
| Comparator vs Comparable | `Animal.compareTo()`（按 id）、`src/comparison/ComparableDemo.java`、`Shelter.sortedNames()` / `sortedNamesBy(Comparator)` |
| Interface vs Abstract class | `src/shelter/Animal.java`、`Pet.java`、`Trainable.java`、`src/lessons/Lesson01_Oop.java` |
| equals / hashCode | `src/shelter/Adopter.java`、`src/lessons/Lesson03_EqualsHashCode.java` |
| Collections、fail-fast | `src/lessons/Lesson02_Collections.java` |
| Thread pool、Race condition、`synchronized` / `AtomicInteger`、Deadlock | `src/concurrency/` |
| CompletableFuture（`thenCombine`、`thenCompose`、`exceptionally`、自定义 `ExecutorService`） | `src/concurrency/CompletableFutureDemo.java` |
| Null 与 Optional | `Shelter.findAnimal()`、`src/optional/OptionalDemo.java` |
| try-with-resources、suppressed exception | `src/resources/` |

## ⬜ 待练习（可以穿插在 Spring 阶段里做）

- [ ] `volatile` 与 happens-before（复用 `IdGenerator` 的 DCL 来讲）
- [ ] Thread vs Process：概念题，讲清楚即可
- [ ] **ConcurrentHashMap vs SynchronizedMap**：多线程同时写入；比较 `null` key、遍历时修改、锁的粒度
- [ ] **Immutable class + deep copy**：不可变的 `AdoptionRecord`；对比 shallow copy 和 deep copy（阶段 ① 可以用 `record` 做 DTO）
- [ ] **String Pool**：字面量 vs `new String()`、`==` vs `equals()`、`intern()`
- [ ] **Stream API**：用 Shelter 的数据练 `filter`、`map`、`collect`、`reduce`、`findFirst`、`Collectors.groupingBy`、`flatMap`（阶段 ① 的查询接口里可以用）
- [ ] **OOP 设计题**：把 AnimalShelter 当作设计题，用"澄清需求 → 找类 → 找方法 → 确定关系"的步骤讲一遍

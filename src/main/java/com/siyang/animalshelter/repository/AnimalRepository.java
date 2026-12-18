package com.siyang.animalshelter.repository;

import com.siyang.animalshelter.domain.Animal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/**
 * No code needed. Spring Data JPA writes the implementation at startup.
 * You get: save(), findById(), findAll(), existsById(), deleteById() ...
 * <Animal, Long> = the entity class, and the type of its @Id.
 */
public interface AnimalRepository extends JpaRepository<Animal, Long> {

    // TODO(you) 4b: 写一个查询，一条 SQL 就把 animal 和它们的 vaccines 一起查出来。
    //   取消下面那行方法的注释，并在它上面加：@Query("select distinct a from Animal a left join fetch a.vaccines")
    //   - join fetch：把 vaccines 一起查出来（这就是 N+1 的解药）
    //   - left：没打过疫苗的 animal 也要出现
    //   - distinct：join 会让同一只 animal 出现多次，去重
    //   然后到 VaccineService.report() 里把 findAll() 换成这个方法。
    @Query("select distinct a from Animal a left join fetch a.vaccines")
    List<Animal> findAllWithVaccines();
}

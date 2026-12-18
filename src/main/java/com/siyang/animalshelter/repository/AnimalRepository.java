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

    // 4b: 写一个查询，一条 SQL 就把 animal 和它们的 vaccines 一起查出来。
    //   - join fetch：把 vaccines 一起查出来（这就是 N+1 的解药）
    //   - left：没打过疫苗的 animal 也要出现
    //   - distinct：join 会让同一只 animal 出现多次，去重
    @Query("select distinct a from Animal a left join fetch a.vaccines")
    List<Animal> findAllWithVaccines();

    /**
     * TODO(you) 6a: GROUP BY。每个 species 有几只？
     *   1. 删掉下面的 default 方法体，改成没有 body 的方法：List<SpeciesCount> countBySpecies();
     *   2. 加 @Query(value = "...", nativeQuery = true)，写一条 SQL：
     *        select species as species, count(*) as total from animals group by species
     *      alias 要和 SpeciesCount 的 getter 对上。（species 是 discriminator column，JPQL 里没有这个 field，所以用 native SQL）
     */
    default List<SpeciesCount> countBySpecies() {
        throw new UnsupportedOperationException("TODO 6a");
    }
}

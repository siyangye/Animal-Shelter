package com.siyang.animalshelter.repository;

import com.siyang.animalshelter.domain.Animal;
import org.springframework.data.jpa.repository.EntityGraph;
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

    // 4c: the same result as findAllWithVaccines(), but without any query text.
    // The method name must be something Spring Data can read as a derived query:
    // "findAllBy" with nothing after "By" means "find all animals". A name like
    // "findAllWithGraph" fails at startup: Spring looks for a property called "WithGraph" in Animal.
    // @EntityGraph tells Hibernate to load the "vaccines" collection in the same SQL (a join).
    @EntityGraph(attributePaths = "vaccines")
    List<Animal> findAllBy();

    /**
     * GROUP BY: how many animals of each species.
     * It is a native SQL query because "species" is the discriminator column: JPQL has no field for it.
     * The aliases (species, total) must match the getters of SpeciesCount (getSpecies, getTotal).
     */
    @Query(value = "select species as species, count(*) as total from animals group by species",
            nativeQuery = true)
    List<SpeciesCount> countBySpecies();
}

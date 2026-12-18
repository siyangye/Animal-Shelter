package com.siyang.animalshelter.repository;

import com.siyang.animalshelter.domain.Shelter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ShelterRepository extends JpaRepository<Shelter, Long> {

    /**
     * INNER JOIN + GROUP BY + HAVING: shelters that have MORE than min animals.
     * "join" is an inner join, so a shelter with no animals does not appear in the result.
     * HAVING filters the groups after GROUP BY (WHERE filters rows before it).
     */
    @Query("""
            select s.name as name, count(a) as total
            from Shelter s join s.animals a
            group by s.name
            having count(a) > :min
            """)
    List<ShelterAnimalCount> sheltersWithMoreThan(@Param("min") long min);

    /**
     * LEFT JOIN: every shelter with its animal count, including shelters with 0 animals.
     * A left join keeps every row from the left table (Shelter), even if nothing matches on the right.
     * count(a) counts only non-null animals, so an empty shelter gets 0 (count(*) would give 1).
     */
    @Query("""
            select s.name as name, count(a) as total
            from Shelter s left join s.animals a
            group by s.name
            """)
    List<ShelterAnimalCount> countAnimalsPerShelter();
}

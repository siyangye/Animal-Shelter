package com.siyang.animalshelter.repository;

import com.siyang.animalshelter.domain.Shelter;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ShelterRepository extends JpaRepository<Shelter, Long> {

    /**
     * TODO(you) 6b: INNER JOIN + GROUP BY + HAVING。animal 数量【大于】min 的 shelter。
     *   把 default 改成抽象方法，加 @Query（JPQL）：
     *     select s.name as name, count(a) as total
     *     from Shelter s join s.animals a
     *     group by s.name
     *     having count(a) > :min
     *   参数要加 @Param("min")。
     */
    default List<ShelterAnimalCount> sheltersWithMoreThan(long min) {
        throw new UnsupportedOperationException("TODO 6b");
    }

    /**
     * TODO(you) 6c: LEFT JOIN。所有 shelter 和它们的 animal 数量，没有 animal 的显示 0。
     *   和 6b 几乎一样，去掉 having，并把 join 换成 left join。
     *   想一想：6b 的 join 为什么会让 Empty Place 消失？
     */
    default List<ShelterAnimalCount> countAnimalsPerShelter() {
        throw new UnsupportedOperationException("TODO 6c");
    }
}

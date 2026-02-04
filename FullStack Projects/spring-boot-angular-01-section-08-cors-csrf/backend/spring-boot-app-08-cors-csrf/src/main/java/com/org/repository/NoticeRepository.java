package com.org.repository;

import com.org.model.Notice;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data repository for {@link com.org.model.Notice}.
 */
@Repository
public interface NoticeRepository extends CrudRepository<Notice, Long> {

    /**
     * Finds notices that are active for the current date.
     *
     * @return list of active notices
     */
    @Query(value = "from Notice n where CURDATE() BETWEEN noticBegDt AND noticEndDt")
    List<Notice> findAllActiveNotices();

}

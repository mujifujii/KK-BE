package kkbe.kkbe.chat;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Spring-Data-Repository für die Chat-Tabelle (H2 oder Supabase/Postgres).
 */
public interface ChatMessageJpaRepository extends JpaRepository<ChatMessageEntity, Long> {

    @Query("""
            select m from ChatMessageEntity m
            where (m.sender = :a and m.recipient = :b)
               or (m.sender = :b and m.recipient = :a)
            order by m.createdAt asc
            """)
    List<ChatMessageEntity> conversation(@Param("a") String a, @Param("b") String b);

    @Query("select m from ChatMessageEntity m order by m.createdAt desc")
    List<ChatMessageEntity> recent(Pageable pageable);
}

package com.saas.chat.repository;

import com.saas.chat.entity.ChatRoom;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface ChatRoomRepository extends JpaRepository<ChatRoom, Long> {

    List<ChatRoom> findByTenantIdAndIsClosedFalse(Long tenantId);

    @Query("SELECT r FROM ChatRoom r WHERE :userId MEMBER OF r.participantIds AND r.isClosed = false")
    List<ChatRoom> findByParticipant(Long userId);
}


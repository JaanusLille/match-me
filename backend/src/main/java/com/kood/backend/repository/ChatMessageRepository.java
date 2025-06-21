package com.kood.backend.repository;

import com.kood.backend.entity.ChatMessage;
import com.kood.backend.entity.Connection;
import com.kood.backend.entity.MessageStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    // Paginated chat history for a connection
    Page<ChatMessage> findByConnectionOrderByTimestampDesc(Connection connection, Pageable pageable);

    // All unread messages for a user in a connection
    List<ChatMessage> findByConnectionAndReceiverAndStatus(Connection connection, Long receiverId, MessageStatus status);

    // Count of unread messages in all chats for a user
    Long countByReceiverAndStatus(Long receiverId, MessageStatus status);

    Optional<ChatMessage> findTopByConnectionIdOrderByTimestampDesc(Long connectionId);

    Long countByConnectionAndReceiverAndStatus(Connection connection, Long receiverId, MessageStatus status);

}



// package com.kood.backend.repository;

// import java.util.List;
// import java.util.Optional;

// import org.springframework.data.domain.Page;
// import org.springframework.data.domain.Pageable;
// import org.springframework.data.jpa.repository.JpaRepository;

// import com.kood.backend.entity.ChatMessage;
// import com.kood.backend.entity.Connection;
// import com.kood.backend.entity.MessageStatus;

// public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {
//     // Paginated chat history for a connection
//     Page<ChatMessage> findByConnectionOrderByTimestampDesc(Connection connection, Pageable pageable);

//     // All unread messages for a user in a connection
//     List<ChatMessage> findByConnectionAndReceiverAndStatus(Connection connection, Long receiverId,
//             MessageStatus status);

//     // Count of unread messages in all chats for a user
//     Long countByReceiverAndStatus(Long receiverId, MessageStatus status);

//     Optional<ChatMessage> findTopByConnectionIdOrderByTimestampDesc(Long connectionId);

//     Long countByConnectionAndReceiverAndStatus(Connection connection, Long receiverId, MessageStatus status);

// }

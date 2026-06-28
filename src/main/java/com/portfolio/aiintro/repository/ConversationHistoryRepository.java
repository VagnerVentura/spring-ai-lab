package com.portfolio.aiintro.repository;

import com.portfolio.aiintro.entity.ConversationMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ConversationHistoryRepository extends JpaRepository<ConversationMessage, UUID> {
}

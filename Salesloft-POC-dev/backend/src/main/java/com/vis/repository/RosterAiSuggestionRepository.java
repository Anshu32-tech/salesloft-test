package com.vis.repository;

import com.vis.model.RosterAiSuggestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RosterAiSuggestionRepository extends JpaRepository<RosterAiSuggestion, Long> {

    List<RosterAiSuggestion> findByRosterId(Long rosterId);
}
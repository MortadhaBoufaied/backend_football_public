package com.footballacademy.services.activity;

import com.footballacademy.model.Match;
import com.footballacademy.repository.MatchRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

@Service
@Transactional
public class MatchService {

    private final MatchRepository matchRepository;

    public MatchService(MatchRepository matchRepository) {
        this.matchRepository = matchRepository;
    }

    public Match recordResult(Long matchId, String result) {
        Match match = matchRepository.findById(matchId)
                .orElseThrow(() -> new RuntimeException("Match not found with id: " + matchId));
        match.setResult(result);
        return matchRepository.save(match);
    }

    public Match createMatch(Match match) {
        return matchRepository.save(match);
    }

    public Match getMatchById(Long id) {
        return matchRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Match not found with id: " + id));
    }

    public List<Match> getAllMatches() {
        List<Match> matches = matchRepository.findAll();
        return matches != null ? matches : Collections.emptyList();
    }

    public List<Match> getMatchesByOpponent(String opponent) {
        List<Match> matches = matchRepository.findByOpponentContainingIgnoreCase(opponent);
        return matches != null ? matches : Collections.emptyList();
    }

    public void deleteMatch(Long id) {
        Match match = getMatchById(id);
        matchRepository.delete(match);
    }

    public List<Match> getUpcomingMatches() {
        LocalDate today = LocalDate.now();
        List<Match> matches = matchRepository.findByDateGreaterThanEqualOrderByDateAsc(today);
        return matches != null ? matches : Collections.emptyList();
    }

    public List<Match> getMatchesInDateRange(LocalDate startDate, LocalDate endDate) {
        List<Match> matches = matchRepository.findByDateBetweenOrderByDateAsc(startDate, endDate);
        return matches != null ? matches : Collections.emptyList();
    }
}







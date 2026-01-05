package com.footballacademy.services.player;

import com.footballacademy.model.Player;
import com.footballacademy.repository.PlayerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

import java.util.stream.Collectors;

@Service
@Transactional
public class PlayerStatsService {

    private final PlayerRepository playerRepository;

    public PlayerStatsService(PlayerRepository playerRepository) {
        this.playerRepository = playerRepository;
    }

    public Map<String, Object> getPlayerStats(Long playerId) {
        Player player = playerRepository.findById(playerId)
                .orElseThrow(() -> new RuntimeException("Player not found with id: " + playerId));

        Map<String, Object> stats = new HashMap<>();
        stats.put("playerId", player.getId());
        stats.put("playerName", player.getUser() != null ? player.getUser().getNom() : "Unknown");
        stats.put("goals", player.getGoals());
        stats.put("assists", player.getAssists());
        stats.put("matches", player.getMatches());
        stats.put("averageRating", player.getAverageRating());
        stats.put("position", player.getPosition() != null ? player.getPosition() : "Not set");

        double goalsPerMatch = player.getMatches() > 0 ? (double) player.getGoals() / player.getMatches() : 0;
        double assistsPerMatch = player.getMatches() > 0 ? (double) player.getAssists() / player.getMatches() : 0;
        double contribution = goalsPerMatch + assistsPerMatch;

        stats.put("goalsPerMatch", Math.round(goalsPerMatch * 100.0) / 100.0);
        stats.put("assistsPerMatch", Math.round(assistsPerMatch * 100.0) / 100.0);
        stats.put("contributionPerMatch", Math.round(contribution * 100.0) / 100.0);

        return stats;
    }

    public Player updatePlayerStats(Long playerId, int goals, int assists, double rating, boolean played) {
        Player player = playerRepository.findById(playerId)
                .orElseThrow(() -> new RuntimeException("Player not found with id: " + playerId));

        if (played) {
            player.setGoals(player.getGoals() + goals);
            player.setAssists(player.getAssists() + assists);
            player.setMatches(player.getMatches() + 1);

            double totalRating = player.getAverageRating() * (player.getMatches() - 1);
            double newAvg = (totalRating + rating) / player.getMatches();
            player.setAverageRating(Math.round(newAvg * 100.0) / 100.0);
        }

        return playerRepository.save(player);
    }

    public List<Map<String, Object>> getTopScorers(int limit) {
        List<Player> players = playerRepository.findAll();
        if (players == null || players.isEmpty()) {
            return Collections.emptyList();
        }

        return players.stream()
                .sorted(Comparator.comparingInt(Player::getGoals).reversed())
                .limit(limit)
                .map(p -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("id", p.getId());
                    m.put("name", p.getUser() != null ? p.getUser().getNom() : "Unknown");
                    m.put("goals", p.getGoals());
                    m.put("position", p.getPosition() != null ? p.getPosition() : "Not set");
                    return m;
                })
                .collect(Collectors.toList());
    }

    public List<Map<String, Object>> getTopAssists(int limit) {
        List<Player> players = playerRepository.findAll();
        if (players == null || players.isEmpty()) {
            return Collections.emptyList();
        }

        return players.stream()
                .sorted(Comparator.comparingInt(Player::getAssists).reversed())
                .limit(limit)
                .map(p -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("id", p.getId());
                    m.put("name", p.getUser() != null ? p.getUser().getNom() : "Unknown");
                    m.put("assists", p.getAssists());
                    m.put("position", p.getPosition() != null ? p.getPosition() : "Not set");
                    return m;
                })
                .collect(Collectors.toList());
    }

    public List<Map<String, Object>> getTopRatedPlayers(int limit) {
        List<Player> players = playerRepository.findAll();
        if (players == null || players.isEmpty()) {
            return Collections.emptyList();
        }

        return players.stream()
                .sorted(Comparator.comparingDouble(Player::getAverageRating).reversed())
                .limit(limit)
                .map(p -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("id", p.getId());
                    m.put("name", p.getUser() != null ? p.getUser().getNom() : "Unknown");
                    m.put("averageRating", p.getAverageRating());
                    m.put("matches", p.getMatches());
                    m.put("position", p.getPosition() != null ? p.getPosition() : "Not set");
                    return m;
                })
                .collect(Collectors.toList());
    }

    public Map<String, Object> getComparativeStats(Long playerId) {
        List<Player> all = playerRepository.findAll();
        if (all == null || all.isEmpty()) {
            Map<String, Object> emptyComparative = new HashMap<>();
            emptyComparative.put("player", "Unknown");
            emptyComparative.put("goalsVsAvg", 0);
            emptyComparative.put("assistsVsAvg", 0);
            emptyComparative.put("ratingVsAvg", 0);
            return emptyComparative;
        }

        Player target = all.stream().filter(p -> p.getId().equals(playerId))
                .findFirst().orElseThrow(() -> new RuntimeException("Player not found"));

        double avgGoals = all.stream().mapToInt(Player::getGoals).average().orElse(0);
        double avgAssists = all.stream().mapToInt(Player::getAssists).average().orElse(0);
        double avgRating = all.stream().mapToDouble(Player::getAverageRating).average().orElse(0);

        Map<String, Object> comparative = new HashMap<>();
        comparative.put("player", target.getUser() != null ? target.getUser().getNom() : "Unknown");
        comparative.put("goalsVsAvg", Math.round((target.getGoals() - avgGoals) * 100.0) / 100.0);
        comparative.put("assistsVsAvg", Math.round((target.getAssists() - avgAssists) * 100.0) / 100.0);
        comparative.put("ratingVsAvg", Math.round((target.getAverageRating() - avgRating) * 100.0) / 100.0);
        return comparative;
    }

    public Map<String, Object> getPerformanceTrend(Long playerId) {
        Player player = playerRepository.findById(playerId)
                .orElseThrow(() -> new RuntimeException("Player not found"));

        Map<String, Object> trend = new LinkedHashMap<>();
        trend.put("playerId", player.getId());
        trend.put("playerName", player.getUser() != null ? player.getUser().getNom() : "Unknown");
        trend.put("recentRatings", List.of(6.8, 7.2, 7.5, 8.0, player.getAverageRating()));

        return trend;
    }

    public Map<String, Object> getOverallStats() {
        List<Player> all = playerRepository.findAll();
        if (all == null || all.isEmpty()) {
            Map<String, Object> emptyStats = new HashMap<>();
            emptyStats.put("totalPlayers", 0);
            emptyStats.put("totalGoals", 0);
            emptyStats.put("totalAssists", 0);
            emptyStats.put("totalMatches", 0);
            emptyStats.put("averageRating", 0);
            return emptyStats;
        }

        int totalGoals = all.stream().mapToInt(Player::getGoals).sum();
        int totalAssists = all.stream().mapToInt(Player::getAssists).sum();
        int totalMatches = all.stream().mapToInt(Player::getMatches).sum();
        double avgRating = all.stream().mapToDouble(Player::getAverageRating).average().orElse(0);

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalPlayers", all.size());
        stats.put("totalGoals", totalGoals);
        stats.put("totalAssists", totalAssists);
        stats.put("totalMatches", totalMatches);
        stats.put("averageRating", Math.round(avgRating * 100.0) / 100.0);
        return stats;
    }
}







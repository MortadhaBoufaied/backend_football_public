package com.footballacademy.services.chat;

import com.footballacademy.DTO.chat.ContactDTO;
import com.footballacademy.model.Player;
import com.footballacademy.model.Trainer;
import com.footballacademy.model.User;
import com.footballacademy.repository.PlayerRepository;
import com.footballacademy.repository.TrainerRepository;
import com.footballacademy.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ChatAccessService {

    private final UserRepository userRepository;
    private final PlayerRepository playerRepository;
    private final TrainerRepository trainerRepository;

    public ChatAccessService(UserRepository userRepository,
                             PlayerRepository playerRepository,
                             TrainerRepository trainerRepository) {
        this.userRepository = userRepository;
        this.playerRepository = playerRepository;
        this.trainerRepository = trainerRepository;
    }

    public boolean canContact(User me, Long otherUserId) {
        if (me == null || otherUserId == null) return false;
        if (Objects.equals(me.getId(), otherUserId)) return false;

        // Admin can contact anyone
        if (me.getMainRole() == User.UserRole.ADMIN) return true;

        User other = userRepository.findById(otherUserId).orElse(null);
        if (other == null) return false;

        // Everyone can contact admin
        if (other.getMainRole() == User.UserRole.ADMIN) return true;

        return switch (me.getMainRole()) {
            case PLAYER -> {
                Player p = playerRepository.findById(me.getId()).orElse(null);
                yield p != null && p.getTrainer() != null && Objects.equals(p.getTrainer().getId(), otherUserId);
            }
            case PARENT -> {
                // Parent can contact trainer of any child
                List<Player> kids = playerRepository.findByParentId(me.getId());
                boolean ok = false;
                for (Player kid : kids) {
                    Trainer t = kid.getTrainer();
                    if (t != null && Objects.equals(t.getId(), otherUserId)) { ok = true; break; }
                }
                yield ok;
            }
            case TRAINER -> {
                // Trainer can contact: their players, their parents, other trainers in same division
                boolean ok = false;
                List<Player> players = playerRepository.findByTrainerId(me.getId());
                for (Player pl : players) {
                    if (Objects.equals(pl.getId(), otherUserId)) { ok = true; break; }
                    if (pl.getParent() != null && Objects.equals(pl.getParent().getId(), otherUserId)) { ok = true; break; }
                }
                if (!ok) {
                    Trainer meT = trainerRepository.findById(me.getId()).orElse(null);
                    if (meT != null && meT.getDivision() != null) {
                        List<Trainer> ts = trainerRepository.findByDivisionIdWithUser(meT.getDivision().getId());
                        for (Trainer t : ts) {
                            if (!Objects.equals(t.getId(), me.getId()) && Objects.equals(t.getId(), otherUserId)) { ok = true; break; }
                        }
                    }
                }
                yield ok;
            }
            default -> false;
        };
    }

    public List<ContactDTO> listContacts(User me, String category, String q) {
        String cat = category == null ? "ALL" : category.trim().toUpperCase();
        String qq = q == null ? "" : q.trim().toLowerCase();

        // collect allowed ids
        Set<Long> allowed = new LinkedHashSet<>();

        if (me.getMainRole() == User.UserRole.ADMIN) {
            // admin sees everyone
            List<User> users = qq.isEmpty() ? userRepository.findAll() : userRepository.searchByNomOrEmail(qq);
            for (User u : users) if (!Objects.equals(u.getId(), me.getId())) allowed.add(u.getId());
        } else {
            // always include all admins
            for (User admin : userRepository.findByMainRole(User.UserRole.ADMIN)) {
                if (!Objects.equals(admin.getId(), me.getId())) allowed.add(admin.getId());
            }

            switch (me.getMainRole()) {
                case PLAYER -> {
                    Player p = playerRepository.findById(me.getId()).orElse(null);
                    if (p != null && p.getTrainer() != null) allowed.add(p.getTrainer().getId());
                }
                case PARENT -> {
                    List<Player> kids = playerRepository.findByParentId(me.getId());
                    for (Player kid : kids) if (kid.getTrainer() != null) allowed.add(kid.getTrainer().getId());
                }
                case TRAINER -> {
                    List<Player> players = playerRepository.findByTrainerId(me.getId());
                    for (Player pl : players) {
                        allowed.add(pl.getId());
                        if (pl.getParent() != null) allowed.add(pl.getParent().getId());
                    }
                    Trainer meT = trainerRepository.findById(me.getId()).orElse(null);
                    if (meT != null && meT.getDivision() != null) {
                        for (Trainer t : trainerRepository.findByDivisionIdWithUser(meT.getDivision().getId())) {
                            if (!Objects.equals(t.getId(), me.getId())) allowed.add(t.getId());
                        }
                    }
                }
                default -> {}
            }

            // apply search
            if (!qq.isEmpty()) {
                allowed.removeIf(id -> {
                    User u = userRepository.findById(id).orElse(null);
                    if (u == null) return true;
                    String name = u.getNom() == null ? "" : u.getNom().toLowerCase();
                    String email = u.getEmail() == null ? "" : u.getEmail().toLowerCase();
                    return !(name.contains(qq) || email.contains(qq));
                });
            }
        }

        // convert to DTO and category filter
        List<ContactDTO> out = new ArrayList<>();
        for (Long id : allowed) {
            User u = userRepository.findById(id).orElse(null);
            if (u == null) continue;
            String role = u.getMainRole() == null ? "" : u.getMainRole().name();
            if (!cat.equals("ALL") && !role.equals(cat)) continue;

            Long divisionId = null;
            if (u.getMainRole() == User.UserRole.TRAINER) {
                Trainer t = trainerRepository.findById(u.getId()).orElse(null);
                if (t != null && t.getDivision() != null) divisionId = t.getDivision().getId();
            }
            if (u.getMainRole() == User.UserRole.PLAYER) {
                Player p = playerRepository.findById(u.getId()).orElse(null);
                if (p != null && p.getDivision() != null) divisionId = p.getDivision().getId();
            }

            out.add(new ContactDTO(u.getId(), u.getNom(), u.getEmail(), role, divisionId));
        }
        return out;
    }
}







package com.footballacademy.services.parent;

import com.footballacademy.DTO.ParentCombinedDTO;
import com.footballacademy.model.Parent;
import com.footballacademy.model.Payment;
import com.footballacademy.model.Player;
import com.footballacademy.model.User;
import com.footballacademy.repository.ParentRepository;
import com.footballacademy.repository.PaymentRepository;
import com.footballacademy.repository.PlayerRepository;
import org.springframework.stereotype.Service;
import com.footballacademy.repository.UserRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

@Service
@Transactional
public class ParentService {

    private final ParentRepository parentRepository;
    private final PlayerRepository playerRepository;
    private final PaymentRepository paymentRepository;
    private final UserRepository userRepository;

    public ParentService(ParentRepository parentRepository,
                         PlayerRepository playerRepository,
                         PaymentRepository paymentRepository, UserRepository userRepository) {
        this.parentRepository = parentRepository;
        this.playerRepository = playerRepository;
        this.paymentRepository = paymentRepository;
        this.userRepository = userRepository;
    }

    public List<Parent> getAllParents() {
        List<Parent> parents = parentRepository.findAll();
        return parents != null ? parents : Collections.emptyList();
    }

    @Transactional(readOnly = true)
    public List<ParentCombinedDTO> getAllParentsCombined() {
        List<Parent> parents = parentRepository.findAllWithUser();
        if (parents == null || parents.isEmpty()) return Collections.emptyList();

        return parents.stream().map(p -> {
            User u = p.getUser();
            Long userId = (u != null ? u.getId() : p.getId());
            int childrenCount = (p.getChildren() != null ? p.getChildren().size() : 0);
            return new ParentCombinedDTO(
                    p.getId(),
                    userId,
                    (u != null ? u.getNom() : null),
                    (u != null ? u.getEmail() : null),
                    (u != null ? u.getTel() : null),
                    childrenCount
            );
        }).toList();
    }

    public Parent getParentById(Long id) {
        return parentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Parent not found with id: " + id));
    }

    public Parent createParent(Parent parent) {
        return parentRepository.save(parent);
    }

    public Parent updateParent(Long id, Parent parentDetails) {
        Parent parent = getParentById(id);

        if (parentDetails.getUser() != null) {
            parent.setUser(parentDetails.getUser());
        }

        if (parentDetails.getChildren() != null) {
            parent.setChildren(parentDetails.getChildren());
        }

        return parentRepository.save(parent);
    }

    public void deleteParent(Long id) {
        Parent parent = getParentById(id);
        parentRepository.delete(parent);
    }

    public List<Player> getChildren(Long id) {
        Parent parent = getParentById(id);
        List<Player> children = parent.getChildren();
        return children != null ? children : Collections.emptyList();
    }

    public void addChild(Long parentId, Long playerId) {
        Parent parent = getParentById(parentId);
        Player player = playerRepository.findById(playerId)
                .orElseThrow(() -> new RuntimeException("Player not found with id: " + playerId));

        parent.addChild(player);
        parentRepository.save(parent);
    }

    public void removeChild(Long parentId, Long playerId) {
        Parent parent = getParentById(parentId);
        Player player = playerRepository.findById(playerId)
                .orElseThrow(() -> new RuntimeException("Player not found with id: " + playerId));

        parent.removeChild(player);
        parentRepository.save(parent);
    }

    public Payment payForPlayer(Long parentId, Long playerId, Payment payment) {
        Parent parent = getParentById(parentId);
        Player player = playerRepository.findById(playerId)
                .orElseThrow(() -> new RuntimeException("Player not found with id: " + playerId));

        if (player.getParent() == null || !player.getParent().getId().equals(parent.getId())) {
            throw new RuntimeException("Player does not belong to this parent");
        }

        payment.setParentId(parent.getId());
        payment.setPlayerId(player.getId());
        payment.setPaid(true);

        Payment savedPayment = paymentRepository.save(payment);

        player.setPaid(true);
        playerRepository.save(player);

        return savedPayment;
    }

    public List<Payment> getPayments(Long parentId) {
        List<Payment> payments = paymentRepository.findByParentId(parentId);
        return payments != null ? payments : Collections.emptyList();
    }

    public List<Payment> getPendingPayments(Long parentId) {
        List<Payment> payments = paymentRepository.findByIsPaidFalseAndParentId(parentId);
        return payments != null ? payments : Collections.emptyList();
    }

    public Long findUserIdByEmail(String email) {
        return userRepository.findByEmail(email).map(u -> u.getId()).orElse(null);
    }

}







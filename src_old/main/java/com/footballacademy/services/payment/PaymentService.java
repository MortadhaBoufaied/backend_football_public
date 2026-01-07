package com.footballacademy.services.payment;

import com.footballacademy.model.Payment;
import com.footballacademy.model.Player;
import com.footballacademy.repository.PaymentRepository;
import com.footballacademy.repository.PlayerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

@Service
@Transactional
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final PlayerRepository playerRepository;

    public PaymentService(PaymentRepository paymentRepository, PlayerRepository playerRepository) {
        this.paymentRepository = paymentRepository;
        this.playerRepository = playerRepository;
    }

    public Payment createPayment(Payment payment) {
        validatePaymentData(payment);
        return paymentRepository.save(payment);
    }

    public List<Payment> getPaymentsForPlayer(Long playerId) {
        List<Payment> payments = paymentRepository.findByPlayerId(playerId);
        return payments != null ? payments : Collections.emptyList();
    }

    public List<Payment> getPaymentsForParent(Long parentId) {
        List<Payment> payments = paymentRepository.findByParentId(parentId);
        return payments != null ? payments : Collections.emptyList();
    }

    public Payment markAsPaid(Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found with id: " + paymentId));

        payment.setPaid(true);

        Player player = playerRepository.findById(payment.getPlayerId())
                .orElseThrow(() -> new RuntimeException("Player not found"));
        player.setPaid(true);
        playerRepository.save(player);

        return paymentRepository.save(payment);
    }

    public Payment getPaymentById(Long id) {
        return paymentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Payment not found with id: " + id));
    }

    public List<Payment> getAllPayments() {
        List<Payment> payments = paymentRepository.findAll();
        return payments != null ? payments : Collections.emptyList();
    }

    public void deletePayment(Long id) {
        Payment payment = getPaymentById(id);
        paymentRepository.delete(payment);
    }

    public List<Payment> getPendingPayments() {
        List<Payment> payments = paymentRepository.findByIsPaidFalse();
        return payments != null ? payments : Collections.emptyList();
    }

    public List<Payment> getOverduePayments() {
        List<Payment> payments = paymentRepository.findByIsPaidFalse();
        return payments != null ? payments : Collections.emptyList();
    }

    public List<Payment> getPaymentsByMonth(int year, int month) {
        List<Payment> payments = paymentRepository.findByMonth(year, month);
        return payments != null ? payments : Collections.emptyList();
    }

    public Double getMonthlyRevenue() {
        LocalDate now = LocalDate.now();
        List<Payment> payments = paymentRepository.findByMonth(now.getYear(), now.getMonthValue());
        if (payments == null || payments.isEmpty()) {
            return 0.0;
        }
        return payments.stream()
                .mapToDouble(p -> p.getMontant() != null ? p.getMontant() : 0.0)
                .sum();
    }

    private void validatePaymentData(Payment payment) {
        if (payment.getMontant() == null || payment.getMontant() <= 0) {
            throw new RuntimeException("Payment amount must be positive");
        }

        if (payment.getMois() == null) {
            throw new RuntimeException("Payment month is required");
        }

        if (payment.getPlayerId() == null) {
            throw new RuntimeException("Player ID is required");
        }

        if (payment.getParentId() == null) {
            throw new RuntimeException("Parent ID is required");
        }
    }
}







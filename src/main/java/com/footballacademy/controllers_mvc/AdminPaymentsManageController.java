
package com.footballacademy.controllers_mvc;

import com.footballacademy.services.payment.PaymentService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin")
public class AdminPaymentsManageController {

    private final PaymentService paymentService;

    public AdminPaymentsManageController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/payments/{id}/mark-paid")
    public String markPaid(@PathVariable Long id) {
        paymentService.markAsPaid(id);
        return "redirect:/admin/view/payments";
    }

    @PostMapping("/payments/{id}/delete")
    public String delete(@PathVariable Long id) {
        paymentService.deletePayment(id);
        return "redirect:/admin/view/payments";
    }
}

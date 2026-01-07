
package com.footballacademy.controllers_mvc;

import com.footballacademy.repository.DivisionRepository;
import com.footballacademy.security.UserPrincipal;
import com.footballacademy.services.academy.AcademyInfoService;
import com.footballacademy.services.activity.ActivityService;
import com.footballacademy.services.admin.AdminService;
import com.footballacademy.services.chatbot.ChatbotDataService;
import com.footballacademy.services.division.DivisionDTOService;
import com.footballacademy.services.notification.NotificationService;
import com.footballacademy.services.parent.ParentService;
import com.footballacademy.services.payment.PaymentService;
import com.footballacademy.services.trainer.TrainerService;
import com.footballacademy.util.MediaUrlUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin/view")
public class AdminPagesController {
    private final AdminService adminService;
    private final TrainerService trainerService;
    private final ParentService parentService;
    private final DivisionDTOService divisionDTOService;
    private final ActivityService activityService;
    private final PaymentService paymentService;
    private final NotificationService notificationService;
    private final AcademyInfoService academyInfoService;
    private final ChatbotDataService chatbotDataService;
    private final DivisionRepository divisionRepository;

    public AdminPagesController(AdminService adminService,
                                TrainerService trainerService,
                                ParentService parentService,
                                DivisionDTOService divisionDTOService,
                                ActivityService activityService,
                                PaymentService paymentService,
                                NotificationService notificationService,
                                AcademyInfoService academyInfoService,
                                ChatbotDataService chatbotDataService,
                                DivisionRepository divisionRepository) {
        this.adminService = adminService;
        this.trainerService = trainerService;
        this.parentService = parentService;
        this.divisionDTOService = divisionDTOService;
        this.activityService = activityService;
        this.paymentService = paymentService;
        this.notificationService = notificationService;
        this.academyInfoService = academyInfoService;
        this.chatbotDataService = chatbotDataService;
        this.divisionRepository = divisionRepository;
    }

    private String page(UserPrincipal principal, HttpServletRequest request, Model model,
                        String active, String title, String template) {
        if (principal == null) return "redirect:/admin/view/auth/login";
        model.addAttribute("baseUrl", MediaUrlUtil.baseUrl(request));
        model.addAttribute("activeMenu", active);
        model.addAttribute("pageTitle", title);
        model.addAttribute("user", principal.getUser());
        return template;
    }

    @GetMapping("/users")
    public String users(@AuthenticationPrincipal UserPrincipal p, HttpServletRequest r, Model m) {
        page(p, r, m, "users", "Users", "admin/users/list");
        m.addAttribute("users", adminService.getAllUsers());
        return "admin/users/list";
    }

    @GetMapping("/trainers")
    public String trainers(@AuthenticationPrincipal UserPrincipal p, HttpServletRequest r, Model m) {
        page(p, r, m, "trainers", "Trainers", "admin/trainers/list");
        m.addAttribute("trainers", trainerService.getAllTrainersCombined());
        m.addAttribute("divisions", divisionRepository.findAll());
        return "admin/trainers/list";
    }

    @GetMapping("/parents")
    public String parents(@AuthenticationPrincipal UserPrincipal p, HttpServletRequest r, Model m) {
        page(p, r, m, "parents", "Parents", "admin/parents/list");
        m.addAttribute("parents", parentService.getAllParentsCombined());
        return "admin/parents/list";
    }

    @GetMapping("/divisions")
    public String divisions(@AuthenticationPrincipal UserPrincipal p, HttpServletRequest r, Model m) {
        page(p, r, m, "divisions", "Divisions", "admin/divisions/list");
        m.addAttribute("divisions", divisionDTOService.getSummaryList());
        return "admin/divisions/list";
    }

    @GetMapping("/activities")
    public String activities(@AuthenticationPrincipal UserPrincipal p, HttpServletRequest r, Model m) {
        page(p, r, m, "activities", "Activities", "admin/activities/list");
        m.addAttribute("activities", activityService.getAllActivities());
        return "admin/activities/list";
    }

    @GetMapping("/calendar")
    public String calendar(@AuthenticationPrincipal UserPrincipal p, HttpServletRequest r, Model m) {
        page(p, r, m, "calendar", "Calendar", "admin/activities/calendar");
        m.addAttribute("upcoming", activityService.getUpcomingActivities());
        return "admin/activities/calendar";
    }

    @GetMapping("/payments")
    public String payments(@AuthenticationPrincipal UserPrincipal p, HttpServletRequest r, Model m) {
        page(p, r, m, "payments", "Payments", "admin/payments/list");
        m.addAttribute("payments", paymentService.getAllPayments());
        m.addAttribute("monthlyRevenue", paymentService.getMonthlyRevenue());
        m.addAttribute("pendingPayments", paymentService.getPendingPayments());
        m.addAttribute("overduePayments", paymentService.getOverduePayments());
        return "admin/payments/list";
    }

    @GetMapping("/payments/overview")
    public String paymentsOverview(@AuthenticationPrincipal UserPrincipal p, HttpServletRequest r, Model m) {
        page(p, r, m, "payments", "Payments Overview", "admin/payments/overview");
        m.addAttribute("monthlyRevenue", paymentService.getMonthlyRevenue());
        m.addAttribute("pending", paymentService.getPendingPayments());
        m.addAttribute("overdue", paymentService.getOverduePayments());
        return "admin/payments/overview";
    }

    @GetMapping("/notifications")
    public String notifications(@AuthenticationPrincipal UserPrincipal p, HttpServletRequest r, Model m) {
        page(p, r, m, "notifications", "Notifications", "admin/notifications/list");
        m.addAttribute("notifications", notificationService.getNotificationsForUser(p.getUser().getId()));
        m.addAttribute("unreadCount", notificationService.countUnreadNotifications(p.getUser().getId()));
        return "admin/notifications/list";
    }

    @GetMapping("/academy-info")
    public String academy(@AuthenticationPrincipal UserPrincipal p, HttpServletRequest r, Model m) {
        page(p, r, m, "settings", "Academy Information", "admin/settings/academy-info");
        m.addAttribute("academy", academyInfoService.getAcademyInfo());
        m.addAttribute("allDivisions", divisionRepository.findAll());
        return "admin/settings/academy-info";
    }

    @GetMapping("/chatbot-data")
    public String chatbot(@AuthenticationPrincipal UserPrincipal p, HttpServletRequest r, Model m) {
        page(p, r, m, "settings", "Chatbot Data", "admin/settings/chatbot-data");
        m.addAttribute("chatbotData", chatbotDataService.getAllData());
        return "admin/settings/chatbot-data";
    }
}

package sesson14_bai4.ptit_cntt1_it210_session14_bai4.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import sesson14_bai4.ptit_cntt1_it210_session14_bai4.repository.PaymentRepositoryImpl;

@Controller
@RequestMapping("")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentRepositoryImpl paymentRepository;

    @GetMapping("/buy")
    public String viewBuy() {
        return "form-buy";
    }

    @PostMapping("/buy-product")
    public String buyProduct(
            @RequestParam Long productId,
            @RequestParam Integer quantity,
            Model model
    ) {
        try {
            // dùng checkout thay vì buyProduct cũ
            paymentRepository.checkout(productId, quantity);
            return "redirect:/success";

        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            return "form-buy";

        } catch (Exception e) {
            model.addAttribute("error", "Hệ thống đang bận");
            return "form-buy";
        }
    }

    @GetMapping("/view-payment")
    public String viewPayment() {
        return "form-payment";
    }

    @PostMapping("/handle-payment")
    public String handlePayment(
            @RequestParam Long orderId,
            Model model
    ) {
        try {
            // dùng pay thay vì processPayment
            paymentRepository.pay(orderId);
            return "redirect:/success";

        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            return "form-payment";

        } catch (Exception e) {
            model.addAttribute("error", "Hệ thống đang bận");
            return "form-payment";
        }
    }

    @GetMapping("/view-cancel")
    public String viewCancel() {
        return "form-cancel";
    }

    @PostMapping("/cancel-order")
    public String cancelOrder(
            @RequestParam Long orderId,
            Model model
    ) {
        try {
            paymentRepository.cancelOrder(orderId);
            return "redirect:/success";

        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "form-cancel";
        }
    }

    @GetMapping("/success")
    public String success() {
        return "success";
    }
}
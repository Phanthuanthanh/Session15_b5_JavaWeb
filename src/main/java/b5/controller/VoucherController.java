package b5.controller;

import b5.entity.Voucher;
import b5.exception.VoucherException;
import b5.service.VoucherService;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class VoucherController {

    private final VoucherService voucherService;

    public VoucherController(VoucherService voucherService) {
        this.voucherService = voucherService;
    }

    @GetMapping("/cart")
    public String cart(Model model) {
        model.addAttribute("userId", "");
        model.addAttribute("voucherCode", "");
        return "cart";
    }

    @PostMapping("/cart/apply-voucher")
    public String applyVoucher(
            @RequestParam Long userId,
            @RequestParam String voucherCode,
            Model model
    ) {
        model.addAttribute("userId", userId);
        model.addAttribute("voucherCode", voucherCode);

        try {
            Voucher voucher = voucherService.applyVoucher(userId, voucherCode);
            model.addAttribute("successMessage",
                    "Áp dụng thành công mã " + voucher.getCode() +
                            ". Đã dùng: " + voucher.getUsedCount() + "/" + voucher.getUsageLimit());
        } catch (VoucherException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
        } catch (PessimisticLockingFailureException ex) {
            model.addAttribute("errorMessage", "Hệ thống đang bận, vui lòng thử lại trong giây lát");
        } catch (Exception ex) {
            model.addAttribute("errorMessage", "Có lỗi xảy ra, vui lòng thử lại");
        }

        return "cart";
    }
}


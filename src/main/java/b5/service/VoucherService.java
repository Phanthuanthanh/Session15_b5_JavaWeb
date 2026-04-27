package b5.service;

import b5.entity.User;
import b5.entity.Voucher;
import b5.entity.VoucherStatus;
import b5.entity.VoucherUsage;
import b5.exception.VoucherException;
import b5.repository.UserRepository;
import b5.repository.VoucherRepository;
import b5.repository.VoucherUsageRepository;
import java.time.LocalDateTime;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VoucherService {

    private final UserRepository userRepository;
    private final VoucherRepository voucherRepository;
    private final VoucherUsageRepository voucherUsageRepository;

    public VoucherService(
            UserRepository userRepository,
            VoucherRepository voucherRepository,
            VoucherUsageRepository voucherUsageRepository
    ) {
        this.userRepository = userRepository;
        this.voucherRepository = voucherRepository;
        this.voucherUsageRepository = voucherUsageRepository;
    }

    @Transactional
    public Voucher applyVoucher(Long userId, String voucherCode) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new VoucherException("Người dùng không tồn tại"));

        Voucher voucher = voucherRepository.findByCodeForUpdate(voucherCode)
                .orElseThrow(() -> new VoucherException("Mã voucher không tồn tại"));

        if (voucher.getStatus() != VoucherStatus.ACTIVE) {
            throw new VoucherException("Mã voucher đã bị vô hiệu hóa");
        }

        if (voucher.isExpired(LocalDateTime.now())) {
            throw new VoucherException("Mã voucher đã hết hạn sử dụng");
        }

        if (voucherUsageRepository.existsByUser_IdAndVoucher_Id(userId, voucher.getId())) {
            throw new VoucherException("Bạn đã sử dụng mã voucher này trước đó");
        }

        if (!voucher.hasRemainingQuota()) {
            throw new VoucherException("Mã giảm giá đã hết lượt sử dụng");
        }

        voucher.increaseUsedCount();

        try {
            voucherUsageRepository.save(new VoucherUsage(user, voucher, LocalDateTime.now()));
            return voucherRepository.save(voucher);
        } catch (DataIntegrityViolationException ex) {
            throw new VoucherException("Bạn đã sử dụng mã voucher này trước đó");
        }
    }
}


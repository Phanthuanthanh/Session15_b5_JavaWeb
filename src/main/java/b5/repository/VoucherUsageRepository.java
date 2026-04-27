package b5.repository;

import b5.entity.VoucherUsage;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VoucherUsageRepository extends JpaRepository<VoucherUsage, Long> {

    boolean existsByUser_IdAndVoucher_Id(Long userId, Long voucherId);
}


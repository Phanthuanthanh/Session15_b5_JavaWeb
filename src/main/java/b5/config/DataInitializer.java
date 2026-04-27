package b5.config;

import b5.entity.User;
import b5.entity.Voucher;
import b5.repository.UserRepository;
import b5.repository.VoucherRepository;
import java.time.LocalDateTime;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedData(UserRepository userRepository, VoucherRepository voucherRepository) {
        return args -> {
            if (userRepository.count() == 0) {
                userRepository.save(new User("alice"));
                userRepository.save(new User("bob"));
                userRepository.save(new User("charlie"));
            }

            if (voucherRepository.findByCode("IPHONE_1K").isEmpty()) {
                Voucher voucher = new Voucher("IPHONE_1K", 10, LocalDateTime.now().plusDays(1));
                voucherRepository.save(voucher);
            }
        };
    }
}


package com.session20_bai2.config;

import com.session20_bai2.entity.Account;
import com.session20_bai2.entity.Artwork;
import com.session20_bai2.entity.Role;
import com.session20_bai2.repository.AccountRepository;
import com.session20_bai2.repository.ArtworkRepository;
import com.session20_bai2.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@RequiredArgsConstructor
public class DatabaseInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final AccountRepository accountRepository;
    private final ArtworkRepository artworkRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        if (roleRepository.count() == 0) {
            Role adminRole = roleRepository.save(Role.builder().roleName("ROLE_ADMIN").build());
            Role artistRole = roleRepository.save(Role.builder().roleName("ROLE_ARTIST").build());

            Account admin = Account.builder()
                    .username("admin")
                    .password(passwordEncoder.encode("admin123"))
                    .isActive(true)
                    .roles(Set.of(adminRole))
                    .build();

            Account artist1 = Account.builder()
                    .username("artist1")
                    .password(passwordEncoder.encode("artist123"))
                    .isActive(true)
                    .roles(Set.of(artistRole))
                    .build();

            Account artist2 = Account.builder()
                    .username("artist2")
                    .password(passwordEncoder.encode("artist123"))
                    .isActive(true)
                    .roles(Set.of(artistRole))
                    .build();

            accountRepository.save(admin);
            accountRepository.save(artist1);
            accountRepository.save(artist2);

            artworkRepository.save(Artwork.builder()
                    .title("Tranh Mua Thu Ha Noi")
                    .description("Buc tranh phong canh mua thu Ha Noi tuyet dep")
                    .isPublished(true)
                    .owner(artist1)
                    .build());

            artworkRepository.save(Artwork.builder()
                    .title("Biet Thu Mau Luc")
                    .description("Tranh phac thao doc ban chua cong bo cua artist 1")
                    .isPublished(false)
                    .owner(artist1)
                    .build());

            artworkRepository.save(Artwork.builder()
                    .title("Phong Canh Ruong Bac Thang")
                    .description("Buc tranh son dau ve Tay Bac hung vi")
                    .isPublished(true)
                    .owner(artist2)
                    .build());

            artworkRepository.save(Artwork.builder()
                    .title("Hoa Huong Duong")
                    .description("Net ve phac thao hoa huong duong chua hoan thien cua artist 2")
                    .isPublished(false)
                    .owner(artist2)
                    .build());
        }
    }
}

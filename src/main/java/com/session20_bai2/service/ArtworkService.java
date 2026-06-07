package com.session20_bai2.service;

import com.session20_bai2.dto.ArtworkDTO;
import com.session20_bai2.entity.Account;
import com.session20_bai2.entity.Artwork;
import com.session20_bai2.repository.AccountRepository;
import com.session20_bai2.repository.ArtworkRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ArtworkService {

    private final ArtworkRepository artworkRepository;
    private final AccountRepository accountRepository;

    public List<ArtworkDTO> getArtworksForCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("Người dùng chưa được xác thực!");
        }

        String username = authentication.getName();
        Account currentUser = accountRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy thông tin tài khoản đang đăng nhập!"));

        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
        boolean isAdmin = authorities.stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        boolean isArtist = authorities.stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ARTIST"));

        List<Artwork> allArtworks = artworkRepository.findAll();

        return allArtworks.stream()
                .filter(artwork -> {
                    if (isAdmin) {
                        return true;
                    }
                    if (isArtist) {
                        return artwork.isPublished() || artwork.getOwner().getId().equals(currentUser.getId());
                    }
                    return artwork.isPublished();
                })
                .map(artwork -> ArtworkDTO.builder()
                        .id(artwork.getId())
                        .title(artwork.getTitle())
                        .description(artwork.getDescription())
                        .isPublished(artwork.isPublished())
                        .ownerId(artwork.getOwner().getId())
                        .ownerUsername(artwork.getOwner().getUsername())
                        .build())
                .collect(Collectors.toList());
    }
}

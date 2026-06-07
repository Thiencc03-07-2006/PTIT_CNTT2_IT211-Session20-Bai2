package com.session20_bai2.repository;

import com.session20_bai2.entity.Artwork;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ArtworkRepository extends JpaRepository<Artwork, Long> {
    List<Artwork> findByOwner_Id(Long ownerId);
    List<Artwork> findByIsPublishedTrue();
}

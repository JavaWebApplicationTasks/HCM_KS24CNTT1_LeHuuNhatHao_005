package com.attractionmanagement.hcm_ks24cntt1_lehuunhathao_005.service;

import com.attractionmanagement.hcm_ks24cntt1_lehuunhathao_005.model.Attraction;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class AttractionService {
    private final List<Attraction> attractionList = new ArrayList<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public List<Attraction> findAll() {
        return attractionList;
    }

    public Attraction findById(Long id) {
        return attractionList.stream()
                .filter(a -> a.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    public void save(Attraction attraction) {
        if (attraction.getId() == null) {
            // Thêm mới
            attraction.setId(idGenerator.getAndIncrement());
            attractionList.add(attraction);
        } else {
            // Cập nhật
            Attraction existing = findById(attraction.getId());
            if (existing != null) {
                existing.setName(attraction.getName());
                existing.setLocation(attraction.getLocation());
                existing.setDescription(attraction.getDescription());
                existing.setRating(attraction.getRating());
                existing.setCoverImage(attraction.getCoverImage());
            }
        }
    }

    public void deleteById(Long id) {
        attractionList.removeIf(a -> a.getId().equals(id));
    }
}
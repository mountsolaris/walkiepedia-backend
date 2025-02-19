package com.walkspring.services;

import com.walkspring.repositories.PoiCheckinRespository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor

public class PoiCheckinService {
    private final PoiCheckinRespository poiCheckinRespository;
}

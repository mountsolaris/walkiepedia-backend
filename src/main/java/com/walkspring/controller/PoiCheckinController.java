package com.walkspring.controller;

import com.walkspring.services.PoiCheckinService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("api/poicheckin")
@RequiredArgsConstructor
public class PoiCheckinController {
    private final PoiCheckinService poiCheckinService;

}

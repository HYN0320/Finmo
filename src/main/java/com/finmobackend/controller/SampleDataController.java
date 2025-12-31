package com.finmobackend.controller;

import com.finmobackend.service.SampleDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/sample")
public class SampleDataController {

    private final SampleDataService sampleDataService;

    @PostMapping
    public ResponseEntity<String> generateData() {
        sampleDataService.generateSampleData();
        return ResponseEntity.ok("샘플 데이터 생성 완료!");
    }
}

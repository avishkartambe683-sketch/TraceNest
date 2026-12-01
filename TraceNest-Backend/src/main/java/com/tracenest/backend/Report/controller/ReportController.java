package com.tracenest.backend.Report.controller;

import com.tracenest.backend.Auth.security.UserDetailsImpl;
import com.tracenest.backend.Common.dto.PaginatedResponse;
import com.tracenest.backend.Common.exception.CustomException;
import com.tracenest.backend.Report.dto.CreateReportRequest;
import com.tracenest.backend.Report.dto.ReportDto;
import com.tracenest.backend.Report.dto.UpdateReportStatusRequest;
import com.tracenest.backend.Report.service.ReportService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @GetMapping
    public ResponseEntity<PaginatedResponse<ReportDto>> getReports(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) Double lat,
            @RequestParam(required = false) Double lng,
            @RequestParam(required = false) Double radiusKm,
            @RequestParam(defaultValue = "newest") String sort,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(reportService.getReports(q, type, status, city, lat, lng, radiusKm, sort, page, size));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReportDto> getReportById(@PathVariable String id) {
        return ResponseEntity.ok(reportService.getReportById(id));
    }

    @PostMapping(consumes = org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ReportDto> createReport(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestPart("request") @Valid CreateReportRequest request,
            @RequestPart(value = "images", required = false) java.util.List<org.springframework.web.multipart.MultipartFile> images) {
        
        if (images == null || images.isEmpty() || images.size() > 5) {
            throw new CustomException(400, "Bad Request", "BAD_REQUEST", "Please provide between 1 and 5 images");
        }
        for (org.springframework.web.multipart.MultipartFile file : images) {
            if (file.getSize() > 5 * 1024 * 1024) {
                throw new CustomException(400, "Bad Request", "BAD_REQUEST", "Image " + file.getOriginalFilename() + " exceeds 5MB");
            }
        }

        ReportDto report = reportService.createReport(userDetails.getId(), request, images);
        return new ResponseEntity<>(report, HttpStatus.CREATED);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ReportDto> updateReport(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @PathVariable String id,
            @RequestBody CreateReportRequest request) {
        return ResponseEntity.ok(reportService.updateReport(userDetails.getId(), id, request));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ReportDto> updateReportStatus(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @PathVariable String id,
            @Valid @RequestBody UpdateReportStatusRequest request) {
        return ResponseEntity.ok(reportService.updateReportStatus(userDetails.getId(), id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReport(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @PathVariable String id) {
        reportService.deleteReport(userDetails.getId(), id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/mine")
    public ResponseEntity<PaginatedResponse<ReportDto>> getMyReports(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(reportService.getMyReports(userDetails.getId(), page, size));
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        return ResponseEntity.ok(reportService.getStats());
    }

    @GetMapping("/map")
    public ResponseEntity<PaginatedResponse<ReportDto>> getMapReports(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) Double lat,
            @RequestParam(required = false) Double lng,
            @RequestParam(required = false) Double radiusKm
    ) {
        return ResponseEntity.ok(reportService.getMapReports(q, type, status, city, lat, lng, radiusKm));
    }

    @GetMapping(value = "/{id}/poster", produces = org.springframework.http.MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> getReportPoster(@PathVariable String id) {
        byte[] pdf = reportService.getReportPoster(id);
        return ResponseEntity.ok()
                .header(org.springframework.http.HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"tracenest-poster-" + id + ".pdf\"")
                .body(pdf);
    }
}

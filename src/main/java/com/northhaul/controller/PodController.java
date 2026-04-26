package com.northhaul.controller;

import com.northhaul.entity.ProofOfDelivery;
import com.northhaul.service.PodService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/pod")
@RequiredArgsConstructor
public class PodController {

    private final PodService podService;

    @PostMapping("/shipments/{shipmentId}")
    public ResponseEntity<ProofOfDelivery> uploadPod(
            @PathVariable Long shipmentId,
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "notes", required = false) String notes) {
        
        ProofOfDelivery pod = podService.uploadPod(shipmentId, file, notes);
        return ResponseEntity.ok(pod);
    }

    @GetMapping("/shipments/{shipmentId}")
    public ResponseEntity<List<ProofOfDelivery>> getShipmentPods(@PathVariable Long shipmentId) {
        return ResponseEntity.ok(podService.getShipmentPods(shipmentId));
    }

    @GetMapping("/download/{podId}")
    public ResponseEntity<Resource> downloadPodFile(@PathVariable Long podId) {
        // We need to fetch the POD again just to get the content-type, 
        // a slight inefficiency for simplicity here without rewriting service layer
        Resource resource = podService.loadFileAsResource(podId);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("application/octet-stream")) // generic binary
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }
}

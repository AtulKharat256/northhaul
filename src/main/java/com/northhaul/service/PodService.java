package com.northhaul.service;

import com.northhaul.entity.ProofOfDelivery;
import com.northhaul.entity.Shipment;
import com.northhaul.repository.ProofOfDeliveryRepository;
import com.northhaul.repository.ShipmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PodService {

    private final ProofOfDeliveryRepository podRepository;
    private final ShipmentRepository shipmentRepository;

    @Value("${app.upload.dir}")
    private String uploadDir;

    @Transactional
    public ProofOfDelivery uploadPod(Long shipmentId, MultipartFile file, String notes) {
        Shipment shipment = shipmentRepository.findById(shipmentId)
                .orElseThrow(() -> new RuntimeException("Shipment not found"));

        if (file.isEmpty()) {
            throw new RuntimeException("File is empty");
        }

        try {
            // Ensure directory exists
            Path uploadPath = Paths.get(uploadDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            // Clean original file name
            String originalName = StringUtils.cleanPath(file.getOriginalFilename());
            String extension = originalName.substring(originalName.lastIndexOf("."));
            
            // Generate unique filename: NH-2026...-pod-timestamp.jpg
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
            String fileName = shipment.getReferenceNo() + "-pod-" + timestamp + extension;

            // Copy file
            Path targetLocation = uploadPath.resolve(fileName);
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

            // Save metadata to DB
            ProofOfDelivery pod = ProofOfDelivery.builder()
                    .shipment(shipment)
                    .fileType(file.getContentType())
                    .originalFileName(originalName)
                    .filePath(targetLocation.toString())
                    .notes(notes)
                    .uploadedBy(1L) // Fake user ID until auth
                    .build();

            return podRepository.save(pod);

        } catch (IOException ex) {
            throw new RuntimeException("Could not store file", ex);
        }
    }

    public List<ProofOfDelivery> getShipmentPods(Long shipmentId) {
        return podRepository.findByShipmentId(shipmentId);
    }

    public Resource loadFileAsResource(Long podId) {
        try {
            ProofOfDelivery pod = podRepository.findById(podId)
                    .orElseThrow(() -> new RuntimeException("POD not found"));

            Path filePath = Paths.get(pod.getFilePath()).normalize();
            Resource resource = new UrlResource(filePath.toUri());
            
            if (resource.exists()) {
                return resource;
            } else {
                throw new RuntimeException("File not found");
            }
        } catch (MalformedURLException ex) {
            throw new RuntimeException("File not found", ex);
        }
    }
}

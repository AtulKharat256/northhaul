package com.northhaul.service;

import com.northhaul.entity.ProofOfDelivery;
import com.northhaul.entity.Shipment;
import com.northhaul.repository.ProofOfDeliveryRepository;
import com.northhaul.repository.ShipmentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("PodService Unit Tests")
class PodServiceTest {

    @Mock
    private ProofOfDeliveryRepository podRepository;

    @Mock
    private ShipmentRepository shipmentRepository;

    @InjectMocks
    private PodService podService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(podService, "uploadDir", "target/test_uploads");
    }

    @Test
    @DisplayName("TC-P01: uploadPod successfully saves file and metadata")
    void uploadPod_success() {
        Shipment shipment = Shipment.builder().id(1L).referenceNo("NH-0001").build();
        MultipartFile file = new MockMultipartFile("file", "test.jpg", "image/jpeg", "test image content".getBytes());

        when(shipmentRepository.findById(1L)).thenReturn(Optional.of(shipment));
        when(podRepository.save(any(ProofOfDelivery.class))).thenAnswer(i -> i.getArgument(0));

        ProofOfDelivery savedPod = podService.uploadPod(1L, file, "Signed document");

        assertThat(savedPod.getOriginalFileName()).isEqualTo("test.jpg");
        assertThat(savedPod.getFileType()).isEqualTo("image/jpeg");
        assertThat(savedPod.getNotes()).isEqualTo("Signed document");
        assertThat(savedPod.getFilePath()).contains("NH-0001-pod-");
    }

    @Test
    @DisplayName("TC-P02: uploadPod throws exception if shipment not found")
    void uploadPod_shipmentNotFound_throwsException() {
        MultipartFile file = new MockMultipartFile("file", "test.jpg", "image/jpeg", "content".getBytes());
        when(shipmentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> podService.uploadPod(99L, file, ""))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Shipment not found");
    }

    @Test
    @DisplayName("TC-P03: getShipmentPods returns list of PODs")
    void getShipmentPods_returnsList() {
        ProofOfDelivery pod = ProofOfDelivery.builder().id(10L).originalFileName("doc.pdf").build();
        when(podRepository.findByShipmentId(1L)).thenReturn(List.of(pod));

        List<ProofOfDelivery> result = podService.getShipmentPods(1L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getOriginalFileName()).isEqualTo("doc.pdf");
    }
}

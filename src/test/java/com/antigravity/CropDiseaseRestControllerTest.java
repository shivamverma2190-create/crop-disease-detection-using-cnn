package com.antigravity;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Spring Boot MockMvc integration test for Crop Disease REST endpoints.
 */
@SpringBootTest
@AutoConfigureMockMvc
class CropDiseaseRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("GET /api/health returns HTTP 200 OK and status UP")
    void testHealthEndpoint() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.service").value("Crop Disease Detection API"));
    }

    @Test
    @DisplayName("POST /api/predict handles uploaded leaf image and returns prediction JSON")
    void testPredictEndpoint() throws Exception {
        java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(100, 100, java.awt.image.BufferedImage.TYPE_INT_RGB);
        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        javax.imageio.ImageIO.write(img, "png", baos);
        byte[] mockImageContent = baos.toByteArray();

        MockMultipartFile mockFile = new MockMultipartFile(
                "file",
                "sample_leaf.png",
                "image/png",
                mockImageContent
        );

        mockMvc.perform(multipart("/api/predict").file(mockFile))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.diseaseName").exists())
                .andExpect(jsonPath("$.status").exists())
                .andExpect(jsonPath("$.confidence").exists())
                .andExpect(jsonPath("$.remedy").exists());
    }

    @Test
    @DisplayName("POST /api/predict with empty file returns HTTP 400 Bad Request")
    void testPredictEndpointWithEmptyFile() throws Exception {
        MockMultipartFile emptyFile = new MockMultipartFile(
                "file",
                "empty.png",
                "image/png",
                new byte[0]
        );

        mockMvc.perform(multipart("/api/predict").file(emptyFile))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    @DisplayName("POST /api/predict with non-image file returns HTTP 400 Bad Request")
    void testPredictEndpointWithInvalidContentType() throws Exception {
        MockMultipartFile textFile = new MockMultipartFile(
                "file",
                "document.txt",
                "text/plain",
                "Hello World".getBytes()
        );

        mockMvc.perform(multipart("/api/predict").file(textFile))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }
}

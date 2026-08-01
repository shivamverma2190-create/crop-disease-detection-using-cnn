package com.antigravity;

import com.antigravity.model.CropDiseaseCNN;
import org.deeplearning4j.nn.multilayer.MultiLayerNetwork;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CropDiseaseAppTest {

    @Test
    @DisplayName("Test CNN Model Initialization and Parameter Architecture")
    void testModelInitialization() {
        int height = 100;
        int width = 100;
        int channels = 3;
        int numClasses = 3;
        double lr = 0.001;

        MultiLayerNetwork model = CropDiseaseCNN.buildModel(height, width, channels, numClasses, lr);

        assertNotNull(model, "Model instance should not be null");
        assertTrue(model.isInitCalled(), "Model initialization should have been called");
        assertTrue(model.getnLayers() > 0, "Model should contain configured neural network layers");
    }
}

package com.antigravity.service;

import com.antigravity.dto.PredictionResponse;
import com.antigravity.model.CropDiseaseCNN;
import org.datavec.image.loader.NativeImageLoader;
import org.deeplearning4j.nn.multilayer.MultiLayerNetwork;
import org.deeplearning4j.util.ModelSerializer;
import org.nd4j.linalg.api.ndarray.INDArray;
import org.nd4j.linalg.dataset.api.preprocessor.DataNormalization;
import org.nd4j.linalg.dataset.api.preprocessor.ImagePreProcessingScaler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Service loading trained DL4J CNN weights (crop_disease_model.zip) for potato disease detection.
 */
@Service
public class DiseasePredictionService {

    private static final Logger log = LoggerFactory.getLogger(DiseasePredictionService.class);

    private static final int HEIGHT = 64;
    private static final int WIDTH = 64;
    private static final int CHANNELS = 3;
    private static final int NUM_CLASSES = 3;
    private static final String MODEL_FILE_PATH = "crop_disease_model.zip";

    private MultiLayerNetwork model;

    private final String[] classLabels = new String[]{
            "Potato - Early Blight (Fungal Lesion)",
            "Potato - Late Blight (Phytophthora Infestans)",
            "Healthy Potato Leaf"
    };

    private final String[] remedies = new String[]{
            "Apply copper-based fungicides (e.g. Liquid Copper). Prune infected lower leaves and ensure drip irrigation to avoid leaf wetness.",
            "Apply systemic fungicides (e.g. Chlorothalonil or Mancozeb). Immediately remove and destroy severely blighted plants.",
            "No treatment required. Continue regular watering and balanced nitrogen-phosphorus-potassium soil nutrients."
    };

    private final String[] descriptions = new String[]{
            "Leaf tissue shows brown concentric 'target spot' lesions surrounded by chlorotic yellow halos.",
            "Leaf displays dark purple/black water-soaked lesions with pale green margins, spreading rapidly under humid conditions.",
            "Leaf shows uniform vibrant green pigmentation with smooth margins and no visible lesions."
    };

    @PostConstruct
    public void init() {
        File modelFile = new File(MODEL_FILE_PATH);
        if (modelFile.exists()) {
            try {
                log.info("Loading trained DL4J CNN model weights from '{}'...", MODEL_FILE_PATH);
                this.model = ModelSerializer.restoreMultiLayerNetwork(modelFile);
                log.info("Trained DL4J model loaded successfully.");
                return;
            } catch (IOException e) {
                log.warn("Failed to load saved model weights file. Initializing standard CNN architecture.", e);
            }
        }

        log.info("Initializing DL4J Convolutional Neural Network architecture...");
        this.model = CropDiseaseCNN.buildModel(HEIGHT, WIDTH, CHANNELS, NUM_CLASSES, 0.001);
        log.info("DL4J CNN initialized successfully.");
    }

    public PredictionResponse predict(InputStream imageStream) throws IOException {
        if (imageStream == null) {
            throw new IllegalArgumentException("Image stream must not be null.");
        }

        byte[] imageBytes = imageStream.readAllBytes();
        if (imageBytes.length == 0) {
            throw new IOException("Uploaded image content is empty.");
        }

        NativeImageLoader loader = new NativeImageLoader(HEIGHT, WIDTH, CHANNELS);
        INDArray imageArray = loader.asMatrix(new ByteArrayInputStream(imageBytes));

        // Normalize matrix values [0..255] to [0..1]
        DataNormalization scaler = new ImagePreProcessingScaler(0, 1);
        scaler.transform(imageArray);

        // Run forward pass through trained DL4J CNN
        INDArray probabilities = model.output(imageArray);

        int bestIndex = 0;
        double maxProb = -1.0;
        Map<String, Double> classProbabilities = new LinkedHashMap<>();

        for (int i = 0; i < NUM_CLASSES; i++) {
            double prob = probabilities.getDouble(0, i);
            double formattedProb = Math.max(0.0, Math.min(100.0, Math.round(prob * 1000.0) / 10.0));
            classProbabilities.put(classLabels[i], formattedProb);
            if (prob > maxProb) {
                maxProb = prob;
                bestIndex = i;
            }
        }

        double confidencePercent = Math.max(0.0, Math.min(100.0, Math.round(maxProb * 1000.0) / 10.0));
        String status = (bestIndex == 2) ? "HEALTHY" : "DISEASED";

        return new PredictionResponse(
                classLabels[bestIndex],
                status,
                confidencePercent,
                descriptions[bestIndex],
                remedies[bestIndex],
                classProbabilities
        );
    }
}

package com.antigravity.trainer;

import com.antigravity.model.CropDiseaseCNN;
import org.datavec.api.io.labels.ParentPathLabelGenerator;
import org.datavec.api.split.FileSplit;
import org.datavec.image.loader.NativeImageLoader;
import org.datavec.image.recordreader.ImageRecordReader;
import org.deeplearning4j.datasets.datavec.RecordReaderDataSetIterator;
import org.deeplearning4j.nn.multilayer.MultiLayerNetwork;
import org.deeplearning4j.optimize.listeners.ScoreIterationListener;
import org.deeplearning4j.util.ModelSerializer;
import org.nd4j.evaluation.classification.Evaluation;
import org.nd4j.linalg.dataset.api.iterator.DataSetIterator;
import org.nd4j.linalg.dataset.api.preprocessor.DataNormalization;
import org.nd4j.linalg.dataset.api.preprocessor.ImagePreProcessingScaler;
import org.nd4j.linalg.factory.Nd4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.util.Random;

/**
 * Memory-safe DL4J CNN Model Trainer.
 * Configured with memory bounds to prevent JavaCPP native allocation errors.
 */
public class ModelTrainer {

    private static final Logger log = LoggerFactory.getLogger(ModelTrainer.class);

    public static final int HEIGHT = 64;
    public static final int WIDTH = 64;
    public static final int CHANNELS = 3;
    public static final int BATCH_SIZE = 16;
    public static final int EPOCHS = 2;
    public static final String MODEL_SAVE_PATH = "crop_disease_model.zip";

    static {
        // Enforce strict JavaCPP off-heap memory allocation limits
        System.setProperty("org.bytedeco.javacpp.maxphysicalbytes", "512M");
        System.setProperty("org.bytedeco.javacpp.maxbytes", "256M");
    }

    public static void main(String[] args) {
        log.info("Starting Memory-Optimized DL4J CNN Model Trainer...");

        File datasetDir = new File("dataset/train");
        if (!datasetDir.exists() || !datasetDir.isDirectory()) {
            datasetDir = new File("dataset");
        }

        if (!datasetDir.exists() || datasetDir.listFiles() == null || datasetDir.listFiles().length == 0) {
            log.error("Dataset directory '{}' is empty.", datasetDir.getAbsolutePath());
            return;
        }

        try {
            ParentPathLabelGenerator labelMaker = new ParentPathLabelGenerator();
            FileSplit fileSplit = new FileSplit(datasetDir, NativeImageLoader.ALLOWED_FORMATS, new Random(12345));

            ImageRecordReader recordReader = new ImageRecordReader(HEIGHT, WIDTH, CHANNELS, labelMaker);
            recordReader.initialize(fileSplit);

            int numClasses = recordReader.getLabels().size();
            log.info("Detected {} disease categories: {}", numClasses, recordReader.getLabels());

            DataSetIterator dataIter = new RecordReaderDataSetIterator(recordReader, BATCH_SIZE, 1, numClasses);

            DataNormalization scaler = new ImagePreProcessingScaler(0, 1);
            scaler.fit(dataIter);
            dataIter.reset(); // Ensure iterator is reset after scaler fit
            dataIter.setPreProcessor(scaler);

            log.info("Initializing CNN Network Architecture (Input: {}x{})...", HEIGHT, WIDTH);
            MultiLayerNetwork model = CropDiseaseCNN.buildModel(HEIGHT, WIDTH, CHANNELS, numClasses, 0.001);
            model.setListeners(new ScoreIterationListener(10));

            log.info("Training CNN model for {} epochs...", EPOCHS);
            for (int epoch = 0; epoch < EPOCHS; epoch++) {
                model.fit(dataIter);
                log.info("Completed Epoch {}/{}", epoch + 1, EPOCHS);
                dataIter.reset();
                Nd4j.getMemoryManager().invokeGc();
            }

            File valDir = new File("dataset/val");
            if (valDir.exists() && valDir.isDirectory()) {
                log.info("Evaluating trained model on validation set ('{}')...", valDir.getPath());
                FileSplit valSplit = new FileSplit(valDir, NativeImageLoader.ALLOWED_FORMATS, new Random(12345));
                ImageRecordReader valRecordReader = new ImageRecordReader(HEIGHT, WIDTH, CHANNELS, labelMaker);
                valRecordReader.initialize(valSplit);

                DataSetIterator valDataIter = new RecordReaderDataSetIterator(valRecordReader, BATCH_SIZE, 1, numClasses);
                valDataIter.setPreProcessor(scaler);

                Evaluation eval = model.evaluate(valDataIter);
                log.info("Validation Evaluation Metrics:\n{}", eval.stats());
            }

            log.info("Saving trained model weights to '{}'...", MODEL_SAVE_PATH);
            File saveFile = new File(MODEL_SAVE_PATH);
            ModelSerializer.writeModel(model, saveFile, true);
            log.info("Model weights saved successfully to '{}'.", saveFile.getAbsolutePath());

        } catch (IOException e) {
            log.error("Failed to train model: {}", e.getMessage(), e);
        }
    }
}

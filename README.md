# Crop Disease Detection using DL4J (Convolutional Neural Network)

A Java Maven application for crop disease detection utilizing DeepLearning4J (DL4J), ND4J native platform engine, and DataVec image processing pipelines.

## Project Specifications

- **Group ID**: `com.antigravity`
- **Artifact ID**: `CropDiseaseDetection`
- **Java Version**: 11
- **DeepLearning4J Version**: `1.0.0-M2.1`

## Project Structure

```
CropDiseaseDetection/
├── pom.xml
├── README.md
├── dataset/                    # Place crop disease images organized by label folders
│   ├── Healthy/
│   ├── Early_Blight/
│   └── Late_Blight/
└── src/
    ├── main/
    │   ├── java/
    │   │   └── com/
    │   │       └── antigravity/
    │   │           ├── CropDiseaseApp.java         # Main Application Entry Point
    │   │           └── model/
    │   │               └── CropDiseaseCNN.java     # CNN Neural Network Architecture
    │   └── resources/
    │       └── simplelogger.properties             # SLF4J logger configuration
    └── test/
        └── java/
            └── com/
                └── antigravity/
                    └── CropDiseaseAppTest.java     # Unit tests for CNN initialization
```

## Dependencies Included

- `deeplearning4j-core`: Deep learning neural network builder (CNNs, layers, activation functions, loss functions).
- `nd4j-native-platform`: Native CPU tensor acceleration engine for linear algebra computations.
- `datavec-api`: Data preprocessing & transformation pipeline.
- `datavec-data-image`: Image loading, normalization, scaling (`ImageRecordReader`).
- `slf4j-simple`: Logging implementation.

## How to Build & Run

### Prerequisites
- JDK 11 installed and configured (`java -version`)
- Apache Maven installed (`mvn -version`)

### 1. Compile the Project
```bash
mvn clean compile
```

### 2. Run Unit Tests
```bash
mvn test
```

### 3. Run Application
```bash
mvn exec:java
```

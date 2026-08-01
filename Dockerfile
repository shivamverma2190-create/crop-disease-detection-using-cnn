# AWS Deployment Dockerfile for Crop Disease Detection
FROM eclipse-temurin:11-jre

WORKDIR /app

# Copy built executable JAR and trained DL4J model weights
COPY target/CropDiseaseDetection-1.0-SNAPSHOT.jar app.jar
COPY crop_disease_model.zip crop_disease_model.zip

# Enforce JavaCPP memory allocation limits for ND4J native tensors
ENV JAVA_OPTS="-Xmx1g -Dorg.bytedeco.javacpp.maxphysicalbytes=512M"

EXPOSE 8081

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]

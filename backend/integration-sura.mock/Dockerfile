# Usa una imagen base de OpenJDK 21
FROM openjdk:21-jdk-slim

# Argumento para la ruta del JAR (ajustado para Gradle)
ARG JAR_FILE=build/libs/*.jar

# Copia el JAR construido a la imagen
COPY ${JAR_FILE} app.jar

# Define el comando para correr la aplicación
ENTRYPOINT ["java","-jar","/app.jar"]

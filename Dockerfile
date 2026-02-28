FROM maven:3.8.4-openjdk-17 AS build
WORKDIR /build
COPY src ./src
COPY pom.xml ./
RUN mvn clean package -DskipTests

FROM mcr.microsoft.com/playwright/java:latest

RUN apt-get update && apt-get install -y \
    wget \
    gnupg2 \
    xvfb \
    openbox \
    libpolkit-gobject-1-0 \
    net-tools \
    --no-install-recommends && \
    apt-get clean && rm -rf /var/lib/apt/lists/*

ENV DISPLAY=:99

WORKDIR /app
COPY --from=build /build/target/whatsapp-bot-solution*jar whatsapp-bot-solution.jar
COPY --from=build /build/src/main/resources/application.properties config/application.properties
COPY --from=build /build/src/main/resources/application-docker.properties config/application-docker.properties

EXPOSE 8080
CMD ["sh", "-c", "Xvfb :99 -screen 0 1920x1080x24 & openbox & java -jar whatsapp-bot-solution.jar --spring.profiles.active=docker"]

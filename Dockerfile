FROM mcr.microsoft.com/playwright/java:v1.56.0-noble

USER root

RUN apt-get update && apt-get install -y maven \
    && rm -rf /var/lib/apt/lists/*

WORKDIR /app

COPY pom.xml .

RUN mvn dependency:go-offline

COPY . .

CMD ["mvn", "clean", "test"]
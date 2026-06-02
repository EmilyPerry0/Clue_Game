FROM eclipse-temurin:17-jdk AS build
WORKDIR /build
COPY src/clueGame ./src/clueGame
RUN find src/clueGame -name "*.java" > sources.txt && \
    javac -d out @sources.txt

FROM eclipse-temurin:17-jre
RUN apt-get update && apt-get install -y --no-install-recommends \
        libfontconfig1 \
        libxrender1 \
        libxtst6 \
        libxi6 \
    && rm -rf /var/lib/apt/lists/*
WORKDIR /app
COPY --from=build /build/out ./out
COPY data ./data
CMD ["java", "-cp", "out", "clueGame.ClueGame"]

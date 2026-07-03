# Usamos la versión exacta que pediste sobre un sistema Ubuntu (jammy)
FROM maven:3.9.9-eclipse-temurin-21-jammy

WORKDIR /app

# Actualizamos repositorios base (Playwright instalará el resto luego)
RUN apt-get update && apt-get install -y \
    wget \
    curl \
    git \
    && rm -rf /var/lib/apt/lists/*
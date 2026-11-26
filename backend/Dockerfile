# ---------- Etapa 1: compila a API ----------
FROM gradle:8.7-jdk17 AS build
WORKDIR /app
COPY . .
RUN gradle installDist --no-daemon

# ---------- Etapa 2: imagem leve só para rodar ----------
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/build/install/mercado-lobo-backend /app
# Limita a memória da JVM (planos gratuitos têm pouca RAM)
ENV JAVA_OPTS="-Xmx300m"
# Banco SQLite no volume persistente montado em /data (configurado no Railway)
ENV DB_PATH=/data/mercadolobo.db
EXPOSE 8080
CMD ["/app/bin/mercado-lobo-backend"]

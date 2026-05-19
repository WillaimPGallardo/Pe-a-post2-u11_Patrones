#!/bin/bash
# ============================================================
# Script de ejecucion completa del laboratorio Post-Contenido 2
# Ejecutar desde la raiz del proyecto
# ============================================================

set -e

SONAR_TOKEN="${1:-TU_TOKEN_AQUI}"
SONAR_URL="http://localhost:9000"
PROJECT_KEY="envio-refactorizacion"

echo "================================================"
echo " Post-Contenido 2 — Unidad 11 UDES"
echo " Refactorizacion Avanzada y Clean Code Profundo"
echo "================================================"
echo ""

# 1. Ejecutar pruebas con cobertura JaCoCo
echo "[1/3] Ejecutando pruebas con JaCoCo..."
mvn clean verify -q
echo "      ✅ Pruebas pasadas con cobertura generada"
echo ""

# 2. Analisis SonarQube
echo "[2/3] Enviando analisis a SonarQube..."
mvn sonar:sonar \
  -Dsonar.projectKey=${PROJECT_KEY} \
  -Dsonar.host.url=${SONAR_URL} \
  -Dsonar.token=${SONAR_TOKEN} \
  -q
echo "      ✅ Analisis completado"
echo ""

# 3. Abrir dashboard
echo "[3/3] Dashboard disponible en:"
echo "      ${SONAR_URL}/dashboard?id=${PROJECT_KEY}"
echo ""
echo "================================================"
echo " Verificar en SonarQube:"
echo "   • CC calcularEnvio : 5 → 1"
echo "   • CC aprobarCredito: 6 → 2"
echo "   • Quality Gate     : Passed"
echo "   • Cobertura        : >= 80%"
echo "================================================"

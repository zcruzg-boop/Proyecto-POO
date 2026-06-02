#!/bin/bash

# 1. Crear y limpiar directorio para los binarios compilados
mkdir -p bin
rm -rf bin/*

# 2. Buscar TODOS los archivos .java dentro de src de manera automática
echo "⚙️  Buscando y compilando clases de Java..."
find src -name "*.java" > lista_fuentes.txt

# 3. Compilar todo el proyecto enlazando el JAR de la raíz
javac -cp "mysql-connector-j-9.7.0.jar:src:." -d bin @lista_fuentes.txt
rm -f lista_fuentes.txt

# 4. Ejecutar metiendo explícitamente el JAR en el classpath
echo "🚀 Arrancando Computech Repair..."
java -cp "mysql-connector-j-9.7.0.jar:bin:." Main

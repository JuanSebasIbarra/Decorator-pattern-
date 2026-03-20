#!/bin/bash

# Script de utilidad para compilar y ejecutar el sistema de torres defensivas
# Uso: ./run.sh [compile|run|web|clean|help]

set -e

PROJECT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
SRC_DIR="$PROJECT_DIR/src"
BIN_DIR="$PROJECT_DIR/bin"

# Colores para output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Funciones
print_header() {
    echo -e "\n${BLUE}╔════════════════════════════════════════╗${NC}"
    echo -e "${BLUE}║  🛡️  SISTEMA DE TORRES DEFENSIVAS      ║${NC}"
    echo -e "${BLUE}╚════════════════════════════════════════╝${NC}\n"
}

print_success() {
    echo -e "${GREEN}✅ $1${NC}"
}

print_error() {
    echo -e "${RED}❌ $1${NC}"
}

print_info() {
    echo -e "${YELLOW}ℹ️  $1${NC}"
}

compile() {
    echo -e "\n${BLUE}Compilando proyecto...${NC}"

    if [ ! -d "$BIN_DIR" ]; then
        mkdir -p "$BIN_DIR"
        print_info "Directorio bin creado"
    fi

    javac -d "$BIN_DIR" \
        "$SRC_DIR/model"/*.java \
        "$SRC_DIR/model/decorators"/*.java \
        "$SRC_DIR/controller"/*.java \
        "$SRC_DIR/server"/*.java \
        "$SRC_DIR/Main.java" 2>&1

    if [ $? -eq 0 ]; then
        print_success "Compilación exitosa"
    else
        print_error "Error en la compilación"
        exit 1
    fi
}

run_main() {
    echo -e "\n${BLUE}Ejecutando ejemplos en consola...${NC}\n"

    if [ ! -d "$BIN_DIR" ]; then
        print_error "Primero debes compilar (./run.sh compile)"
        exit 1
    fi

    cd "$BIN_DIR"
    java Main
    cd "$PROJECT_DIR"
}

run_web() {
    echo -e "\n${BLUE}Iniciando servidor web...${NC}"
    print_info "Asegúrate de que Main.java tenga descomentada la línea:"
    print_info "WebServer.main(new String[]{});"
    print_info ""
    print_info "Accede a: http://localhost:8080"

    if [ ! -d "$BIN_DIR" ]; then
        print_error "Primero debes compilar (./run.sh compile)"
        exit 1
    fi

    cd "$BIN_DIR"
    java Main
    cd "$PROJECT_DIR"
}

clean() {
    echo -e "\n${BLUE}Limpiando archivos compilados...${NC}"

    if [ -d "$BIN_DIR" ]; then
        rm -rf "$BIN_DIR"
        print_success "Directorio bin eliminado"
    else
        print_info "No hay archivos compilados que limpiar"
    fi
}

show_help() {
    cat << EOF
${BLUE}╔════════════════════════════════════════╗${NC}
${BLUE}║  🛡️  Sistema de Torres Defensivas     ║${NC}
${BLUE}╚════════════════════════════════════════╝${NC}

${GREEN}Uso:${NC} $0 [comando]

${GREEN}Comandos disponibles:${NC}

  ${YELLOW}compile${NC}     Compilar el proyecto
  ${YELLOW}run${NC}         Ejecutar ejemplos en consola
  ${YELLOW}web${NC}         Iniciar servidor web (puerto 8080)
  ${YELLOW}clean${NC}       Limpiar archivos compilados
  ${YELLOW}help${NC}        Mostrar esta ayuda

${GREEN}Ejemplos:${NC}

  $0 compile           # Compilar
  $0 run               # Ejecutar consola
  $0 web               # Servidor web
  $0 clean             # Limpiar

${GREEN}Flujo típico:${NC}

  1. $0 compile
  2. $0 run                # Para ejemplos en consola
     O
     $0 web                # Para interfaz web

EOF
}

# Main
main() {
    case "${1:-help}" in
        compile)
            print_header
            compile
            ;;
        run)
            print_header
            compile
            run_main
            ;;
        web)
            print_header
            compile
            run_web
            ;;
        clean)
            print_header
            clean
            ;;
        help|*)
            show_help
            ;;
    esac
}

main "$@"


#!/bin/bash

# Script de Setup para Social Network
# Este script automatiza a instalação e configuração inicial do projeto

set -e  # Parar em caso de erro

# Cores para output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Função para log colorido
log() {
    echo -e "${GREEN}[INFO]${NC} $1"
}

warn() {
    echo -e "${YELLOW}[WARN]${NC} $1"
}

error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

info() {
    echo -e "${BLUE}[SETUP]${NC} $1"
}

# Banner
echo -e "${BLUE}"
echo "╔════════════════════════════════════════╗"
echo "║         SOCIAL NETWORK SETUP          ║"
echo "║     Configuração Automática v1.0      ║"
echo "╚════════════════════════════════════════╝"
echo -e "${NC}"

# Verificar pré-requisitos
info "Verificando pré-requisitos..."

# Java
if command -v java &> /dev/null; then
    JAVA_VERSION=$(java -version 2>&1 | head -n1 | awk -F '"' '{print $2}' | cut -d'.' -f1)
    if [ "$JAVA_VERSION" -ge 21 ]; then
        log "✓ Java $JAVA_VERSION encontrado"
    else
        error "✗ Java 21 ou superior é necessário. Versão atual: $JAVA_VERSION"
        exit 1
    fi
else
    error "✗ Java não encontrado. Instale Java 21 ou superior"
    exit 1
fi

# Node.js
if command -v node &> /dev/null; then
    NODE_VERSION=$(node -v | sed 's/v//' | cut -d'.' -f1)
    if [ "$NODE_VERSION" -ge 18 ]; then
        log "✓ Node.js v$(node -v) encontrado"
    else
        error "✗ Node.js 18 ou superior é necessário. Versão atual: v$(node -v)"
        exit 1
    fi
else
    error "✗ Node.js não encontrado. Instale Node.js 18 ou superior"
    exit 1
fi

# Docker
if command -v docker &> /dev/null; then
    log "✓ Docker $(docker --version | awk '{print $3}' | sed 's/,//') encontrado"
else
    warn "✗ Docker não encontrado. Você precisará configurar PostgreSQL e Redis manualmente"
fi

# Docker Compose
if command -v docker-compose &> /dev/null; then
    log "✓ Docker Compose $(docker-compose --version | awk '{print $3}' | sed 's/,//') encontrado"
else
    warn "✗ Docker Compose não encontrado"
fi

# Maven (opcional)
if command -v mvn &> /dev/null; then
    log "✓ Maven $(mvn --version | head -n1 | awk '{print $3}') encontrado"
else
    log "✓ Maven não encontrado, usando wrapper incluído"
fi

echo ""
info "Iniciando configuração do projeto..."

# Configurar Backend
info "1. Configurando Backend..."
cd social-network-backend

# Criar diretório de uploads se não existir
if [ ! -d "uploads" ]; then
    mkdir -p uploads
    log "Diretório uploads criado"
fi

# Iniciar serviços Docker se disponível
if command -v docker-compose &> /dev/null; then
    info "Iniciando PostgreSQL e Redis com Docker..."
    docker-compose up -d postgres redis
    
    info "Aguardando serviços iniciarem..."
    sleep 10
    
    # Verificar se PostgreSQL está rodando
    if docker-compose ps postgres | grep -q "Up"; then
        log "✓ PostgreSQL iniciado com sucesso"
    else
        warn "⚠ PostgreSQL pode não ter iniciado corretamente"
    fi
    
    # Verificar se Redis está rodando
    if docker-compose ps redis | grep -q "Up"; then
        log "✓ Redis iniciado com sucesso"
    else
        warn "⚠ Redis pode não ter iniciado corretamente"
    fi
else
    warn "Docker não disponível. Configure PostgreSQL e Redis manualmente:"
    echo "  - PostgreSQL: localhost:5432"
    echo "  - Database: social_network"
    echo "  - User: social_user"
    echo "  - Password: social_password"
    echo ""
    echo "  - Redis: localhost:6379"
    echo "  - Password: redis_password"
fi

# Voltar para raiz e configurar Frontend
cd ..
info "2. Configurando Frontend..."
cd social-network-frontend

# Instalar dependências do frontend
info "Instalando dependências do React..."
npm install
log "✓ Dependências do frontend instaladas"

# Voltar para raiz
cd ..

echo ""
info "Configuração concluída!"
echo -e "${GREEN}"
echo "╔════════════════════════════════════════╗"
echo "║            SETUP COMPLETO              ║"
echo "╚════════════════════════════════════════╝"
echo -e "${NC}"

echo ""
info "Para iniciar o projeto, execute:"
echo ""
echo -e "${YELLOW}# Terminal 1 - Backend:${NC}"
echo "cd social-network-backend"
echo "./mvnw spring-boot:run"
echo ""
echo -e "${YELLOW}# Terminal 2 - Frontend:${NC}"
echo "cd social-network-frontend"
echo "npm start"
echo ""
echo -e "${BLUE}Acesso:${NC}"
echo "• Frontend: http://localhost:3000"
echo "• Backend:  http://localhost:8081"
echo "• pgAdmin:  http://localhost:8080 (admin@social.com / admin123)"
echo ""
log "🎉 Projeto pronto para uso!"
#!/bin/bash

# Social Network Database Management Script
# Este script facilita o gerenciamento dos containers da aplicação

set -e

# Cores para output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[0;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Função para imprimir mensagens coloridas
print_message() {
    local color=$1
    local message=$2
    echo -e "${color}${message}${NC}"
}

# Função para verificar se o Docker está rodando
check_docker() {
    if ! docker info > /dev/null 2>&1; then
        print_message $RED "❌ Docker não está rodando. Por favor, inicie o Docker Desktop."
        exit 1
    fi
    print_message $GREEN "✅ Docker está rodando"
}

# Função para iniciar os containers
start_containers() {
    print_message $BLUE "🚀 Iniciando containers da Social Network..."
    
    # Construir e iniciar os containers
    docker-compose up -d
    
    print_message $GREEN "✅ Containers iniciados com sucesso!"
    print_message $YELLOW "📊 Status dos serviços:"
    docker-compose ps
    
    print_message $BLUE "🔗 Links úteis:"
    echo "  📁 pgAdmin: http://localhost:8080"
    echo "     Email: admin@social.com"
    echo "     Senha: admin123"
    echo ""
    echo "  🐘 PostgreSQL: localhost:5432"
    echo "     Database: social_network"
    echo "     User: social_user"
    echo "     Password: social_password"
    echo ""
    echo "  🔴 Redis: localhost:6379"
    echo "     Password: redis_password"
    
    # Aguardar containers ficarem saudáveis
    print_message $YELLOW "⏳ Aguardando containers ficarem prontos..."
    sleep 10
    
    # Verificar status dos containers
    check_health
}

# Função para parar os containers
stop_containers() {
    print_message $YELLOW "🛑 Parando containers..."
    docker-compose down
    print_message $GREEN "✅ Containers parados"
}

# Função para limpar todos os dados (CUIDADO!)
reset_data() {
    print_message $RED "⚠️  ATENÇÃO: Isso vai apagar TODOS os dados!"
    read -p "Tem certeza? Digite 'CONFIRMO' para continuar: " confirmation
    
    if [ "$confirmation" = "CONFIRMO" ]; then
        print_message $YELLOW "🗑️  Removendo containers e volumes..."
        docker-compose down -v --remove-orphans
        docker volume prune -f
        print_message $GREEN "✅ Dados removidos"
    else
        print_message $BLUE "ℹ️  Operação cancelada"
    fi
}

# Função para verificar saúde dos containers
check_health() {
    print_message $BLUE "🏥 Verificando saúde dos containers..."
    
    # Verificar PostgreSQL
    if docker-compose exec -T postgres pg_isready -U social_user -d social_network; then
        print_message $GREEN "✅ PostgreSQL está saudável"
    else
        print_message $RED "❌ PostgreSQL não está respondendo"
    fi
    
    # Verificar Redis
    if docker-compose exec -T redis redis-cli -a redis_password ping | grep -q "PONG"; then
        print_message $GREEN "✅ Redis está saudável"
    else
        print_message $RED "❌ Redis não está respondendo"
    fi
}

# Função para mostrar logs
show_logs() {
    local service=$1
    if [ -z "$service" ]; then
        print_message $BLUE "📋 Mostrando logs de todos os serviços..."
        docker-compose logs -f
    else
        print_message $BLUE "📋 Mostrando logs do serviço: $service"
        docker-compose logs -f $service
    fi
}

# Função para conectar ao PostgreSQL
connect_db() {
    print_message $BLUE "🐘 Conectando ao PostgreSQL..."
    docker-compose exec postgres psql -U social_user -d social_network
}

# Função para conectar ao Redis
connect_redis() {
    print_message $BLUE "🔴 Conectando ao Redis..."
    docker-compose exec redis redis-cli -a redis_password
}

# Função para backup do banco
backup_db() {
    local timestamp=$(date +"%Y%m%d_%H%M%S")
    local backup_file="backup_social_network_${timestamp}.sql"
    
    print_message $BLUE "💾 Criando backup do banco de dados..."
    docker-compose exec -T postgres pg_dump -U social_user -d social_network > $backup_file
    print_message $GREEN "✅ Backup criado: $backup_file"
}

# Função para restaurar backup
restore_db() {
    local backup_file=$1
    if [ -z "$backup_file" ]; then
        print_message $RED "❌ Especifique o arquivo de backup"
        echo "Uso: $0 restore <arquivo_backup.sql>"
        exit 1
    fi
    
    if [ ! -f "$backup_file" ]; then
        print_message $RED "❌ Arquivo de backup não encontrado: $backup_file"
        exit 1
    fi
    
    print_message $YELLOW "📥 Restaurando backup: $backup_file"
    docker-compose exec -T postgres psql -U social_user -d social_network < $backup_file
    print_message $GREEN "✅ Backup restaurado com sucesso"
}

# Função para mostrar estatísticas
show_stats() {
    print_message $BLUE "📊 Estatísticas dos containers:"
    docker stats --no-stream --format "table {{.Container}}\t{{.CPUPerc}}\t{{.MemUsage}}\t{{.NetIO}}\t{{.BlockIO}}"
}

# Função de ajuda
show_help() {
    echo "Social Network Database Management Script"
    echo ""
    echo "Uso: $0 [comando]"
    echo ""
    echo "Comandos disponíveis:"
    echo "  start       - Iniciar todos os containers"
    echo "  stop        - Parar todos os containers"  
    echo "  restart     - Reiniciar todos os containers"
    echo "  status      - Mostrar status dos containers"
    echo "  logs [srv]  - Mostrar logs (opcionalmente de um serviço específico)"
    echo "  health      - Verificar saúde dos serviços"
    echo "  db          - Conectar ao PostgreSQL"
    echo "  redis       - Conectar ao Redis"
    echo "  backup      - Fazer backup do banco de dados"
    echo "  restore     - Restaurar backup do banco"
    echo "  stats       - Mostrar estatísticas dos containers"
    echo "  reset       - APAGAR todos os dados (CUIDADO!)"
    echo "  help        - Mostrar esta ajuda"
    echo ""
    echo "Exemplos:"
    echo "  $0 start"
    echo "  $0 logs postgres"
    echo "  $0 backup"
    echo "  $0 restore backup_social_network_20231108_143022.sql"
}

# Main script
case "$1" in
    start)
        check_docker
        start_containers
        ;;
    stop)
        stop_containers
        ;;
    restart)
        check_docker
        stop_containers
        start_containers
        ;;
    status)
        docker-compose ps
        ;;
    logs)
        show_logs $2
        ;;
    health)
        check_health
        ;;
    db)
        connect_db
        ;;
    redis)
        connect_redis
        ;;
    backup)
        backup_db
        ;;
    restore)
        restore_db $2
        ;;
    stats)
        show_stats
        ;;
    reset)
        reset_data
        ;;
    help|--help|-h)
        show_help
        ;;
    *)
        if [ -z "$1" ]; then
            show_help
        else
            print_message $RED "❌ Comando desconhecido: $1"
            show_help
            exit 1
        fi
        ;;
esac
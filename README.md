# Social Network - Rede Social Completa

## Instalação e Execução

### Opção 1: Execução com Docker (Recomendada)

1. **Inicie os serviços de infraestrutura:**
```bash
cd social-network-backend
docker-compose up -d postgres redis
```

2. **Aguarde os serviços iniciarem (30-60 segundos):**
```bash
docker-compose logs -f postgres redis
```

3. **Execute o backend:**
```bash
# No diretório social-network-backend
./mvnw spring-boot:run
# ou se tiver Maven instalado:
mvn spring-boot:run
```

4. **Execute o frontend:**
```bash
# Em outro terminal, no diretório social-network-frontend
cd ../social-network-frontend
npm install
npm start
```

5. **Acesse a aplicação:**
   - **Frontend**: http://localhost:3000
   - **Backend API**: http://localhost:8081
   - **pgAdmin**: http://localhost:8080 (admin@social.com / admin123)

### Opção 2: Execução Manual

Se preferir não usar Docker para PostgreSQL e Redis:

1. **Instale PostgreSQL e Redis localmente**

2. **Configure o banco PostgreSQL:**
```sql
-- Conecte ao PostgreSQL e execute:
CREATE DATABASE social_network;
CREATE USER social_user WITH PASSWORD 'social_password';
GRANT ALL PRIVILEGES ON DATABASE social_network TO social_user;
```

3. **Inicie o Redis:**
```bash
redis-server
```

4. **Execute backend e frontend** conforme passos 4-6 da Opção 1

## Configuração do Banco de Dados

### Configurações Automáticas

O projeto está configurado para:
- **Criação automática das tabelas** via JPA/Hibernate
- **Configuração de conexão** via `application.properties`
- **Inicialização via Docker** com scripts SQL

### Configurações Manuais (se necessário)

Se precisar alterar as configurações do banco, edite:

**Backend** - `social-network-backend/src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/social_network
spring.datasource.username=social_user
spring.datasource.password=social_password
```

**Docker** - `social-network-backend/docker-compose.yml`:
```yaml
environment:
  POSTGRES_DB: social_network
  POSTGRES_USER: social_user
  POSTGRES_PASSWORD: social_password
```
## API Endpoints

### Autenticação
- `POST /api/auth/register` - Registro de usuário
- `POST /api/auth/login` - Login de usuário

### Posts
- `GET /api/posts/feed` - Feed de posts do usuário
- `POST /api/posts` - Criar novo post
- `POST /api/posts/{id}/like` - Curtir/descurtir post

### Amizades
- `GET /api/friendship/requests` - Pedidos de amizade
- `POST /api/friendship/request/{userId}` - Enviar pedido
- `POST /api/friendship/accept/{requestId}` - Aceitar pedido
- `GET /api/friendship/friends` - Lista de amigos

### Chat
- `GET /api/chat/history/{friendId}` - Histórico de mensagens
- `WebSocket /ws` - Conexão em tempo real

### Uploads
- `POST /api/uploads` - Upload de arquivos
- `GET /api/uploads/{filename}` - Servir arquivos

## Funcionalidades

### Implementadas
- [x] Registro e login de usuários
- [x] Autenticação JWT
- [x] Criação e visualização de posts
- [x] Upload e exibição de imagens
- [x] Sistema de amizades completo
- [x] Chat em tempo real
- [x] Notificações WebSocket
- [x] Feed personalizado
- [x] Interface responsiva
- [x] Cache Redis para performance
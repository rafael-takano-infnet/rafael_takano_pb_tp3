# Locadora de Filmes - CRUD System

Sistema CRUD completo para gerenciamento de filmes em uma locadora, com backend Spring Boot e frontend Vue.js.

## Tecnologias

- **Backend:** Spring Boot 3.2, Spring Data JPA, H2 Database, Bean Validation
- **Frontend:** Vue.js 3, Vite, Tailwind CSS v4
- **Testes:** JUnit 5, Mockito, JaCoCo (85%+), Selenium WebDriver

## Como Executar

### Backend

```bash
cd backend
mvn spring-boot:run
```

O backend inicia em http://localhost:8080. O console do H2 está disponível em http://localhost:8080/h2-console.

### Frontend

```bash
cd frontend
npm install
npm run dev
```

O frontend inicia em http://localhost:5173.

## API Endpoints

| Método | Endpoint          | Descrição           |
|--------|-------------------|---------------------|
| GET    | /api/filmes       | Listar todos        |
| GET    | /api/filmes/{id}  | Buscar por ID       |
| POST   | /api/filmes       | Criar filme         |
| PUT    | /api/filmes/{id}  | Atualizar filme     |
| DELETE | /api/filmes/{id}  | Excluir filme       |

## Testes

### Testes unitários e de integração

```bash
cd backend
mvn verify
```

O relatório de cobertura JaCoCo é gerado em `backend/target/site/jacoco/index.html`.

### Testes Selenium (requer backend e frontend rodando)

```bash
cd backend
mvn test -Dtest="br.com.locadora.selenium.FilmeCrudSeleniumTest"
```

## Estrutura do Projeto

```
backend/    - API REST Spring Boot com H2
frontend/   - SPA Vue.js com Tailwind CSS
```

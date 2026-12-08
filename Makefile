.DEFAULT_GOAL := help

GRADLE := ./gradlew
APP_URL := http://localhost:8080

DB_HOST ?= localhost
DB_PORT ?= 5432
DB_NAME ?= consignado_db
DB_USER ?= admin
DB_PASSWORD ?= admin123
MICROCKS_MOCK_BASE_URL ?= http://localhost:8585/rest/Hiperban+CLT+API/1.1.0

# Variáveis repassadas ao plugin Flyway via environment (o build.gradle lê DB_*).
FLYWAY_ENV = DB_HOST=$(DB_HOST) DB_PORT=$(DB_PORT) DB_NAME=$(DB_NAME) \
	DB_USER=$(DB_USER) DB_PASSWORD=$(DB_PASSWORD)
BASELINE_VERSION ?= 1

.PHONY: help
help:
	@echo "Comandos disponiveis:"
	@echo "  make run          Inicia a API com o perfil padrao (PostgreSQL)"
	@echo "  make run-dev      Inicia a API explicitamente com o perfil default"
	@echo "  make mock-up      Inicia Microcks e importa o contrato Hiperban"
	@echo "  make run-mock     Inicia a API usando o mock local da Hiperban"
	@echo "  make mock-down    Para o Microcks local"
	@echo "  make docker-up    Sobe API, PostgreSQL e Microcks em containers"
	@echo "  make docker-down  Para API e PostgreSQL em containers"
	@echo "  make docker-build Gera a imagem Docker da API"
	@echo "                  (API_HOST_PORT=8082 para escolher outra porta)"
	@echo "  make run-prod     Inicia a API com PostgreSQL"
	@echo "  make test         Executa os testes"
	@echo "  make test-filter  Executa testes filtrados (TEST=NomeDaClasse)"
	@echo "  make build        Compila e gera o JAR"
	@echo "  make check        Executa verificacoes do build"
	@echo "  make clean        Remove os artefatos de build"
	@echo "  make rebuild      Limpa e gera o build completo"
	@echo "  make jar          Gera o JAR da aplicacao"
	@echo "  make dependencies Lista as dependencias"
	@echo "  make health       Consulta o health check da API"
	@echo "  make info         Exibe informacoes do projeto"
	@echo ""
	@echo "Flyway (usa DB_HOST/DB_PORT/DB_NAME/DB_USER/DB_PASSWORD):"
	@echo "  make flyway-info      Mostra o estado das migrations"
	@echo "  make flyway-migrate   Aplica as migrations pendentes"
	@echo "  make flyway-validate  Valida migrations aplicadas x disponiveis"
	@echo "  make flyway-repair    Remove falhas e realinha checksums"
	@echo "  make flyway-baseline  Cria o baseline (BASELINE_VERSION=$(BASELINE_VERSION))"
	@echo "  make flyway-clean     Apaga o schema (exige CONFIRM=yes)"

.PHONY: run
run:
	$(GRADLE) bootRun --args='$(ARGS)'

.PHONY: run-dev
run-dev:
	$(GRADLE) bootRun --args='$(ARGS) --spring.profiles.active=default'

.PHONY: mock-up
mock-up:
	@mkdir -p build
	@sed \
		-e 's/^  title: Hiperban — API Pública Consignado CLT$$/  title: Hiperban CLT API/' \
		-e 's/^  version: v1\.1 · set\/2026$$/  version: 1.1.0/' \
		src/main/resources/openapi/hiperban-clt-v1.1.yaml > build/hiperban-clt-microcks.yaml
	docker compose up -d microcks
	@ready=0; \
	for attempt in $$(seq 1 60); do \
		if curl --fail --silent http://localhost:8585/api/keycloak/config >/dev/null; then \
			ready=1; \
			break; \
		fi; \
		sleep 2; \
	done; \
	if [ $$ready -ne 1 ]; then \
		echo "Microcks did not become ready at http://localhost:8585" >&2; \
		exit 1; \
	fi; \
	docker compose run --rm microcks-import

.PHONY: run-mock
run-mock: mock-up
	HIPERBAN_BASE_URL='$(MICROCKS_MOCK_BASE_URL)' HIPERBAN_API_KEY=local-mock \
	$(GRADLE) bootRun --args='--spring.profiles.active=default $(ARGS)'

.PHONY: mock-down
mock-down:
	docker compose stop microcks

.PHONY: docker-build
docker-build:
	docker build -t api-consig-clt:local .

.PHONY: docker-up
docker-up: mock-up
	API_HOST_PORT=$(API_HOST_PORT) docker compose up -d --build api

.PHONY: docker-down
docker-down:
	docker compose stop api postgres

.PHONY: run-prod
run-prod:
	DB_HOST=$(DB_HOST) DB_PORT=$(DB_PORT) DB_NAME=$(DB_NAME) \
	DB_USER=$(DB_USER) DB_PASSWORD=$(DB_PASSWORD) \
	$(GRADLE) bootRun --args='--spring.profiles.active=prod $(ARGS)'

.PHONY: test
test:
	$(GRADLE) test

.PHONY: test-filter
test-filter:
	@if [ -z "$(TEST)" ]; then echo "Informe TEST=NomeDaClasse ou TEST=NomeDoMetodo"; exit 2; fi
	$(GRADLE) test --tests '$(TEST)'

.PHONY: build
build:
	$(GRADLE) build

.PHONY: check
check:
	$(GRADLE) check

.PHONY: clean
clean:
	$(GRADLE) clean

.PHONY: rebuild
rebuild:
	$(GRADLE) clean build

.PHONY: jar
jar:
	$(GRADLE) bootJar

.PHONY: dependencies
dependencies:
	$(GRADLE) dependencies

.PHONY: health
health:
	curl --fail --silent --show-error $(APP_URL)/actuator/health
	@echo

.PHONY: info
info:
	@printf 'Projeto: api-consig-clt\nJava: 21\nGradle: wrapper\nURL: %s\n' "$(APP_URL)"

# ---------------------------------------------------------------------------
# Flyway — utilitários de migração
# ---------------------------------------------------------------------------

.PHONY: flyway-info
flyway-info:
	$(FLYWAY_ENV) $(GRADLE) flywayInfo

.PHONY: flyway-migrate
flyway-migrate:
	$(FLYWAY_ENV) $(GRADLE) flywayMigrate

.PHONY: flyway-validate
flyway-validate:
	$(FLYWAY_ENV) $(GRADLE) flywayValidate

.PHONY: flyway-repair
flyway-repair:
	$(FLYWAY_ENV) $(GRADLE) flywayRepair

.PHONY: flyway-baseline
flyway-baseline:
	$(FLYWAY_ENV) $(GRADLE) flywayBaseline -PbaselineVersion=$(BASELINE_VERSION)

.PHONY: flyway-clean
flyway-clean:
	@if [ "$(CONFIRM)" != "yes" ]; then \
		echo "flyway-clean apaga TODOS os objetos do schema '$(DB_NAME)'."; \
		echo "Confirme com: make flyway-clean CONFIRM=yes"; \
		exit 2; \
	fi
	$(FLYWAY_ENV) $(GRADLE) flywayClean -PallowClean=true
.PHONY: dev scale monitoring scale-monitoring down logs status build rebuild clean

dev:
	docker compose up -d

scale:
	docker compose -f docker-compose.yml -f docker-compose.scale.yml up -d

monitoring:
	docker compose -f docker-compose.yml -f docker-compose.override.yml -f docker-compose.monitoring.yml up -d

scale-monitoring:
	docker compose -f docker-compose.yml -f docker-compose.scale.yml -f docker-compose.monitoring.yml -f docker-compose.scale.monitoring.yml up -d

down:
	docker compose -f docker-compose.yml -f docker-compose.override.yml -f docker-compose.scale.yml -f docker-compose.monitoring.yml -f docker-compose.scale.monitoring.yml down

logs:
	docker compose logs -f

status:
	docker compose ps

build:
	docker compose build

rebuild:
	docker compose build --no-cache

clean:
	docker compose -f docker-compose.yml -f docker-compose.override.yml -f docker-compose.scale.yml -f docker-compose.monitoring.yml -f docker-compose.scale.monitoring.yml down -v

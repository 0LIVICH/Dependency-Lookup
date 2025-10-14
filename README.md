# CRUD Servlet App

Простой In-Memory CRUD-сервер на сервлетах с потокобезопасным репозиторием.

## Сборка

```bash
mvn -B -DskipTests package
```

## Запуск (WebApp Runner)

```bash
java -jar target/dependency/webapp-runner.jar target/crud-servlet.war
```

- Базовый URL: 
- REST:  и 

## Примеры curl

- Получить все:
```bash
curl http://localhost:8080/api/posts
```
- Создать:
```bash
curl -X POST -H 'Content-Type: application/json' -d '{id:0,content:hello}' http://localhost:8080/api/posts
```
- Обновить:
```bash
curl -X POST -H 'Content-Type: application/json' -d '{id:1,content:updated}' http://localhost:8080/api/posts
```
- Удалить:
```bash
curl -X DELETE http://localhost:8080/api/posts/1
```

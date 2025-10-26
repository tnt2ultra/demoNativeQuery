curl -X POST http://localhost:8080/api/items -H "Content-Type: application/json" -d '{"id": 4, "name": "Date"}'

rem POST /api/items/by-name?name=Orange

curl -X POST http://localhost:8080/api/items/by-name-body \
  -H "Content-Type: application/json" \
  -d '{"name": "Mango"}'

curl -X POST "http://localhost:8080/api/items/by-name?name=Pineapple"

curl -X POST http://localhost:8080/api/items/by-name-body \
  -H "Content-Type: application/json" \
  -d '{"name": "Mango"}'


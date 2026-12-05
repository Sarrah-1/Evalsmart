# EvalSmart – Sprints 1 & 2

## Lancer
```bash
cp .env.example .env      # puis modifier les secrets
docker compose up --build
```
Gateway : http://localhost:8080

## Tester l'authentification
```bash
curl -X POST localhost:8080/api/auth/register -H 'Content-Type: application/json' \
  -d '{"email":"prof@ecole.ma","password":"Motdepasse123","fullName":"Prof Test","role":"TEACHER"}'
curl -X POST localhost:8080/api/auth/login -H 'Content-Type: application/json' \
  -d '{"email":"prof@ecole.ma","password":"Motdepasse123"}'
curl localhost:8080/api/auth/me -H "Authorization: Bearer <token>"
```
## Tests
`cd services/identity-service && mvn test`

## Sprint 3 (à faire)
Reprendre la structure d'identity-service pour assessment / submission / feedback (migrations Flyway déjà prêtes),
valider le JWT avec le même `JWT_SECRET` (JwtService + JwtAuthFilter) et ajouter OpenFeign entre submission et assessment.
Voir docs/conception.md.

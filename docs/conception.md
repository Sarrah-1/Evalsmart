# EvalSmart – Conception (Sprint 1)

## Architecture
```mermaid
flowchart LR
  W[React web] --> G[Spring Cloud Gateway :8080]
  M[Mobile] --> G
  G --> I[identity-service :8081]
  G --> A[assessment-service :8082]
  G --> S[submission-service :8083]
  G --> F[feedback-service :8084]
  S -- OpenFeign --> A
  F -- OpenFeign --> S
  S -. événement AttemptCorrected (RabbitMQ, optionnel) .-> F
  I --- DI[(identity_db)]
  A --- DA[(assessment_db)]
  S --- DS[(submission_db)]
  F --- DF[(feedback_db)]
```

## Diagramme de classes
```mermaid
classDiagram
  class User {UUID id; String email; String passwordHash; String fullName; Role role}
  class Question {UUID id; UUID authorId; String category; int difficulty; String objective; QuestionType type; String statement}
  class Choice {UUID id; String label; boolean correct}
  class Quiz {UUID id; UUID authorId; String title; int durationMinutes; Instant availableFrom; Instant availableUntil; int maxAttempts; QuizStatus status}
  class QuizQuestion {int position; double points}
  class Attempt {UUID id; UUID quizId; UUID studentId; int attemptNumber; AttemptStatus status; Double score; String idempotencyKey}
  class Answer {UUID id; UUID questionId; List selectedChoiceIds; String openText; Double pointsAwarded; CorrectionStatus status}
  class Rubric {UUID id; String title}
  class RubricCriterion {String label; double maxPoints}
  class Feedback {UUID id; UUID attemptId; UUID questionId; String comment}
  class Resource {UUID id; String title; String url; String competency}
  Question "1" *-- "2..*" Choice
  Quiz "1" *-- "*" QuizQuestion
  QuizQuestion "*" --> "1" Question
  Attempt "1" *-- "*" Answer
  Rubric "1" *-- "*" RubricCriterion
  Feedback "*" --> "0..1" Resource
```
Les liens entre services (quizId, studentId, questionId…) sont de simples UUID : **aucune clé étrangère inter-bases**.

## Règles métier clés
| Règle | Où |
|---|---|
| Fenêtre de disponibilité et nb max de tentatives vérifiés côté serveur | submission-service |
| Tentative soumise = immuable (statut SUBMITTED/CORRECTED) | submission-service |
| Idempotence : `Idempotency-Key` unique + unique(quiz, étudiant, n°) | submission-service |
| Bonnes réponses jamais envoyées avant clôture (DTO étudiant ≠ DTO enseignant) | assessment-service |
| Question ouverte → PENDING jusqu'à validation enseignant | submission-service |
| Score QCM multiple : points × (bonnes cochées − mauvaises cochées) / nb bonnes, plancher 0 | submission-service |

## Backlog Sprints 1-2
1. Inscription / connexion / JWT / rôles (identity) ✔ squelette fourni
2. CRUD banque de questions (assessment)
3. Création et publication d'un quiz (assessment)
4. Passage d'un quiz + correction auto (submission)
5. Feedback par question (feedback)
6. Statistiques enseignant

## Matrice services / bases
| Service | Base | Tables |
|---|---|---|
| identity | identity_db | users |
| assessment | assessment_db | questions, choices, quizzes, quiz_questions |
| submission | submission_db | attempts, answers |
| feedback | feedback_db | rubrics, rubric_criteria, feedbacks, resources |

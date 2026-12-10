package com.example.knowledge_bank_backend.assessment.controller;
import com.example.knowledge_bank_backend.assessment.service.AssessmentService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
@RestController
@RequestMapping("/api")
public class AssessmentController {
 private final AssessmentService service;
 public AssessmentController(AssessmentService service){this.service=service;}
 @PostMapping("/workspaces/{workspaceId}/quizzes") @ResponseStatus(HttpStatus.CREATED)
 public Object createQuiz(@PathVariable long workspaceId,@RequestBody Map<String,Object>b){return service.createQuiz(workspaceId,b);}
 @GetMapping("/workspaces/{workspaceId}/quizzes") public Object quizzes(@PathVariable long workspaceId){return service.quizzes(workspaceId);}
 @GetMapping("/quizzes/{quizId}") public Object quiz(@PathVariable long quizId){return service.quiz(quizId);}
 @PutMapping("/quizzes/{quizId}") public Object updateQuiz(@PathVariable long quizId,@RequestBody Map<String,Object>b){return service.updateQuiz(quizId,b);}
 @PostMapping("/quizzes/{quizId}/questions") @ResponseStatus(HttpStatus.CREATED)
 public Object addQuestion(@PathVariable long quizId,@RequestBody Map<String,Object>b){return service.addQuestion(quizId,b);}
 @GetMapping("/quizzes/{quizId}/questions") public Object questions(@PathVariable long quizId){return service.questions(quizId);}
 @PostMapping("/quizzes/{quizId}/attempts") @ResponseStatus(HttpStatus.CREATED)
 public Object startAttempt(@PathVariable long quizId,@RequestBody Map<String,Object>b){return service.startAttempt(quizId,b);}
 @PostMapping("/quiz-attempts/{attemptId}/submit") public Object submit(@PathVariable long attemptId,@RequestBody Map<String,Object>b){return service.submit(attemptId,b);}
 @GetMapping("/users/{userId}/quiz-attempts") public Object attempts(@PathVariable long userId){return service.attempts(userId);}
 @PostMapping("/workspaces/{workspaceId}/flashcard-decks") @ResponseStatus(HttpStatus.CREATED)
 public Object createDeck(@PathVariable long workspaceId,@RequestBody Map<String,Object>b){return service.createDeck(workspaceId,b);}
 @GetMapping("/workspaces/{workspaceId}/flashcard-decks") public Object decks(@PathVariable long workspaceId){return service.decks(workspaceId);}
 @PostMapping("/flashcard-decks/{deckId}/cards") @ResponseStatus(HttpStatus.CREATED)
 public Object addCard(@PathVariable long deckId,@RequestBody Map<String,Object>b){return service.addCard(deckId,b);}
 @GetMapping("/flashcard-decks/{deckId}/cards") public Object cards(@PathVariable long deckId){return service.cards(deckId);}
 @GetMapping("/users/{userId}/flashcards/due") public Object due(@PathVariable long userId){return service.due(userId);}
 @PostMapping("/flashcards/{cardId}/review") public Object review(@PathVariable long cardId,@RequestBody Map<String,Object>b){return service.review(cardId,b);}
}

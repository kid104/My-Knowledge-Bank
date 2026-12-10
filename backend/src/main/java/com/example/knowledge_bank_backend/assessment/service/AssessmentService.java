package com.example.knowledge_bank_backend.assessment.service;
import org.springframework.jdbc.core.JdbcTemplate;
import com.example.knowledge_bank_backend.common.exception.ConflictException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
@Service
public class AssessmentService {
 private final JdbcTemplate jdbc;
 public AssessmentService(JdbcTemplate jdbc){this.jdbc=jdbc;}
 private String s(Map<String,Object>b,String k,String d){Object v=b.get(k);return v==null?d:v.toString();}
 private long n(Map<String,Object>b,String k,long d){Object v=b.get(k);return v==null?d:Long.parseLong(v.toString());}
 private Map<String,Object> one(String q,Object...a){return jdbc.queryForMap(q,a);}
 private List<Map<String,Object>> many(String q,Object...a){return jdbc.queryForList(q,a);}
 public Map<String,Object> createQuiz(long w,Map<String,Object>b){jdbc.update("INSERT INTO quizzes(workspace_id,lesson_id,title,description,passing_score,time_limit_minutes,quiz_status,created_by_user_id) VALUES(?,?,?,?,?,?,?,?)",w,b.get("lessonId"),s(b,"title","Untitled quiz"),b.get("description"),b.getOrDefault("passingScore",70),b.get("timeLimitMinutes"),s(b,"quizStatus","DRAFT"),n(b,"createdByUserId",1));return one("SELECT * FROM quizzes WHERE quiz_id=LAST_INSERT_ID()");}
 public List<Map<String,Object>> quizzes(long w){return many("SELECT * FROM quizzes WHERE workspace_id=? ORDER BY created_at DESC",w);}
 public Map<String,Object> quiz(long id){return one("SELECT * FROM quizzes WHERE quiz_id=?",id);}
 public Map<String,Object> updateQuiz(long id,Map<String,Object>b){jdbc.update("UPDATE quizzes SET title=?,description=?,passing_score=?,time_limit_minutes=?,quiz_status=? WHERE quiz_id=?",s(b,"title","Untitled quiz"),b.get("description"),b.getOrDefault("passingScore",70),b.get("timeLimitMinutes"),s(b,"quizStatus","DRAFT"),id);return quiz(id);}
 @Transactional public Map<String,Object> addQuestion(long quiz,Map<String,Object>b){
  jdbc.update("INSERT INTO quiz_questions(quiz_id,question_text,question_type,points,sequence_order,explanation) VALUES(?,?,?,?,?,?)",quiz,s(b,"questionText",""),s(b,"questionType","SINGLE_CHOICE"),b.getOrDefault("points",1),n(b,"sequenceOrder",1),b.get("explanation"));
  long q=jdbc.queryForObject("SELECT LAST_INSERT_ID()",Long.class);Object raw=b.get("options");
  if(raw instanceof List<?> opts){int i=1;for(Object x:opts){Map<?,?> o=(Map<?,?>)x;jdbc.update("INSERT INTO quiz_options(question_id,option_text,is_correct,sequence_order) VALUES(?,?,?,?)",q,o.get("optionText"),(o.containsKey("correct")?o.get("correct"):Boolean.FALSE),(o.containsKey("sequenceOrder")?o.get("sequenceOrder"):i++));}}
  return one("SELECT * FROM quiz_questions WHERE question_id=?",q);
 }
 public List<Map<String,Object>> questions(long quiz){List<Map<String,Object>> qs=many("SELECT * FROM quiz_questions WHERE quiz_id=? ORDER BY sequence_order",quiz);for(Map<String,Object>q:qs)q.put("options",many("SELECT option_id,option_text,sequence_order FROM quiz_options WHERE question_id=? ORDER BY sequence_order",q.get("question_id")));return qs;}
 @Transactional public Map<String,Object> startAttempt(long quiz,Map<String,Object>b){
  long user=n(b,"userId",1);Integer num=jdbc.queryForObject("SELECT COALESCE(MAX(attempt_number),0)+1 FROM quiz_attempts WHERE quiz_id=? AND user_id=?",Integer.class,quiz,user);
  jdbc.update("INSERT INTO quiz_attempts(quiz_id,user_id,attempt_number) VALUES(?,?,?)",quiz,user,num);
  return one("SELECT * FROM quiz_attempts WHERE attempt_id=LAST_INSERT_ID()");
 }
 @Transactional public Map<String,Object> submit(long attempt,Map<String,Object>b){
  Map<String,Object>a=one("SELECT * FROM quiz_attempts WHERE attempt_id=?",attempt);
  if(!"IN_PROGRESS".equals(a.get("attempt_status")))throw new ConflictException("Attempt has already been submitted");
  Object raw=b.get("answers");if(raw instanceof List<?> answers){for(Object x:answers){Map<?,?> ans=(Map<?,?>)x;long q=Long.parseLong(ans.get("questionId").toString());
    Integer belongs=jdbc.queryForObject("SELECT COUNT(*) FROM quiz_questions WHERE question_id=? AND quiz_id=?",Integer.class,q,a.get("quiz_id"));
    if(belongs==null || belongs==0) throw new IllegalArgumentException("Question does not belong to this quiz.");
    Object selected=ans.get("selectedOptionIds");String answerText=ans.get("answerText")==null?null:ans.get("answerText").toString();
    List<Long> selectedIds=new ArrayList<>();if(selected instanceof List<?> l)for(Object v:l)selectedIds.add(Long.parseLong(v.toString()));
    List<Long> correct=jdbc.query("SELECT option_id FROM quiz_options WHERE question_id=? AND is_correct=1",(rs,i)->rs.getLong(1),q);
    boolean isCorrect=!correct.isEmpty()&&new HashSet<>(correct).equals(new HashSet<>(selectedIds));
    double points=jdbc.queryForObject("SELECT points FROM quiz_questions WHERE question_id=?",Double.class,q);
    double awarded=isCorrect?points:0;
    jdbc.update("INSERT INTO quiz_answers(attempt_id,question_id,selected_option_ids,answer_text,is_correct,awarded_points) VALUES(?,?,?,?,?,?) ON DUPLICATE KEY UPDATE selected_option_ids=VALUES(selected_option_ids),answer_text=VALUES(answer_text),is_correct=VALUES(is_correct),awarded_points=VALUES(awarded_points)",attempt,q,selectedIds.toString(),answerText,isCorrect,awarded);
  }}
  Double score=jdbc.queryForObject("SELECT COALESCE(SUM(awarded_points),0) FROM quiz_answers WHERE attempt_id=?",Double.class,attempt);
  Double max=jdbc.queryForObject("SELECT COALESCE(SUM(points),0) FROM quiz_questions WHERE quiz_id=?",Double.class,a.get("quiz_id"));
  Double pct=max==0?0:score*100.0/max;
  Double passing=jdbc.queryForObject("SELECT passing_score FROM quizzes WHERE quiz_id=?",Double.class,a.get("quiz_id"));
  boolean passed=pct>=passing;
  jdbc.update("UPDATE quiz_attempts SET submitted_at=NOW(6),score=?,max_score=?,percentage=?,passed=?,attempt_status='SUBMITTED' WHERE attempt_id=?",score,max,pct,passed,attempt);
  return one("SELECT * FROM quiz_attempts WHERE attempt_id=?",attempt);
 }
 public List<Map<String,Object>> attempts(long user){return many("SELECT qa.*,q.title AS quiz_title FROM quiz_attempts qa JOIN quizzes q ON q.quiz_id=qa.quiz_id WHERE qa.user_id=? ORDER BY qa.started_at DESC",user);}
 public Map<String,Object> createDeck(long w,Map<String,Object>b){jdbc.update("INSERT INTO flashcard_decks(workspace_id,title,description,created_by_user_id) VALUES(?,?,?,?)",w,s(b,"title","Untitled deck"),b.get("description"),n(b,"createdByUserId",1));return one("SELECT * FROM flashcard_decks WHERE deck_id=LAST_INSERT_ID()");}
 public List<Map<String,Object>> decks(long w){return many("SELECT * FROM flashcard_decks WHERE workspace_id=? AND archived_at IS NULL ORDER BY updated_at DESC",w);}
 public Map<String,Object> addCard(long deck,Map<String,Object>b){jdbc.update("INSERT INTO flashcards(deck_id,front_text,back_text,sequence_order) VALUES(?,?,?,?)",deck,s(b,"frontText",""),s(b,"backText",""),n(b,"sequenceOrder",1));return one("SELECT * FROM flashcards WHERE flashcard_id=LAST_INSERT_ID()");}
 public List<Map<String,Object>> cards(long deck){return many("SELECT * FROM flashcards WHERE deck_id=? ORDER BY sequence_order",deck);}
 public List<Map<String,Object>> due(long user){return many("SELECT f.*,d.title AS deck_title,fs.due_at,fs.interval_days,fs.repetitions FROM flashcards f JOIN flashcard_decks d ON d.deck_id=f.deck_id LEFT JOIN flashcard_schedules fs ON fs.flashcard_id=f.flashcard_id AND fs.user_id=? WHERE fs.schedule_id IS NULL OR fs.due_at<=NOW(6) ORDER BY fs.due_at",user);}
 @Transactional public Map<String,Object> review(long card,Map<String,Object>b){
  long user=n(b,"userId",1);String rating=s(b,"rating","GOOD");
  jdbc.update("INSERT INTO flashcard_reviews(flashcard_id,user_id,rating,response_time_ms) VALUES(?,?,?,?)",card,user,rating,b.get("responseTimeMs"));
  jdbc.update("INSERT INTO daily_activity(workspace_id,user_id,activity_date,cards_reviewed) SELECT d.workspace_id,?,CURDATE(),1 FROM flashcards f JOIN flashcard_decks d ON d.deck_id=f.deck_id WHERE f.flashcard_id=? ON DUPLICATE KEY UPDATE cards_reviewed=cards_reviewed+1",user,card);
  Map<String,Object> prev=jdbc.query("SELECT * FROM flashcard_schedules WHERE flashcard_id=? AND user_id=?",(rs)->rs.next()?Map.of("interval",rs.getInt("interval_days"),"ease",rs.getDouble("ease_factor"),"reps",rs.getInt("repetitions")):null,card,user);
  int reps=prev==null?0:(int)prev.get("reps");int interval=prev==null?0:(int)prev.get("interval");double ease=prev==null?2.5:(double)prev.get("ease");
  if("AGAIN".equals(rating)){reps=0;interval=1;ease=Math.max(1.3,ease-0.2);}
  else {reps++;if("HARD".equals(rating)){interval=Math.max(1,(int)Math.ceil(Math.max(1,interval)*1.2));ease=Math.max(1.3,ease-0.15);}else if("EASY".equals(rating)){interval=reps==1?4:Math.max(1,(int)Math.ceil(Math.max(1,interval)*ease*1.3));ease+=0.15;}else{interval=reps==1?1:reps==2?3:Math.max(1,(int)Math.ceil(Math.max(1,interval)*ease));}}
  jdbc.update("INSERT INTO flashcard_schedules(flashcard_id,user_id,due_at,interval_days,ease_factor,repetitions) VALUES(?,?,DATE_ADD(NOW(6),INTERVAL ? DAY),?,?,?) ON DUPLICATE KEY UPDATE due_at=VALUES(due_at),interval_days=VALUES(interval_days),ease_factor=VALUES(ease_factor),repetitions=VALUES(repetitions)",card,user,interval, ease,reps);
  return one("SELECT * FROM flashcard_schedules WHERE flashcard_id=? AND user_id=?",card,user);
 }
}

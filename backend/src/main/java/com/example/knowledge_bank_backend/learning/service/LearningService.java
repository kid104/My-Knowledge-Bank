package com.example.knowledge_bank_backend.learning.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service
public class LearningService {
    private final JdbcTemplate jdbc;
    public LearningService(JdbcTemplate jdbc) { this.jdbc = jdbc; }
    private long n(Map<String,Object> b,String k,long d) { Object v=b.get(k); return v==null?d:Long.parseLong(v.toString()); }
    private String s(Map<String,Object>b,String k,String d){Object v=b.get(k);return v==null?d:v.toString();}
    private Map<String,Object> one(String sql,Object... args){return jdbc.queryForMap(sql,args);}
    private List<Map<String,Object>> many(String sql,Object... args){return jdbc.queryForList(sql,args);}
    private void exists(String sql,Object...args){if(jdbc.queryForObject(sql,Integer.class,args)==0) throw new NoSuchElementException("Resource not found");}
    public Map<String,Object> createPath(long w,Map<String,Object>b){
      jdbc.update("INSERT INTO learning_paths(workspace_id,title,description,difficulty_level,estimated_minutes,path_status,created_by_user_id) VALUES(?,?,?,?,?,?,?)",w,s(b,"title","Untitled path"),b.get("description"),s(b,"difficultyLevel","BEGINNER"),b.get("estimatedMinutes"),s(b,"pathStatus","DRAFT"),n(b,"createdByUserId",1));
      return one("SELECT * FROM learning_paths WHERE path_id=LAST_INSERT_ID()");
    }
    public List<Map<String,Object>> paths(long w){return many("SELECT * FROM learning_paths WHERE workspace_id=? AND archived_at IS NULL ORDER BY updated_at DESC",w);}
    public Map<String,Object> path(long w,long id){return one("SELECT * FROM learning_paths WHERE workspace_id=? AND path_id=? AND archived_at IS NULL",w,id);}
    public Map<String,Object> updatePath(long w,long id,Map<String,Object>b){exists("SELECT COUNT(*) FROM learning_paths WHERE workspace_id=? AND path_id=? AND archived_at IS NULL",w,id);jdbc.update("UPDATE learning_paths SET title=?,description=?,difficulty_level=?,estimated_minutes=?,path_status=? WHERE path_id=?",s(b,"title","Untitled path"),b.get("description"),s(b,"difficultyLevel","BEGINNER"),b.get("estimatedMinutes"),s(b,"pathStatus","DRAFT"),id);return path(w,id);}
    public void archivePath(long w,long id){jdbc.update("UPDATE learning_paths SET archived_at=NOW(6),path_status='ARCHIVED' WHERE workspace_id=? AND path_id=?",w,id);}
    public Map<String,Object> createLesson(long w,Map<String,Object>b){jdbc.update("INSERT INTO lessons(workspace_id,title,description,estimated_minutes,lesson_status,created_by_user_id) VALUES(?,?,?,?,?,?)",w,s(b,"title","Untitled lesson"),b.get("description"),b.get("estimatedMinutes"),s(b,"lessonStatus","DRAFT"),n(b,"createdByUserId",1));return one("SELECT * FROM lessons WHERE lesson_id=LAST_INSERT_ID()");}
    public List<Map<String,Object>> lessons(long w){return many("SELECT * FROM lessons WHERE workspace_id=? AND archived_at IS NULL ORDER BY updated_at DESC",w);}
    public Map<String,Object> lesson(long w,long id){return one("SELECT * FROM lessons WHERE workspace_id=? AND lesson_id=? AND archived_at IS NULL",w,id);}
    public Map<String,Object> updateLesson(long w,long id,Map<String,Object>b){exists("SELECT COUNT(*) FROM lessons WHERE workspace_id=? AND lesson_id=? AND archived_at IS NULL",w,id);jdbc.update("UPDATE lessons SET title=?,description=?,estimated_minutes=?,lesson_status=? WHERE lesson_id=?",s(b,"title","Untitled lesson"),b.get("description"),b.get("estimatedMinutes"),s(b,"lessonStatus","DRAFT"),id);return lesson(w,id);}
    public void archiveLesson(long w,long id){jdbc.update("UPDATE lessons SET archived_at=NOW(6),lesson_status='ARCHIVED' WHERE workspace_id=? AND lesson_id=?",w,id);}
    @Transactional public List<Map<String,Object>> setPathLessons(long pathId,Map<String,Object>b){
      exists("SELECT COUNT(*) FROM learning_paths WHERE path_id=? AND archived_at IS NULL",pathId);jdbc.update("DELETE FROM learning_path_lessons WHERE path_id=?",pathId);
      Object raw=b.get("lessons"); if(raw instanceof List<?> list){int order=1;for(Object o:list){Map<?,?> m=(Map<?,?>)o;long lessonId=Long.parseLong(m.get("lessonId").toString());
        exists("SELECT COUNT(*) FROM learning_paths p JOIN lessons l ON l.workspace_id=p.workspace_id WHERE p.path_id=? AND l.lesson_id=?",pathId,lessonId);
        jdbc.update("INSERT INTO learning_path_lessons(path_id,lesson_id,sequence_order,is_required) VALUES(?,?,?,?)",pathId,lessonId,m.get("sequenceOrder")==null?order:Integer.parseInt(m.get("sequenceOrder").toString()),m.get("required")==null?true:Boolean.parseBoolean(m.get("required").toString()));order++;}}
      return pathLessons(pathId);
    }
    public List<Map<String,Object>> pathLessons(long id){return many("SELECT l.*,pl.sequence_order,pl.is_required FROM learning_path_lessons pl JOIN lessons l ON l.lesson_id=pl.lesson_id WHERE pl.path_id=? ORDER BY pl.sequence_order",id);}
    public Map<String,Object> addBlock(long id,Map<String,Object>b){jdbc.update("INSERT INTO lesson_content_blocks(lesson_id,block_type,title,content_text,content_json,sequence_order) VALUES(?,?,?,?,?,?)",id,s(b,"blockType","TEXT"),b.get("title"),b.get("contentText"),b.get("contentJson"),n(b,"sequenceOrder",1));return one("SELECT * FROM lesson_content_blocks WHERE block_id=LAST_INSERT_ID()");}
    public List<Map<String,Object>> blocks(long id){return many("SELECT * FROM lesson_content_blocks WHERE lesson_id=? ORDER BY sequence_order",id);}
    public Map<String,Object> updateBlock(long lesson,long block,Map<String,Object>b){exists("SELECT COUNT(*) FROM lesson_content_blocks WHERE lesson_id=? AND block_id=?",lesson,block);jdbc.update("UPDATE lesson_content_blocks SET block_type=?,title=?,content_text=?,content_json=?,sequence_order=? WHERE block_id=?",s(b,"blockType","TEXT"),b.get("title"),b.get("contentText"),b.get("contentJson"),n(b,"sequenceOrder",1),block);return one("SELECT * FROM lesson_content_blocks WHERE block_id=?",block);}
    public void deleteBlock(long lesson,long block){jdbc.update("DELETE FROM lesson_content_blocks WHERE lesson_id=? AND block_id=?",lesson,block);}
    @Transactional
    public Map<String,Object> updateProgress(long lesson,long user,Map<String,Object>b){
      exists("SELECT COUNT(*) FROM lessons WHERE lesson_id=?",lesson);
      String requestedStatus=s(b,"progressStatus","IN_PROGRESS").toUpperCase();
      Map<String,Object> previous=jdbc.query("SELECT progress_status FROM lesson_progress WHERE lesson_id=? AND user_id=?",
          rs->rs.next()?Map.of("status",rs.getString("progress_status")):null,lesson,user);
      boolean newlyCompleted="COMPLETED".equals(requestedStatus) &&
          (previous==null || !"COMPLETED".equals(previous.get("status")));
      jdbc.update("INSERT INTO lesson_progress(lesson_id,user_id,progress_status,progress_percent,started_at,completed_at,last_position) VALUES(?,?,?,?,IF(?='NOT_STARTED',NULL,NOW(6)),IF(?='COMPLETED',NOW(6),NULL),?) ON DUPLICATE KEY UPDATE progress_status=VALUES(progress_status),progress_percent=VALUES(progress_percent),started_at=COALESCE(lesson_progress.started_at,VALUES(started_at)),completed_at=IF(VALUES(progress_status)='COMPLETED',COALESCE(lesson_progress.completed_at,VALUES(completed_at)),NULL),last_position=VALUES(last_position)",
      lesson,user,requestedStatus,b.getOrDefault("progressPercent",0),requestedStatus,requestedStatus,n(b,"lastPosition",0));
      if(newlyCompleted){
        jdbc.update("INSERT INTO daily_activity(workspace_id,user_id,activity_date,lessons_completed) SELECT workspace_id,?,CURDATE(),1 FROM lessons WHERE lesson_id=? ON DUPLICATE KEY UPDATE lessons_completed=lessons_completed+1",user,lesson);
      }
      return one("SELECT * FROM lesson_progress WHERE lesson_id=? AND user_id=?",lesson,user);
    }
    public List<Map<String,Object>> progress(long user){return many("SELECT lp.*,l.title AS lesson_title FROM lesson_progress lp JOIN lessons l ON l.lesson_id=lp.lesson_id WHERE lp.user_id=? ORDER BY lp.updated_at DESC",user);}
    @Transactional
    public void setLessonItems(long lesson,Map<String,Object>b){
      Object raw=b.get("itemIds");
      if(raw!=null && !(raw instanceof List<?>)) throw new IllegalArgumentException("itemIds must be an array.");
      if(raw instanceof List<?> ids){
        for(Object id:ids){
          long itemId=Long.parseLong(id.toString());
          exists("SELECT COUNT(*) FROM lessons l JOIN knowledge_items k ON k.workspace_id=l.workspace_id WHERE l.lesson_id=? AND k.item_id=? AND k.is_archived=FALSE",lesson,itemId);
        }
      }
      jdbc.update("DELETE FROM lesson_knowledge_items WHERE lesson_id=?",lesson);
      if(raw instanceof List<?> ids){int i=1;for(Object id:ids)jdbc.update("INSERT INTO lesson_knowledge_items(lesson_id,item_id,sequence_order) VALUES(?,?,?)",lesson,Long.parseLong(id.toString()),i++);}
    }
    public List<Map<String,Object>> lessonItems(long lesson){return many("SELECT ki.*,lki.sequence_order FROM lesson_knowledge_items lki JOIN knowledge_items ki ON ki.item_id=lki.item_id WHERE lki.lesson_id=? ORDER BY lki.sequence_order",lesson);}
}

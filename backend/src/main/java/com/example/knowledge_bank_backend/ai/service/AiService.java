package com.example.knowledge_bank_backend.ai.service;

import org.springframework.jdbc.core.JdbcTemplate;
import com.example.knowledge_bank_backend.common.exception.ConflictException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service
public class AiService {
    private final JdbcTemplate jdbc; private final OllamaAiProvider ollama;
    public AiService(JdbcTemplate jdbc, OllamaAiProvider ollama) { this.jdbc=jdbc; this.ollama=ollama; }
    public Map<String,Object> generate(long workspaceId, Map<String,Object> body) {
        long userId = number(body,"userId"); String type = str(body,"generationType","SUMMARY").toUpperCase();
        String prompt = str(body,"prompt", ""); String input = str(body,"inputText", "");
        if (prompt.isBlank() && input.isBlank()) throw new IllegalArgumentException("Provide prompt or inputText.");
        String provider = str(body,"provider","OLLAMA").toUpperCase();
        if (!provider.equals("OLLAMA")) throw new IllegalArgumentException("Only OLLAMA is enabled in this prototype.");
        String model = str(body,"model",ollama.defaultModel());
        long started=System.currentTimeMillis();
        long id = insertGeneration(workspaceId,userId,type,prompt,input,provider,model);
        try {
            String instruction = "You are the private study assistant for a personal knowledge bank. " +
                "Return useful, well-structured Markdown. Do not claim facts unsupported by the supplied material. " +
                "Task: " + type + "\nUser instructions: " + prompt + "\nSource material:\n" + input;
            String output=ollama.generate(instruction,model);
            String title = str(body,"title", type.replace('_',' ') + " result");
            jdbc.update("UPDATE ai_generations SET generated_title=?, generated_content=?, status='PENDING' WHERE generation_id=?",title,output,id);
            jdbc.update("INSERT INTO ai_usage_logs(workspace_id,user_id,provider,model_name,operation,input_characters,output_characters,duration_ms,succeeded) VALUES(?,?,?,?,?,?,?,?,1)",workspaceId,userId,provider,model,type,input.length()+prompt.length(),output.length(),System.currentTimeMillis()-started);
            return getGeneration(id);
        } catch (Exception ex) {
            jdbc.update("UPDATE ai_generations SET status='FAILED', error_message=? WHERE generation_id=?",safe(ex.getMessage()),id);
            jdbc.update("INSERT INTO ai_usage_logs(workspace_id,user_id,provider,model_name,operation,input_characters,output_characters,duration_ms,succeeded) VALUES(?,?,?,?,?,?,0,?,0)",workspaceId,userId,provider,model,type,input.length()+prompt.length(),System.currentTimeMillis()-started);
            throw new IllegalStateException("AI generation failed. Confirm Ollama is running and the selected model is installed. Details: "+safe(ex.getMessage()),ex);
        }
    }

    public Map<String,Object> createConversation(long workspaceId, Map<String,Object> body) {
        long userId = number(body, "userId");
        String title = str(body, "title", "New conversation");
        jdbc.update("INSERT INTO ai_conversations(workspace_id,user_id,title) VALUES(?,?,?)",
                workspaceId, userId, title);
        Long id = jdbc.queryForObject("SELECT LAST_INSERT_ID()", Long.class);
        return jdbc.queryForMap("SELECT * FROM ai_conversations WHERE conversation_id=?", id);
    }

    public List<Map<String,Object>> conversations(long workspaceId, long userId) {
        return jdbc.queryForList("SELECT conversation_id,workspace_id,user_id,title,is_archived,created_at,updated_at " +
                "FROM ai_conversations WHERE workspace_id=? AND user_id=? ORDER BY updated_at DESC",
                workspaceId, userId);
    }

    public List<Map<String,Object>> messages(long conversationId, long userId) {
        requireConversation(conversationId, userId);
        return jdbc.queryForList("SELECT message_id,conversation_id,role,message_text,created_at " +
                "FROM ai_messages WHERE conversation_id=? ORDER BY message_id", conversationId);
    }

    @Transactional
    public Map<String,Object> sendMessage(long conversationId, Map<String,Object> body) {
        long userId = number(body, "userId");
        String message = str(body, "message", "").trim();
        if (message.isBlank()) throw new IllegalArgumentException("message is required.");
        Map<String,Object> conversation = requireConversation(conversationId, userId);
        jdbc.update("INSERT INTO ai_messages(conversation_id,role,message_text) VALUES(?,'USER',?)",
                conversationId, message);

        List<Map<String,Object>> history = jdbc.queryForList(
                "SELECT role,message_text FROM ai_messages WHERE conversation_id=? ORDER BY message_id DESC LIMIT 20",
                conversationId);
        Collections.reverse(history);
        StringBuilder prompt = new StringBuilder(
                "You are a helpful assistant inside a personal knowledge bank. " +
                "Answer accurately, explain concepts clearly, and use Markdown when helpful.\n\n");
        for (Map<String,Object> entry : history) {
            prompt.append(entry.get("role")).append(": ").append(entry.get("message_text")).append("\n");
        }

        String response = ollama.generate(prompt.toString(), ollama.defaultModel());
        jdbc.update("INSERT INTO ai_messages(conversation_id,role,message_text) VALUES(?,'ASSISTANT',?)",
                conversationId, response);
        jdbc.update("UPDATE ai_conversations SET updated_at=CURRENT_TIMESTAMP(6) WHERE conversation_id=?",
                conversationId);
        Map<String,Object> result = new LinkedHashMap<>();
        result.put("conversationId", conversationId);
        result.put("workspaceId", conversation.get("workspace_id"));
        result.put("userMessage", message);
        result.put("assistantMessage", response);
        return result;
    }

    private Map<String,Object> requireConversation(long conversationId, long userId) {
        List<Map<String,Object>> rows = jdbc.queryForList(
                "SELECT * FROM ai_conversations WHERE conversation_id=? AND user_id=? AND is_archived=0",
                conversationId, userId);
        if (rows.isEmpty()) throw new NoSuchElementException("Conversation not found.");
        return rows.get(0);
    }

    private long insertGeneration(long w,long u,String t,String p,String i,String provider,String model){
        jdbc.update("INSERT INTO ai_generations(workspace_id,user_id,generation_type,prompt_text,input_text,provider,model_name,status) VALUES(?,?,?,?,?,?,?,'PENDING')",w,u,t,p,i,provider,model);
        return jdbc.queryForObject("SELECT LAST_INSERT_ID()",Long.class);
    }
    public List<Map<String,Object>> list(long workspaceId){return jdbc.queryForList("SELECT generation_id,workspace_id,user_id,generation_type,provider,model_name,status,generated_title,generated_content,error_message,approved_item_id,created_at,updated_at FROM ai_generations WHERE workspace_id=? ORDER BY generation_id DESC",workspaceId);}
    public Map<String,Object> getGeneration(long id){return jdbc.queryForMap("SELECT * FROM ai_generations WHERE generation_id=?",id);}
    @Transactional public Map<String,Object> approve(long id, Map<String,Object> body){
        Map<String,Object> g=getGeneration(id); if(!"PENDING".equals(g.get("status"))) throw new ConflictException("Only pending generations can be approved.");
        String title=str(body,"title",Objects.toString(g.get("generated_title"),"AI generated knowledge"));
        String content=Objects.toString(g.get("generated_content"),""); long workspace=((Number)g.get("workspace_id")).longValue(); long user=((Number)g.get("user_id")).longValue();
        jdbc.update("INSERT INTO knowledge_items(item_uuid,workspace_id,created_by_user_id,title,summary,item_type,item_status) VALUES(?,?,?,?,?,'NOTE','ACTIVE')",UUID.randomUUID().toString(),workspace,user,title,content.length()>500?content.substring(0,500):content);
        Long itemId=jdbc.queryForObject("SELECT LAST_INSERT_ID()",Long.class);
        jdbc.update("INSERT INTO knowledge_contents(item_id,content_format,content_text) VALUES(?,'MARKDOWN',?)",itemId,content);
        jdbc.update("INSERT INTO daily_activity(workspace_id,user_id,activity_date,items_created) VALUES(?,?,CURDATE(),1) ON DUPLICATE KEY UPDATE items_created=items_created+1",workspace,user);
        jdbc.update("UPDATE ai_generations SET status='APPROVED',approved_item_id=?,generated_title=? WHERE generation_id=?",itemId,title,id);
        return getGeneration(id);
    }
    public Map<String,Object> reject(long id){
        Map<String,Object> generation=getGeneration(id);
        if(!"PENDING".equals(generation.get("status"))) throw new ConflictException("Only pending generations can be rejected.");
        jdbc.update("UPDATE ai_generations SET status='REJECTED' WHERE generation_id=? AND status='PENDING'",id);
        return getGeneration(id);
    }
    private static long number(Map<String,Object> m,String k){Object v=m.get(k);if(!(v instanceof Number))throw new IllegalArgumentException(k+" is required and must be numeric.");return ((Number)v).longValue();}
    private static String str(Map<String,Object> m,String k,String d){Object v=m.get(k);return v==null?d:v.toString();}
    private static String safe(String s){return s==null?"Unknown error":s.substring(0,Math.min(1500,s.length()));}
}

-- Allow the additional content types exposed by the Knowledge Bank UI.
ALTER TABLE knowledge_items DROP CONSTRAINT chk_knowledge_items_type;
ALTER TABLE knowledge_items ADD CONSTRAINT chk_knowledge_items_type
    CHECK (item_type IN ('NOTE','ARTICLE','BOOKMARK','QUOTE','RESOURCE','IDEA','VIDEO','LINK','FILE'));

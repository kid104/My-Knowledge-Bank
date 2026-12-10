CREATE TABLE quizzes (
  quiz_id BIGINT NOT NULL AUTO_INCREMENT,
  workspace_id BIGINT NOT NULL,
  lesson_id BIGINT NULL,
  title VARCHAR(200) NOT NULL,
  description TEXT NULL,
  passing_score DECIMAL(5,2) NOT NULL DEFAULT 70.00,
  time_limit_minutes INT NULL,
  quiz_status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
  created_by_user_id BIGINT NOT NULL,
  created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (quiz_id),
  KEY idx_quizzes_workspace (workspace_id),
  CONSTRAINT fk_quizzes_workspace FOREIGN KEY (workspace_id) REFERENCES workspaces(workspace_id),
  CONSTRAINT fk_quizzes_lesson FOREIGN KEY (lesson_id) REFERENCES lessons(lesson_id) ON DELETE SET NULL,
  CONSTRAINT fk_quizzes_creator FOREIGN KEY (created_by_user_id) REFERENCES users(user_id),
  CONSTRAINT chk_quiz_passing_score CHECK (passing_score >= 0 AND passing_score <= 100),
  CONSTRAINT chk_quiz_status CHECK (quiz_status IN ('DRAFT','PUBLISHED','ARCHIVED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE quiz_questions (
  question_id BIGINT NOT NULL AUTO_INCREMENT,
  quiz_id BIGINT NOT NULL,
  question_text LONGTEXT NOT NULL,
  question_type VARCHAR(30) NOT NULL DEFAULT 'SINGLE_CHOICE',
  points DECIMAL(8,2) NOT NULL DEFAULT 1.00,
  sequence_order INT NOT NULL,
  explanation LONGTEXT NULL,
  PRIMARY KEY (question_id),
  KEY idx_quiz_questions_order (quiz_id, sequence_order),
  CONSTRAINT fk_quiz_questions_quiz FOREIGN KEY (quiz_id) REFERENCES quizzes(quiz_id) ON DELETE CASCADE,
  CONSTRAINT chk_quiz_question_type CHECK (question_type IN ('SINGLE_CHOICE','MULTIPLE_CHOICE','TRUE_FALSE','SHORT_ANSWER'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE quiz_options (
  option_id BIGINT NOT NULL AUTO_INCREMENT,
  question_id BIGINT NOT NULL,
  option_text LONGTEXT NOT NULL,
  is_correct TINYINT(1) NOT NULL DEFAULT 0,
  sequence_order INT NOT NULL,
  PRIMARY KEY (option_id),
  KEY idx_quiz_options_order (question_id, sequence_order),
  CONSTRAINT fk_quiz_options_question FOREIGN KEY (question_id) REFERENCES quiz_questions(question_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE quiz_attempts (
  attempt_id BIGINT NOT NULL AUTO_INCREMENT,
  quiz_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  attempt_number INT NOT NULL,
  started_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  submitted_at DATETIME(6) NULL,
  score DECIMAL(8,2) NULL,
  max_score DECIMAL(8,2) NULL,
  percentage DECIMAL(5,2) NULL,
  passed TINYINT(1) NULL,
  attempt_status VARCHAR(20) NOT NULL DEFAULT 'IN_PROGRESS',
  PRIMARY KEY (attempt_id),
  UNIQUE KEY uk_quiz_attempt_number (quiz_id, user_id, attempt_number),
  KEY idx_quiz_attempt_user (quiz_id, user_id, started_at),
  CONSTRAINT fk_quiz_attempt_quiz FOREIGN KEY (quiz_id) REFERENCES quizzes(quiz_id) ON DELETE CASCADE,
  CONSTRAINT fk_quiz_attempt_user FOREIGN KEY (user_id) REFERENCES users(user_id),
  CONSTRAINT chk_quiz_attempt_status CHECK (attempt_status IN ('IN_PROGRESS','SUBMITTED','EXPIRED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE quiz_answers (
  answer_id BIGINT NOT NULL AUTO_INCREMENT,
  attempt_id BIGINT NOT NULL,
  question_id BIGINT NOT NULL,
  selected_option_ids LONGTEXT NULL,
  answer_text LONGTEXT NULL,
  is_correct TINYINT(1) NULL,
  awarded_points DECIMAL(8,2) NOT NULL DEFAULT 0.00,
  answered_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (answer_id),
  UNIQUE KEY uk_attempt_question (attempt_id, question_id),
  CONSTRAINT fk_quiz_answers_attempt FOREIGN KEY (attempt_id) REFERENCES quiz_attempts(attempt_id) ON DELETE CASCADE,
  CONSTRAINT fk_quiz_answers_question FOREIGN KEY (question_id) REFERENCES quiz_questions(question_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE flashcard_decks (
  deck_id BIGINT NOT NULL AUTO_INCREMENT,
  workspace_id BIGINT NOT NULL,
  title VARCHAR(200) NOT NULL,
  description TEXT NULL,
  created_by_user_id BIGINT NOT NULL,
  created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  archived_at DATETIME(6) NULL,
  PRIMARY KEY (deck_id),
  KEY idx_flashcard_decks_workspace (workspace_id, archived_at),
  CONSTRAINT fk_flashcard_decks_workspace FOREIGN KEY (workspace_id) REFERENCES workspaces(workspace_id),
  CONSTRAINT fk_flashcard_decks_creator FOREIGN KEY (created_by_user_id) REFERENCES users(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE flashcards (
  flashcard_id BIGINT NOT NULL AUTO_INCREMENT,
  deck_id BIGINT NOT NULL,
  front_text LONGTEXT NOT NULL,
  back_text LONGTEXT NOT NULL,
  sequence_order INT NOT NULL DEFAULT 1,
  created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (flashcard_id),
  KEY idx_flashcards_deck (deck_id, sequence_order),
  CONSTRAINT fk_flashcards_deck FOREIGN KEY (deck_id) REFERENCES flashcard_decks(deck_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE flashcard_reviews (
  review_id BIGINT NOT NULL AUTO_INCREMENT,
  flashcard_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  rating VARCHAR(20) NOT NULL,
  reviewed_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  response_time_ms INT NULL,
  PRIMARY KEY (review_id),
  KEY idx_flashcard_reviews_user (user_id, flashcard_id, reviewed_at),
  CONSTRAINT fk_flashcard_reviews_card FOREIGN KEY (flashcard_id) REFERENCES flashcards(flashcard_id) ON DELETE CASCADE,
  CONSTRAINT fk_flashcard_reviews_user FOREIGN KEY (user_id) REFERENCES users(user_id),
  CONSTRAINT chk_flashcard_rating CHECK (rating IN ('AGAIN','HARD','GOOD','EASY'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE flashcard_schedules (
  schedule_id BIGINT NOT NULL AUTO_INCREMENT,
  flashcard_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  due_at DATETIME(6) NOT NULL,
  interval_days INT NOT NULL DEFAULT 0,
  ease_factor DECIMAL(4,2) NOT NULL DEFAULT 2.50,
  repetitions INT NOT NULL DEFAULT 0,
  updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (schedule_id),
  UNIQUE KEY uk_flashcard_schedule_user (flashcard_id, user_id),
  KEY idx_flashcard_due (user_id, due_at),
  CONSTRAINT fk_flashcard_schedule_card FOREIGN KEY (flashcard_id) REFERENCES flashcards(flashcard_id) ON DELETE CASCADE,
  CONSTRAINT fk_flashcard_schedule_user FOREIGN KEY (user_id) REFERENCES users(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

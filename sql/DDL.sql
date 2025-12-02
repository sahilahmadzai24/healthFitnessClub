--TABLES:
CREATE TABLE members (
  member_id SERIAL PRIMARY KEY,
  full_name VARCHAR(50) NOT NULL,
  phone_number VARCHAR(20),
  email VARCHAR(255) UNIQUE NOT NULL,
  gender VARCHAR(20),
  date_of_birth DATE NOT NULL,
  registered TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE fitness_goals (
  goal_id SERIAL PRIMARY KEY,
  member_id INT REFERENCES members(member_id),
  goal_type VARCHAR(50) NOT NULL,
  target_value DECIMAL(6,2),
  current_value DECIMAL(6,2) DEFAULT 0,
  description TEXT,
  start_date DATE DEFAULT CURRENT_DATE,
  target_date DATE,
  is_active BOOLEAN DEFAULT TRUE
);

CREATE TABLE health_metrics (
  metric_id SERIAL PRIMARY KEY,
  member_id INT REFERENCES members(member_id),
  metric_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  height INT,
  weight INT,
  heart_rate INT
);

CREATE TABLE trainers (
    trainer_id SERIAL PRIMARY KEY,
    full_name VARCHAR(50) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL
);

CREATE TABLE rooms (
    room_id SERIAL PRIMARY KEY,
    room_name VARCHAR(50) NOT NULL,
    room_number VARCHAR(10) UNIQUE NOT NULL
);

CREATE TABLE pt_sessions (
    session_id SERIAL PRIMARY KEY,
    trainer_id INT REFERENCES trainers(trainer_id),
    session_time TIMESTAMP NOT NULL,
    room_id INT REFERENCES rooms(room_id)
);

CREATE TABLE group_classes (
    class_id SERIAL PRIMARY KEY,
    class_name VARCHAR(100) NOT NULL,
    class_date TIMESTAMP NOT NULL,
    trainer_id INT REFERENCES trainers(trainer_id),
    capacity INT,
    room_id INT REFERENCES rooms(room_id)
);

CREATE TABLE class_registrations (
    registration_id SERIAL PRIMARY KEY,
    member_id INT REFERENCES members(member_id),
    class_id INT REFERENCES group_classes(class_id),
    attended BOOLEAN DEFAULT FALSE
);

CREATE TABLE trainer_availability (
    availability_id SERIAL PRIMARY KEY,
    trainer_id INT REFERENCES trainers(trainer_id),
    start_time TIMESTAMP NOT NULL,
    end_time TIMESTAMP NOT NULL
);



--VIEW: shows each member with their most recent health metric.
--useful for dashboards and summaries.
CREATE OR REPLACE VIEW member_latest_metrics AS
SELECT
    m.member_id,          --member's ID
    m.full_name,          --member's name
    hm.height,            --latest height entry
    hm.weight,            --latest weight entry
    hm.heart_rate,        --latest heart rate entry
    hm.metric_date        --timestamp of the latest metric
FROM members m
--LATERAL allows this subquery to run once per row of 'members m'
LEFT JOIN LATERAL (
    SELECT *
    FROM health_metrics
    WHERE member_id = m.member_id        --only metrics for this member
    ORDER BY metric_date DESC            --newest metric first
    LIMIT 1                              --take only the most recent
) hm                                     --alias for the subquery
ON TRUE;                                 --dummy join condition (always true)



--FUNCTION: checks if a fitness goal is completed (current_value >= target_value).
--if completed, it automatically sets is_active = FALSE.
CREATE OR REPLACE FUNCTION check_goal_completion()
RETURNS TRIGGER AS $$
BEGIN
    --if the updated current_value meets or exceeds the target
    IF NEW.current_value >= NEW.target_value THEN
        NEW.is_active := FALSE;          --deactivate the goal
    END IF;

    RETURN NEW;                          --return the updated row
END;
$$ LANGUAGE plpgsql;                     --function uses PostgreSQL
--TRIGGER: runs BEFORE any update on fitness_goals.
--ensures goal completion is enforced by the database.
CREATE TRIGGER trg_goal_completion
BEFORE UPDATE ON fitness_goals
FOR EACH ROW                         --run once per updated row
EXECUTE FUNCTION check_goal_completion();



--INDEX: Optimizes queries that filter by member_id in health_metrics.
--this program frequently runs:
--SELECT * FROM health_metrics WHERE member_id = ?
--this index helps PostgreSQL find those rows quickly.
CREATE INDEX idx_health_metrics_member_id
ON health_metrics(member_id);          --index built on member_id column
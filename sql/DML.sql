INSERT INTO members (full_name, phone_number, email, gender, date_of_birth)
VALUES
('John Smith', '6135551111', 'john@example.com', 'Male', '1990-04-10'),
('Emily Johnson', '6135552222', 'emily@example.com', 'Female', '1985-09-21'),
('Michael Brown', '6135553333', 'michael@example.com', 'Male', '1998-12-05');

INSERT INTO fitness_goals (member_id, goal_type, target_value, current_value, description, target_date)
VALUES
(1, 'Weight Loss', 7, 0, 'Lose 7 kg before summer', '2025-06-01'),
(2, 'Muscle Gain', 5, 1, 'Gain 5 kg of muscle mass', '2025-08-15'),
(3, 'Cardio Improvement', 30, 10, 'Run 30 minutes without break', '2025-05-10');

INSERT INTO health_metrics (member_id, height, weight, heart_rate)
VALUES
(1, 180, 85, 72),
(2, 165, 60, 78),
(3, 175, 90, 80);

INSERT INTO trainers (full_name, email)
VALUES
('Alice Strong', 'alice@fit.com'),
('Bob Power', 'bob@fit.com'),
('Chris Stone', 'chris@fit.com');

INSERT INTO rooms (room_name, room_number)
VALUES
('Yoga Studio', '101'),
('Spin Room', '202'),
('Weights Room', '303');

INSERT INTO trainer_availability (trainer_id, start_time, end_time)
VALUES
(1, '2025-11-29 09:00', '2025-11-29 12:00'),
(2, '2025-11-29 13:00', '2025-11-29 16:00'),
(3, '2025-11-29 10:00', '2025-11-29 14:00');

INSERT INTO pt_sessions (trainer_id, session_time, room_id)
VALUES
(1, '2025-11-30 10:00', 1),
(2, '2025-11-30 13:00', 2),
(3, '2025-11-30 15:00', 3);

INSERT INTO group_classes (class_name, class_date, trainer_id, capacity, room_id)
VALUES
('Morning Yoga', '2025-12-01 09:00', 1, 20, 1),
('Spin Session', '2025-12-01 11:00', 2, 15, 2),
('Strength Class', '2025-12-01 14:00', 3, 25, 3);

INSERT INTO class_registrations (member_id, class_id)
VALUES
(1, 1),
(2, 2),
(3, 3);
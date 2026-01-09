-- ===============================================
-- DATE INIȚIALE PENTRU TESTARE
-- Acest fișier se execută automat la pornirea aplicației
-- ===============================================

-- Categorii
INSERT INTO categories (nume, descriere, prioritate_implicita, activ) VALUES 
('Tehnic', 'Probleme tehnice și bug-uri', 'RIDICATA', true),
('Facturare', 'Probleme legate de facturare', 'MEDIE', true),
('General', 'Întrebări generale', 'SCAZUTA', true),
('Sugestii', 'Sugestii de îmbunătățire', 'SCAZUTA', true);

-- Produse
INSERT INTO products (nume, versiune, data_lansare, descriere, activ) VALUES 
('CRM Pro', '2.5.0', '2024-01-15', 'Sistem CRM pentru companii', true),
('ERP Suite', '1.0.0', '2024-03-01', 'Suite ERP integrat', true),
('Mobile App', '3.2.1', '2024-02-20', 'Aplicație mobilă', true);

-- Clienți
INSERT INTO clients (nume, email, telefon, anonim, locale, created_at, activ) VALUES 
('Ion Popescu', 'ion.popescu@email.com', '+40721234567', false, 'ro_RO', CURRENT_TIMESTAMP, true),
('Maria Ionescu', 'maria.ionescu@email.com', '+40722345678', false, 'ro_RO', CURRENT_TIMESTAMP, true),
('Andrei Vasilescu', 'andrei.v@email.com', '+40723456789', false, 'ro_RO', CURRENT_TIMESTAMP, true);

-- Agenți
INSERT INTO agents (nume, email, departament, data_angajare, activ, max_tickets, created_at) VALUES 
('Alexandru Dan', 'alex.dan@support.com', 'Suport Tehnic', '2023-01-15', true, 10, CURRENT_TIMESTAMP),
('Elena Mihai', 'elena.mihai@support.com', 'Suport General', '2023-06-01', true, 15, CURRENT_TIMESTAMP),
('Andrei Popa', 'andrei.popa@support.com', 'Suport Tehnic', '2024-01-10', true, 8, CURRENT_TIMESTAMP);

-- Feedback-uri
INSERT INTO feedbacks (titlu, descriere, source, created_at, updated_at, tip, sentiment_score, client_id, categorie_id, produs_id) VALUES 
('Aplicația se blochează', 'Când deschid modulul de rapoarte, aplicația se închide forțat. Am încercat să reinstalez dar problema persistă.', 'web', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'BUG', 25, 1, 1, 1),
('Sugestie nouă funcționalitate', 'Ar fi foarte util să existe opțiunea de export în format Excel pentru toate rapoartele din sistem.', 'email', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'SUGGESTIE', 70, 2, 4, 1),
('Problemă facturare', 'Nu am primit factura pe luna trecută, deși plata a fost procesată. Am verificat și în spam.', 'telefon', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'RECLAMATIE', 30, 1, 2, NULL),
('Aplicație excelentă', 'Sunt foarte mulțumit de serviciile voastre! Aplicația merge perfect și suportul este excelent.', 'web', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'LAUDA', 95, 2, 3, 3),
('Întrebare despre integrare', 'Cum pot integra sistemul CRM cu platforma noastră de email marketing?', 'chat', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'INTREBARE', 60, 3, 1, 1);

-- Tickete
INSERT INTO tickets (status, prioritate, created_at, updated_at, feedback_id, atribuit_lui_agent_id) VALUES 
('NOU', 'RIDICATA', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 1, NULL),
('TRIAT', 'MEDIE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 3, NULL),
('IN_LUCRU', 'SCAZUTA', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 5, 1);

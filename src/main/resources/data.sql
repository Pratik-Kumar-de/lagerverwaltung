-- Testdaten, ON CONFLICT damit beim Neustart nichts doppelt wird

-- 10 Gänge x 5 Regale x 2 Ebenen = 100 Plätze
INSERT INTO storage_location (zone, aisle, shelf, level)
SELECT CASE WHEN aisle <= 3 THEN 'A' WHEN aisle <= 6 THEN 'B' ELSE 'C' END,
       aisle, shelf, level
FROM generate_series(1, 10) AS aisle
CROSS JOIN generate_series(1, 5) AS shelf
CROSS JOIN generate_series(1, 2) AS level
ON CONFLICT (zone, aisle, shelf, level) DO NOTHING;

INSERT INTO article (sku, name) VALUES
    ('ART-001', 'Schraube M4'),        ('ART-002', 'Schraube M6'),
    ('ART-003', 'Mutter M4'),          ('ART-004', 'Mutter M6'),
    ('ART-005', 'Unterlegscheibe'),    ('ART-006', 'Dübel 8 mm'),
    ('ART-007', 'Nagel 40 mm'),        ('ART-008', 'Holzschraube'),
    ('ART-009', 'Winkel klein'),       ('ART-010', 'Winkel groß'),
    ('ART-011', 'Scharnier'),          ('ART-012', 'Türgriff'),
    ('ART-013', 'Schloss'),            ('ART-014', 'Kabelbinder'),
    ('ART-015', 'Klebeband'),          ('ART-016', 'Isolierband'),
    ('ART-017', 'Verlängerungskabel'), ('ART-018', 'Steckdosenleiste'),
    ('ART-019', 'Glühbirne E27'),      ('ART-020', 'Glühbirne E14'),
    ('ART-021', 'Batterie AA'),        ('ART-022', 'Batterie AAA'),
    ('ART-023', 'Taschenlampe'),       ('ART-024', 'Hammer'),
    ('ART-025', 'Zange'),              ('ART-026', 'Schraubendreher'),
    ('ART-027', 'Maulschlüssel'),      ('ART-028', 'Säge'),
    ('ART-029', 'Wasserwaage'),        ('ART-030', 'Maßband'),
    ('ART-031', 'Cuttermesser'),       ('ART-032', 'Bohrer Set'),
    ('ART-033', 'Akkuschrauber'),      ('ART-034', 'Schleifpapier'),
    ('ART-035', 'Pinsel'),             ('ART-036', 'Farbroller'),
    ('ART-037', 'Wandfarbe weiß'),     ('ART-038', 'Silikon'),
    ('ART-039', 'Holzleim'),           ('ART-040', 'Arbeitshandschuhe'),
    ('ART-041', 'Schutzbrille'),       ('ART-042', 'Gehörschutz'),
    ('ART-043', 'Staubmaske'),         ('ART-044', 'Eimer'),
    ('ART-045', 'Besen'),              ('ART-046', 'Müllsäcke'),
    ('ART-047', 'Leiter'),             ('ART-048', 'Sackkarre'),
    ('ART-049', 'Werkzeugkoffer'),     ('ART-050', 'Gartenschlauch')
ON CONFLICT (sku) DO NOTHING;

-- Artikel n kommt ins n-te Fach auf Ebene 1
-- Ebene 2 bleibt frei, brauche ich später für Vorschläge
INSERT INTO stock (article_id, location_id, quantity)
SELECT a.id, l.id, 5 + (a.nr * 7) % 60
FROM (SELECT id, ROW_NUMBER() OVER (ORDER BY sku) AS nr
      FROM article WHERE sku LIKE 'ART-%') a
JOIN (SELECT id, ROW_NUMBER() OVER (ORDER BY aisle, shelf) AS nr
      FROM storage_location WHERE level = 1 AND aisle <= 10) l ON l.nr = a.nr
ON CONFLICT (article_id, location_id) DO NOTHING;

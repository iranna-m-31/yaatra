-- Restores pilot catalog when regions/places were cleared (e.g. admin catalog e2e tests).
INSERT INTO regions (id, name, state, centroid_lat, centroid_lng, default_radius_km, status) VALUES
('region-coorg', 'Coorg', 'Karnataka', 12.4200, 75.7400, 25, 'LIVE'),
('region-hampi', 'Hampi', 'Karnataka', 15.3300, 76.4650, 30, 'LIVE'),
('region-mysuru', 'Mysuru', 'Karnataka', 12.2958, 76.6394, 25, 'LIVE'),
('region-ooty', 'Ooty', 'Tamil Nadu', 11.5050, 76.6900, 25, 'LIVE')
ON CONFLICT (id) DO UPDATE SET status = EXCLUDED.status;

INSERT INTO places (id, name, category, region, latitude, longitude, entry_fee, popularity_score, description) VALUES
('place-coorg-abbey', 'Abbey Falls', 'waterfall', 'Coorg', 12.4554, 75.7196, 15, 92, 'Scenic waterfall near Madikeri'),
('place-coorg-fort', 'Madikeri Fort', 'heritage', 'Coorg', 12.4244, 75.7382, 0, 85, 'Historic hill fort in Madikeri'),
('place-ooty-lake', 'Ooty Lake', 'viewpoint', 'Ooty', 11.5069, 76.6935, 10, 90, 'Boating lake in Nilgiris'),
('place-ooty-garden', 'Botanical Garden', 'garden', 'Ooty', 11.5026, 76.6847, 30, 88, 'Government Botanical Gardens'),
('place-hampi-virupaksha', 'Virupaksha Temple', 'temple', 'Hampi', 15.3350, 76.4600, 0, 95, 'UNESCO heritage temple complex'),
('place-hampi-vittala', 'Vittala Temple', 'temple', 'Hampi', 15.3420, 76.4780, 40, 93, 'Iconic stone chariot monument'),
('place-mysuru-palace', 'Mysuru Palace', 'heritage', 'Mysuru', 12.3051, 76.6552, 70, 98, 'Royal palace in the heart of Mysuru'),
('place-mysuru-chamundi', 'Chamundi Hills', 'viewpoint', 'Mysuru', 12.2724, 76.6700, 0, 94, 'Hilltop temple with city views')
ON CONFLICT (id) DO NOTHING;

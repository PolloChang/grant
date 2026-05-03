-- Fix the default user passwords. The previous hash was invalid.
-- This sets all default user passwords back to 'password'

UPDATE users 
SET password = '$2a$10$RAJIESWP2Vt1ooM1i3DGVuPpKPAYhr2zAI33ITmqSbJfpWts7RKq6'
WHERE username IN ('admin', 'finance', 'user');

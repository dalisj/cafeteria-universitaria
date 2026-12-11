SET client_encoding = 'UTF8';

SELECT c.numero, c.hora, e.matricula, e.nombre, c.numero_bandeja,
       string_agg(p.nombre, ', ' ORDER BY p.tipo) AS platos
  FROM consumo c
  JOIN estudiante e ON e.matricula = c.matricula
  LEFT JOIN consumo_plato cp ON cp.numero_consumo = c.numero
  LEFT JOIN plato p ON p.codigo = cp.codigo_plato
 WHERE c.fecha = CURRENT_DATE
 GROUP BY c.numero, c.hora, e.matricula, e.nombre, c.numero_bandeja
 ORDER BY c.numero;

SELECT e.matricula, e.nombre, f.nombre AS facultad
  FROM estudiante e JOIN facultad f USING (id_facultad)
 WHERE e.becado
   AND NOT EXISTS (SELECT 1 FROM consumo c WHERE c.matricula = e.matricula AND c.fecha = CURRENT_DATE)
 ORDER BY e.matricula;

SELECT p.codigo, p.nombre, p.tipo, m.preparadas, m.servidas, m.preparadas - m.servidas AS restantes, m.retirado
  FROM menu_dia m JOIN plato p ON p.codigo = m.codigo_plato
 WHERE m.fecha = CURRENT_DATE ORDER BY m.orden;

SELECT estado, count(*) AS cantidad FROM bandeja GROUP BY estado ORDER BY estado;

SELECT f.nombre AS facultad, count(c.numero) AS almuerzos
  FROM facultad f
  LEFT JOIN estudiante e USING (id_facultad)
  LEFT JOIN consumo c ON c.matricula = e.matricula AND c.fecha = CURRENT_DATE
 GROUP BY f.nombre ORDER BY almuerzos DESC, f.nombre;

SELECT p.codigo, p.nombre, m.servidas
  FROM menu_dia m JOIN plato p ON p.codigo = m.codigo_plato
 WHERE m.fecha = CURRENT_DATE AND m.servidas = m.preparadas ORDER BY p.codigo;

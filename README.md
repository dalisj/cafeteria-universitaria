# Cafetería universitaria (Ejercicio 40)

Requisitos: JDK 17 o superior, Maven 3.8+ y PostgreSQL 12 o superior.

## 1. Base de datos
    createdb -U postgres cafeteria
    psql -U postgres -d cafeteria -f sql/01_esquema.sql
    psql -U postgres -d cafeteria -f sql/02_datos_prueba.sql

En Windows también puede abrir y ejecutar ambos scripts desde pgAdmin (Query Tool).

## 2. Conexión
Edite `db.properties` con su usuario y clave de PostgreSQL.

## 3. Ejecutar (desde la carpeta del proyecto)
    mvn compile exec:java

NetBeans, IntelliJ o Eclipse: abra la carpeta como proyecto Maven y ejecute `cu.universidad.cafeteria.Main`.

## 4. Pruebas
    mvn test                      # estructuras (vacías, un elemento, orden)
    mvn test -Dintegracion=true   # además la situación de ejemplo. BORRA y recrea las tablas

## 5. Demostración
1. Con los datos de prueba hay 30 estudiantes en cola y 5 bandejas limpias (6 a 13 sucias).
2. Pulse "Atender al primero" 5 veces: la pila queda vacía y la atención se detiene.
3. Pulse "Lavar todas las sucias": se apilan 8 bandejas.
4. En la atención número 12 se agota el pollo asado y sale de la lista.
5. Los datos de prueba usan la fecha actual: vuelva a cargarlos el día de la defensa.

## Consultas
`sql/03_consultas.sql`

## Paquetes
`estructuras` (Cola, Pila, ListaEnlazada), `modelo`, `datos` (JDBC), `servicio` (reglas) e `ui` (Swing).

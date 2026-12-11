# Cafetería universitaria (Ejercicio 40)

Requisitos: JDK 17, Maven 3.8 o superior y PostgreSQL 12 o superior.

## Configurar el IDE (JDK 17, language level 17)

- IntelliJ IDEA: abra el archivo `pom.xml` como proyecto. En File > Project Structure > Project elija SDK 17 y Language level 17. En Settings > Editor > File Encodings ponga UTF-8 en todo. Después pulse "Reload All Maven Projects".
- NetBeans: File > Open Project. En Properties > Build > Compile elija JDK 17.
- Eclipse: Import > Existing Maven Projects. En el proyecto, Text file encoding: UTF-8.

El código usa tildes en los nombres, por eso la codificación debe ser UTF-8.

## Base de datos

    createdb -U postgres cafeteria
    psql -U postgres -d cafeteria -f sql/01_esquema.sql
    psql -U postgres -d cafeteria -f sql/02_datos_prueba.sql

También puede ejecutar los scripts desde pgAdmin (Query Tool). Edite `db.properties` con su usuario y clave.

## Ejecutar

    mvn clean compile exec:java

En el IDE ejecute `cu.universidad.cafeteria.Main` con la carpeta del proyecto como directorio de trabajo.

Sin Maven:

    javac -encoding UTF-8 --release 17 -d out (todos los archivos .java de src/main/java)
    java -cp "out;postgresql.jar" cu.universidad.cafeteria.Main

En Linux o macOS se usa `:` en lugar de `;`.

## Pruebas

    mvn test
    mvn test -Dintegracion=true

La segunda orden incluye la situación de ejemplo y borra y recrea las tablas.

## Demostración

1. Hay 30 estudiantes en cola y 5 bandejas limpias.
2. Tras 5 atenciones la pila queda vacía.
3. En el módulo Fregadero, "Lavar todas las sucias" apila 8 bandejas.
4. En la atención 12 se agota el pollo asado.

Los datos de prueba usan la fecha del día: vuelva a cargarlos antes de la defensa.

## Módulos de la interfaz

`ui` (ventana y menú lateral), `ui.modulos` (Atención, Fregadero, Menú, Estudiantes, Reportes) y `ui.componentes` (estructuras dibujadas, tarjetas y estilo).

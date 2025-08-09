# Curso Practicando Spring Boot: Challenge Literalura

Este repositorio contiene el proyecto **LiterAlura**, desarrollado como parte del curso **"Practicando Spring Boot: Challenge Literalura"** impartido por **Eric Monné Fraga de Oliveira** a través de **Alura Latam**.

El objetivo principal fue crear una aplicación de consola capaz de consumir datos de libros y autores desde la **API Gutendex**, almacenarlos en una base de datos PostgreSQL y permitir su consulta y análisis mediante diferentes opciones de un menú interactivo.

## Descripción
Durante el curso, aprendí a aplicar los siguientes conceptos clave:

- Consultar libros por título directamente desde la API Gutendex.
- Guardar los resultados en una base de datos local para su posterior consulta.
- Buscar libros y autores en la base de datos.
- Filtrar por idioma.
- Mostrar estadísticas de descargas.
- Listar autores vivos en un año determinado.
- Mostrar el **Top 10** de libros más descargados.

## Tecnologías utilizadas
- **Java**: Lenguaje de programación principal utilizado.
- **JDK 17.0.6**: Versión del Java Development Kit empleada.
- **Maven 4**: Gestión de dependencias y construcción del proyecto.
- **IntelliJ IDEA**: IDE utilizado para el desarrollo.
- **Spring Framework (CLI), Spring Boot 3.5.4 & Spring Data JPA**: Utilizado para estructurar el proyecto en un contexto real.
- **PostgreSQL 17**: como base de datos.
- **Jackson**: Biblioteca utilizada para deserializar datos JSON.
- **API Gutendex**: Fuente de datos de libros y autores.
- **Variables de entorno gestionadas en `resources/application.properties`**: para proteger claves y configuraciones.

## Requisitos
- Tener instalado [Java JDK 17.0.6](https://www.oracle.com/java/technologies/javase/jdk17-archive-downloads.html).
- Tener instalado [PostgreSQL 17](https://www.postgresql.org/download/).
- IntelliJ IDEA u otro IDE compatible con Java.
- Conexión a internet para consumir la API de Gutendex.

## Cómo ejecutar el proyecto
1. Clona este repositorio en tu máquina local.
2. Abre el proyecto con IntelliJ IDEA.
3. Asegúrate de tener añadida la biblioteca Jackson en el classpath.
4. Ejecuta la clase `Principal.java` dentro del paquete `com.aluracursos.literalura.principal`.
6. Sigue las instrucciones de la consola para ingresar el nombre de un libro.

## Lo aprendido en este curso
- Crear aplicaciones Java con Spring Boot.
- Consumir e integrar APIs REST procesando datos JSON.
- Modelar y mapear entidades con Spring Data JPA.
- Persistir datos en una base de datos PostgreSQL.
- Construir consultas derivadas y personalizadas con Repositories.
- Implementar menús interactivos en consola para la búsqueda y gestión de datos.
- Manejar excepciones y validar entradas de usuario.
- Utilizar Streams y Collectors para filtrado, ordenamiento y generación de estadísticas.
- Aplicar buenas prácticas de programación y estructuración de proyectos.

## Instructor
**Eric Monné Fraga de Oliveira**  
Desarrollador y educador en tecnologías de la información.
Especialista en Java y formación de nuevos talentos en programación.
LinkedIn: https://www.linkedin.com/in/ericmonnefo/  
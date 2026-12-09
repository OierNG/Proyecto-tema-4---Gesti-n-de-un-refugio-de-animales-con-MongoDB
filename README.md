# Gestión de un refugio de animales

Aplicación de consola en Java + MongoDB para gestionar los animales, adoptantes y
adopciones de un refugio.

## Tecnologías
- Java 17
- MongoDB 8 (MongoDB Java Driver, sin ORM/ODM)
- Jackson (exportación a JSON y XML)
- Maven
- JUnit 5 (tests)
- IntelliJ IDEA

## Estructura del repositorio
```
docker-compose.yml          MongoDB (puerto 27017) + mongo-express (puerto 8081)
mongo/
  init.js                   crea la BD "refugio", los índices y carga los datos iniciales
  refugio.json              datos del refugio
  animales.json             animales con su historial médico
  adoptantes.json           adoptantes con sus preferencias
  adopciones.json           adopciones con su seguimiento
Proyecto4_Chej_eta_Oier/    proyecto Maven de IntelliJ
```

## Puesta en marcha

### 1. Arrancar MongoDB

**Con Docker** (desde la raíz del repositorio):
```bash
docker compose up -d
```
La primera vez que se crea el contenedor se ejecuta `mongo/init.js` y se cargan los datos.
Para volver a empezar con los datos iniciales hay que borrar el volumen:
```bash
docker compose down -v
docker compose up -d
```

**Con MongoDB Community Server instalado en local** (desde la raíz del repositorio):
```bash
mongosh -u admin -p admin123 --authenticationDatabase admin mongo/init.js
```
La aplicación se conecta con el usuario `admin` / `admin123` (ver `util/MongoUtil.java`).

### 2. Ejecutar la aplicación
1. Abrir la carpeta `Proyecto4_Chej_eta_Oier` en IntelliJ como proyecto Maven.
2. Esperar a que descargue las dependencias del `pom.xml`.
3. Ejecutar `org.example.Main`.
4. La primera vez se pide crear el usuario administrador. Después hay que iniciar sesión
   (3 intentos como máximo).

Los ficheros exportados se guardan en la carpeta `exportaciones/`. Los usuarios (`usuarios.dat`,
fichero binario) y el registro de sesiones (`sesiones.log`) se guardan en la carpeta `datos/`.

### 3. Ejecutar los tests
En IntelliJ: clic derecho sobre `src/test/java` → *Run 'All Tests'*. También con Maven:
```bash
mvn test
```
Los tests de base de datos usan una base de datos aparte, `refugio_test`, que se vacía antes de cada
test, así que no tocan los datos de la aplicación. Necesitan MongoDB arrancado; si no lo está, se omiten.

## Base de datos
Base de datos `refugio`:

| Colección   | Contenido                                                                 |
|-------------|---------------------------------------------------------------------------|
| refugio     | un único documento con los datos del refugio                              |
| animales    | `historialMedico` es un array embebido; índices sobre `estado` y `edad`   |
| adoptantes  | `preferencias` es un documento embebido; índice único sobre `dni`         |
| adopciones  | referencias `animalId` y `adoptanteId`; `seguimiento` es un array embebido; índices sobre `animalId`, `adoptanteId`, `estado` y `fechaSolicitud` |
| contadores  | último id usado en cada colección (ids autoincrementales)                 |

Las bajas pueden ser físicas (se borra el documento) o lógicas (`eliminado: true`).
Un animal o adoptante que tiene adopciones no se puede borrar físicamente.

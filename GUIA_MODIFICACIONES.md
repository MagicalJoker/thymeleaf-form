# Guía de implementación: Registro, Inicio de Sesión y Currículum del Alumno

Esta guía explica paso a paso cómo transformar tu proyecto actual (`proyecto2`), manteniendo estrictamente el patrón **MVC (Modelo - Vista - Controlador)** con **Spring Boot 4.2.0 + Spring MVC + Thymeleaf**, para añadir:

1. Elección entre **Registro de alumno** o **Inicio de sesión**.
2. Registro con los datos actuales (permitiendo **DNI o NIE**) más **correo electrónico** y **contraseña**.
3. Inicio de sesión mediante **correo y contraseña**.
4. Redirección a una **nueva vista de perfil y currículum**, donde se muestran los datos del alumno y se pueden rellenar y guardar sus datos curriculares (titulaciones, idiomas, carnet/coche propio, "sobre mí", aptitudes y experiencias laborales).

---

## 1. Punto de partida y enfoque MVC

Actualmente tu aplicación sigue una arquitectura **MVC** básica, pero en un flujo lineal sin persistencia ni sesiones:

- **Modelo (`com.springboot.model`):** `Alumno.java` representa los datos del estudiante y contiene `tieneDniValido()` (que actualmente solo valida DNI, no NIE).
- **Vista (`src/main/resources/templates`):** `index.html`, `form.html` y `todoEstaOk.html` renderizadas en servidor con Thymeleaf.
- **Controlador (`com.springboot.controller`):**
  - `indexController.java` (`GET /`) devuelve `index.html`.
  - `AlumnoController.java` (`GET /open`, `POST /ok`) instancia `Alumno`, valida el DNI y redirige a `/ok` **sin guardar el objeto en ningún sitio**.
  - `okController.java` (`GET /ok`) devuelve `todoEstaOk.html` con un mensaje estático.
- **Base actual (`pom.xml`):** ya está actualizado a **Spring Boot `4.2.0`** y **Java `25`**, con `spring-boot-starter-webmvc`, `spring-boot-starter-thymeleaf` y `spring-boot-starter-test`. Para añadir la base de datos local H2 faltará incorporar las dependencias de JPA y H2.

> **Cambios clave por usar Spring Boot 4.2.0 y Java 25:**
> - **Versión de Java:** Spring Boot 4 requiere Java 17 como mínimo y ofrece soporte completo para **Java 25** (tu JDK instalado). En `pom.xml` deberás fijar `<java.version>25</java.version>` en lugar de `1.8`.
> - **Paquetes Jakarta EE 11:** Todas las importaciones de JPA, Servlets (`HttpSession`) y validación usan `jakarta.*` (`jakarta.persistence.*`, `jakarta.servlet.http.HttpSession`, `jakarta.validation.*`), nunca `javax.*`.
> - **Starters modularizados:** En Spring Boot 4 los starters se han dividido en módulos más específicos; por ejemplo, el starter web de Spring MVC pasa a ser `spring-boot-starter-webmvc` (y para usar la consola web `/h2-console` de H2 es necesario añadir explícitamente `spring-boot-h2console`).

> **Nota de limpieza previa:** Actualmente la lógica de validación del documento está duplicada en `Alumno.tieneDniValido()` y en el método privado `AlumnoController.dniValido(String)` (donde además hay un comentario indicando `NO NIE`). Debes eliminar esa duplicación del controlador y dejar la nueva validación unificada de **DNI/NIE** dentro del **Modelo** (o en un componente validador dedicado).

### Cómo se reparte la nueva funcionalidad en MVC

Al ampliar la aplicación, respeta la separación de responsabilidades de MVC:

- **Modelo (`model` + opcionalmente `repository`/`service`):**
  - Entidades de dominio y sus reglas de validación: `Alumno` (incluyendo la validación de **DNI o NIE**), `Curriculum`, `Titulacion`, `Idioma` y `ExperienciaLaboral`.
  - Capa de acceso a datos (`JpaRepository` o servicio en memoria) para persistir y consultar esos modelos sin mezclar lógica de negocio ni consultas en los controladores.
- **Vista (`templates`):**
  - Plantillas Thymeleaf puras encargadas únicamente de mostrar los datos del `Model` y enviar formularios: `index.html`, `form.html` (registro), `login.html` y `perfil.html` (sustituyendo a `todoEstaOk.html`).
- **Controlador (`controller`):**
  - Clases anotadas con `@Controller` (`indexController`, `AuthController`/`AlumnoController` y `PerfilController`). Reciben las peticiones HTTP, delegan la validación/persistencia al Modelo/Servicio, gestionan `HttpSession`, rellenan el objeto `Model` para Thymeleaf y devuelven el nombre de la vista o una redirección (`redirect:/...`).

---

## 2. Arquitectura y flujo objetivo

El nuevo flujo de navegación será el siguiente:

```mermaid
flowchart TD
    A["Inicio (GET /) - index.html"] -->|Elegir Registro| B["Registro (GET/POST /registro) - form.html"]
    A -->|Elegir Iniciar sesión| C["Login (GET/POST /login) - login.html"]
    B -->|Datos válidos + guardar alumno| D["Guardar usuario en sesión"]
    C -->|Correo y contraseña correctos| D
    C -->|Credenciales incorrectas| C
    D --> E["Vista Perfil y CV (GET /perfil) - perfil.html"]
    E -->|Guardar datos generales CV| E
    E -->|Añadir/eliminar experiencia, título o idioma| E
    E -->|Cerrar sesión (POST /logout)| A
```

---

## 3. Persistencia con Base de Datos local H2 y Control de Sesión

Para que un alumno pueda registrarse y **después iniciar sesión**, la aplicación necesita guardar los alumnos y sus currículums en la **base de datos local H2** y recordar qué alumno está autenticado en cada petición HTTP.

### A. Persistencia elegida: Spring Data JPA + Base de datos local H2

- **Dependencias a añadir en `pom.xml`:**
  - `spring-boot-starter-data-jpa` (ORM con Hibernate y repositorios `JpaRepository`).
  - `com.h2database:h2` con `<scope>runtime</scope>`.
  - `spring-boot-h2console` (necesario en Spring Boot 4 por la modularización de autoconfiguraciones para acceder a la consola web en `/h2-console`).
- **Configuración en `application.properties`:**
  - Usar H2 en **archivo local** (`jdbc:h2:file:./data/alumnosdb`) en lugar de en memoria (`mem:`) para que los alumnos registrados y sus currículums **no se borren** al reiniciar la aplicación.
  - Configurar `spring.jpa.hibernate.ddl-auto=update` para que Hibernate cree y actualice automáticamente las tablas a partir de tus entidades `@Entity`.
  - Habilitar la consola web con `spring.h2.console.enabled=true` para poder consultar tus tablas en `http://localhost:8081/h2-console`.
  - *(Recomendado en `.gitignore`)*: ignorar la carpeta `./data/` para no subir la base de datos local al repositorio Git.
- **Paquetes JPA:** En Spring Boot 4.2.0, todas las anotaciones (`@Entity`, `@Id`, `@GeneratedValue`, `@Column`, `@OneToOne`, `@OneToMany`, `@ManyToOne`, etc.) deben importarse desde `jakarta.persistence.*`.
- **Repositorios necesarios (`com.springboot.repository`):**
  - `AlumnoRepository` (extiende `JpaRepository<Alumno, Long>`) con métodos derivados como `findByCorreo(String correo)`, `existsByCorreo(String correo)` y `existsByDni(String dni)`.
  - `CurriculumRepository` (extiende `JpaRepository<Curriculum, Long>`) con `findByAlumnoId(Long alumnoId)`.
  - Repositorios para `Titulacion`, `Idioma` y `ExperienciaLaboral` si gestionas altas y bajas desde mini-formularios independientes.

### B. Control de sesión del usuario autenticado

También hay dos formas habituales:

1. **Manejo manual con `HttpSession` (la más directa para tu proyecto actual):**
   - Importa `jakarta.servlet.http.HttpSession` en tus controladores.
   - Al registrarse o hacer login correcto, guardas el identificador del alumno (su `id` o su `correo`) en la sesión: `session.setAttribute("alumnoId", ...)`.
   - En los métodos protegidos (como `GET /perfil` o los `POST` del currículum), compruebas si ese atributo existe en la sesión; si es `null`, rediriges a `/login`.
   - Al cerrar sesión llamas a `session.invalidate()`.
   - *Seguridad mínima de contraseñas:* Aunque no uses todo Spring Security, puedes añadir únicamente el módulo `spring-security-crypto` (o usar `BCryptPasswordEncoder`) para guardar la contraseña cifrada (hash) y verificarla en el login con `matches(...)`, en lugar de guardarla en texto plano.

2. **Spring Security completo (`spring-boot-starter-security`):**
   - Es la opción profesional, pero requiere configurar `SecurityFilterChain`, `UserDetailsService` y formularios propios; puede añadir bastante complejidad si estás empezando con Spring MVC y Thymeleaf. Para una práctica de clase o proyecto inicial, `HttpSession` + `BCrypt` suele ser mucho más claro de entender y depurar.

---

## 4. Cambios paso a paso

### Paso 1: Actualizar la portada (`index.html` y `indexController.java`)

En lugar de mostrar un único enlace al formulario:

- En `index.html`, ofrece **dos opciones claras** (enlaces o botones estilizados):
  - **Registrarse** -> apunta a `/registro` (puedes renombrar el antiguo `/open` a `/registro` para que las rutas sean semánticas).
  - **Iniciar sesión** -> apunta a `/login`.
- (Opcional) Si el usuario ya tiene una sesión activa y entra a `/`, en `indexController` puedes comprobar `HttpSession` y redirigirlo directamente a `/perfil` o mostrar un botón "Ir a mi perfil".

---

### Paso 2: Ampliar el modelo `Alumno` (DNI o NIE) y el formulario de registro

#### Qué cambiar en el Modelo (`Alumno.java`)
Además de los campos que ya tienes (`nombre`, `apellido1`, `apellido2`, `fecha`, `dni`), necesitas:

1. **Convertir `Alumno` en entidad JPA (`@Entity`) y añadir los campos de autenticación:**
   - **`id`** (`Long`): clave primaria autoincremental (`@Id`, `@GeneratedValue(strategy = GenerationType.IDENTITY)`).
   - **`correo`** (`String`): será el usuario para iniciar sesión; márcalo como único (`@Column(unique = true, nullable = false)`).
   - **`password`** (`String`): contraseña del alumno (`@Column(nullable = false)`).

2. **Actualizar la validación para aceptar DNI o NIE:**
   - Puedes mantener el nombre del atributo `dni` (o renombrarlo a `documento` / `dniNie` si quieres ser más preciso en todo el proyecto, asegurándote de que coincida en `Alumno`, `form.html` y `perfil.html`).
   - Antes de validar, normaliza la cadena recibida (`trim().toUpperCase()`).
   - El algoritmo oficial de cálculo de la letra de control permite validar **DNI y NIE de forma unificada**:
     - **Formato DNI:** `^[0-9]{8}[A-Z]$` (8 dígitos + letra final).
     - **Formato NIE:** `^[XYZ][0-9]{7}[A-Z]$` (`X`, `Y` o `Z` + 7 dígitos + letra final).
     - **Conversión previa para el NIE:** sustituye la letra inicial por su dígito equivalente (`X` -> `'0'`, `Y` -> `'1'`, `Z` -> `'2'`). De ese modo obtienes también una cadena de 8 dígitos numéricos.
     - **Cálculo común de la letra:** toma esos 8 dígitos, conviértelos a entero, calcula `numero % 23` y obtén el carácter correspondiente en la tabla `"TRWAGMYFPDXBNJZSQVHLCKE"`. Será válido si coincide con la letra final introducida.
   - Marca también el documento como único (`@Column(unique = true, nullable = false)`) para no permitir dos cuentas con el mismo DNI/NIE.

#### Qué cambiar en la Vista (`form.html`)
- Cambia la acción del formulario (`th:action`) para que apunte a `@{/registro}` en lugar de `@{/ok}`.
- Mantén los inputs actuales (`nombre`, `apellido1`, `apellido2`, `fecha`, `dni`).
- Actualiza el placeholder y etiqueta del campo de documento para que indique claramente **"DNI o NIE"** (por ejemplo, `placeholder="Ingrese su DNI o NIE"`).
- Añade dos campos nuevos vinculados con `th:field`:
  - `<input type="email">` para `correo`.
  - `<input type="password">` para `password`.
- Prepara zonas para mostrar posibles errores de validación (por ejemplo, DNI/NIE inválido, correo ya registrado, documento ya registrado, etc.) igual que ya haces con `th:if="${errorDni}"` (actualizando el texto del error a `"DNI o NIE no válido"`).

#### Qué debe hacer el Controlador al recibir el `POST /registro`
1. Normalizar el documento y validarlo llamando al método del Modelo (DNI o NIE). Si no es válido, volver a `"form"` pasando el error correspondiente.
2. Comprobar que el correo no esté vacío y que **no exista ya otro alumno registrado con ese mismo correo** (y opcionalmente con ese mismo DNI/NIE). Si ya existe, volver a la vista `"form"` enviando un mensaje de error en el `Model` (sin perder los datos introducidos).
3. Encriptar la contraseña antes de guardar (si usas `BCrypt`) y guardar el `Alumno` en H2 mediante `AlumnoRepository`.
4. **Decidir qué ocurre tras registrarse:**
   - *Opción A (más fluida):* Guardar su `id` en `HttpSession` y redirigir directamente a `redirect:/perfil`.
   - *Opción B:* Redirigir a `redirect:/login` con un parámetro o `RedirectAttributes` (`addFlashAttribute`) indicando "Registro completado, inicia sesión".

---

### Paso 3: Crear el Inicio de Sesión (`login.html` y su controlador)

#### Nueva vista: `src/main/resources/templates/login.html`
- Debe contener un `<form method="post" th:action="@{/login}">`.
- Solo necesita **dos campos**:
  - Correo (`type="email"`, `name="correo"`, `required`).
  - Contraseña (`type="password"`, `name="password"`, `required`).
- Un bloque condicional (`th:if="${errorLogin}"`) para mostrar el error si el correo no existe o la contraseña no coincide.
- Un enlace secundario por si el usuario aún no tiene cuenta ("¿No tienes cuenta? Regístrate aquí" -> `@{/registro}`).

#### Lógica del controlador (`AuthController` o `AlumnoController`)
- **`GET /login`**: devuelve la vista `"login"`.
- **`POST /login`**:
  1. Recibe `correo`, `password` y `HttpSession`.
  2. Busca al alumno por su correo.
  3. Verifica que exista **y** que la contraseña coincida con la guardada.
  4. Si **no** coincide: añade `errorLogin` al `Model` ("Correo o contraseña incorrectos") y devuelve `"login"`.
  5. Si **coincide**: guarda el identificador del alumno en `HttpSession` y redirige a `redirect:/perfil`.
- **`POST /logout`** (o `GET /logout`):
  - Llama a `session.invalidate()` y redirige a `redirect:/`.

---

### Paso 4: Modelar los datos del Currículum

El currículum tiene **dos tipos de información**: campos únicos del alumno y listas de elementos repetibles (porque un alumno puede tener varios títulos, varios idiomas y varias experiencias laborales).

No metas todos estos campos directamente dentro de `Alumno` ni en una sola cadena de texto; es mucho más limpio separar las entidades/clases así:

#### 1. Clase/Entidad `Curriculum`
Relación **1 a 1** con `Alumno` (`@OneToOne` hacia `Alumno`, y en `Alumno` referencia opcional al `Curriculum`):

| Campo pedido | Tipo Java recomendado | Elemento HTML en Thymeleaf | Notas |
| :--- | :--- | :--- | :--- |
| Sobre mí | `String` | `<textarea>` | En JPA usa `@Column(length = 2000)` o `@Lob` para textos largos. |
| Carnet de conducir | `boolean` (o `String` si quieres el tipo: B, A2...) | `<input type="checkbox">` (o `<select>`) | Si es checkbox booleano, Thymeleaf lo bindea directo con `th:field`. |
| Coche propio | `boolean` | `<input type="checkbox">` | Igual que el anterior. |
| Aptitudes | `String` (o `List<String>`) | `<textarea>` o `<input type="text">` | Lo más sencillo es un campo de texto separado por comas (ej. "Java, Trabajo en equipo, SQL") o lista. |

#### 2. Clases/Entidades para los bloques repetibles (relación 1 a muchos con `Curriculum`)

- **Titulación (`Titulacion`)** (`@ManyToOne` hacia `Curriculum`):
  - `nombreTitulo` (`String`, ej. "CFGS Desarrollo de Aplicaciones Web")
  - `centro` (`String`, opcional pero muy útil)
  - `anioFinalizacion` (`Integer` o `LocalDate`, opcional)

- **Idioma (`Idioma`)** (`@ManyToOne` hacia `Curriculum`):
  - `nombre` (`String`, ej. "Inglés")
  - `nivel` (`String`, ej. "B2", "C1", "Nativo" — ideal para un `<select>` en HTML)

- **Experiencia laboral (`ExperienciaLaboral`)** (`@ManyToOne` hacia `Curriculum`):
  - `nombreEmpresa` (`String`)
  - `puesto` (`String`, muy recomendable incluirlo)
  - `fechaInicio` (`LocalDate` con `@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)`)
  - `fechaFin` (`LocalDate` con `@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)` — **debe poder quedar vacío** si sigue trabajando ahí actualmente)
  - `descripcion` (`String`, opcional, `<textarea>` breve de funciones)

> **Nota sobre JPA:** En `Curriculum`, cada lista (`titulaciones`, `idiomas`, `experiencias`) llevará `@OneToMany(mappedBy = "curriculum", cascade = CascadeType.ALL, orphanRemoval = true)`. Así al guardar o eliminar elementos hijos se sincronizan automáticamente.

---

### Paso 5: Diseñar la nueva vista de Perfil y Currículum (`perfil.html`)

Puedes sustituir `todoEstaOk.html` (y `okController.java`) por una nueva vista `perfil.html` gestionada por un `CurriculumController` (o `PerfilController`).

#### Cómo organizar visualmente `perfil.html`

1. **Cabecera con botón de Cerrar Sesión:**
   - Saludo personalizado con `th:text="${alumno.nombre}"` y un botón/formulario `POST` a `/logout`.

2. **Sección 1 — Datos personales del alumno (solo lectura):**
   - Muestra los datos con los que se registró usando `th:text` (no inputs editables, o campos `readonly`):
     - Nombre y apellidos (`nombre`, `apellido1`, `apellido2`)
     - DNI / NIE (`dni`)
     - Fecha de nacimiento (`fecha`, formateable con `#temporals.format(alumno.fecha, 'dd/MM/yyyy')`)
     - Correo electrónico (`correo`)

3. **Sección 2 — Datos generales del currículum (formulario principal):**
   - `<form method="post" th:action="@{/perfil/curriculum}" th:object="${curriculum}">`
   - Aquí van los campos únicos:
     - `<textarea th:field="*{sobreMi}">` ("Sobre mí")
     - `<textarea>` o `<input>` para `aptitudes`
     - Checkboxes para `carnetConducir` y `cochePropio`
   - Botón **"Guardar datos del currículum"**.
   - Feedback visual tras guardar usando `RedirectAttributes` (ej. un mensaje verde "Currículum actualizado").

4. **Sección 3, 4 y 5 — Bloques dinámicos (Titulaciones, Idiomas, Experiencia laboral):**
   - **¿Cómo gestionar listas dinámicas sin complicarte con JavaScript?**
     La forma más limpia y robusta en Spring MVC + Thymeleaf es separar cada bloque repetible en:
     1. **Una lista/tabla de los elementos ya guardados** (`th:each="exp : ${curriculum.experiencias}"`), donde cada fila tiene un pequeño formulario/botón **"Eliminar"** que envía un `POST` a `/perfil/experiencia/eliminar/{id}`.
     2. **Un mini-formulario independiente justo debajo** para añadir uno nuevo (`POST /perfil/experiencia/agregar` con `th:object="${nuevaExperiencia}"`).
   - *Por qué hacerlo así:* Si intentas meter todo (datos del CV + N experiencias + N títulos + N idiomas) en un único `<form>` gigante, al añadir o borrar filas dinámicamente con JavaScript suelen desincronizarse los índices (`experiencias[0]`, `experiencias[1]`) y Spring falla al hacer el binding. Con mini-formularios por bloque no necesitas nada de JavaScript y cada operación es clara y segura.

---

### Paso 6: Controladores y resumen de rutas

Te conviene organizar los controladores por responsabilidad (puedes renombrar o reemplazar `okController.java`):

1. **`indexController.java`**
   - `GET /` -> muestra `index.html` con botones de Registro y Login.

2. **`AuthController.java`** (o ampliando `AlumnoController.java`)
   - `GET /registro` -> prepara `new Alumno()` y muestra `form.html`.
   - `POST /registro` -> valida DNI/NIE y correo único, guarda el alumno, inicia sesión y redirige a `/perfil` (o a `/login`).
   - `GET /login` -> muestra `login.html`.
   - `POST /login` -> valida credenciales, guarda `alumnoId` en `HttpSession` y redirige a `/perfil`.
   - `POST /logout` -> invalida `HttpSession` y redirige a `/`.

3. **`PerfilController.java`** (reemplaza a `okController.java`)
   - **Regla en todos sus métodos:** comprobar primero si `session.getAttribute("alumnoId")` existe; si es `null`, devolver `redirect:/login`.
   - `GET /perfil` -> carga el `Alumno` y su `Curriculum` (si aún no tiene currículum creado, crea una instancia vacía asociada a ese alumno), carga también objetos vacíos `nuevaTitulacion`, `nuevoIdioma`, `nuevaExperiencia` para los mini-formularios, y devuelve `perfil.html`.
   - `POST /perfil/curriculum` -> actualiza `sobreMi`, `aptitudes`, `carnetConducir` y `cochePropio`, guarda y hace `redirect:/perfil`.
   - `POST /perfil/titulacion/agregar` y `POST /perfil/titulacion/eliminar/{id}` -> añade o elimina una titulación verificando que pertenezca al alumno en sesión, y hace `redirect:/perfil`.
   - `POST /perfil/idioma/agregar` y `POST /perfil/idioma/eliminar/{id}` -> igual para idiomas.
   - `POST /perfil/experiencia/agregar` y `POST /perfil/experiencia/eliminar/{id}` -> igual para experiencias (validando opcionalmente que `fechaFin` no sea anterior a `fechaInicio` cuando `fechaFin` no es nula).

> **Detalle de seguridad importante:** Cuando recibas un `{id}` para eliminar una experiencia, titulación o idioma, comprueba siempre en el servidor que ese registro pertenece al `Curriculum` del alumno que está en `HttpSession`, para evitar que alguien borre datos de otro alumno cambiando el ID en la URL.

---

## 5. Orden recomendado para implementarlo sin bloqueos

1. **Añadir JPA + H2 local (base ya en Spring Boot 4.2.0 y Java 25):** Añade `spring-boot-starter-data-jpa`, `com.h2database:h2` y `spring-boot-h2console` en `pom.xml`, configura la BD H2 en archivo local (`jdbc:h2:file:./data/alumnosdb`) en `application.properties` y verifica que la app arranca con `mvn spring-boot:run` y puedes entrar a `/h2-console`.
2. **Entidad `Alumno` (Modelo) + `AlumnoRepository`:** Marca `Alumno` con `@Entity`, añade `id`, `correo`, `password`, actualiza la validación para aceptar **DNI o NIE**, crea `AlumnoRepository` (`findByCorreo`, `existsByCorreo`, `existsByDni`) y prueba el registro guardando en H2.
3. **Portada y Login:** Actualiza `index.html`, crea `login.html`, implementa `POST /login` con `HttpSession` y `POST /logout`.
4. **Vista `perfil.html` básica:** Crea `PerfilController` protegido por sesión y muestra primero solo los datos personales del alumno (`nombre`, `apellido1`, `apellido2`, `fecha`, `dni`, `correo`).
5. **Entidad `Curriculum` (campos simples):** Crea `Curriculum` + `CurriculumRepository` e implementa el formulario para guardar "Sobre mí", "Aptitudes", "Carnet de conducir" y "Coche propio".
6. **Bloques repetibles:** Añade de uno en uno (`Titulacion`, `Idioma`, `ExperienciaLaboral`) con su listado + botón añadir + botón eliminar.
7. **Estilos (CSS / Bootstrap):** Una vez funcione todo el flujo, añade Bootstrap (por CDN o local) en tus plantillas para dar formato de currículum limpio a `perfil.html`, tarjetas a `index.html` y mejor aspecto a los formularios.

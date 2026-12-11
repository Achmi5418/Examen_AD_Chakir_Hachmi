# AGENTS.md: Examen Acceso a Datos - Taller Mecánico

## 1. Contexto

Aplicación Java (Maven) que gestiona los clientes y las citas de un taller mecánico.
Los datos de partida llegan en `clientes.json`. La aplicación:
- Carga el JSON en memoria (H1).
- Genera la agenda de un día en un fichero de texto (H2).
- Importa los clientes a MySQL con JDBC (H3, H5).
- Registra citas con JDBC (H4).
- Guarda, consulta y corrige clientes y citas con Hibernate (H6 a H9).

El alumno entrega el repositorio con un commit por historia. Solo se entregan el esquema de la BD (Anexo A) y `clientes.json` (Anexo B). Todo lo demás lo crea el alumno.

---

## 2. REGLAS DE TRABAJO (OBLIGATORIAS)

1. Implementa **una sola historia cada vez**, en el orden de la sección 6.
2. Tras cada historia:
   a. Compila con `mvn compile`.
   b. Ejecuta su prueba desde `Main`.
   c. **PARA** y muestra el bloque de parada (sección 3).
3. **No ejecutes `git add`, `git commit` ni `git push`.** Los commits los hace el alumno a mano.
4. No avances a la siguiente historia hasta que el alumno escriba "continúa".
5. Un commit = un cambio lógico y completo. No mezcles historias en un mismo paso.
6. Si una prueba necesita la base de datos en un estado concreto, pide al alumno que la reinicie ejecutando el Anexo A antes de seguir.
7. **Antes de añadir o modificar un método que no aparezca en este documento, pregunta al alumno.**
8. Antes de empezar, haz las preguntas de la sección 7 y espera la respuesta.
9. **Usa solo métodos y clases que aparezcan en los ejemplos de clase del profesor.** Si necesitas algo que no aparece en ellos (por ejemplo `session.persist`, `join fetch` o anotaciones de relaciones que no hayas visto), **pregunta antes de usarlo**. No lo elijas por tu cuenta.

---

## 3. Bloque de parada (formato exacto)

Cada vez que termines una historia (o un paso de configuración), muestra este bloque y no hagas nada más:

```
=== PARAR: COMMIT ===
Mensaje:        H<n> <nombreHistoria>        (ejemplo: H1 leerClientes)
Archivos:       lista de archivos nuevos o modificados en este paso
Qué hace:       explicación en 2-3 frases, en lenguaje sencillo, para que el alumno la use como texto del commit
Prueba:         qué has ejecutado y qué salida has obtenido
Esperando:      escribe "continúa" cuando hayas hecho el commit
=== FIN ===
```

---

## 4. Metodología del profesor (estilo de código)

- **Código sencillo y fácil de entender. No optimices.** Usa bucles `for` clásicos y `if`.
- **No uses `break`, `continue` ni `return;` para controlar el flujo.** Usa variables `boolean` con nombres descriptivos.
- Se permite `return valor;` solo cuando el método devuelve un resultado.
- **Los métodos se llaman exactamente como su historia** (`leerClientes`, `generarAgenda`, `importarClientes`, `registrarCita`, `facturacionPorCliente`, `guardarClienteConCitas`, `buscarFichaCompleta`, `moverCita`, `citasCaras`).
- **JDBC:** `DriverManager.getConnection(url, usuario, password)`, `try-with-resources`, `PreparedStatement` y `ResultSet`. Usa `commit` y `rollback` cuando haya transacción.
- **Hibernate:** `new Configuration().configure().buildSessionFactory()`, `session.find`, `session.createQuery`, `session.remove` y `beginTransaction`/`commit`/`rollback`. Para guardar, usa solo lo que aparezca en los ejemplos; si no sabes cuál usar, pregunta.
- **Lombok:** `@Data` está permitido. En relaciones bidireccionales, cuidado con `toString` y `hashCode`: pregunta antes de añadir `@ToString.Exclude` o `@EqualsAndHashCode.Exclude`.
---

## 5. Stack, configuración y arquitectura

### 5.1 Tecnologías
- Java 27 (`maven.compiler.release` 27) y Maven.
- Dependencias en `pom.xml`:
    - `org.hibernate.orm:hibernate-core:7.4.13.Final`
    - `com.mysql:mysql-connector-j:26.10.0`
    - `org.projectlombok:lombok:1.18.48` (scope `provided`)
    - `com.fasterxml.jackson.core:jackson-databind:2.18.2`
    - `com.fasterxml.jackson.datatype:jackson-datatype-jsr310:2.18.2` (misma versión que databind)

### 5.2 Base de datos
- Nombre: `taller_clientes`. Esquema: Anexo A (tablas `cliente` y `cita`, en singular).
- Puerto, usuario y contraseña: **no escribir contraseñas reales en el código ni en el repositorio.** Usa los valores de ejemplo `PUERTO`, `USUARIO` y `PASSWORD`, y pide al alumno que los cambie en local.
- `hibernate.cfg.xml` en `src/main/resources`, con `hibernate.hbm2ddl.auto` en `validate` y las dos entidades mapeadas.

### 5.3 Entidades y mapeo
- **`Cliente`** → tabla `cliente`. Campos: `Integer id` (IDENTITY), `nombre`, `tipo`, `fechaAlta` (`fecha_alta`, `LocalDate`), `personaContacto` (`persona_contacto`), `telefonoContacto` (`telefono_contacto`), `ultimaCita` (`ultima_cita`, `LocalDate`) y `List<Cita> citas` con `@OneToMany(mappedBy = "cliente", cascade = CascadeType.ALL)`.
- **`Cita`** → tabla `cita`. Campos: `Integer id` (IDENTITY), `fecha` (`LocalDate`), `motivo`, `importe` (`BigDecimal`) y `Cliente cliente` con `@ManyToOne` y `@JoinColumn(name = "cliente_id")`.
- Los ids de la BD son `INT`, así que en Java son `Integer`, no `Long`.

### 5.4 Ficheros de datos
- `clientes.json` (Anexo B) en la raíz del proyecto.
- Fechas en formato `yyyy-MM-dd`. El `ObjectMapper` debe registrar `new JavaTimeModule()`.
- Los `record` `ClienteJson` y `CitaJson` representan el JSON. Antes de guardar, se convierten en entidades (`Cliente` y `Cita`).

### 5.5 Clases
- `models`: `Cliente`, `Cita`, `ClienteJson` (record), `CitaJson` (record).
- `services`:
    - `FicherosService`: lee el JSON (H1) y genera la agenda (H2). No usa la BD.
    - `JdbcService`: configura la conexión JDBC, importa clientes (H3), registra citas (H4) y calcula la facturación (H5).
    - `HibernateService`: crea su propio `SessionFactory` y gestiona H6, H7, H8 y H9.
- `Main`: ejecuta H1 a H9 en orden, con los comentarios `// H1`, `// H2`, etc. Cierra el `SessionFactory` al final.

Cada servicio gestiona su propia conexión. JDBC y Hibernate apuntan a la misma BD, pero no comparten transacción.

---

## 6. Plan de commits (en este orden)

Para cada paso: implementa, prueba, para y muestra el bloque de la sección 3.

**Paso 0. Estructura inicial del proyecto Maven y .gitignore**
- Crear `pom.xml` (sección 5.1) y `.gitignore` con `target/`, `.idea/` y `*.iml`.
- Compilar. Parar.

**Paso 1. H1 leerClientes**
- Crear `ClienteJson` y `CitaJson` (records), y `FicherosService.leerClientes(String ruta)` que devuelve `List<ClienteJson>`.
- Copiar `clientes.json` (Anexo B) en la raíz del proyecto.
- Prueba: en `Main`, leer el fichero e imprimir el número de clientes y el nombre de cada uno.
- Parar.

**Paso 2. H2 generarAgenda**
- `FicherosService.generarAgenda(LocalDate fecha, List<ClienteJson> clientes)`. Filtra las citas de esa fecha, las ordena por nombre de cliente y escribe `agenda_yyyy-MM-dd.txt`.
- Formato (Anexo C):
  ```
  AGENDA DEL 2025-03-05
  =====================
  Hermanos Pardo - Cambio de aceite
  Transportes Lara - Revisión de frenos

  Total de citas: 2
  ```
- Si no hay citas ese día, el fichero se genera y dice "No hay citas para este día" con total 0.
- Prueba: generar la agenda del 2025-03-05 y revisar el fichero.
- Parar.

**Paso 3. Configuración de la conexión JDBC**
- `JdbcService` con un método privado `conectar()` que usa `DriverManager`.
- Prueba: abrir la conexión e imprimir "Conexión OK".
- Parar.

**Paso 4. H3 importarClientes**
- `int importarClientes(List<ClienteJson> clientes)`. Inserta solo los clientes que no existen (mismo `nombre` y misma `persona_contacto`) y devuelve cuántos insertó.
- Prueba: ejecutarlo dos veces seguidas. La primera inserta N clientes y la segunda inserta 0. (Antes de la primera prueba, pide reiniciar la BD.)
- Parar.

**Paso 5. H4 registrarCita**
- `void registrarCita(int clienteId, LocalDate fecha, String motivo, BigDecimal importe)`. Inserta la cita y actualiza `ultima_cita` del cliente, en **una sola transacción**: o se hacen las dos operaciones, o ninguna.
- Prueba 1: registrar una cita a un cliente existente y comprobar `ultima_cita`.
- Prueba 2: registrar una cita a un cliente que no existe. Debe hacer rollback y no insertar nada.
- Parar.

**Paso 6. H5 facturacionPorCliente**
- `Map<Integer, BigDecimal> facturacionPorCliente()`. Suma el importe de las citas de cada cliente, por id.
- Prueba: imprimir el total por cliente.
- Parar.

**Paso 7. Configuración de Hibernate**
- `hibernate.cfg.xml`, entidades `Cliente` y `Cita` (sección 5.3), y `HibernateService` con su `SessionFactory`.
- Prueba: arrancar el `SessionFactory` sin errores de validación.
- Parar.

**Paso 8. H6 guardarClienteConCitas**
- `void guardarClienteConCitas(Cliente cliente)`. Asigna el cliente a cada cita y guarda todo con `session.persist(cliente)` en **una sola transacción** (gracias al cascade).
- Prueba: guardar un cliente nuevo con dos citas y comprobarlo en la BD.
- Parar.

**Paso 9. H7 buscarFichaCompleta**
- `Cliente buscarFichaCompleta(Integer clienteId)`. Devuelve el cliente con sus citas ya cargadas, para que sean accesibles después de cerrar la sesión (usa `left join fetch`).
- Prueba: imprimir la ficha de un cliente con todas sus citas.
- Parar.

**Paso 10. H8 moverCita**
- `void moverCita(Integer citaId, Integer clienteDestinoId)`. En una transacción, cambia el cliente de la cita. La fecha, el motivo y el importe se conservan.
- Prueba: mover una cita y comprobar que deja de estar en el cliente original y aparece en el de destino.
- Parar.

**Paso 11. H9 citasCaras**
- `List<Cita> citasCaras(BigDecimal importeMinimo)`. Consulta JPQL con `join fetch` al cliente, filtrando `importe > :minimo` y ordenando de mayor a menor importe.
- Prueba: listar las citas con importe mayor que 100 y mostrar fecha, motivo, importe, nombre del cliente y persona de contacto.
- Parar.

**Paso 12. Main completo**
- `Main` llama a H1 a H9 en orden, con su comentario `// Hn`. Cierra el `SessionFactory` al final.
- Prueba: ejecutar `Main` completo sobre la BD vacía (Anexo A).
- Parar.

**Paso 13. README**
- `README.md` con cómo configurar la BD, el puerto y las credenciales, y cómo ejecutar `Main`.
- Parar.

---

## 7. Preguntas que debes hacer al alumno ANTES de empezar

1. ¿Qué puerto, usuario y contraseña tiene su MySQL? (No se guardan en el repositorio.)
2. ¿El paso H3 (`importarClientes`) inserta también las citas de cada cliente nuevo, o solo el cliente? El enunciado dice "solo los clientes", así que por defecto inserta solo el cliente.
3. ¿Cuál es el nombre del paquete base? (Por ejemplo, `cesur.dam.g1`.)
14. 
15. Antes de usar cualquier método o anotación que no aparezca en los ejemplos de clase (por ejemplo, para guardar un cliente con sus citas, o para la relación `@OneToMany`/`@ManyToOne`), ¿lo confirmo contigo primero?

No empieces con el Paso 0 hasta tener las respuestas.

---

## 8. Formato del repositorio

- El proyecto completo, sin la carpeta `target/`.
- Los ficheros que genere el programa (`agenda_*.txt`) pueden quedar en el repositorio, como prueba de la H2.
- Repositorio público en GitHub.
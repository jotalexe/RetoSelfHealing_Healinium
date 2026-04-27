# RetoSelfHealing_Healinium

Proyecto de automatización de pruebas con **SerenityBDD + Cucumber + Screenplay** e integración de **Healenium** para self-healing de localizadores sobre [SauceDemo](https://www.saucedemo.com/).

---

## Tecnologías

| Tecnología | Versión |
|---|---|
| Java | 11+ |
| Gradle | 7.x |
| SerenityBDD | 3.7.1 |
| Cucumber | 7.11.1 |
| Healenium-web | 3.4.4 |
| WebDriverManager | 5.7.0 |
| PostgreSQL (Docker) | 14-alpine |

---

## Estructura del proyecto

```
src/
├── main/java/com/saucedemo/
│   ├── HealeniumDriverFactory.java          # Fábrica WebDriver + SelfHealingDriver
│   └── screenplay/
│       ├── ui/
│       │   ├── LoginPage.java               # Localizadores página de login
│       │   ├── ProductosPage.java           # Localizadores página de productos
│       │   └── CarritoPage.java             # Localizadores página del carrito
│       ├── tasks/
│       │   ├── IngresarCredenciales.java    # Tarea: ingresar usuario y contraseña
│       │   ├── ClickEnBotonLogin.java       # Tarea: clic en botón de login
│       │   ├── IniciarSesion.java           # Tarea compuesta: login completo
│       │   └── AgregarAlCarrito.java        # Tarea: agregar producto al carrito
│       └── questions/
│           ├── PaginaDashboard.java         # Pregunta: título del dashboard
│           ├── MensajeError.java            # Pregunta: mensaje de error de login
│           ├── ContadorCarrito.java         # Pregunta: contador del carrito
│           └── ItemEnCarrito.java           # Pregunta: nombre del ítem en carrito
└── test/
    ├── java/com/saucedemo/
    │   ├── hooks/CucumberHooks.java         # Hooks Cucumber (Before/After)
    │   ├── runner/
    │   │   ├── LoginRunner.java             # Runner todos los @smoke
    │   │   └── ProductosRunner.java         # Runner escenarios de productos
    │   └── stepdefinitions/
    │       ├── LoginStepDefinitions.java    # Steps de login
    │       └── ProductosStepDefinitions.java # Steps de productos
    └── resources/
        ├── features/
        │   ├── login/login.feature          # Escenarios de login
        │   └── productos/productos.feature  # Escenarios de productos
        ├── healenium.properties             # Configuración Healenium
        ├── serenity.conf                    # Configuración SerenityBDD
        └── logback-test.xml                 # Configuración de logs
```

---

## Credenciales de prueba

| Usuario | Contraseña | Estado |
|---|---|---|
| `standard_user` | `secret_sauce` | Activo (login exitoso) |
| `locked_out_user` | `secret_sauce` | Bloqueado |
| `usuario_invalido` | `cualquier_clave` | No existe |

---

## Prerrequisitos

1. **Java 11+** instalado y `JAVA_HOME` configurado.
2. **Docker Desktop** instalado y en ejecución.
3. **Google Chrome** instalado (WebDriverManager descarga el driver automáticamente).

---

## Configuración e instalación

### 1. Clonar el repositorio

```bash
git clone https://github.com/<tu-usuario>/RetoSelfHealing_Healinium.git
cd RetoSelfHealing_Healinium
```

### 2. Levantar la infraestructura Healenium

```bash
docker-compose up -d
```

Esto inicia:
- **healenium-db** – PostgreSQL 14 en el puerto `5432`
- **healenium-backend** – API REST Healenium en el puerto `7878`

Verificar que esté activo:
```bash
curl http://localhost:7878/healenium/info
```

Dashboard de reportes Healenium: [http://localhost:7878/healenium/report](http://localhost:7878/healenium/report)

### 3. Compilar el proyecto

```bash
./gradlew compileTestJava
```

---

## Ejecución de pruebas

### Todos los escenarios `@smoke`

```bash
./gradlew test
```

### Solo escenarios de login

```bash
./gradlew test -Dcucumber.filter.tags="@login"
```

### Solo escenarios de productos

```bash
./gradlew test -Dcucumber.filter.tags="@productos"
```

### Solo login exitoso

```bash
./gradlew test -Dcucumber.filter.tags="@login_exitoso"
```

### Generar reporte Serenity

```bash
./gradlew aggregate
```

El reporte HTML se genera en: `target/site/serenity/index.html`

---

## Configuración Healenium

Archivo `src/test/resources/healenium.properties`:

```properties
recovery-tries=3        # Intentos de curación antes de fallar
score-cap=0.6           # Similitud mínima (0.0 – 1.0) para aceptar candidato
heal-enabled=true       # Activar/desactivar self-healing
serverHost=localhost    # Host del backend Healenium
serverPort=7878         # Puerto del backend Healenium
imitateTypes=false
```

### Cómo funciona el Self-Healing

1. **Primera ejecución**: Healenium registra el árbol DOM de cada elemento localizado en PostgreSQL.
2. **Ejecución posterior con localizador roto**: Si un elemento no se encuentra, Healenium busca en el árbol DOM guardado el elemento más similar y lo usa automáticamente.
3. **Evidencia**: El log mostrará `[Healenium] Element healed: ...` y en el dashboard (`/healenium/report`) aparecerá el historial de curaciones.

---

## Escenarios automatizados

### Feature: Login (`@login`)

| Tag | Escenario | Resultado esperado |
|---|---|---|
| `@login_exitoso` | Login con `standard_user` / `secret_sauce` | Dashboard con título "Products" |
| `@login_invalido` | Login con credenciales incorrectas | Mensaje de error |
| `@login_usuario_bloqueado` | Login con `locked_out_user` | Mensaje de usuario bloqueado |

### Feature: Productos (`@productos`)

| Tag | Escenario | Resultado esperado |
|---|---|---|
| `@agregar_carrito` | Agregar Sauce Labs Backpack | Contador = "1", ítem en carrito |
| `@agregar_multiples` | Agregar Backpack + Bike Light | Contador = "2" |

---

## Control de versiones

```bash
# Crear y subir la rama principal
git checkout -b main
git add .
git commit -m "feat: configuración inicial proyecto SerenityBDD + Healenium"

# Commit de implementación
git add src/
git commit -m "feat: implementación automatización login y productos SauceDemo"

# Commit de self-healing
git commit -m "feat: integración Healenium self-healing con SelfHealingDriver"

# Commit de evidencias
git commit -m "docs: evidencias self-healing y reporte Serenity"

# Tag de versión
git tag -a v1.0 -m "Release v1.0 - Automatización SauceDemo con Healenium Self-Healing"
git push origin main --tags
```

---

## Detener la infraestructura

```bash
docker-compose down
```

Para también eliminar los datos guardados:
```bash
docker-compose down -v
```

---

## Autor

Proyecto desarrollado como reto de automatización con SerenityBDD + Cucumber + Screenplay + Healenium Self-Healing.

# ZAFE Android - Grupo 20

Trabajo Práctico Integrador N.º 2 - App Android + backend + cloud
Aplicaciones Móviles y Cloud Computing · Tecnicatura Universitaria en Tecnologías de Programación
Docentes: Eduardo Mónaco · Heber Alonso

> **Importante para quien corrige:** la API está publicada en un servicio gratuito que se duerme tras unos minutos sin uso. La primera carga puede tardar entre 30 y 60 segundos. Antes de probar la app, abrí en el navegador la URL de la API (sección 1) y esperá a que responda. Después anda con normalidad.

---

## 1. Presentación

**ZAFE** es una app para gestionar el stock de un negocio chico: cargás los productos con su cantidad, su stock mínimo y su fecha de vencimiento, y la app te dice si cada producto está vigente, vencido o con stock bajo. Esta es la versión **Android (Java)** de la app web del TP N.º 1, y usa el mismo backend.

**¿Por qué ZAFE?** Fue el nombre ganador de la votación del grupo. Viene de "zafar" en lunfardo y suena a *safe* (seguro en inglés): tu stock a salvo.
El proyecto ZAFE comenzó como trabajo grupal en el TP N.º 1. Desde el TP N.º 2 lo desarrollo de forma individual.

| Dato                                | Detalle                                                |
|-------------------------------------|--------------------------------------------------------|
| Nombre de la app                    | ZAFE                                                   |
| Tema                                | Gestor de stock                                        |
| Integrantes                         | Velazquez Yanina                                       |
| Repositorio de la app Android       | https://github.com/Yani-V/Zafe.git                     |
| Repositorio del backend (TP N.º 1)  | https://github.com/Yani-V/zafe-app-upso-g20            |
| URL de la API de productos          | https://zafe-app-upso-g20.onrender.com/api/productos.php |
| Proveedor de la API (PHP)           | Render (servicio web gratuito con Docker)              |
| Proveedor de la base de datos       | TiDB Cloud (MySQL compatible, plan gratuito)           |
| Servicio cloud de la app            | Firebase Authentication                                |
| Video de demostración               | https://youtube.com/shorts/NTWXn6naa3Y                 |
| Video de demostración Modo Avión    | https://youtube.com/shorts/fB_WoAWsB5k                 |
|----------------------------------------------------------------------------------------------|
---

2 ## Descargar la APK

La APK lista para instalar está en la sección de Releases del repositorio:
[Descargar app-debug.apk (v1.0)](ENLACE-DEL-RELEASE)

Para instalarla en un celular Android hay que permitir la instalación desde orígenes desconocidos. Para usarla se necesita una cuenta: se puede crear desde "Crear cuenta" o usar el usuario de prueba indicado en el mensaje del campus.


## 3. Cómo correrla

**Requisitos**

- Android Studio Rabbit 1 | 2026.2.1 con JDK incluido.
- `minSdk` 24. Probada en el emulador **Medium Phone, Android API 37.0**. Dispositivo físico: Motorola.
- Conexión a internet (la app consume la API publicada en la nube).

**Pasos**

1. Clonar el repositorio y abrir la carpeta `Zafe` con **File → Open** en Android Studio.
2. Esperar a que Gradle termine de sincronizar.
3. **Archivo de configuración de Firebase:** hace falta `google-services.json` en la carpeta `app/`. **No se incluye en el repositorio** (está en el `.gitignore`). Para conseguirlo:
    1. **Archivo de configuración de Firebase:** hace falta `google-services.json` en la carpeta `app/`. **No se incluye en el repositorio** (está en el `.gitignore`). Hay dos formas de obtenerlo:
   - **Opción A (recomendada):** pedirlo a la autora (se envía por mensaje privado del campus). Copiarlo dentro de `app/` (al lado de `build.gradle.kts`) y hacer **Sync Project with Gradle Files**.
   - **Opción B (proyecto propio):** crear un proyecto en https://console.firebase.google.com, agregar una app Android con paquete `app.zafe`, activar **Authentication → Correo electrónico/contraseña** y descargar su `google-services.json`.

   *La APK entregada ya incluye la configuración, así que se puede probar sin este paso.* 

4. **URL base de la API:** está en la constante `URL_BASE` de `ApiCliente.java`. Tiene que terminar en `/`.
5. **Despertar la API:** antes de probar, abrir en el navegador `https://zafe-app-upso-g20.onrender.com/api/productos.php` y esperar a que responda (la primera vez puede tardar hasta un minuto).
6. **Elegir un emulador** (o conectar un celular con depuración USB) y apretar **Run ▶**.

**Generar la APK de depuración:** **Build → Build App Bundle(s) / APK(s) → Build APK(s)**. Queda en `app/build/outputs/apk/debug/app-debug.apk`.

---

## 4. Pantallas

| Activity                  | Qué muestra | Desde dónde se llega | Datos que recibe |
|---------------------------| --- | --- | --- |
| `CargaActivity`           | Pantalla de inicio con el logo de ZAFE y el eslogan. Animación y paso automático al ingreso | Al abrir la app | Ninguno |
| `IniciarActivity`         | Ingreso con email y contraseña (Firebase Authentication). Muestra el error si los datos son incorrectos | Desde el inicio y desde "Salir" | Ninguno |
| `CrearCuentaActivity`     | Alta de usuario con nombre, email y contraseña repetida, con validación | Desde el ingreso ("Crear cuenta") | Ninguno |
| `HomeActivity`            | Lista de productos con el estado de cada uno (Vigente, Vencido, Stock bajo), tres contadores y buscador | Después de ingresar o crear la cuenta | Ninguno (lee los productos de la API) |
| `DetalleProductoActivity` | Todos los datos de un producto, el estado y el aviso de vencimiento. Permite editar y eliminar | Al tocar una tarjeta del Home | Extras: `id`, `nombre`, `codigo`, `stock`, `minimo`, `precio`, `vencimiento`, `proveedor`, `ubicacion` |
| `NuevoProductoActivity`   | Formulario para crear un producto. Si recibe extras, funciona como **editar** | Desde "+ Producto" (Home) o "Editar" (Detalle) | Los mismos extras del detalle (solo en modo editar) |

**Navegación:** la pantalla de ingreso no queda en la pila (se cierra con `finish()` al entrar). Al guardar un producto se vuelve al Home y la lista se actualiza sola.

**Capturas:** 

| Carga | Ingreso | Crear cuenta |
|--|---|---|
| ![01.CargaActivity.jpg](Capturas_app_Zafe/01.CargaActivity.jpg) | ![02.IniciarActivity.jpg](Capturas_app_Zafe/02.IniciarActivity.jpg) | ![03.CrearCuentaActivity.jpg](Capturas_app_Zafe/03.CrearCuentaActivity.jpg) |

| Home                                           | Detalle | Nuevo producto |
|------------------------------------------------|---|---|
| ![04.HomeActivity.jpg](Capturas_app_Zafe/04.HomeActivity.jpg) | ![05.DetalleProductoActivity.png](Capturas_app_Zafe/05.DetalleProductoActivity.png) | ![06.NuevoProductoActivity.jpg](Capturas_app_Zafe/06.NuevoProductoActivity.jpg) |
---

## 5. Endpoints que usa la app

La app **no agrega ni modifica endpoints**: reutiliza la API del TP N.º 1 tal como está. Los nombres de los campos del JSON son los de la base: `nombre`, `codigo_barras`, `cantidad_stock`, `stock_minimo`, `fecha_vencimiento`, `proveedor`, `ubicacion`, `precio_unitario`.

| Método | Ruta | Para qué lo usa la app | Códigos | Estado en la app |
| --- | --- | --- | --- | --- |
| GET | `/api/productos.php` | Cargar la lista del Home | 200, 500 | Implementado |
| GET | `/api/productos.php?id=1` | Pedir un producto por su id (Detalle) | 200, 404, 500 | Implementado |
| POST | `/api/productos.php` | Alta de un producto | 201, 400, 500 | Implementado |
| PUT | `/api/productos.php?id=1` | Editar un producto | 200, 400, 404, 500 | Implementado |
| DELETE | `/api/productos.php?id=1` | Eliminar un producto | 200, 404, 500 | Implementado |

**Formato de fechas:** la API guarda y devuelve `AAAA-MM-DD`. La app la muestra y la pide como `dd/mm/aaaa` y convierte entre los dos formatos.

**Manejo de respuestas:** si la API contesta con un error (400, 404, 500), la app muestra el mensaje que devuelve la API. Si no hay respuesta (sin conexión, modo avión, servicio dormido), muestra un aviso distinto y no se cierra.

---

## 6. Servicio cloud

**Elegido: Firebase Authentication** (requisito R4), con correo y contraseña.

- **Por qué:** permite el ingreso con sesión sin guardar contraseñas en nuestro backend ni en la app.
- **Qué datos salen de la app y hacia dónde:** el email y la contraseña viajan a **Firebase (Google)**. La app no guarda la contraseña. Los datos de los productos **no** pasan por Firebase: van a la API del TP N.º 1.
- **Ver usuarios:** consola de Firebase → Authentication → Usuarios.
- **Cloud Firestore:** No se usa para los productos.

**Servicios externos del backend** (los llama el servidor PHP, no la app Android):


---

## 7. Decisiones de diseño

**Organización de pantallas.** Cada pantalla es una Activity con una sola responsabilidad: ingreso, alta de usuario, lista, detalle y formulario. El formulario se reutiliza para crear y para editar. La lista se arma en `HomeActivity` y cada tarjeta se infla desde `item_producto.xml`.

**Librerías.** Retrofit y Gson (cliente de la API REST y conversión del JSON), Firebase Authentication con `firebase-bom` y AndroidX (`AppCompat`, `ConstraintLayout`).

**API en un solo lugar.** Interfaz de Retrofit con todos los endpoints y clase cliente con la URL base. Las Activities no escriben URLs.

**Modelos separados.** Clase `Producto` con los campos de la API. Las reglas de negocio (estado del producto, formato de pesos y dólares, lectura de fechas y números) están en `ProductoUtil`, compartida por el Home y el Detalle.

**Manejo de errores.**
- *Validación antes de enviar:* el nombre es obligatorio, el código de barras debe tener 13 dígitos y el vencimiento, si se escribe, debe tener el formato `dd/mm/aaaa`.
- *Sin respuesta vs. error de la API:* se muestran avisos distintos.
- *Esperar y no repetir envíos:* el botón Guardar y el botón Eliminar se desactivan mientras se espera la respuesta, con texto "Cargando…".
- La app no se cierra con modo avión, con la API caída ni con datos inválidos.

**Estado del producto.** Se calcula igual en el Home y en el Detalle: primero Vencido (fecha anterior a hoy), después Stock bajo (stock menor o igual al mínimo) y si no, Vigente.

**Diseño visual.** El logo lo elegí yo. La paleta usa fondo amarillo claro y botones bordó; no se usa azul. Los estados del producto siguen una lógica de semáforo, con color y también con texto: verde para Vigente, ámbar para Stock bajo y rojo para Vencido. El logo aparece en el inicio y en la esquina superior de cada pantalla.

**Configuración y seguridad.** La URL base está en un solo lugar. `google-services.json` está en el `.gitignore` y nunca se subió al repositorio. No hay contraseñas, claves ni cuentas de servicio en el código.

**Textos.** Los textos de la interfaz están en `strings.xml`.

---

## 8. Limitaciones conocidas

- **La API se duerme.** Está en un servicio gratuito: la primera consulta después de un rato tarda entre 30 y 60 segundos. La app amplía el tiempo de espera para no cortar.
- **Cambio de proveedor.** El backend del TP N.º 1 estaba en Railway y su período de prueba terminó. Se volvió a publicar en Render + TiDB Cloud.
- **La cotización del dólar es un valor fijo.** La app calcula el precio en dólares con un tipo de cambio de referencia fijo en `ProductoUtil`. No consume el endpoint de cotización de la API.
- **La API no tiene autenticación.** El login de Firebase protege las pantallas de la app, pero los endpoints de la API siguen abiertos, igual que en el TP N.º 1.
- **No se probó el caso de un producto inexistente (id borrado)
---

## 9. Backend y despliegue (requisito R8)

El backend es el del TP N.º 1 (PHP + MySQL), sin cambios de endpoints. Está en https://github.com/Yani-V/zafe-app-upso-g20. El repositorio ya incluye un `Dockerfile` y el script de la base en `sql/script.sql`.

**Variables de entorno.** Se leen con `getenv()` en `api/config.php`.

| Variable | Para qué sirve |
| --- | --- |
| `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD` | Conexión MySQL |
| `RESEND_API_KEY` | Clave de Resend para los mails |
| `EMAIL_AVISOS` | Mail donde llegan los avisos de stock bajo |
| `ENTORNO` | `desarrollo` o `produccion` |

**Pasos del despliegue.**

1. **Base de datos (TiDB Cloud):** crear el cluster, crear la base, importar `sql/script.sql` y anotar host, puerto, usuario y contraseña. [COMPLETAR: nombre de la base y región]
2. **API (Render, Docker):** crear un *Web Service* desde el repositorio del TP N.º 1, elegir **Docker**, cargar las variables de entorno y desplegar.
3. **Probar:** abrir `URL/api/productos.php` desde el navegador. Tiene que devolver la lista en JSON.
4. **Para correr el backend en local:** descomprimir en `C:\xampp\htdocs\zafe`, iniciar Apache y MySQL en XAMPP e importar `sql/script.sql` desde phpMyAdmin.

**Por qué no un hosting gratuito tradicional:** los hostings tipo InfinityFree bloquean las llamadas de la app Android. Por eso se usa un servicio que corre contenedores y entrega HTTPS.

---

## 10. Cómo probar los casos de error

1. **Modo avión:** activar el modo avión y tocar Guardar o abrir la lista. La app avisa que no hay conexión y no se cierra.
2. **Datos inválidos:** dejar el nombre vacío, escribir un código de barras de menos de 13 dígitos o un vencimiento mal escrito (por ejemplo `10-10-26`). La app muestra el mensaje de validación y no envía nada.
3**Rotación:** girar el celular en cada pantalla. No se pierden los datos escritos ni se repiten envíos.
4**Atrás:** desde el Home, el botón Atrás no vuelve a la pantalla de ingreso.

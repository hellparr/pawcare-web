# PawCare Web — Spring Boot + Thymeleaf + MySQL

Proyecto web para el proyecto productivo SENA ADSO PawCare.

## 1. Tecnologías
- Java 17
- Spring Boot 3.5.16
- Spring MVC + Thymeleaf
- Spring Data JPA / Hibernate
- Spring Security
- MySQL 8.4
- Maven
- Docker / Docker Compose

## 2. Qué funciona en esta primera versión
- Página pública de inicio con identidad visual PawCare.
- Registro de usuario.
- Inicio de sesión con contraseña almacenada mediante hash BCrypt.
- Sesión protegida con Spring Security.
- Dashboard privado.
- Crear y guardar mascotas asociadas al usuario.
- Base preparada para agregar salud, citas, medicamentos, recordatorios y alimentación.

## 3. Ejecutar con Docker (recomendado)
Requisitos: Docker Desktop.

```bash
docker compose up --build
```

Abrir: http://localhost:8080

Para detener:
```bash
docker compose down
```

Los datos de MySQL quedan en el volumen `pawcare_mysql`.

## 4. Ejecutar desde IntelliJ sin Docker para la app
Puedes usar Docker solo para MySQL:

```bash
docker compose up -d mysql
```

Luego abrir el proyecto en IntelliJ y ejecutar `PawCareApplication`.

## 5. Base de datos
Por defecto:
- BD: pawcare
- Usuario: pawcare
- Contraseña local: pawcare123
- Puerto: 3306

En producción NO uses estas credenciales. Configura variables de entorno.

## 6. Rutas principales
- `/` página pública
- `/registro` crear cuenta
- `/login` iniciar sesión
- `/dashboard` panel privado
- `/mascotas` guardar mascota (POST)

## 7. Próximos módulos de PawCare
1. Editar/eliminar mascota.
2. Registro de salud.
3. Medicamentos.
4. Citas veterinarias.
5. Recordatorios.
6. Plan de alimentación.
7. Actividades/paseos.
8. Perfil de veterinario.
9. Módulo para clínicas veterinarias.
10. Pruebas con Postman/Selenium.
11. Despliegue y documentación técnica/usuario.

## 8. Despliegue gratis: Render (app) + TiDB Cloud Starter (base de datos)
TiDB es compatible con MySQL, así que se usa el mismo driver.

### Base de datos (TiDB Cloud)
1. Crear una cuenta en https://tidbcloud.com (el plan Starter no pide tarjeta).
2. Crear una instancia **Starter** en AWS Oregon (`us-west-2`), la misma zona de Render.
3. En el SQL Editor ejecutar: `CREATE DATABASE pawcare;`
4. Abrir **Connect**, generar la contraseña y copiar host y usuario (el usuario tiene un prefijo, por ejemplo `abc123.root`).

### Aplicación (Render)
1. Subir el proyecto a GitHub.
2. En Render: **New > Blueprint** y elegir el repositorio (usa `render.yaml`).
3. Completar las variables:

| Variable | Valor |
|---|---|
| `DB_URL` | `jdbc:mysql://<host>:4000/pawcare?sslMode=VERIFY_IDENTITY&serverTimezone=UTC` |
| `DB_USERNAME` | `<prefijo>.root` |
| `DB_PASSWORD` | la contraseña generada en TiDB |
| `ADMIN_EMAIL` | correo de la primera cuenta de administrador |
| `ADMIN_PASSWORD` | contraseña propia y segura; sin ella no se crea el administrador |

`SPRING_PROFILES_ACTIVE=prod` ya viene definido en `render.yaml`.

## 9. Límites del plan gratuito
- Render apaga el servicio tras 15 minutos sin visitas y tarda cerca de un minuto en despertar. **Antes de una presentación, abrir la página unos minutos antes.**
- TiDB Starter incluye 5 GiB de datos y 50 millones de Request Units al mes; al superarlos rechaza conexiones nuevas hasta el mes siguiente.
- Las tablas se crean solas con `ddl-auto=update`, suficiente para un MVP. Antes de tener usuarios reales conviene pasar a migraciones con Flyway.

## 10. Seguridad
Nunca subas contraseñas reales al repositorio. Usa variables de entorno/secretos. Las contraseñas de los usuarios no se guardan en texto plano: se codifican con BCrypt.

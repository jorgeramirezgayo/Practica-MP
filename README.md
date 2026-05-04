> [!CAUTION]
> Este proyecto requiere tener instalado **Maven** y un servidor **MySQL** (por ejemplo, mediante XAMPP).

## 📦 Requisitos previos

Antes de comenzar, asegúrate de tener instalado:

* **Java JDK 21** (versión compatible con el proyecto)
* **Maven**
* **XAMPP** (o cualquier alternativa con MySQL)

---

## 🗄️ Configuración de la base de datos

1. **Descargar e instalar XAMPP**
   Puedes descargarlo desde: https://www.apachefriends.org/

2. **Iniciar servicios necesarios**

   * Abrir el panel de control de XAMPP
   * Iniciar:

     * `Apache`
     * `MySQL`

3. **Acceder a phpMyAdmin**

   * Haz clic en el botón **Admin** junto a MySQL
   * Se abrirá automáticamente en el navegador

4. **Importar la base de datos**

   * Ir a la pestaña **Importar**
   * Seleccionar el archivo `database.sql`
   * Ejecutar la importación

5. **Cargar datos de prueba**

   * Seleccionar la base de datos recién creada
   * Ir a la pestaña **SQL**
   * Pegar el contenido del archivo `test_data.sql`
   * Ejecutar la consulta

---

## ⚙️ Instalación de Maven

Si no tienes Maven instalado, puedes seguir este tutorial:
https://www.youtube.com/watch?v=rl5-yyrmp-0

Para comprobar que Maven está correctamente instalado, ejecuta:

```sh
mvn -v
```

---

## 🚀 Ejecución del proyecto

Abre una terminal en la raíz del proyecto y ejecuta:

### 1. Instalar dependencias y compilar

```sh
mvn clean compile
```

### 2. Ejecutar la aplicación

```sh
mvn exec:java
```

---

## 🧪 Ejecutar tests

Para ejecutar las pruebas automatizadas:

```sh
mvn test
```

---

## 📝 Notas adicionales

* Asegúrate de que la configuración de conexión a la base de datos (usuario, contraseña, puerto, etc.) coincide con la de tu entorno local.
* Si encuentras errores al ejecutar Maven, revisa que la variable de entorno `JAVA_HOME` esté correctamente configurada.
* Puedes usar cualquier cliente MySQL alternativo si no deseas usar phpMyAdmin.

---

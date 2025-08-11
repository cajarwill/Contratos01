# Configuración de Credenciales para Google Sheets API

Este directorio debe contener el archivo `credentials.json` necesario para la autenticación con la API de Google Sheets.

## Pasos para obtener el archivo credentials.json

1. **Crear un proyecto en Google Cloud Platform**:
   - Accede a [Google Cloud Console](https://console.cloud.google.com/)
   - Crea un nuevo proyecto o selecciona uno existente

2. **Habilitar la API de Google Sheets**:
   - En el menú lateral, navega a "APIs y servicios" > "Biblioteca"
   - Busca "Google Sheets API" y habilítala para tu proyecto

3. **Crear credenciales**:
   - En el menú lateral, navega a "APIs y servicios" > "Credenciales"
   - Haz clic en "Crear credenciales" y selecciona "ID de cliente OAuth"
   - Configura la pantalla de consentimiento OAuth si se te solicita
   - Para el tipo de aplicación, selecciona "Aplicación de escritorio"
   - Asigna un nombre a tu cliente OAuth (por ejemplo, "Contratos App")
   - Haz clic en "Crear"

4. **Descargar el archivo de credenciales**:
   - Después de crear las credenciales, se te dará la opción de descargar el archivo JSON
   - Descarga este archivo y renómbralo como `credentials.json`
   - Coloca el archivo en este directorio (`src/main/resources/credentials/`)

## Notas importantes

- **No compartas ni subas el archivo credentials.json a repositorios públicos**
- La primera vez que ejecutes la aplicación, se te pedirá autorizar el acceso a Google Sheets
- Se creará un directorio `tokens` en la raíz del proyecto para almacenar los tokens de acceso
- El ID de la hoja de cálculo ya está configurado en `application.yml` con el valor: `1desPjj-ww0JfbixweTxSL9QL0B8QO2ZZTETcPns4h04`

## Estructura de la hoja de cálculo

La aplicación espera que la hoja de cálculo tenga las siguientes hojas:

1. **Contratos**: Información sobre los contratos
2. **Pedidos**: Información sobre los pedidos asociados a los contratos

Consulta la documentación de la aplicación para más detalles sobre la estructura esperada de cada hoja.

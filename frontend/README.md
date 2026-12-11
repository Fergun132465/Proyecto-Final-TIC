# Panel técnico

React, TypeScript y Tailwind CSS. Con Node.js 24, ejecuta `npm ci` y `npm run dev`. Vite reenvía `/api` al backend local. En Docker, Nginx usa el servicio `backend` de la red de Compose. Ejecuta `npm run build` para verificar tipos y generar el sitio.

El panel permite buscar solicitudes, filtrar por estado, revisar el diagnóstico preliminar, guardar observaciones técnicas y actualizar el estado de atención. Los indicadores se calculan con todas las incidencias registradas.

# Fase 1 — auditoría actual de las 115 motocicletas

Última actualización: 15 de diciembre de 2026.

## Inventario y fichas técnicas

El catálogo activo contiene **115 motocicletas únicas**. La cobertura técnica actual se compone de:

| Origen de la ficha | Motos activas | Estado |
|---|---:|---|
| Fichas anteriores conservadas | 19 | 11 OEM verificadas, 2 OEM parciales, 1 conflicto de variante y 5 fichas parciales aportadas por el usuario |
| Fichas añadidas al índice de investigación | 96 | 66 OEM verificadas, 26 independientes parciales, 3 OEM parciales y 1 conflicto de variante |
| **Total activo** | **115 / 115** | **Sin fallback genérico por clase** |

El archivo de fichas anterior conserva cuatro registros que ya no pertenecen al catálogo activo: `yamaha_yz250`, `ducati_panigale_v4s`, `bmw_s1000rr` y `kawasaki_h2r`. No se cuentan como motocicletas activas ni como cobertura adicional.

Las pruebas de catálogo comprueban los 115 IDs, la unicidad, que cada moto activa resuelva una ficha y que las fichas tengan rutas técnicas, visuales y acústicas. Una ruta visual o acústica puede ser una búsqueda individualizada, no necesariamente una foto o grabación validada. Los valores que la fuente no publica se mantienen pendientes o nulos; los estados parciales y los conflictos de mercado no deben presentarse como homologación OEM completa.

## Referencias visuales y acústicas

Cada ficha tiene una ruta para localizar fotos del modelo y otra para localizar vídeos de sonido. En la mayoría de los casos son búsquedas por marca, modelo y variante. Eso facilita la investigación, pero **no equivale a haber elegido y comprobado una fotografía concreta ni a tener un archivo de audio real descargado**.

Hay algunas referencias audiovisuales directas descritas en `FASE_1_ESTADO_REAL.md`, pero no existe todavía un paquete de 115 grabaciones OEM seleccionadas, limpias, identificadas por año/variante y con permisos documentados.

## Modelos 3D

El renderizador actual construye motocicletas mediante geometría procedural. Los 115 IDs se asocian a perfiles visuales dentro de 26 familias, con geometría general de scooter, commuter, naked, deportiva, enduro, motard y otras arquitecturas.

Esto **no son 115 mallas 3D OEM exclusivas**. Todavía se comparten proporciones y piezas entre modelos de la misma familia; las siluetas, depósitos, carenados, chasis, faros, asiento, escape y detalles deben contrastarse individualmente con referencias correctas antes de declarar cada modelo fiel.

## Sonido de motor

El audio en tiempo real es síntesis procedural, no grabaciones OEM. El perfil considera arquitectura y secuencia de encendido, y usa los datos técnicos disponibles para ajustar el carácter del pulso y el timbre. En esta actualización se separaron las formas de onda de los V-twin LC8 de 75° y los V-twin de 90° de las formas de onda de bicilíndricos paralelos. La KTM 1290 Super Duke R, Suzuki SV650 y Ducati Monster 937 tienen caracteres V-twin propios; la Yamaha R1M conserva su patrón crossplane.

Se mantiene la excepción solicitada para Freedom ZS150 y Nano 200: no reciben personalización acústica individual. Incluso una síntesis más detallada sigue siendo una aproximación; no debe anunciarse como sonido OEM grabado.

## Tacómetro, retrovisores y validación

El tacómetro usa las RPM de `RideTelemetry`, no la velocidad de la moto. Los retrovisores de primera persona usan una textura de cámara trasera con frecuencias de actualización distintas según la calidad gráfica. Falta comprobar lectura, imagen y rendimiento en un teléfono Android físico; una compilación CI no sustituye esa prueba.

## Pendiente real antes de cerrar Fase 1

1. Elegir y verificar fotos de cada modelo, año, mercado y variante; registrar la referencia concreta que se use para modelar.
2. Terminar las 115 mallas 3D fieles de forma individual y revisar sus LOD/rendimiento en Android.
3. Revisar cada muestra de sonido, confirmar que corresponde a motor y escape de serie y documentar licencia/permisos antes de empaquetarla. Donde no haya autorización o grabación limpia, conservar la síntesis procedural y etiquetarla como tal.
4. Completar únicamente los campos técnicos pendientes cuando haya una fuente fiable; no inventar especificaciones no publicadas.
5. Probar tacómetro, retrovisores y calidades baja/media/alta en un Android real.

**Conclusión:** el catálogo y las fichas técnicas cubren las 115 motos activas. La parte de datos está trazada con distintos niveles de evidencia, no toda es OEM completa. La Fase 1 sigue abierta porque no existen todavía 115 modelos 3D fieles y verificados, ni un conjunto de sonidos OEM licenciados, y falta validación en dispositivo real.

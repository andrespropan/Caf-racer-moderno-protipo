# Fase 1 — Auditoría del catálogo de 115 motocicletas

> Estado de auditoría: **ABIERTA / NO CERRADA**. Este documento refleja lo que está realmente trazado en `main`; no convierte estimaciones de simulación en datos OEM.

## Inventario objetivo

- Catálogo en código: **115 motocicletas** (40 calle/scooter, 29 doble propósito/motard, 46 street/deportivas).
- Fichas técnicas individuales en `MotorcycleTechSpecs.kt`: **23 / 115**.
- Fichas específicas marcadas como OEM verificadas: **15**.
- Fichas con conflicto OEM, OEM parciales o datos aportados parcialmente: **8**.
- Motos sin ficha individual que usan el fallback por clase: **92**.

El fallback de `MotorcycleTechSpecs.forSpec()` genera cilindrada/arquitectura aproximada, relación de compresión, distribución, potencia estimada, geometría, neumáticos, refrigeración y una curva genérica por clase. Es útil como placeholder de juego, pero **no satisface la fidelidad técnica de Fase 1**.

**Trazabilidad visual/acústica:** en la versión auditada de `main` no hay una matriz con enlaces individuales de imagen y sonido por ID, año y variante. Por eso las columnas de evidencia de esos dos tipos se marcan como `No trazable` para los 115 registros: esto significa que no hay un enlace local que permita auditarlo, no que se haya demostrado que nadie haya recopilado el material en otro lugar.

Los valores `maxTorqueNm`, RPM de corte/ralentí, relaciones de caja, masas, suspensiones, frenos, centro de gravedad y coeficiente aerodinámico en `MotorcycleSpec` también contienen parámetros de física de juego. Salvo que una ficha individual y fuente concreta los respalden, no deben presentarse como especificación OEM. La curva dibujada es provisional, no una curva de dinamómetro.

## Registro completo

| # | Modelo | ID | Categoría | Estado de ficha en código | Visual en `main` | Audio en `main` |
|---:|---|---|---|---|---|---|
| 1 | Honda Navi 110 | `honda_navi_110` | SCOOTER | Ficha específica marcada OEM verificada (falta enlazar fuente por campo en el dossier) | No trazable | No trazable |
| 2 | Honda Dio 110 | `honda_dio_110` | SCOOTER | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 3 | Kymco Agility RS 125 | `kymco_agility_125` | SCOOTER | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 4 | Yamaha BWS 125 | `yamaha_bws_125` | SCOOTER | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 5 | Formula LX 150 | `formula_150_scooter` | COMMUTER | Datos aportados por usuario; ficha parcial | No trazable | No trazable |
| 6 | Freedom ZS 150 Scooter | `freedom_zs_150` | SCOOTER | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 7 | Hero Dash 125 | `hero_dash_125` | SCOOTER | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 8 | Honda PCX 160 | `honda_pcx_160` | SCOOTER | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 9 | Honda ADV 160 | `honda_adv_160` | SCOOTER | Conflicto de variante/fuente OEM | No trazable | No trazable |
| 10 | Yamaha NMax 155 VVA | `yamaha_nmax_155` | SCOOTER | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 11 | Yamaha XMax 300 | `yamaha_xmax_300` | SCOOTER | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 12 | Yamaha TMax 560 Tech | `yamaha_tmax_560` | SCOOTER | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 13 | Vespa Primavera 150 | `vespa_primavera_150` | SCOOTER | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 14 | Vespa GTS 300 Super | `vespa_gts_300` | SCOOTER | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 15 | Suzuki Burgman 400 | `suzuki_burgman_400` | SCOOTER | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 16 | Katana Sport 150 | `katana_scooter_150` | COMMUTER | Datos aportados por usuario; ficha parcial | No trazable | No trazable |
| 17 | Suzuki GN 125H | `suzuki_gn125h` | COMMUTER | Ficha OEM parcial | No trazable | No trazable |
| 18 | Suzuki AX100 2T | `suzuki_ax100` | COMMUTER | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 19 | Bajaj Boxer BM150 | `bajaj_boxer_bm150` | COMMUTER | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 20 | Honda CGL 125 Tool | `honda_cgl_125` | COMMUTER | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 21 | Honda CB125F Twister | `honda_cb125f` | COMMUTER | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 22 | Honda GLH 150 Gaucha | `honda_glh_150` | COMMUTER | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 23 | Honda CG 160 Titan | `cg_160_titan` | COMMUTER | Ficha específica marcada OEM verificada (falta enlazar fuente por campo en el dossier) | No trazable | No trazable |
| 24 | Honda CB190R | `honda_cb190r` | COMMUTER | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 25 | Honda CB250F Twister | `honda_cb250_twister` | COMMUTER | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 26 | Yamaha YBR 125 | `yamaha_ybr125` | COMMUTER | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 27 | Yamaha FZ-S 150 v3 | `yamaha_fz150` | COMMUTER | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 28 | Yamaha FZ25 250 | `yamaha_fz25` | COMMUTER | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 29 | Suzuki Gixxer 155 | `suzuki_gixxer_150` | COMMUTER | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 30 | Suzuki Gixxer 250 | `suzuki_gixxer_250` | COMMUTER | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 31 | Bajaj Discover 125 ST | `bajaj_discover_125` | COMMUTER | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 32 | Bajaj Pulsar NS 125 | `bajaj_pulsar_ns125` | COMMUTER | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 33 | Bajaj Pulsar NS 160 | `bajaj_pulsar_ns160` | COMMUTER | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 34 | Bajaj Pulsar NS 200 | `bajaj_pulsar_ns200` | COMMUTER | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 35 | Bajaj Dominar 400 UG | `bajaj_dominar_400` | COMMUTER | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 36 | Hero Hunk 160R | `hero_hunk_160r` | COMMUTER | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 37 | Freedom RX1 200 | `freedom_rx1_200` | COMMUTER | Ficha OEM parcial | No trazable | No trazable |
| 38 | Katana CR1 200 | `katana_cr1_200` | COMMUTER | Datos aportados por usuario; ficha parcial | No trazable | No trazable |
| 39 | TVS Apache RTR 160 4V | `tvs_apache_rtr160` | COMMUTER | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 40 | TVS Apache RTR 200 4V | `tvs_apache_rtr200` | COMMUTER | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 41 | Honda XR 150L | `honda_xr150l` | DIRT_BIKE | Ficha específica marcada OEM verificada (falta enlazar fuente por campo en el dossier) | No trazable | No trazable |
| 42 | Honda XR 190L | `honda_xr190l` | DIRT_BIKE | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 43 | Honda XR 250 Tornado | `honda_xr250_tornado` | DIRT_BIKE | Ficha específica marcada OEM verificada (falta enlazar fuente por campo en el dossier) | No trazable | No trazable |
| 44 | Honda XRE 300 | `honda_xre300` | DIRT_BIKE | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 45 | Honda CRF 250F | `honda_crf250f` | DIRT_BIKE | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 46 | Honda CRF 300L | `honda_crf300l` | DIRT_BIKE | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 47 | Honda CRF 450R | `honda_crf450r` | DIRT_BIKE | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 48 | Honda CRF 450RL Motard | `honda_crf450_motard` | DIRT_BIKE | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 49 | Yamaha XTZ 125 | `yamaha_xtz125` | DIRT_BIKE | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 50 | Yamaha XTZ 150 Crosser | `yamaha_xtz150` | DIRT_BIKE | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 51 | Yamaha XTZ 250 Lander | `yamaha_xtz250` | DIRT_BIKE | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 52 | Yamaha WR250F | `yamaha_wr250f` | DIRT_BIKE | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 53 | Yamaha YZ125 2T | `yamaha_yz125` | DIRT_BIKE | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 54 | Yamaha YZ250 2T Smoke | `yamaha_yz250_2t` | DIRT_BIKE | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 55 | Yamaha YZ450F | `yamaha_yz450f` | DIRT_BIKE | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 56 | Suzuki DR-Z400SM | `suzuki_drz400sm` | DIRT_BIKE | Ficha específica marcada OEM verificada (falta enlazar fuente por campo en el dossier) | No trazable | No trazable |
| 57 | Suzuki DR650SE | `suzuki_dr650se` | DIRT_BIKE | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 58 | Suzuki RM-Z450 | `suzuki_rmz450` | DIRT_BIKE | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 59 | Kawasaki KLX 150 | `kawasaki_klx150` | DIRT_BIKE | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 60 | Kawasaki KLX 300SM | `kawasaki_klx300sm` | DIRT_BIKE | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 61 | Kawasaki KX 250 | `kawasaki_kx250` | DIRT_BIKE | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 62 | Kawasaki KX 450 | `kawasaki_kx450` | DIRT_BIKE | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 63 | KTM 300 EXC TPI | `ktm_300_exc` | DIRT_BIKE | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 64 | KTM 450 SMR | `ktm_450_smr` | DIRT_BIKE | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 65 | KTM 690 SMC R | `ktm_690_smc_r` | DIRT_BIKE | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 66 | Husqvarna 701 Supermoto | `husqvarna_701_sm` | DIRT_BIKE | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 67 | Serpento Scorpion 200 | `serpento_scorpion_200` | DIRT_BIKE | Datos aportados por usuario; ficha parcial | No trazable | No trazable |
| 68 | Freedom Fire 200 | `freedom_fire_200` | DIRT_BIKE | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 69 | Formula Terra 200 | `formula_terra_200` | DIRT_BIKE | Datos aportados por usuario; ficha parcial | No trazable | No trazable |
| 70 | KTM Duke 200 NG | `ktm_duke_200` | STREET | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 71 | KTM Duke 250 | `ktm_duke_250` | STREET | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 72 | KTM 390 Duke | `ktm_duke_390` | STREET | Ficha específica marcada OEM verificada (falta enlazar fuente por campo en el dossier) | No trazable | No trazable |
| 73 | KTM 790 Duke Scalpel | `ktm_duke_790` | STREET | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 74 | KTM 1290 Super Duke R | `ktm_duke_1290` | STREET | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 75 | Yamaha MT-03 | `mt_03` | STREET | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 76 | Yamaha MT-07 CP2 | `yamaha_mt07` | STREET | Ficha específica marcada OEM verificada (falta enlazar fuente por campo en el dossier) | No trazable | No trazable |
| 77 | Yamaha MT-09 SP | `mt_09_sp` | STREET | Ficha específica marcada OEM verificada (falta enlazar fuente por campo en el dossier) | No trazable | No trazable |
| 78 | Yamaha MT-10 SP | `yamaha_mt10_sp` | STREET | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 79 | Yamaha XJ6 N | `xj6_600` | STREET | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 80 | Kawasaki Z400 | `kawasaki_z400` | STREET | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 81 | Kawasaki Z650 | `kawasaki_z650` | STREET | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 82 | Kawasaki Z900 | `kawasaki_z900` | STREET | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 83 | Kawasaki Z H2 | `kawasaki_zh2` | STREET | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 84 | Honda CB500F | `honda_cb500f` | STREET | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 85 | Honda CB650R Neo Sports | `honda_cb650r` | STREET | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 86 | Honda CB1000R Black Edition | `honda_cb1000r` | STREET | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 87 | Suzuki SV650 | `suzuki_sv650` | STREET | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 88 | Suzuki GSX-S750 | `suzuki_gsxs750` | STREET | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 89 | Triumph Street Triple 765 RS | `triumph_street_triple_765` | STREET | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 90 | Ducati Monster 937 | `ducati_monster_937` | STREET | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 91 | Ducati Streetfighter V4 S | `ducati_streetfighter_v4` | STREET | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 92 | CFMoto 800NK | `cfmoto_800nk` | STREET | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 93 | Yamaha YZF-R15 v4 | `yamaha_r15_v4` | SUPERBIKE | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 94 | Yamaha YZF-R3 | `yamaha_r3` | SUPERBIKE | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 95 | Yamaha YZF-R6 | `r6_race` | SUPERBIKE | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 96 | Yamaha YZF-R7 | `yamaha_r7` | SUPERBIKE | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 97 | Yamaha YZF-R1M | `yamaha_r1m` | SUPERBIKE | Ficha específica marcada OEM verificada (falta enlazar fuente por campo en el dossier) | No trazable | No trazable |
| 98 | Kawasaki Ninja 400 | `kawasaki_ninja_400` | SUPERBIKE | Ficha específica marcada OEM verificada (falta enlazar fuente por campo en el dossier) | No trazable | No trazable |
| 99 | Kawasaki Ninja 500 SE | `kawasaki_ninja_500` | SUPERBIKE | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 100 | Kawasaki Ninja ZX-4RR | `kawasaki_zx4rr` | SUPERBIKE | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 101 | Kawasaki Ninja ZX-6R | `kawasaki_zx6r` | SUPERBIKE | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 102 | Kawasaki Ninja ZX-10R | `kawasaki_zx10r` | SUPERBIKE | Ficha específica marcada OEM verificada (falta enlazar fuente por campo en el dossier) | No trazable | No trazable |
| 103 | Kawasaki Ninja H2 Carbon | `h2_carbon` | SUPERBIKE | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 104 | Honda CBR250RR | `honda_cbr250rr` | SUPERBIKE | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 105 | Honda CBR500R | `honda_cbr500r` | SUPERBIKE | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 106 | Honda CBR600RR | `honda_cbr600rr` | SUPERBIKE | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 107 | Honda CBR1000RR-R Fireblade SP | `honda_cbr1000rrr` | SUPERBIKE | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 108 | Suzuki GSX-R600 | `suzuki_gsxr600` | SUPERBIKE | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 109 | Suzuki GSX-R1000R | `suzuki_gsxr1000r` | SUPERBIKE | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 110 | Suzuki Hayabusa GSX1300R | `suzuki_hayabusa` | SUPERBIKE | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 111 | BMW S1000RR M Pack | `s1000rr` | SUPERBIKE | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 112 | Ducati Panigale V4 R | `ducati_panigale_v4r` | SUPERBIKE | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 113 | Aprilia RSV4 1100 Factory | `aprilia_rsv4_factory` | SUPERBIKE | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 114 | Aprilia RS 660 | `aprilia_rs660` | SUPERBIKE | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |
| 115 | CFMoto 450SR | `cfmoto_450sr` | SUPERBIKE | Solo fallback genérico por clase; sin ficha individual | No trazable | No trazable |

## Fuentes comprobadas durante esta auditoría

### Honda ADV160 (2024)

- El folleto técnico Honda 2024 publica 156.9 cc, 60.0 × 55.5 mm, compresión 12.0:1, SOHC 4 válvulas, PGM-FI 28 mm y CVT. https://powersports.honda.com/-/media/products/family/adv160/brochure/2024/2024-adv160-brochure.pdf
- Otra ficha de Honda News para ADV160 2024 publica 2 válvulas y carrera de 55.0 mm, mientras que el comunicado de novedades 2024 habla del nuevo eSP+ de 4 válvulas. La ficha se mantiene como `OEM_MARKET_VARIANT_CONFLICT`; no se debe borrar el conflicto sin fijar mercado/versión exactos. https://hondanews.com/en-US/powersports/releases/release-28a0418eb9f96c2502c6b9941713fa99-2024-honda-adv160-specifications y https://hondanews.com/en-US/releases/release-28a0418eb9f96c2502c6b9941713ef46-2024-honda-adv160-features-benefits

### Suzuki GN125H

- La ficha del distribuidor Suzuki publica 124 cc, OHC refrigerado por aire, 57 × 48.8 mm, Mikuni BS26SS, 5 velocidades, neumáticos 2.75-18 / 3.50-16, 113 kg, asiento 745 mm y largo 1945 mm. No publica potencia, par, RPM de potencia ni avance/rake. Por eso se cambió a `OEM_PARTIAL` y esos campos se muestran como no publicados. https://motos-suzuki.com/catalogo/gn125h/

### Freedom RX1

- La ficha PDF del fabricante Freedom publica 204 cc, 14.75 HP, refrigeración por aire, carburador, 6 velocidades, cadena, 100/80-17 y 120/80-17, suspensión invertida/mono shock, freno de disco en ambos ejes, tanque 14 L, largo 2090 mm, batalla 1370 mm y peso en vacío 156 kg. No publica distribución, número de válvulas, régimen de potencia ni par máximo. https://www.motosfreedom.com/wp-content/uploads/2023/12/FT-RX1.pdf
- La ficha actual del producto también identifica RX1 2027 como 204 cc, caja manual de 6 velocidades y 156 kg; se conserva el año de modelo como no especificado en la ficha histórica, para no asumir que la moto concreta es 2024 o 2027. https://www.motosfreedom.com/adventure/rx1/

### Modelos locales que siguen sin identificación exacta

- **Serpento Scorpion 200:** no se encontró una ficha oficial exacta de la Scorpion local. El manual Serpento Yara 200 usa motor 164FML y publica 196 cc / 63.5 × 62.2 mm, pero Yara no es Scorpion. No se transfieren automáticamente potencia, relación de compresión, relaciones de caja o geometría de Yara a Scorpion. https://www.manualslib.es/manual/366959/Serpento-Yara-200.html?page=27
- **Formula Terra 200:** no se encontró una ficha técnica oficial exacta de la Terra. El catálogo vigente de Formula muestra otros modelos; no se mezclan especificaciones del LX 200, X2 200 o cuatrimotos con Terra. https://motosformula.com/motocicletas/doble-proposito/
- **Formula LX 150:** la página vigente de Formula consultada no lista una LX 150; la LX 200 es otro modelo y no se usa para completar la 150. https://motosformula.com/motocicletas/doble-proposito/
- **Katana CR1 150:** se encontró una referencia pública para Katana CG150 (149.4 cc, 62 × 49.5 mm, 5 velocidades), pero no prueba que CR1 sea la misma variante. Se deja la ficha parcial. https://www.santabarbara.go.cr/index.php/actas-2018/31-extraordinarias.html?download=651%3Aacta-extr-46-2018
- **Katana Sport 150:** una lista comercial consultada corresponde a Katana SMX150, no a Sport 150. No se transfieren sus datos a la Sport. https://www.gollo.com/motocicleta-doble-proposito-katana-150-cc-multicolor-smx-150-2024-0561010591/p

## Sonido y referencias visuales

- El motor de audio actual (`EngineAudioEngine.kt`) genera sonido procedural en tiempo real mediante osciladores y armónicos según `EngineType` y escape. **No son grabaciones reales individuales de cada motocicleta.** Esto es una observación de implementación; no equivale al registro de referencia acústica de Fase 1.
- En el historial de trabajo se había anotado un avance de 114/115 referencias acústicas. Sin embargo, en el `main` auditado no aparece un manifiesto por ID con 115 enlaces y el ID que falta. Por tanto, no puedo identificar responsablemente cuál sería la referencia 115 ni dar esa tarea por terminada.
- Tampoco aparece en los archivos de catálogo revisados un manifiesto trazable de 115 referencias visuales (URL/foto, año, mercado y variante). Las imágenes de catálogo o assets gráficos, si existen, deben cruzarse individualmente antes de afirmar 115/115.

## Condiciones para cerrar la Fase 1

1. Crear una ficha por cada uno de los 115 IDs, con año/mercado/variante definidos y fuente primaria o distribuidor oficial por campo; cuando no exista dato, dejarlo como no publicado.
2. Sustituir los 92 fallbacks de clase por fichas individuales o documentar explícitamente qué campos no existen para esa moto. No inventar geometría, potencia, relación de caja ni curvas de par.
3. Adjuntar para cada moto una referencia visual identificada por modelo/año/mercado y una referencia acústica con enlace, timestamp de muestra y nota de condiciones de grabación.
4. Confirmar las variantes Formula Terra, Formula LX150, Katana CR1, Katana Sport y Serpento Scorpion mediante placa/código de motor o ficha local exacta.
5. Ejecutar revisión de consistencia de los 115 registros y pruebas de catálogo antes de pasar a Fase 2.

## Alcance de los cambios aplicados en esta auditoría

- Se agregaron estados `OEM_PARTIAL` y se hicieron opcionales año, potencia/RPM, rake/trail y medidas no publicadas para que puedan quedar vacíos.
- Se retiraron valores exactos arbitrarios de potencia/RPM y geometría de seis fichas parciales (RX1, CR1, Scorpion, Terra, Formula LX150 y Katana Sport 150); RX1 mantiene 14.75 HP porque aparece en la ficha del fabricante.
- Se corrigió GN125H a OHC y se dejó la potencia no publicada por el distribuidor; la ficha usa ahora `OEM_PARTIAL`.
- Se cambió el cuadro técnico para distinguir potencia publicada, potencia estimada y par de simulación; la curva se etiqueta como provisional.
- Los valores de transmisión de RX1 siguen teniendo relaciones de juego provisionales: Freedom confirma seis marchas, pero no se encontró la tabla de relación primaria/secundaria/engranajes.

**Decisión:** Fase 1 continúa abierta. El inventario de 115 está completo como lista de modelos, pero la investigación específica, el manifiesto visual y el acústico no están completos en el repositorio. No se inicia Fase 2.
# Fase 1 — inventario, fichas y trazabilidad de las 115 motocicletas

Última actualización: 15 de diciembre de 2026.

## Cobertura del catálogo

| Elemento | Cantidad | Estado |
|---|---:|---|
| Motocicletas activas en catálogo | 115 | Inventario |
| Fichas individuales previas que corresponden al catálogo actual | 19 | Conservadas y enriquecidas con rutas de fuentes, imagen y sonido |
| Fichas individuales añadidas en esta auditoría | 96 | Fuente técnica/variante identificada |
| Fichas individuales resueltas en total | 115 / 115 | Todas tienen ficha individual |
| Fallback genérico de clase para motos activas | 0 | Ninguno |

Había 23 entradas previas en el mapa antiguo, pero solo 19 correspondían a modelos que siguen en el catálogo actual; las demás son fichas huérfanas. Por eso se conserva el conteo correcto de 19 + 96 = 115 modelos activos cubiertos.

**Una ficha individual no equivale necesariamente a una ficha OEM completa.** Los estados de las 96 fichas añadidas se distribuyen así:

- `OEM_PARTIAL`: 3
- `VERIFIED_OEM`: 66
- `VERIFIED_INDEPENDENT_PARTIAL`: 26
- `OEM_MARKET_VARIANT_CONFLICT`: 1

Las fuentes parciales, los manuales de distribuidor y las variantes de mercado se mantienen etiquetados. Los valores no publicados permanecen como `null` o por confirmar; no se rellenan con números de otras generaciones o con estimaciones de clase.

## Las 96 fichas nuevas con fuente técnica o variante identificada

| Motocicleta | Año / variante | Estado de fuente | Fuente técnica |
|---|---:|---|---|
| Honda PCX 160 (`honda_pcx_160`) | 2025 | OEM_PARTIAL | [Ficha técnica](https://cdn-motos-honda.b-cdn.net/wp-content/uploads/2025/11/FICHA-TE%CC%81CNICA-PCX160.pdf) |
| Honda XR 190L (`honda_xr190l`) | 2025 | OEM_PARTIAL | [Ficha técnica](https://motos.honda.cl/wp-content/uploads/2025/01/XR190L-2024.pdf) |
| KTM Duke 200 NG (`ktm_duke_200`) | 2026 | VERIFIED_OEM | [Ficha técnica](https://www.ktm.com/es-cr/models/naked-bike/2026-ktm-200-duke/especificaciones-tecnicas.html) |
| KTM 790 Duke Scalpel (`ktm_duke_790`) | 2025 | VERIFIED_INDEPENDENT_PARTIAL | [Ficha técnica](https://www.motofichas.com/marcas/ktm/790-duke-2025) |
| Honda CB500F (`honda_cb500f`) | 2022 | VERIFIED_INDEPENDENT_PARTIAL | [Ficha técnica](https://www.motofichas.com/marcas/honda/cb500f/1000) |
| Yamaha YZF-R15 v4 (`yamaha_r15_v4`) | 2024 | VERIFIED_OEM | [Ficha técnica](https://www.yamaha-motor-india.com/theme/v4/pdfs/brochure/r15v4.pdf) |
| Kawasaki Ninja ZX-4RR (`kawasaki_zx4rr`) | 2025 | VERIFIED_OEM | [Ficha técnica](https://www.kawasaki.co.uk/en/Motorcycles/Supersport_Sport/ninja_zx-4rr_2025.dispdir.html/ZX400SSFAN.html) |
| Triumph Street Triple 765 RS (`triumph_street_triple_765`) | 2025 | VERIFIED_OEM | [Ficha técnica](https://es.triumphmotorcycles.com/motorcycles/roadsters/street-triple/street-triple-765-rs) |
| Yamaha YZF-R3 (`yamaha_r3`) | 2025 | VERIFIED_INDEPENDENT_PARTIAL | [Ficha técnica](https://www.motofichas.com/marcas/yamaha/yzf-r3) |
| Honda Dio 110 (`honda_dio_110`) | 2024 | VERIFIED_INDEPENDENT_PARTIAL | [Ficha técnica](https://www.capitalsf.mx/admin/uploads/archivos-productos/1755115652_1721512524_1718298437_ficha-tecnica-dio110.pdf) |
| Yamaha XMax 300 (`yamaha_xmax_300`) | 2025 | VERIFIED_OEM | [Ficha técnica](https://www.yamaha-motor.eu/es/es/motorcycles/35kw/pdp/xmax-300-2025/) |
| Vespa Primavera 150 (`vespa_primavera_150`) | 2024 | VERIFIED_INDEPENDENT_PARTIAL | [Ficha técnica](https://vespa.cr/pdfs/Vespa-Catalogo-2024.pdf) |
| Vespa GTS 300 Super (`vespa_gts_300`) | 2025 | VERIFIED_INDEPENDENT_PARTIAL | [Ficha técnica](https://vespa.cr/pdfs/Cata%CC%81logo_Vespa%202025.pdf) |
| Suzuki Burgman 400 (`suzuki_burgman_400`) | 2025 | VERIFIED_OEM | [Ficha técnica](https://suzukicycles.com/scooter/2025/burgman-400) |
| Bajaj Boxer BM150 (`bajaj_boxer_bm150`) | 2020 | VERIFIED_OEM | [Ficha técnica](https://cdn.globalbajaj.com/-/media/Mexico/Documents/Boxer/Boxer-BM150/Manual-de-usuario-Boxer-BM-150.pdf) |
| Honda CB190R (`honda_cb190r`) | 2025 | OEM_MARKET_VARIANT_CONFLICT | [Ficha técnica](https://motos.honda.com.pe/wp-content/uploads/2025/11/ficha-tecnica-cb190r.pdf) |
| Honda CB250F Twister (`honda_cb250_twister`) | 2022 | VERIFIED_OEM | [Ficha técnica](https://www.honda.com.br/pos-venda/motos/sites/customer_service_motos/files/manuais/MP%20CB250F%20TWISTER%20%282022%29%20D2203-MAN-1293_WEB.pdf) |
| Suzuki Gixxer 250 (`suzuki_gixxer_250`) | 2025 | VERIFIED_INDEPENDENT_PARTIAL | [Ficha técnica](https://www.suzuki.com.co/sites/default/files/2025-04/CATALOGO%20GIXXER%20SF%20250%20-%20VIG%201%20ABRIL%20-%2030%20JUNIO%202025.pdf) |
| Bajaj Pulsar NS 160 (`bajaj_pulsar_ns160`) | 2025 | VERIFIED_INDEPENDENT_PARTIAL | [Ficha técnica](https://assets.ctfassets.net/8zlbnewncp6f/1Wl3hwX7HxzwlAz5g7MK1f/26bc844f996fc082f42b44930e1c7d2a/Ficha_tecnica_Bajaj_Pulsar_NS_160_FI_ABS_UG.pdf) |
| Bajaj Pulsar NS 200 (`bajaj_pulsar_ns200`) | 2023 | VERIFIED_OEM | [Ficha técnica](https://www.bajajauto.com/news-media/press-releases/bajaj-auto-reboots-its-streetfighter-pulsar-ns-series-with-segment-first-features-ns200-and-ns160) |
| Bajaj Dominar 400 UG (`bajaj_dominar_400`) | 2022 | VERIFIED_OEM | [Ficha técnica](https://www.bajajauto.com/corporate/media-centre/press-releases/bajaj-auto-launches-the-new-dominar-400-with-factoryfitted-touring-accessories-at-217-lacs) |
| Honda XRE 300 (`honda_xre300`) | 2024 | VERIFIED_INDEPENDENT_PARTIAL | [Ficha técnica](https://motos.honda.com.pe/wp-content/uploads/2024/05/AF_FICHA_XRE300.pdf) |
| Honda CRF 250F (`honda_crf250f`) | 2025 | VERIFIED_OEM | [Ficha técnica](https://hondanews.com/en-US/powersports/releases/release-70527d767f112a34ec2e42bfb5062b5e-2025-honda-crf250f-specifications) |
| Honda CRF 300L (`honda_crf300l`) | 2025 | VERIFIED_OEM | [Ficha técnica](https://powersports.honda.com/motorcycle/dual-sport/crf300l/2025/crf300l) |
| Yamaha YZ125 2T (`yamaha_yz125`) | 2025 | VERIFIED_OEM | [Ficha técnica](https://www.yamahamotorsports.com/models/25-yz125/specs) |
| Yamaha YZ250 2T Smoke (`yamaha_yz250_2t`) | 2025 | VERIFIED_OEM | [Ficha técnica](https://www.yamahamotorsports.com/models/25-yz250/specs) |
| Suzuki DR650SE (`suzuki_dr650se`) | 2025 | VERIFIED_OEM | [Ficha técnica](https://www.globalsuzuki.com/motorcycle/smgs/products/2025dr650se/) |
| Yamaha YZF-R7 (`yamaha_r7`) | 2025 | VERIFIED_OEM | [Ficha técnica](https://www.yamahamotorsports.com/models/25-yzf-r7/specs) |
| Honda CBR500R (`honda_cbr500r`) | 2025 | VERIFIED_OEM | [Ficha técnica](https://powersports.honda.com/motorcycle/sport/cbr500r/2025/cbr500r) |
| Kawasaki Ninja ZX-6R (`kawasaki_zx6r`) | 2025 | VERIFIED_OEM | [Ficha técnica](https://costarica.kawasaki-la.com/es-la/products/ProductSpecSheetPDF/2025-ninja-zx-6r) |
| Honda CBR600RR (`honda_cbr600rr`) | 2025 | VERIFIED_OEM | [Ficha técnica](https://powersports.honda.com/api/custom/downloads/specs?category=supersport&segment=motorcycle&trim=CBR600RRS&year=2025) |
| Suzuki GSX-R600 (`suzuki_gsxr600`) | 2025 | VERIFIED_OEM | [Ficha técnica](https://www.globalsuzuki.com/motorcycle/smgs/products/2025gsx-r600/) |
| TVS Apache RTR 160 4V (`tvs_apache_rtr160`) | 2025 | VERIFIED_OEM | [Ficha técnica](https://www.tvsmotor.com/tvs-apache/premium/apache-rtr-160-4v) |
| TVS Apache RTR 200 4V (`tvs_apache_rtr200`) | 2026 | VERIFIED_OEM | [Ficha técnica](https://www.tvsmotor.com/-/media/Feature/Owners/UserManual2026/Apache-OnAfter-April-2025/TVS-Apache-RTR-200-4V---USD.pdf) |
| Hero Hunk 160R (`hero_hunk_160r`) | 2025 | VERIFIED_OEM | [Ficha técnica](https://heromotos.cr/hunk160r/) |
| Kawasaki Z900 (`kawasaki_z900`) | 2026 | VERIFIED_OEM | [Ficha técnica](https://www.kawasaki.co.uk/en/Motorcycles/Supernaked/Z900_2026.html) |
| Honda CB1000R Black Edition (`honda_cb1000r`) | 2024 | VERIFIED_OEM | [Ficha técnica](https://hondanews.com/en-US/powersports/releases/release-a463299e9046a088b84018a7581f1f59-2024-honda-cb1000r-specifications) |
| Yamaha NMax 155 VVA (`yamaha_nmax_155`) | 2025 | VERIFIED_OEM | [Ficha técnica](https://www.yamaha-motor.com.tw/assets/images/motor/NMAX2025/NMAX.pdf) |
| Yamaha MT-10 SP (`yamaha_mt10_sp`) | 2025 | VERIFIED_OEM | [Ficha técnica](https://www.yamahamotorsports.com/models/25-mt-10-sp/specs) |
| Yamaha MT-03 (`mt_03`) | 2025 | VERIFIED_OEM | [Ficha técnica](https://www.yamaha-motor.eu/es/es/motorcycles/hyper-naked/pdp/mt-03-2025/) |
| Yamaha FZ-S 150 v3 (`yamaha_fz150`) | 2024 | VERIFIED_OEM | [Ficha técnica](https://www.yamaha-motor-india.com/theme/v4/pdfs/brochure/fzs-fi-series_2024.pdf) |
| Suzuki Gixxer 155 (`suzuki_gixxer_150`) | 2025 | VERIFIED_INDEPENDENT_PARTIAL | [Ficha técnica](https://www.suzukimotorcycle.co.in/brochure/gixxer-sf-feb-25.pdf) |
| Kawasaki Z650 (`kawasaki_z650`) | 2025 | VERIFIED_OEM | [Ficha técnica](https://www.kawasaki-la.com/es-la/products/ProductSpecSheetPDF/2025-z650) |
| Honda CRF 450R (`honda_crf450r`) | 2025 | VERIFIED_OEM | [Ficha técnica](https://hondanews.com/en-US/powersports/releases/release-70527d767f112a34ec2e42bfb506153d-2025-honda-crf450r-specifications) |
| Honda CRF 450RL Motard (`honda_crf450_motard`) | 2025 | VERIFIED_INDEPENDENT_PARTIAL | [Ficha técnica](https://hondanews.com/en-US/powersports/releases/release-70527d767f112a34ec2e42bfb5136be1-2025-honda-crf450rl-specifications) |
| KTM 690 SMC R (`ktm_690_smc_r`) | 2026 | VERIFIED_OEM | [Ficha técnica](https://www.ktm.com/es-cr/models/supermoto/2026-ktm-690-smcr/especificaciones-tecnicas.html) |
| Suzuki GSX-R1000R (`suzuki_gsxr1000r`) | 2025 | VERIFIED_OEM | [Ficha técnica](https://www.globalsuzuki.com/motorcycle/smgs/products/2025gsx-r1000r/) |
| Suzuki SV650 (`suzuki_sv650`) | 2025 | VERIFIED_OEM | [Ficha técnica](https://www.globalsuzuki.com/motorcycle/smgs/products/2025sv650/) |
| Kawasaki Ninja 500 SE (`kawasaki_ninja_500`) | 2025 | VERIFIED_OEM | [Ficha técnica](https://content.kawasaki.com/en-us/products/ProductSpecSheetPDF/2025-ninja-500-se-abs) |
| Ducati Streetfighter V4 S (`ducati_streetfighter_v4`) | 2025 | VERIFIED_OEM | [Ficha técnica](https://www.ducati.com/es/es/motocicletas/streetfighter/streetfighter-v4/engine) |
| Ducati Monster 937 (`ducati_monster_937`) | 2025 | VERIFIED_OEM | [Ficha técnica](https://www.ducati.com/us/en/bikes/monster/monster-937/insights?tab=Tech+Spec) |
| Honda CBR1000RR-R Fireblade SP (`honda_cbr1000rrr`) | 2025 | VERIFIED_OEM | [Ficha técnica](https://hondanews.com/en-US/releases/release-410d07897fdd63d8043cb727500a9ce5-2025-honda-cbr1000rr-r-fireblade-sp-specifications) |
| Yamaha YZF-R6 (`r6_race`) | 2025 | VERIFIED_OEM | [Ficha técnica](https://www.yamaha-motor.eu/es/es/motorcycles/supersport/pdp/r6-race-2025/) |
| Honda CGL 125 Tool (`honda_cgl_125`) | 2025 | VERIFIED_OEM | [Ficha técnica](https://www.hondamotored.com.mx/modelos/trabajo/cgl-125-tool) |
| Honda CB125F Twister (`honda_cb125f`) | 2025 | VERIFIED_OEM | [Ficha técnica](https://www.honda.co.uk/motorcycles/range/125cc/cb125f/specifications.html) |
| Hero Dash 125 (`hero_dash_125`) | 2023 | VERIFIED_INDEPENDENT_PARTIAL | [Ficha técnica](https://heromotos.com.co/wp-content/uploads/2023/09/Catalogo_Dash125-Fi.pdf) |
| Yamaha TMax 560 Tech (`yamaha_tmax_560`) | 2025 | VERIFIED_OEM | [Ficha técnica](https://yamaha-motor.com.mx/motos/scooters/t-max-tech-max-2025) |
| Bajaj Pulsar NS 125 (`bajaj_pulsar_ns125`) | 2026 | VERIFIED_OEM | [Ficha técnica](https://www.bajajauto.com/es-cr/bikes/pulsar/pulsar-ns125) |
| Yamaha WR250F (`yamaha_wr250f`) | 2025 | VERIFIED_OEM | [Ficha técnica](https://www.yamahamotorsports.com/models/25-wr250f/specs) |
| Yamaha YZ450F (`yamaha_yz450f`) | 2025 | VERIFIED_OEM | [Ficha técnica](https://www.yamahamotorsports.com/models/25-yz450f/specs) |
| Suzuki RM-Z450 (`suzuki_rmz450`) | 2025 | VERIFIED_OEM | [Ficha técnica](https://www.globalsuzuki.com/motorcycle/smgs/products/2025rm-z450/) |
| Kawasaki KLX 150 (`kawasaki_klx150`) | 2025 | VERIFIED_INDEPENDENT_PARTIAL | [Ficha técnica](https://s3-ap-southeast-2.amazonaws.com/imotor-cms/files_cms/104974_specsheet_2025-klx150.pdf) |
| Kawasaki KX 450 (`kawasaki_kx450`) | 2025 | OEM_PARTIAL | [Ficha técnica](https://content.kawasaki.com/en-us/products/ProductSpecSheetPDF/2025-kx450) |
| BMW S1000RR M Pack (`s1000rr`) | 2025 | VERIFIED_INDEPENDENT_PARTIAL | [Ficha técnica](https://www.bmw-motorrad.in/en/models/sport/s1000rr/technicaldata.html) |
| Kawasaki Ninja H2 Carbon (`h2_carbon`) | 2025 | VERIFIED_OEM | [Ficha técnica](https://www.kawasaki.com/en-us/products/ProductSpecSheetPDF/2025-ninja-h2-carbon-abs) |
| Kawasaki Z H2 (`kawasaki_zh2`) | 2025 | VERIFIED_OEM | [Ficha técnica](https://www.kawasaki.co.uk/en/Motorcycles/Supernaked/zh2_2025.html) |
| Ducati Panigale V4 R (`ducati_panigale_v4r`) | 2026 | VERIFIED_OEM | [Ficha técnica](https://www.ducati.com/ww/en/bikes/panigale/panigale-v4-r/insights?tab=Tech+Spec) |
| Aprilia RS 660 (`aprilia_rs660`) | 2025 | VERIFIED_OEM | [Ficha técnica](https://wlassets.aprilia.com/wlassets/aprilia/my/tech-spec/RS_660-%281%29/original/RS_660%2B%281%29.pdf) |
| CFMoto 800NK (`cfmoto_800nk`) | 2025 | VERIFIED_INDEPENDENT_PARTIAL | [Ficha técnica](https://www.cfgo1.com.mx/800nk) |
| CFMoto 450SR (`cfmoto_450sr`) | 2025 | VERIFIED_INDEPENDENT_PARTIAL | [Ficha técnica](https://cfmotocolombia.com/motos-cfmotos/450-sr/) |
| Kawasaki KLX 300SM (`kawasaki_klx300sm`) | 2025 | VERIFIED_OEM | [Ficha técnica](https://www.kawasaki.ca/en-ca/motorcycle/klx/supermoto/klx300sm/2025-klx300sm) |
| Kawasaki KX 250 (`kawasaki_kx250`) | 2026 | VERIFIED_INDEPENDENT_PARTIAL | [Ficha técnica](https://s3-ap-southeast-2.amazonaws.com/imotor-cms/files_cms/109215_specsheet_2026-kx250.pdf) |
| Suzuki AX100 2T (`suzuki_ax100`) | 2021 | VERIFIED_INDEPENDENT_PARTIAL | [Ficha técnica](https://suzukimotosarg.com.ar/wp-content/uploads/2021/08/Ficha-tecnica-AX100.pdf) |
| Freedom Fire 200 (`freedom_fire_200`) | 2026 | VERIFIED_INDEPENDENT_PARTIAL | [Ficha técnica](https://www.motorevistacr.com/motos/freedom/freedom-fire-200) |
| Freedom ZS 150 Scooter (`freedom_zs_150`) | 2026 | VERIFIED_INDEPENDENT_PARTIAL | [Ficha técnica](https://www.motorevistacr.com/motos/freedom/freedom-zs-150) |
| Honda GLH 150 Gaucha (`honda_glh_150`) | 2025 | VERIFIED_OEM | [Ficha técnica](https://motos.honda.com.ar/uploads/modelos/71/fichas_tecnicas/71c-1ficha-tecnica-glh-150-2025.pdf) |
| Yamaha YBR 125 (`yamaha_ybr125`) | 2025 | VERIFIED_OEM | [Ficha técnica](https://www.yamaha-motor.com.mx/motos/doble-proposito/ybr-125g-2025) |
| Yamaha FZ25 250 (`yamaha_fz25`) | 2025 | VERIFIED_OEM | [Ficha técnica](https://www.incolmotos-yamaha.com.co/vehiculo/fzn250a/9260/) |
| Bajaj Discover 125 ST (`bajaj_discover_125`) | 2022 | VERIFIED_INDEPENDENT_PARTIAL | [Ficha técnica](https://assets.ctfassets.net/8zlbnewncp6f/14SiwwdjWUQCkv7kvNeIil/29ea3a3f7d2e1b50b22a32c4696ddc27/Ficha_t__cnica_bajaj_discover_125_ST.pdf) |
| Yamaha XTZ 125 (`yamaha_xtz125`) | 2025 | VERIFIED_OEM | [Ficha técnica](https://yamaha-colombia.co/wp-content/uploads/2025/02/Manual-de-propietario-y-garantias-XTZ125.pdf) |
| Yamaha XTZ 150 Crosser (`yamaha_xtz150`) | 2026 | VERIFIED_OEM | [Ficha técnica](https://www.yamaha-motor.com.mx/motos/doble-proposito/xtz-150-2026) |
| KTM 300 EXC TPI (`ktm_300_exc`) | 2022 | VERIFIED_OEM | [Ficha técnica](https://www.ktm.com/en-ph/models/enduro/2-stroke/ktm-300-exc-tpi-sixdays2022/technical-specifications.html) |
| KTM 450 SMR (`ktm_450_smr`) | 2024 | VERIFIED_INDEPENDENT_PARTIAL | [Ficha técnica](https://assets.ctfassets.net/8zlbnewncp6f/4zCnyaYD9ZCqpOY1dXpgBn/8d2462b4fe1c05845136ddcf2aeb005b/FICHA_TECNICA_KTM_450_SMR.pdf) |
| KTM Duke 250 (`ktm_duke_250`) | 2025 | VERIFIED_OEM | [Ficha técnica](https://www.ktm.cl/naked/2025-ktm-250-duke) |
| Yamaha XJ6 N (`xj6_600`) | 2016 | VERIFIED_OEM | [Ficha técnica](https://www.yamaha-parts.ca/thumbs/y/pdf/pb6128199e1e.pdf) |
| Kawasaki Z400 (`kawasaki_z400`) | 2025 | VERIFIED_INDEPENDENT_PARTIAL | [Ficha técnica](https://media.autecomobility.com/recursos/pdf/manuales/Kawasaki/manuales-2025/Manual_de_garant%C3%ADa_y_mantenimiento_Z400.pdf) |
| Honda CB650R Neo Sports (`honda_cb650r`) | 2025 | VERIFIED_OEM | [Ficha técnica](https://hondanews.com/en-US/releases/release-219200caec99384eab6b5fad76019485-2025-honda-cb650r-e-clutch-specifications) |
| Suzuki GSX-S750 (`suzuki_gsxs750`) | 2022 | VERIFIED_OEM | [Ficha técnica](https://www.globalsuzuki.com/motorcycle/smgs/products/2022gsx-s750/) |
| Honda CBR250RR (`honda_cbr250rr`) | 2025 | VERIFIED_OEM | [Ficha técnica](https://www.honda.co.jp/CBR250RR/) |
| Suzuki Hayabusa GSX1300R (`suzuki_hayabusa`) | 2025 | VERIFIED_OEM | [Ficha técnica](https://www.globalsuzuki.com/motorcycle/smgs/products/2025hayabusa/) |
| Kymco Agility RS 125 (`kymco_agility_125`) | 2023 | VERIFIED_INDEPENDENT_PARTIAL | [Ficha técnica](https://kymcomty.com/wp-content/uploads/2023/11/KYMCO-FT-AGILITY-RS-125_compressed.pdf) |
| Yamaha BWS 125 (`yamaha_bws_125`) | 2026 | VERIFIED_OEM | [Ficha técnica](https://www.yamaha-motor.com.tw/assets/images/motor/BWS-2026/BBJ-F8199-T4.pdf) |
| Yamaha XTZ 250 Lander (`yamaha_xtz250`) | 2024 | VERIFIED_INDEPENDENT_PARTIAL | [Ficha técnica](https://assets.ctfassets.net/8zlbnewncp6f/2U40jHtqUZepC1oFZTmtTh/e6b3790a0e249964d42ce9d516780b64/FICHA_TECNICA_XTZ250.pdf) |
| Husqvarna 701 Supermoto (`husqvarna_701_sm`) | 2026 | VERIFIED_OEM | [Ficha técnica](https://www.husqvarna-motorcycles.com/es-cr/models/supermoto/701-supermoto-2026.html) |
| KTM 1290 Super Duke R (`ktm_duke_1290`) | 2023 | VERIFIED_OEM | [Ficha técnica](https://www.ktm.com/en-ph/models/naked-bike/2023-ktm-1290-superdukerevo/technical-specifications.html) |
| Aprilia RSV4 1100 Factory (`aprilia_rsv4_factory`) | 2025 | VERIFIED_INDEPENDENT_PARTIAL | [Ficha técnica](https://www.press.piaggiogroup.com/en_EN/post/show/308733/nuove-aprilia-rsv4-e-rsv4-fact.html) |

## Fotos y sonidos por motocicleta

Las 115 fichas individuales incorporan tres accesos personalizados:
- **Ficha técnica:** documento o página concreta cuando se localizó; si falta una fuente directa, abre una búsqueda técnica específica por marca, modelo y cilindrada.
- **Fotos / diseño original:** búsqueda de imágenes de marca/modelo para localizar vistas originales. Las fotos todavía deben seleccionarse y comprobarse para año, mercado, generación, versión, color y accesorios antes de usarse como referencia definitiva.
- **Vídeos / sonido:** búsqueda individual de vídeos del motor y escape de serie al ralentí/acelerando. Un enlace de búsqueda no es un archivo de audio descargado ni demuestra que la muestra sea auténtica.

## Muestras audiovisuales directas ya localizadas

Estos enlaces ya están guardados en las fichas, con la variante y las limitaciones descritas:

- **Kawasaki Ninja ZX-4RR 2025:** PDF oficial Kawasaki con imagen de la variante USA y vídeo de Vcyclenut de la prueba base de una ZX-4RR de serie (ralentí y dinamómetro) antes de las pruebas de modificaciones. La propia página separa el baseline stock de las posteriores pruebas con escapes aftermarket.
- **Husqvarna 701 Supermoto:** Exhaust-Sound.com ofrece tomas START/IDLE e IDLE/REV con escape estándar; la referencia corresponde a la familia 2015 en adelante, no confirma que la unidad sea exactamente MY2026.
- **Kymco Agility RS 125 2023:** PDF de distribuidor con fotografías frontal/lateral y ficha técnica del mismo modelo/año.
- **Honda ADV160:** ficha técnica Honda Powersports 2025 USA; folleto oficial Honda Philippines 2026 con fotografías y variantes de color; vídeo comparativo de escape original frente a aftermarket (solo referencia para aislar el tramo de serie).
- **KTM 1290 Super Duke R EVO:** manual KTM 2023 con fotografía; vídeo de comparación 2022 entre escape estándar y Akrapovic. Solo sirve para identificar el tramo de sonido original, no para sustituirlo por el aftermarket.

El resto de motos conserva búsquedas individualizadas hasta localizar una muestra concreta del año/escape correcto. No se etiqueta una toma modificada como sonido original.

## Tacómetro y retrovisores

- **Tacómetro:** el HUD consume `RideTelemetry.rpm` y `redlineRpm` de la simulación. La aguja y la zona roja siguen las RPM del motor simulado; no usa la velocidad como sustituto. Requiere prueba en un Android real para validar lectura, suavidad y visibilidad.
- **Retrovisores en primera persona:** el renderizador genera una vista trasera mediante framebuffer/textura. Alta: 256×128 cada frame; media: 192×96 cada 2 frames; baja: 96×48 cada 4 frames. La configuración de eliminar espejos los desactiva. También requiere prueba visual y de rendimiento en dispositivo real.

## Sonido: estado exacto

El audio no está compuesto por grabaciones reales individuales de las 115 motos. El motor actual es procedural: distingue arquitecturas (2T, monocilíndrico, bicilíndricos paralelos, V-twin, triple, cuatro en línea, crossplane/V4 y sobrealimentado) y recibe ID/cilindrada de la moto para ajustar el timbre. La KTM 1290 Super Duke R usa carácter V-twin de 75°; Suzuki SV650 y Ducati Monster 937 usan carácter V-twin de 90°, con formas de onda separadas de las de un bicilíndrico paralelo. La Yamaha R1M conserva su patrón crossplane. Esto diferencia perfiles sintetizados, pero **no equivale al sonido OEM grabado de cada motocicleta**.

Para incorporar sonido original real todavía hay que seleccionar y revisar vídeos/grabaciones de cada variante, separar ralentí/aceleración/corte/cambios cuando existan, comprobar que el escape sea de serie y documentar la procedencia/licencia antes de empaquetar las muestras.

## Diseño 3D: estado exacto

La geometría actual sigue siendo procedural; no hay 115 modelos OEM 3D exclusivos. El renderizador representa bancos/cilindros por arquitectura de motor y asigna rasgos visuales base por familia (naked, sport, scooter, commuter, enduro/motard). Esto no equivale a diseños 3D originales y fieles por modelo. La silueta, depósito, carenados, faros, chasis, asiento, escape, ruedas y pequeños detalles deben modelarse/validarse contra las fotos concretas de cada moto.

## Lo pendiente antes de cerrar por completo la Fase 1

1. Seleccionar y documentar fotos concretas y correctas de cada año/variante (no dejar solo búsquedas).
2. Comprobar vídeos de sonido uno por uno, identificar tomas limpias de motor/escape de serie y confirmar permisos/licencias.
3. Crear/revisar las 115 mallas 3D fieles por modelo y preparar LOD/rendimiento.
4. Probar tacómetro, retrovisores y calidades baja/media/alta en un dispositivo Android real.
5. Completar las fichas parciales con neumáticos, suspensión, frenos, geometría y relaciones que aún no aparezcan en los documentos localizados.

**Conclusión:** las 115 motos ya tienen ficha individual y rutas de fuentes/fotos/sonido; 96 fichas nuevas quedaron respaldadas por referencias técnicas de modelo/variante y 19 fichas activas anteriores se conservaron. El tacómetro y los espejos tienen implementación de telemetría/cámara en el código. Aun así, no voy a marcar Fase 1 como cerrada: los sonidos OEM individuales, las 115 mallas 3D finales y la selección/validación de imágenes/videos todavía no existen como assets terminados.

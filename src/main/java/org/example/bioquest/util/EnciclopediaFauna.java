package org.example.bioquest.util;

import modelo.Animal;
import modelo.NivelAmenaza;

import java.util.HashMap;
import java.util.Map;

/**
 * Fichas científicas ampliadas para las 25 cartas coleccionables de la Guía de Fauna,
 * elaboradas a partir de fuentes verificables (Lista Roja UICN, Instituto Alexander von Humboldt,
 * SiB Colombia, Parques Nacionales Naturales, WCS Colombia, Fundación Omacha y ProAves).
 */
public final class EnciclopediaFauna {

    public record FichaFauna(
            int numeroCarta,
            int nivelOrigen,
            String nombreCientifico,
            String grupoTaxonomico,
            String descripcionAmpliada,
            String distribucionColombia,
            String dietaYBiologia,
            String amenazas,
            String fuente
    ) {}

    public record RarezaCarta(
            String etiqueta,
            String colorBorde,
            String colorFondoBadge
    ) {}

    private static final Map<String, FichaFauna> FICHAS = new HashMap<>();

    static {
        // ==================== NIVEL 1 ====================
        registrar("delfin_rosado", new FichaFauna(
                1, 1, "Inia geoffrensis", "Mamífero acuático · Cetáceo",
                "También conocido como bufeo o tonina, es el delfín de agua dulce más grande del planeta. A diferencia de los delfines marinos, sus vértebras cervicales no están fusionadas, lo que le permite girar la cabeza hasta 90° para maniobrar entre árboles sumergidos en bosques inundables.",
                "Cuencas de los ríos Amazonas y Orinoco en Colombia (Amazonas, Guainía, Guaviare, Meta, Putumayo y Vichada), destacando los Lagos de Tarapoto en Puerto Nariño.",
                "Mide hasta 2,5 m y pesa hasta 185 kg. Su dieta incluye más de 40 especies de peces, cangrejos y tortugas pequeñas, localizados mediante ecolocalización.",
                "Contaminación por mercurio derivada de la minería aurífera, captura incidental en redes de pesca, uso ilegal como carnada y construcción de represas.",
                "Lista Roja UICN (iucnredlist.org) · Fundación Omacha (omacha.org) · SiB Colombia (biodiversidad.co)"
        ));

        registrar("oso_anteojos", new FichaFauna(
                2, 1, "Tremarctos ornatus", "Mamífero · Úrsido",
                "Único oso nativo de Suramérica y especie sombrilla de los ecosistemas de alta montaña. Al desplazarse grandes distancias cumple un papel ecológico vital como dispersor de semillas y renovador del bosque andino, razón por la que se le llama el «guardián de los páramos».",
                "Las tres cordilleras de los Andes colombianos entre 1.000 y 4.200 m s. n. m., en áreas protegidas como PNN Chingaza, Sumapaz, Cocuy, Tamá y Tatamá.",
                "Predominantemente herbívoro (bromelias, frutos silvestres, cogollos de frailejón y palmas), complementado ocasionalmente con insectos o pequeños vertebrados. Peso: 60–175 kg.",
                "Pérdida y fragmentación de bosques de niebla por ganadería y agricultura, además de cacería por conflicto con ganado doméstico.",
                "Instituto Alexander von Humboldt (humboldt.org.co) · Parques Nacionales Naturales (parquesnacionales.gov.co) · UICN"
        ));

        registrar("titi_cabeciblanco", new FichaFauna(
                3, 1, "Saguinus oedipus", "Mamífero · Primate endémico",
                "Pequeño primate endémico del noroeste de Colombia reconocible por su llamativa cresta de pelo blanco en forma de abanico. Vive en grupos familiares cooperativos donde ambos padres y hermanos mayores cargan y cuidan a las crías, generalmente mellizos.",
                "Bosques secos tropicales y húmedos del Caribe colombiano, entre los ríos Atrato y Magdalena (Atlántico, Bolívar, Sucre, Córdoba y norte de Antioquia).",
                "Pesa menos de 500 gramos y mide ~23 cm (sin cola). Es omnívoro: consume frutos, insectos, néctar, savia y pequeños reptiles; se comunica con más de 40 vocalizaciones.",
                "Deforestación extrema del bosque seco tropical (más del 90 % transformado) y tráfico ilegal de fauna silvestre como mascota.",
                "Lista Roja UICN (iucnredlist.org) · SiB Colombia (biodiversidad.co) · Proyecto Tití / Instituto Humboldt"
        ));

        registrar("caiman_llanero", new FichaFauna(
                4, 1, "Crocodylus intermedius", "Reptil · Crocodiliano",
                "Uno de los depredadores de agua dulce más grandes de América y el único cocodrilo endémico de la cuenca del río Orinoco. Presenta un hocico relativamente estrecho adaptado a la captura de peces y es clave para mantener el equilibrio de los ríos llaneros.",
                "Ríos caudalosos de la Orinoquía colombiana (Arauca, Casanare, Meta y Vichada), con poblaciones remanentes muy reducidas en cuencas como el río Ele, Lipa y Cravo Norte.",
                "Los machos históricos superaban los 5–6 m de longitud. Se alimenta principalmente de peces, además de aves acuáticas y mamíferos medianos. Las hembras cuidan activamente el nido.",
                "Cacería comercial intensiva por su piel en el siglo XX que lo llevó al borde de la extinción, sumada a la pérdida de playas de anidación y extracción de huevos.",
                "Instituto Alexander von Humboldt (humboldt.org.co) · Lista Roja UICN (iucnredlist.org) · MinAmbiente Colombia"
        ));

        registrar("rana_dorada", new FichaFauna(
                5, 1, "Phyllobates terribilis", "Anfibio · Dendrobátido endémico",
                "Anfibio diurno endémico del Chocó biogeográfico colombiano, considerado el vertebrado más venenoso del mundo. Su piel secreta batracotoxina, un alcaloide obtenido de los insectos de su dieta natural que sirve como defensa química frente a depredadores.",
                "Selvas húmedas tropicales de tierras bajas en la costa del Pacífico colombiano, principalmente en los departamentos de Cauca y Valle del Cauca.",
                "Mide apenas 4,5 a 5,5 cm. Se alimenta de hormigas, termitas y pequeños escarabajos del suelo del bosque. Los machos transportan los renacuajos en su espalda hasta charcas.",
                "Deforestación por minería ilegal de oro, cultivos ilícitos, expansión agrícola y extracción ilegal para el comercio internacional de mascotas.",
                "Instituto Alexander von Humboldt (humboldt.org.co) · Fundación ProAves (proaves.org) · Lista Roja UICN"
        ));

        // ==================== NIVEL 2 ====================
        registrar("condor_andes", new FichaFauna(
                6, 2, "Vultur gryphus", "Ave rapaz · Catártido",
                "Ave símbolo nacional de Colombia y una de las aves voladoras de mayor envergadura del planeta. Aprovecha las corrientes térmicas ascendentes de la cordillera para planear durante horas casi sin batir las alas y cumple una función sanitaria esencial como carroñero.",
                "Páramos, cañones y zonas altoandinas de las cordilleras colombianas y la Sierra Nevada de Santa Marta, entre 2.500 y 5.000 m s. n. m.",
                "Alcanza hasta 3,2 m de envergadura y 11–15 kg. Es estrictamente carroñero, lo que previene focos de infección en la montaña. Tiene una tasa reproductiva muy lenta (una cría cada 2 años).",
                "Envenenamiento de carroñas por conflicto ganadero, caza ilegal, colisión con líneas eléctricas y reducción de áreas silvestres.",
                "Parques Nacionales Naturales (parquesnacionales.gov.co) · SiB Colombia (biodiversidad.co) · Lista Roja UICN"
        ));

        registrar("capibara", new FichaFauna(
                7, 2, "Hydrochoerus hydrochaeris", "Mamífero · Roedor semiacuático",
                "Conocido en Colombia como chigüiro o ponche, es el roedor viviente más grande del mundo. Altamente social, vive en manadas familiares cercanas a esteros y morichales, donde sus patas parcialmente palmeadas le permiten nadar y bucear para escapar de depredadores.",
                "Sabanas inundables, humedales, esteros y riberas de la Orinoquía (Arauca, Casanare, Meta y Vichada) y la cuenca amazónica.",
                "Mide hasta 1,3 m y pesa entre 35 y 65 kg. Es herbívoro estricto: consume gramíneas, plantas acuáticas y cortezas tiernas, regulando la vegetación de los humedales.",
                "Aunque globalmente es de preocupación menor, enfrenta presión local por cacería ilegal sin manejo sostenible, sequías extremas y desecación de esteros.",
                "SiB Colombia (biodiversidad.co) · Ministerio de Ambiente (minambiente.gov.co) · Lista Roja UICN"
        ));

        registrar("manati_amazonico", new FichaFauna(
                8, 2, "Trichechus inunguis", "Mamífero acuático · Sirénido",
                "El más pequeño de los manatíes y el único que vive exclusivamente en agua dulce. A diferencia del manatí antillano, carece de uñas en sus aletas pectorales y suele presentar una mancha blanca o rosada distintiva en el pecho o vientre.",
                "Ríos, caños y lagunas de la cuenca amazónica colombiana, especialmente en los ríos Amazonas, Putumayo, Caquetá y el complejo de Lagos de Tarapoto.",
                "Mide hasta 2,8 m y pesa hasta 450 kg. Es 100 % herbívoro: ingiere hasta el 8 % de su peso diario en plantas acuáticas flotantes y sumergidas, reciclando nutrientes.",
                "Cacería furtiva histórica y actual, enredamiento accidental de crías en mallas de pesca, tráfico fluvial y sequías severas en la Amazonía.",
                "Fundación Omacha (omacha.org) · SiB Colombia (biodiversidad.co) · Lista Roja UICN (iucnredlist.org)"
        ));

        registrar("ballena_jorobada", new FichaFauna(
                9, 2, "Megaptera novaeangliae", "Mamífero marino · Cetáceo misticeto",
                "También llamada yubarta, protagoniza una de las migraciones más largas del reino animal: recorre unos 8.500 km desde la península Antártica hasta las cálidas aguas del Pacífico colombiano entre julio y noviembre para aparearse, parir y amamantar a sus ballenatos.",
                "Aguas costeras y oceánicas del Pacífico colombiano: PNN Uramba Bahía Málaga, PNN Gorgona, PNN Utría y el golfo de Tribugá (Chocó, Valle del Cauca, Cauca y Nariño).",
                "Mide entre 12 y 16 m y pesa hasta 36 toneladas. Se alimenta en aguas frías de kril y pequeños peces mediante redes de burbujas; los machos emiten cantos complejos que viajan kilómetros.",
                "Enmallamiento en artes de pesca, colisiones con embarcaciones, contaminación acústica submarina y perturbación por avistamiento no regulado.",
                "Parques Nacionales Naturales (parquesnacionales.gov.co) · SiB Colombia (biodiversidad.co) · Lista Roja UICN"
        ));

        registrar("paujil_pico_azul", new FichaFauna(
                10, 2, "Crax alberti", "Ave · Crácido endémico",
                "Ave terrestre de gran porte endémica de Colombia, fácilmente identificable por la cera y carúnculas de color azul brillante en la base del pico del macho. Su presencia es un bioindicador directo del buen estado de conservación de los bosques húmedos de tierras bajas.",
                "Bosques húmedos remanentes del Caribe y el valle medio del Magdalena (Antioquia, Bolívar, Cesar, Córdoba, Magdalena, Santander y Sucre), incluyendo la Serranía de San Lucas.",
                "Mide alrededor de 85–92 cm. Es frugívoro y granívoro, alimentándose de frutos caídos, semillas e invertebrados del sotobosque, por lo que dispersa árboles nativos.",
                "Pérdida superior al 90 % de su hábitat boscoso original por ganadería extensiva, tala, minería y cacería de subsistencia.",
                "Fundación ProAves (proaves.org) · BirdLife International (birdlife.org) · Lista Roja UICN"
        ));

        // ==================== NIVEL 3 ====================
        registrar("tapir_montana", new FichaFauna(
                11, 3, "Tapirus pinchaque", "Mamífero · Perisodáctilo",
                "Conocida como danta de páramo o tapir lanudo, es el mamífero herbívoro más grande de los altos Andes y el más pequeño y peludo de los tapires. Su denso pelaje negro-marrón la protege del frío extremo y sus senderos abren claros que enriquecen el bosque nublado.",
                "Bosques altoandinos y páramos de las cordilleras Central y Oriental en Colombia (PNN Los Nevados, PNN Puracé, PNN Las Hermosas, PNN Sumapaz y Macizo Colombiano).",
                "Mide hasta 1,8 m y pesa 150–250 kg. Posee una probóscide prensil para ramonear hojas, helechos, bromelias y frutos de páramo; dispersa semillas fundamentales como las palmas de cera.",
                "Fragmentación del bosque altoandino, expansión de cultivos de papa y ganadería de altura, ataques de perros ferales y cacería furtiva.",
                "SiB Colombia (biodiversidad.co) · Parques Nacionales Naturales · Lista Roja UICN (iucnredlist.org)"
        ));

        registrar("mico_bonito", new FichaFauna(
                12, 3, "Plecturocebus caquetensis", "Mamífero · Primate endémico",
                "Primate descubierto para la ciencia en 2010, endémico del sur de Colombia. Destaca por su barba rojiza brillante y sus estrechos lazos monógamos: las parejas entrelazan sus colas al descansar y emiten duetos vocales al amanecer para defender su territorio.",
                "Piedemonte amazónico entre los ríos Orteguaza y Caquetá, exclusivamente en los departamentos de Caquetá y el sur del Cauca.",
                "Diurno y arborícola; vive en grupos pequeños de 2 a 4 individuos. Se alimenta de frutos, hojas tiernas, semillas e insectos en fragmentos de bosque húmedo.",
                "Reducción poblacional estimada en más del 80 % en tres generaciones por deforestación acelerada, ganadería extensiva y aislamiento de parches de bosque.",
                "Lista Roja UICN (iucnredlist.org) · Sociedad Colombiana de Mastozoología (mamiferoscolombia.org)"
        ));

        registrar("rana_lehmann", new FichaFauna(
                13, 3, "Oophaga lehmanni", "Anfibio · Dendrobátido endémico",
                "Rana venenosa endémica del Pacífico colombiano, célebre por sus vibrantes bandas rojas, naranjas o amarillas sobre fondo negro (coloración aposemática que advierte su toxicidad). La hembra alimenta a cada renacuajo en bromelias con huevos no fecundados.",
                "Distribución sumamente restringida en bosques subandinos húmedos de la cuenca alta del río Anchicayá (Valle del Cauca y Chocó), entre 600 y 1.200 m s. n. m.",
                "Mide entre 3,1 y 3,6 cm. Es insectívora diurna (hormigas y ácaros que le aportan sus alcaloides defensivos) y depende de bromelias epífitas para reproducirse.",
                "Tráfico ilegal intensivo hacia coleccionistas extranjeros, pérdida de cobertura boscosa y fragmentación de su diminuto rango geográfico.",
                "WCS Colombia (colombia.wcs.org) · AmphibiaWeb (amphibiaweb.org) · Lista Roja UICN (iucnredlist.org)"
        ));

        registrar("flamenco_rosado", new FichaFauna(
                14, 3, "Phoenicopterus ruber", "Ave acuática · Fenicopteriforme",
                "Ave zancuda emblemática del Caribe colombiano. Su intenso plumaje rosado-naranja proviene de los pigmentos carotenoides presentes en las algas y crustáceos que filtra al sumergir su pico curvo invertido en lagunas salobres poco profundas.",
                "Lagunas costeras y ciénagas del Caribe colombiano, especialmente en el Santuario de Flora y Fauna Los Flamencos (Camarones, La Guajira), Ciénaga Grande de Santa Marta y Salamanca.",
                "Mide entre 1,2 y 1,45 m de altura. Filtra artemias, moluscos pequeños y microalgas. Llega en grandes bandadas entre noviembre y marzo siguiendo los niveles de salinidad y agua.",
                "Globalmente en preocupación menor, pero vulnerable en Colombia por alteración hídrica de lagunas, contaminación, extracción de huevos y disturbio turístico.",
                "SiB Colombia (biodiversidad.co) · Parques Nacionales Naturales · Lista Roja UICN (iucnredlist.org)"
        ));

        registrar("mono_zocay", new FichaFauna(
                15, 3, "Plecturocebus ornatus", "Mamífero · Primate endémico",
                "Primate endémico de Colombia también llamado socay o tití ornamentado, distinguible por su frente blanca y patas y antebrazos blancuzcos. Es un primate monógamo y territorial donde el macho carga a la cría la mayor parte del tiempo.",
                "Bosques de galería y piedemonte llanero en la Orinoquía colombiana (Meta, Casanare, Cundinamarca y Boyacá), entre los ríos Upía y Guayabero.",
                "Mide ~30–35 cm (sin cola) y pesa alrededor de 1 kg. Consume frutos, semillas, hojas jóvenes e insectos; realiza vocalizaciones matutinas muy características.",
                "Tala de bosques de galería para agricultura (palma, arroz), expansión urbana, infraestructura vial y exploración petrolera.",
                "Lista Roja UICN (iucnredlist.org) · Sociedad Colombiana de Mastozoología · SiB Colombia (biodiversidad.co)"
        ));

        // ==================== NIVEL 4 ====================
        registrar("mono_aullador", new FichaFauna(
                16, 4, "Alouatta seniculus", "Mamífero · Primate platirrino",
                "Conocido como araguato o cotudo, posee un hueso hioides agrandado en la garganta que actúa como caja de resonancia: su potente aullido grupal al amanecer puede escucharse a más de 3 kilómetros de distancia para delimitar territorios.",
                "Amplia distribución en Colombia: bosques húmedos, secos y de galería de las regiones Amazónica, Orinoquía, Caribe y valles interandinos.",
                "Folívoro-frugívoro con cola prensil muy fuerte que funciona como quinta extremidad. Pesa entre 5 y 9 kg y pasa gran parte del día digiriendo hojas en el dosel.",
                "Aunque globalmente es de preocupación menor por su amplia distribución, sufre fragmentación local de bosques y atropellamientos cuando cruza carreteras.",
                "Lista Roja UICN (iucnredlist.org) · Instituto Alexander von Humboldt · SiB Colombia (biodiversidad.co)"
        ));

        registrar("jaguar", new FichaFauna(
                17, 4, "Panthera onca", "Mamífero · Félido",
                "El felino más grande de América y el tercero del mundo. Posee la mordida más potente entre los felinos en proporción a su tamaño, capaz de perforar caparazones de tortugas. Como depredador tope, regula poblaciones de presas y mantiene sanos los bosques.",
                "Presente en Amazonía, Orinoquía, Chocó-Pacífico, Catatumbo, Serranía de San Lucas y Sierra Nevada de Santa Marta; Colombia es un puente biológico clave entre Centro y Suramérica.",
                "Pesa entre 45 y 110 kg. Excelente nadador; caza más de 80 especies (chigüiros, pecaríes, caimanes, tortugas y venados), mayormente al crepúsculo y de noche.",
                "Pérdida de conectividad entre bosques, disminución de presas silvestres y cacería retaliatoria por depredación de ganado.",
                "Lista Roja UICN (iucnredlist.org) · WCS Colombia (colombia.wcs.org) · Instituto Humboldt"
        ));

        registrar("oso_hormiguero", new FichaFauna(
                18, 4, "Myrmecophaga tridactyla", "Mamífero · Pilosa (Vermilingua)",
                "Conocido en los Llanos como oso palmero, carece por completo de dientes pero cuenta con un hocico tubular y una lengua pegajosa de hasta 60 cm capaz de entrar y salir 150 veces por minuto para capturar hormigas y termitas.",
                "Sabanas, bosques secos y bosques de galería de la Orinoquía, la Amazonía, el Magdalena Medio y áreas del Caribe colombiano.",
                "Alcanza 2 metros de longitud (con su cola frondosa) y pesa hasta 40 kg. Consume hasta 30.000 hormigas y termitas diarias; camina apoyando los nudillos para proteger sus garras curvas.",
                "Atropellamientos frecuentes en carreteras llaneras, incendios provocados en sabanas, ataques de perros domésticos y transformación agroindustrial.",
                "Lista Roja UICN (iucnredlist.org) · Fundación Omacha (omacha.org) · SiB Colombia (biodiversidad.co)"
        ));

        registrar("nutria_gigante", new FichaFauna(
                19, 4, "Pteronura brasiliensis", "Mamífero semiacuático · Mustélido",
                "Llamada también perro de agua o lobo de río, es el mustélido más largo del planeta. Cada individuo posee una mancha clara única en el cuello que funciona como huella digital. Caza en grupos familiares cooperativos muy vocales.",
                "Ríos de aguas tranquilas, caños y lagunas de la Amazonía y la Orinoquía colombiana (ríos Bita, Orinoco, Inírida, Meta, Tomo, Amazonas y Caquetá).",
                "Mide hasta 1,8 m y pesa hasta 32 kg. Consume de 3 a 4 kg diarios de peces, crustáceos y ocasionalmente pequeños caimanes.",
                "Caza histórica por su piel, contaminación de ríos con mercurio, conflictos con pescadores, deforestación ribereña y tráfico fluvial.",
                "Lista Roja UICN (iucnredlist.org) · Fundación Omacha (omacha.org) · Libro Rojo de Mamíferos de Colombia"
        ));

        registrar("pez_sierra", new FichaFauna(
                20, 4, "Pristis pectinata / Pristis pristis", "Pez cartilaginoso · Batoideo",
                "Raya gigante de cuerpo alargado cuyo rasgo inconfundible es su rostro plano con dientes laterales en forma de sierra. Usa esta sierra dotada de electrorreceptores para detectar presas enterradas en el fondo y aturdir peces en aguas turbias.",
                "Registros históricos en aguas costeras, manglares y estuarios del Caribe colombiano (Ciénaga Grande, desembocadura del Magdalena y Atrato) y del Pacífico.",
                "Puede superar los 5 metros de longitud. Se alimenta de peces pequeños y crustáceos en zonas estuarinas y ríos costeros de baja profundidad.",
                "Pesca incidental masiva en redes de enmalle (donde su sierra queda atrapada fácilmente), comercio de aletas y destrucción de manglares; posiblemente extinto localmente en gran parte del Caribe colombiano.",
                "Lista Roja UICN (iucnredlist.org) · INVEMAR · Libro Rojo de Peces Marinos de Colombia"
        ));

        // ==================== NIVEL 5 ====================
        registrar("cucarachero_niceforo", new FichaFauna(
                21, 5, "Thryophilus nicefori", "Ave · Troglodítido endémico",
                "Pequeña ave cantora endémica de los enclaves secos interandinos de Colombia, descubierta en 1945 y dedicada al naturalista Hermano Nicéforo María. Construye nidos cerrados en forma de bolsa entre matorrales espinosos y acacias secas.",
                "Bosques secos y matorrales riparios del Cañón del Chicamocha y la cuenca del río Suárez, en los departamentos de Santander y Boyacá (1.100–2.100 m s. n. m.).",
                "Mide alrededor de 14–15 cm. Es insectívora y busca artrópodos entre ramas bajas y hojarasca; las parejas cantan en dueto melódico.",
                "Población extremadamente pequeña y fragmentada debido a la conversión del bosque seco interandino para cultivos, ganadería caprina y expansión vial.",
                "Fundación ProAves (proaves.org) · BirdLife International (birdlife.org) · Lista Roja UICN"
        ));

        registrar("carranchina", new FichaFauna(
                22, 5, "Mesoclemmys dahli", "Reptil · Tortuga dulceacuícola endémica",
                "Tortuga de agua dulce endémica del Caribe colombiano. Durante la época seca se entierra en el lodo o bajo hojarasca del bosque seco para estivar hasta el regreso de las lluvias, dependiendo de pequeños arroyos y jagüeyes estacionales.",
                "Bosques secos tropicales de las tierras bajas del Caribe colombiano (Atlántico, Bolívar, Cesar, Córdoba, Magdalena y Sucre).",
                "Su caparazón mide hasta ~21 cm. Es omnívora-carnívora: consume insectos acuáticos, renacuajos, pequeños peces y materia vegetal en charcas someras.",
                "Destrucción y desecación de más del 95 % del bosque seco del Caribe, contaminación de arroyos, pérdida de diversidad genética y quemas.",
                "WCS Colombia (colombia.wcs.org) · Lista Roja UICN (iucnredlist.org) · Libro Rojo de Reptiles de Colombia"
        ));

        registrar("lagartija_malpelo", new FichaFauna(
                23, 5, "Anolis agassizi", "Reptil · Lagarto endémico insular",
                "Reptil endémico exclusivo del Santuario de Fauna y Flora Malpelo, una remota isla oceánica del Pacífico colombiano. Es notablemente dócil, curiosa y gregaria, adaptada a vivir sobre roca volcánica desnuda junto a grandes colonias de aves marinas.",
                "Exclusiva de la Isla Malpelo y sus islotes adyacentes, a ~500 km de la costa de Buenaventura en el océano Pacífico colombiano.",
                "Mide hasta 11 cm (sin cola). Se alimenta de insectos, arañas, restos de peces dejados por piqueros y ocasionalmente huevos de aves marinas.",
                "Catalogada globalmente en Preocupación menor gracias a la estricta protección del Santuario Malpelo (Patrimonio UNESCO), aunque vulnerable por ser una población insular única.",
                "Parques Nacionales Naturales (parquesnacionales.gov.co) · SiB Colombia · Lista Roja UICN"
        ));

        registrar("cachicamo_sabanero", new FichaFauna(
                24, 5, "Dasypus sabanicola", "Mamífero · Cingulado (Armadillo)",
                "Armadillo de hocico largo propio de las sabanas abiertas de los Llanos colombo-venezolanos. Su caparazón articulado con 7 a 9 bandas móviles le ofrece protección mientras excava madrigueras poco profundas que también sirven de refugio a otras especies.",
                "Sabanas naturales, esteros y bosques de galería de la Orinoquía colombiana (Arauca, Casanare, Meta y Vichada).",
                "Mide unos 45–55 cm en total y pesa de 1 a 2 kg. Es insectívoro-omnívoro (hormigas, termitas, larvas y frutos) y suele parir cuatrillizos genéticamente idénticos.",
                "Presión local por cacería de consumo, expansión de monocultivos y ganadería intensiva, además de quemas de sabana y atropellamientos.",
                "Fundación Omacha (omacha.org) · SiB Colombia (biodiversidad.co) · Lista Roja UICN (iucnredlist.org)"
        ));

        registrar("delfin_gris", new FichaFauna(
                25, 5, "Sotalia fluviatilis", "Mamífero acuático · Cetáceo",
                "Conocido como tucuxi o bufeo gris, es un delfín estrictamente de agua dulce, más pequeño y ágil que el delfín rosado, con una aleta dorsal triangular bien definida. Suele desplazarse en pequeños grupos sincronizados y realizar saltos acrobáticos.",
                "Cuenca amazónica colombiana: ríos Amazonas, Putumayo, Caquetá, Apaporis y sistemas lagunares como Tarapoto.",
                "Mide entre 1,3 y 1,6 m y pesa hasta 55 kg. Se alimenta de peces pelágicos en canales principales de ríos y lagos de aguas blancas y negras.",
                "Mortalidad accidental en redes de pesca (enmallamiento), contaminación por mercurio, ruido de embarcaciones y represamiento de ríos amazónicos.",
                "Lista Roja UICN (iucnredlist.org) · Fundación Omacha (omacha.org) · SiB Colombia (biodiversidad.co)"
        ));
    }

    private EnciclopediaFauna() {}

    private static void registrar(String key, FichaFauna ficha) {
        FICHAS.put(key, ficha);
    }

    public static FichaFauna getFicha(Animal animal) {
        if (animal == null) return null;
        return FICHAS.get(SpriteAnimator.extractKey(animal));
    }

    public static RarezaCarta getRareza(NivelAmenaza amenaza) {
        return switch (amenaza) {
            case EN_PELIGRO_CRITICO -> new RarezaCarta("★ LEGENDARIA", "#ef4444", "#991b1b");
            case EN_PELIGRO -> new RarezaCarta("◆ ÉPICA", "#f97316", "#9a3412");
            case VULNERABLE -> new RarezaCarta("▲ RARA", "#eab308", "#854d0e");
            case CASI_AMENAZADO -> new RarezaCarta("● POCO COMÚN", "#84cc16", "#3f6212");
            case PREOCUPACION_MENOR -> new RarezaCarta("○ COMÚN", "#22c55e", "#166534");
        };
    }
}

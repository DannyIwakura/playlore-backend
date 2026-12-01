package com.playrole.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.playrole.chat.auth.CharacterSessionPrincipal;
import com.playrole.chat.service.PresenceService;
import com.playrole.chat.dto.MensajePrivadoPersonajeDTO;
import com.playrole.chat.service.MensajePrivadoPersonajeService;
import com.playrole.dto.ActualizarAnuncioDTO;
import com.playrole.dto.AnuncioCategoriaDTO;
import com.playrole.dto.AnuncioDTO;
import com.playrole.dto.AnuncioRecomendadoDTO;
import com.playrole.dto.AnunciosRespuestaDTO;
import com.playrole.dto.CambiarActivoDTO;
import com.playrole.dto.ContactarAnuncioDTO;
import com.playrole.dto.ContactoAnuncioRespuestaDTO;
import com.playrole.dto.CrearAnuncioDTO;
import com.playrole.dto.GuardadoRespuestaDTO;
import com.playrole.enums.EstadoRpPersonaje;
import com.playrole.enums.FormatoAnuncio;
import com.playrole.enums.RitmoAnuncio;
import com.playrole.enums.TipoEscenaAnuncio;
import com.playrole.exception.AccessDeniedException;
import com.playrole.exception.BadRequestException;
import com.playrole.exception.ResourceNotFoundException;
import com.playrole.model.Anuncio;
import com.playrole.model.AnuncioCategoria;
import com.playrole.model.AnuncioGuardado;
import com.playrole.model.Categoria;
import com.playrole.model.PerfilPersonaje;
import com.playrole.model.Usuario;
import com.playrole.repository.AnuncioCategoriaRepository;
import com.playrole.repository.AnuncioGuardadoRepository;
import com.playrole.repository.AnuncioRepository;
import com.playrole.repository.CategoríaRepositoryInterface;
import com.playrole.repository.PerfilPersonajeRepositoryInterface;
import com.playrole.repository.PersonajeCategoriaRepositoryInterface;
import com.playrole.specification.AnuncioSpec;
import com.playrole.utils.AuthUtils;
import com.playrole.utils.HtmlUtils;

@Service
public class AnuncioServiceImpl implements AnuncioService {

    static final int MAX_ACTIVOS_POR_CUENTA = 3;
    static final int LOTE_POR_DEFECTO = 9;
    static final int LOTE_MAXIMO = 20;
    static final int MAX_EXCLUIDOS = 100;
    private static final int MAX_CONTENIDO = 10_000;
    private static final int MAX_BUSCO = 280;
    private static final int MAX_DISPONIBILIDAD = 280;
    private static final int MAX_ZONA_HORARIA = 60;
    private static final int MAX_MENSAJE_CONTACTO = 500;
    private static final int MAX_RECOMENDADOS = 20;
    private static final int PUNTOS_CATEGORIA = 30;
    private static final int PUNTOS_ESCENA = 15;
    private static final int PUNTOS_RITMO = 10;
    private static final int PUNTOS_FORMATO = 10;
    private static final int PUNTOS_ONLINE = 10;
    private static final int PUNTOS_BUSCANDO_ROL = 10;
    private static final int PUNTOS_RECIENTE = 5;
    private static final long DIAS_RECIENTE = 7L;

    private final AnuncioRepository anuncioRepository;
    private final AnuncioCategoriaRepository anuncioCategoriaRepository;
    private final AnuncioGuardadoRepository anuncioGuardadoRepository;
    private final PerfilPersonajeRepositoryInterface personajeRepository;
    private final PersonajeCategoriaRepositoryInterface personajeCategoriaRepository;
    private final CategoríaRepositoryInterface categoriaRepository;
    private final PresenceService presenceService;
    private final MensajePrivadoPersonajeService mensajePrivadoService;

    public AnuncioServiceImpl(AnuncioRepository anuncioRepository,
            AnuncioCategoriaRepository anuncioCategoriaRepository,
            AnuncioGuardadoRepository anuncioGuardadoRepository,
            PerfilPersonajeRepositoryInterface personajeRepository,
            PersonajeCategoriaRepositoryInterface personajeCategoriaRepository,
            CategoríaRepositoryInterface categoriaRepository,
            PresenceService presenceService,
            MensajePrivadoPersonajeService mensajePrivadoService) {
        this.anuncioRepository = anuncioRepository;
        this.anuncioCategoriaRepository = anuncioCategoriaRepository;
        this.anuncioGuardadoRepository = anuncioGuardadoRepository;
        this.personajeRepository = personajeRepository;
        this.personajeCategoriaRepository = personajeCategoriaRepository;
        this.categoriaRepository = categoriaRepository;
        this.presenceService = presenceService;
        this.mensajePrivadoService = mensajePrivadoService;
    }

    @Override
    @Transactional
    public AnuncioDTO crear(CrearAnuncioDTO dto, Authentication authentication) {
        // Resolver (y autorizar) el personaje antes de validar el resto evita
        // filtrar información de categorías a quien no puede publicar allí.
        PerfilPersonaje personaje = resolverPersonaje(dto.getPersonajeId(), authentication);
        String contenido = validarContenido(dto.getContenido());
        List<Categoria> categorias = validarCategorias(dto.getCategoriaIds());

        Anuncio anuncio = new Anuncio();
        anuncio.setContenido(contenido);
        aplicarCamposBusqueda(anuncio, dto.getTipoEscena(), dto.getRitmo(), dto.getFormato(),
                dto.getBusco(), dto.getDisponibilidad(), dto.getZonaHoraria());
        anuncio.setActivo(false); // todo anuncio nace inactivo
        anuncio.setPersonaje(personaje);
        anuncio.setFechaCreacion(new Date());
        anuncio.setFechaModificacion(new Date());

        Anuncio guardado = anuncioRepository.save(anuncio);
        List<AnuncioCategoria> relaciones = guardarCategorias(guardado, categorias);
        return aDTO(guardado, relaciones);
    }

    @Override
    @Transactional
    public AnuncioDTO editar(Integer idAnuncio, ActualizarAnuncioDTO dto, Authentication authentication) {
        Anuncio anuncio = obtenerAnuncio(idAnuncio);
        verificarPropiedad(anuncio.getPersonaje(), authentication);

        String contenido = validarContenido(dto.getContenido());
        List<Categoria> categorias = validarCategorias(dto.getCategoriaIds());

        anuncioCategoriaRepository.deleteByAnuncioId(idAnuncio);
        List<AnuncioCategoria> relaciones = guardarCategorias(anuncio, categorias);
        anuncio.setContenido(contenido);
        aplicarCamposBusqueda(anuncio, dto.getTipoEscena(), dto.getRitmo(), dto.getFormato(),
                dto.getBusco(), dto.getDisponibilidad(), dto.getZonaHoraria());
        anuncio.setFechaModificacion(new Date());

        Anuncio actualizado = anuncioRepository.save(anuncio);
        return aDTO(actualizado, relaciones);
    }

    @Override
    @Transactional
    public AnuncioDTO cambiarActivo(Integer idAnuncio, CambiarActivoDTO dto, Authentication authentication) {
        if (dto.getActivo() == null) {
            throw new BadRequestException("El estado activo es obligatorio");
        }

        Anuncio anuncio = obtenerAnuncio(idAnuncio);
        verificarPropiedad(anuncio.getPersonaje(), authentication);

        boolean destino = dto.getActivo();
        if (anuncio.isActivo() == destino) {
            return aDTO(anuncio, categoriasDe(idAnuncio)); // idempotente
        }

        if (destino) {
            Integer usuarioId = anuncio.getPersonaje().getUserId() != null
                    ? anuncio.getPersonaje().getUserId().getUserId()
                    : null;
            long activos = usuarioId != null ? anuncioRepository.countActivosByUsuario(usuarioId) : 0L;
            if (activos >= MAX_ACTIVOS_POR_CUENTA) {
                throw new BadRequestException("Solo puedes tener 3 anuncios activos por cuenta. "
                        + "Desactiva uno antes de activar este.");
            }
        }

        anuncio.setActivo(destino);
        anuncio.setFechaModificacion(new Date());
        Anuncio actualizado = anuncioRepository.save(anuncio);
        return aDTO(actualizado, categoriasDe(idAnuncio));
    }

    @Override
    @Transactional
    public void eliminar(Integer idAnuncio, Authentication authentication) {
        Anuncio anuncio = obtenerAnuncio(idAnuncio);
        verificarPropiedad(anuncio.getPersonaje(), authentication);

        anuncioGuardadoRepository.deleteByAnuncioId(idAnuncio);
        anuncioCategoriaRepository.deleteByAnuncioId(idAnuncio);
        anuncioRepository.delete(anuncio);
    }

    @Override
    @Transactional(readOnly = true)
    public AnunciosRespuestaDTO listar(Integer usuarioId, String nombre, String genero,
            String raza, String clase, Integer edadMin, Integer edadMax,
            List<Integer> categoriaIds, boolean soloOnline,
            List<Integer> excluirIds, int size,
            TipoEscenaAnuncio tipoEscena, RitmoAnuncio ritmo, FormatoAnuncio formato,
            EstadoRpPersonaje estadoRp, boolean soloBuscandoRol) {

        List<Integer> excluidos = limitar(excluirIds, MAX_EXCLUIDOS);
        Specification<Anuncio> spec = AnuncioSpec.filtrar(
                usuarioId, nombre, genero, raza, clase, edadMin, edadMax,
                categoriaIds, excluidos, tipoEscena, ritmo, formato, estadoRp, soloBuscandoRol);
        List<Anuncio> candidatos = new ArrayList<>(anuncioRepository.findAll(spec));

        // La presencia se resuelve siempre en un solo lote: aunque el filtro
        // «solo conectados» esté apagado, el DTO debe informar quién está online.
        Map<Integer, Boolean> presencia = presenciaDe(candidatos);
        List<Anuncio> filtrados = candidatos;
        if (soloOnline) {
            filtrados = candidatos.stream()
                    .filter(a -> Boolean.TRUE.equals(
                            presencia.get(a.getPersonaje().getIdPersonaje())))
                    .collect(Collectors.toList());
        }

        // Orden aleatorio en cada petición y lote de hasta `size` (9 por defecto).
        Collections.shuffle(filtrados);
        int tamanio = Math.min(Math.max(size, 1), LOTE_MAXIMO);
        boolean hayMas = filtrados.size() > tamanio;
        List<Anuncio> lote = filtrados.subList(0, Math.min(tamanio, filtrados.size()));

        return new AnunciosRespuestaDTO(aDTOs(lote, presencia, usuarioId), hayMas);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AnuncioRecomendadoDTO> recomendados(Integer usuarioId, int size) {
        Specification<Anuncio> spec = AnuncioSpec.filtrar(
                usuarioId, null, null, null, null, null, null,
                null, null, null, null, null, null, false);
        List<Anuncio> candidatos = anuncioRepository.findAll(spec);
        if (candidatos.isEmpty()) {
            return List.of();
        }

        // Todas las preferencias se resuelven en consultas fijas, nunca por anuncio.
        Preferencias preferencias = obtenerPreferencias(usuarioId);
        Map<Integer, Boolean> presencia = presenciaDe(candidatos);
        List<AnuncioDTO> dtos = aDTOs(candidatos, presencia, usuarioId);

        int limite = Math.min(Math.max(size, 1), MAX_RECOMENDADOS);
        return dtos.stream()
                .map(dto -> puntuar(dto, preferencias))
                .sorted(Comparator.comparingInt(AnuncioRecomendadoDTO::getScore).reversed()
                        .thenComparingInt(r -> r.getAnuncio().getIdAnuncio()))
                .limit(limite)
                .collect(Collectors.toList());
    }

    private Preferencias obtenerPreferencias(Integer usuarioId) {
        if (usuarioId == null) {
            return new Preferencias(Set.of(), Set.of(), Set.of(), Set.of());
        }
        Set<Integer> categorias = new java.util.HashSet<>(
                personajeCategoriaRepository.findCategoriaIdsByUsuario(usuarioId));
        List<Anuncio> propios = anuncioRepository.findByUsuarioId(usuarioId);
        Set<TipoEscenaAnuncio> escenas = propios.stream().map(Anuncio::getTipoEscena)
                .filter(Objects::nonNull).collect(Collectors.toSet());
        Set<RitmoAnuncio> ritmos = propios.stream().map(Anuncio::getRitmo)
                .filter(Objects::nonNull).collect(Collectors.toSet());
        Set<FormatoAnuncio> formatos = propios.stream().map(Anuncio::getFormato)
                .filter(Objects::nonNull).collect(Collectors.toSet());
        return new Preferencias(categorias, escenas, ritmos, formatos);
    }

    private AnuncioRecomendadoDTO puntuar(AnuncioDTO dto, Preferencias preferencias) {
        int score = 0;
        List<String> razones = new ArrayList<>();

        List<String> categoriasCompartidas = dto.getCategorias().stream()
                .filter(c -> c.getIdCategoria() != null
                        && preferencias.categoriaIds().contains(c.getIdCategoria()))
                .map(c -> c.getNombre())
                .filter(Objects::nonNull)
                .limit(2)
                .collect(Collectors.toList());
        long totalCompartidas = dto.getCategorias().stream()
                .filter(c -> c.getIdCategoria() != null
                        && preferencias.categoriaIds().contains(c.getIdCategoria()))
                .count();
        if (totalCompartidas > 0) {
            score += PUNTOS_CATEGORIA;
            if (categoriasCompartidas.isEmpty()) {
                razones.add("Coincidís en " + totalCompartidas + " categoría(s)");
            } else {
                razones.add("Coincidís en " + String.join(", ", categoriasCompartidas));
            }
        }

        if (dto.getTipoEscena() != null && preferencias.escenas().contains(dto.getTipoEscena())) {
            score += PUNTOS_ESCENA;
            razones.add("Mismo tipo de escena: " + dto.getTipoEscena());
        }
        if (dto.getRitmo() != null && preferencias.ritmos().contains(dto.getRitmo())) {
            score += PUNTOS_RITMO;
            razones.add("Ritmo compatible: " + dto.getRitmo());
        }
        if (dto.getFormato() != null && preferencias.formatos().contains(dto.getFormato())) {
            score += PUNTOS_FORMATO;
            razones.add("Formato compatible: " + dto.getFormato());
        }
        if (dto.isOnline()) {
            score += PUNTOS_ONLINE;
            razones.add("El personaje está conectado ahora");
        }
        if (dto.getEstadoRp() == EstadoRpPersonaje.BUSCANDO_ROL) {
            score += PUNTOS_BUSCANDO_ROL;
            razones.add("Está buscando rol ahora");
        }
        long dias = dto.getFechaCreacion() == null ? Long.MAX_VALUE
                : (System.currentTimeMillis() - dto.getFechaCreacion().getTime()) / 86_400_000L;
        if (dias >= 0 && dias <= DIAS_RECIENTE) {
            score += PUNTOS_RECIENTE;
            razones.add("Anuncio publicado recientemente");
        }

        return new AnuncioRecomendadoDTO(dto, Math.min(score, 100), razones);
    }

    private record Preferencias(Set<Integer> categoriaIds, Set<TipoEscenaAnuncio> escenas,
            Set<RitmoAnuncio> ritmos, Set<FormatoAnuncio> formatos) {
    }

    @Override
    @Transactional(readOnly = true)
    public List<AnuncioDTO> misAnuncios(Integer usuarioId) {
        List<Anuncio> anuncios = anuncioRepository.findByUsuarioId(usuarioId);
        return aDTOs(anuncios, presenciaDe(anuncios), usuarioId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AnuncioDTO> porPersonaje(Integer idPersonaje) {
        List<Anuncio> activos = anuncioRepository.findByPersonajeId(idPersonaje).stream()
                .filter(Anuncio::isActivo)
                .collect(Collectors.toList());
        return aDTOs(activos, presenciaDe(activos), null);
    }

    @Override
    @Transactional
    public GuardadoRespuestaDTO toggleGuardado(Integer idAnuncio, Integer usuarioId) {
        Anuncio anuncio = obtenerAnuncio(idAnuncio);
        if (!anuncio.isActivo()) {
            throw new BadRequestException("Solo se pueden guardar anuncios activos");
        }
        var existente = anuncioGuardadoRepository
                .findByUsuarioUserIdAndAnuncioIdAnuncio(usuarioId, idAnuncio);
        boolean guardado;
        if (existente.isPresent()) {
            anuncioGuardadoRepository.delete(existente.get());
            guardado = false;
        } else {
            Usuario usuario = new Usuario(usuarioId);
            AnuncioGuardado nuevo = new AnuncioGuardado();
            nuevo.setUsuario(usuario);
            nuevo.setAnuncio(anuncio);
            nuevo.setFechaGuardado(new Date());
            anuncioGuardadoRepository.save(nuevo);
            guardado = true;
        }
        long total = guardado
                ? conteoGuardados(List.of(idAnuncio)).getOrDefault(idAnuncio, 1L)
                : conteoGuardados(List.of(idAnuncio)).getOrDefault(idAnuncio, 0L);
        return new GuardadoRespuestaDTO(idAnuncio, guardado, total);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AnuncioDTO> misGuardados(Integer usuarioId) {
        List<AnuncioGuardado> guardados = anuncioGuardadoRepository.findByUsuarioIdWithAnuncio(usuarioId);
        List<Anuncio> anuncios = guardados.stream().map(AnuncioGuardado::getAnuncio).collect(Collectors.toList());
        List<AnuncioDTO> dtos = aDTOs(anuncios, presenciaDe(anuncios), usuarioId);
        dtos.forEach(d -> d.setGuardado(true));
        return dtos;
    }

    @Override
    @Transactional
    public ContactoAnuncioRespuestaDTO contactar(Integer idAnuncio, ContactarAnuncioDTO dto, Authentication authentication) {
        Anuncio anuncio = obtenerAnuncio(idAnuncio);
        if (!anuncio.isActivo()) {
            throw new BadRequestException("El anuncio no está activo");
        }
        PerfilPersonaje emisor = resolverPersonaje(dto.getPersonajeId(), authentication);
        PerfilPersonaje receptor = anuncio.getPersonaje();
        if (receptor == null || receptor.getIdPersonaje() == null) {
            throw new ResourceNotFoundException("Personaje del anuncio no encontrado");
        }
        if (emisor.getIdPersonaje().equals(receptor.getIdPersonaje())) {
            throw new BadRequestException("No puedes contactar con tu propio anuncio");
        }

        String contenido = construirMensajeContacto(anuncio, dto.getMensaje());
        MensajePrivadoPersonajeDTO mensaje = mensajePrivadoService.enviarMensajeDesdeSistema(
                emisor.getIdPersonaje(), receptor.getIdPersonaje(), contenido);

        anuncioRepository.incrementarContactos(idAnuncio);
        int contactos = anuncio.getContactos() + 1;
        anuncio.setContactos(contactos);

        return new ContactoAnuncioRespuestaDTO(idAnuncio, receptor.getIdPersonaje(),
                receptor.getIdPersonaje(), mensaje.getId(), contactos);
    }

    private String construirMensajeContacto(Anuncio anuncio, String mensajeUsuario) {
        String base = "Hola, me interesa tu anuncio";
        String nombre = anuncio.getPersonaje() != null ? anuncio.getPersonaje().getNombre() : null;
        if (nombre != null && !nombre.isBlank()) {
            base += " de " + nombre;
        }
        base += " (#" + anuncio.getIdAnuncio() + ").";
        if (mensajeUsuario == null || mensajeUsuario.isBlank()) {
            return base;
        }
        String limpio = HtmlUtils.toPlainText(mensajeUsuario);
        if (limpio == null || limpio.isBlank()) {
            return base;
        }
        if (limpio.length() > MAX_MENSAJE_CONTACTO) {
            limpio = limpio.substring(0, MAX_MENSAJE_CONTACTO).trim();
        }
        return base + "\n\n" + limpio;
    }

    @Override
    public boolean existeCategoriaEnAnuncios(Integer idCategoria) {
        return anuncioCategoriaRepository.existsByIdCategoriaIdCategoria(idCategoria);
    }

    private Anuncio obtenerAnuncio(Integer idAnuncio) {
        return anuncioRepository.findById(idAnuncio)
                .orElseThrow(() -> new ResourceNotFoundException("Anuncio no encontrado"));
    }

    /**
     * Con JWT de usuario se exige `personajeId` en el body; con JWT de sesión de
     * personaje se usa el personaje de la sesión (se ignore lo que envíe el body).
     */
    private PerfilPersonaje resolverPersonaje(Integer personajeIdBody, Authentication authentication) {
        Integer personajeId;
        if (authentication != null && authentication.getPrincipal() instanceof CharacterSessionPrincipal cp) {
            personajeId = cp.getPersonajeId();
        } else {
            if (personajeIdBody == null) {
                throw new BadRequestException("Debes indicar el personaje para publicar el anuncio");
            }
            personajeId = personajeIdBody;
        }

        PerfilPersonaje personaje = personajeRepository.findById(personajeId)
                .orElseThrow(() -> new ResourceNotFoundException("Personaje no encontrado"));
        verificarPropiedad(personaje, authentication);
        return personaje;
    }

    private void verificarPropiedad(PerfilPersonaje personaje, Authentication authentication) {
        Integer userId = AuthUtils.obtenerUserId(authentication);
        boolean esPropio = personaje.getUserId() != null
                && userId.equals(personaje.getUserId().getUserId());
        if (!esPropio && !AuthUtils.esModerador(authentication)) {
            throw new AccessDeniedException("No puedes gestionar anuncios de otro personaje");
        }
    }

    private String validarContenido(String contenido) {
        if (contenido == null || contenido.isBlank()) {
            throw new BadRequestException("El contenido del anuncio es obligatorio");
        }
        if (contenido.length() > MAX_CONTENIDO) {
            throw new BadRequestException("El contenido no puede superar 10000 caracteres");
        }
        String sanitizado = HtmlUtils.sanitize(contenido);
        if (sanitizado == null || sanitizado.isBlank()) {
            throw new BadRequestException("El contenido del anuncio no es válido");
        }
        return sanitizado;
    }

    private void aplicarCamposBusqueda(Anuncio anuncio, TipoEscenaAnuncio tipoEscena,
            RitmoAnuncio ritmo, FormatoAnuncio formato,
            String busco, String disponibilidad, String zonaHoraria) {
        anuncio.setTipoEscena(tipoEscena);
        anuncio.setRitmo(ritmo);
        anuncio.setFormato(formato);
        anuncio.setBusco(validarTextoCorto(busco, MAX_BUSCO, "El campo 'busco'", true));
        anuncio.setDisponibilidad(validarTextoCorto(disponibilidad, MAX_DISPONIBILIDAD, "La disponibilidad", false));
        anuncio.setZonaHoraria(validarTextoCorto(zonaHoraria, MAX_ZONA_HORARIA, "La zona horaria", false));
    }

    private String validarTextoCorto(String valor, int max, String etiqueta, boolean plano) {
        if (valor == null) return null;
        String limpio = plano ? HtmlUtils.toPlainText(valor) : valor.replaceAll("\\s+", " ").trim();
        if (limpio == null || limpio.isBlank()) return null;
        if (limpio.length() > max) {
            throw new BadRequestException(etiqueta + " no puede superar " + max + " caracteres");
        }
        return limpio;
    }

    /**
     * Las categorías son opcionales (la UI las marca como tal). Si vienen,
     * validamos que existan y que no se repitan; si no vienen, no hay nada que
     * guardar ni que consultar.
     */
    private List<Categoria> validarCategorias(List<Integer> categoriaIds) {
        if (categoriaIds == null || categoriaIds.isEmpty()) {
            return List.of();
        }
        Set<Integer> ids = new LinkedHashSet<>();
        for (Integer id : categoriaIds) {
            if (id == null) {
                throw new BadRequestException("Las categorías seleccionadas no son válidas");
            }
            if (!ids.add(id)) {
                throw new BadRequestException("Las categorías seleccionadas no deben repetirse");
            }
        }

        Map<Integer, Categoria> encontradas = categoriaRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(Categoria::getIdCategoria, Function.identity()));
        if (encontradas.size() != ids.size()) {
            throw new ResourceNotFoundException("Alguna categoría seleccionada no existe");
        }
        return ids.stream().map(encontradas::get).collect(Collectors.toList());
    }

    private List<AnuncioCategoria> guardarCategorias(Anuncio anuncio, List<Categoria> categorias) {
        if (categorias.isEmpty()) {
            return List.of();
        }
        List<AnuncioCategoria> relaciones = categorias.stream().map(categoria -> {
            AnuncioCategoria relacion = new AnuncioCategoria();
            relacion.setAnuncio(anuncio);
            relacion.setIdCategoria(categoria);
            relacion.setFechaAdicion(new Date());
            return relacion;
        }).collect(Collectors.toList());
        return new ArrayList<>(anuncioCategoriaRepository.saveAll(relaciones));
    }

    private List<AnuncioCategoria> categoriasDe(Integer idAnuncio) {
        return anuncioCategoriaRepository.findByAnuncioIdIn(List.of(idAnuncio));
    }

    /** DTO de una sola operación: evita consultar lo que ya tenemos en memoria. */
    private AnuncioDTO aDTO(Anuncio anuncio, List<AnuncioCategoria> relaciones) {
        AnuncioDTO dto = AnuncioDTO.fromEntity(anuncio);
        dto.setCategorias(relaciones == null ? List.of()
                : relaciones.stream().map(AnuncioCategoriaDTO::fromEntity).collect(Collectors.toList()));
        return dto;
    }

    /** Presencia en lote para los personajes de una lista de anuncios. */
    private Map<Integer, Boolean> presenciaDe(List<Anuncio> anuncios) {
        if (anuncios.isEmpty()) {
            return Map.of();
        }
        Set<Integer> personajeIds = anuncios.stream()
                .map(a -> a.getPersonaje().getIdPersonaje())
                .collect(Collectors.toSet());
        Map<Integer, Boolean> estados = presenceService.getOnlineStatusForCharacters(personajeIds);
        return estados == null ? Map.of() : estados;
    }

    /**
     * Enriquecimiento en lote: usuario y categorías se resuelven con una consulta
     * cada uno, nunca una por anuncio.
     */
    private List<AnuncioDTO> aDTOs(List<Anuncio> anuncios, Map<Integer, Boolean> presencia, Integer usuarioActualId) {
        if (anuncios.isEmpty()) {
            return List.of();
        }

        List<Integer> ids = anuncios.stream()
                .map(Anuncio::getIdAnuncio)
                .collect(Collectors.toList());
        Map<Integer, Integer> usuarioIds = anuncioRepository.findUsuarioIdsByAnuncioIds(ids).stream()
                .collect(Collectors.toMap(AnuncioRepository.AnuncioUsuarioId::getAnuncioId,
                        AnuncioRepository.AnuncioUsuarioId::getUsuarioId));
        Map<Integer, List<AnuncioCategoriaDTO>> categorias = anuncioCategoriaRepository
                .findByAnuncioIdIn(ids).stream()
                .collect(Collectors.groupingBy(
                        ac -> ac.getAnuncio().getIdAnuncio(),
                        Collectors.mapping(AnuncioCategoriaDTO::fromEntity, Collectors.toList())));
        Set<Integer> guardados = usuarioActualId == null ? Set.of()
                : new java.util.HashSet<>(anuncioGuardadoRepository.findAnuncioIdsGuardados(usuarioActualId, ids));

        return anuncios.stream().map(anuncio -> {
            AnuncioDTO dto = AnuncioDTO.fromEntity(anuncio);
            dto.setUsuarioId(usuarioIds.getOrDefault(anuncio.getIdAnuncio(), dto.getUsuarioId()));
            dto.setCategorias(categorias.getOrDefault(anuncio.getIdAnuncio(), List.of()));
            dto.setOnline(Boolean.TRUE.equals(presencia.get(dto.getPersonajeId())));
            dto.setGuardado(guardados.contains(anuncio.getIdAnuncio()));
            return dto;
        }).collect(Collectors.toList());
    }

    private Map<Integer, Long> conteoGuardados(List<Integer> anuncioIds) {
        if (anuncioIds == null || anuncioIds.isEmpty()) return Map.of();
        return anuncioGuardadoRepository.countByAnuncioIds(anuncioIds).stream()
                .collect(Collectors.toMap(AnuncioGuardadoRepository.ConteoGuardados::getAnuncioId,
                        AnuncioGuardadoRepository.ConteoGuardados::getTotal));
    }

    private static List<Integer> limitar(List<Integer> ids, int maximo) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return ids.size() <= maximo ? ids : new ArrayList<>(ids.subList(0, maximo));
    }
}

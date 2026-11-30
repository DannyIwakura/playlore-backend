package com.playrole.service;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import javax.imageio.ImageIO;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.playrole.dto.LoginDTO;
import com.playrole.dto.UsuarioCrearDTO;
import com.playrole.dto.UsuarioDTO;
import com.playrole.enums.RolUsuario;
import com.playrole.exception.AccessDeniedException;
import com.playrole.exception.BadRequestException;
import com.playrole.exception.InvalidImageException;
import com.playrole.exception.InvalidImageTypeException;
import com.playrole.model.ImagenPersonaje;
import com.playrole.model.PerfilPersonaje;
import com.playrole.model.Usuario;
import com.playrole.repository.AnuncioCategoriaRepository;
import com.playrole.repository.AnuncioGuardadoRepository;
import com.playrole.repository.AnuncioRepository;
import com.playrole.repository.BaneoGlobalRepository;
import com.playrole.repository.DenunciaRepository;
import com.playrole.repository.ImagenPersonajeRepositoryInterface;
import com.playrole.repository.PerfilPersonajeRepositoryInterface;
import com.playrole.repository.PersonajeCategoriaRepositoryInterface;
import com.playrole.repository.SolicitudAmistadRespositoryInterface;
import com.playrole.repository.UsuarioRepositoryInterface;
import com.playrole.chat.model.Canal;
import com.playrole.chat.model.InvitacionCanal;
import com.playrole.chat.model.MiembroCanal;
import com.playrole.chat.repository.BaneoCanalRepository;
import com.playrole.chat.repository.CanalRepository;
import com.playrole.chat.repository.InvitacionCanalRepository;
import com.playrole.chat.repository.MensajeCanalRepository;
import com.playrole.chat.repository.ConversacionCerradaRepository;
import com.playrole.chat.repository.MensajePrivadoPersonajeRepository;
import com.playrole.chat.repository.MiembroCanalRepository;
import com.playrole.chat.repository.SesionPersonajeRepository;
import com.playrole.service.image.ImageProcessingService;
import com.playrole.service.image.ImageVariant;
import com.playrole.service.image.ProcessedImage;

import jakarta.annotation.PostConstruct;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;

@Service
public class UsuarioServiceImpl implements IUsuarioService {

    private static final Logger log = LoggerFactory.getLogger(UsuarioServiceImpl.class);

    @Autowired
    private UsuarioRepositoryInterface usuarioRepositorio;
    @Autowired
    private SolicitudAmistadRespositoryInterface solicitudRepositorio;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @PersistenceContext
    private EntityManager entityManager;
    @Autowired
    private PerfilPersonajeRepositoryInterface personajeRepositorio;
    @Autowired
    private ImagenPersonajeRepositoryInterface imagenRepositorio;
    @Autowired
    private PersonajeCategoriaRepositoryInterface personajeCategoriaRepositorio;
    @Autowired
    private AnuncioRepository anuncioRepositorio;
    @Autowired
    private AnuncioCategoriaRepository anuncioCategoriaRepositorio;
    @Autowired
    private AnuncioGuardadoRepository anuncioGuardadoRepositorio;
    @Autowired
    private DenunciaRepository denunciaRepositorio;
    @Autowired
    private BaneoGlobalRepository baneoGlobalRepositorio;
    @Autowired
    private CanalRepository canalRepositorio;
    @Autowired
    private MiembroCanalRepository miembroRepositorio;
    @Autowired
    private BaneoCanalRepository baneoCanalRepositorio;
    @Autowired
    private MensajeCanalRepository mensajeRepositorio;
    @Autowired
    private MensajePrivadoPersonajeRepository mensajePrivadoRepositorio;
    @Autowired
    private ConversacionCerradaRepository conversacionCerradaRepositorio;
    @Autowired
    private InvitacionCanalRepository invitacionCanalRepositorio;
    @Autowired
    private SesionPersonajeRepository sesionRepositorio;
    @Autowired
    private ImageProcessingService imageProcessingService;
    
    private static final String DEFAULT_AVATAR =
    	    com.playrole.utils.AppConstants.AVATAR_POR_DEFECTO;
    
    @Value("${app.upload.dir}")
    private String uploadsDir;

    @Override
    public Page<UsuarioDTO> listarUsuarios(int pagina, int size) {
    	Pageable pageable = PageRequest.of(pagina, size);
        return usuarioRepositorio.findAll(pageable)
                .map(UsuarioDTO::fromEntity);
    }

    @Override
    public UsuarioDTO obtenerUsuario(Integer id) {
        Usuario usuario = usuarioRepositorio.findById(id)
                .orElseThrow(() -> 
                    new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado")
                );
        return UsuarioDTO.fromEntity(usuario);
    }
    
    public Optional<UsuarioDTO> buscarPorNombre(String nombre) {
        return usuarioRepositorio.findByNombre(nombre)
            .map(UsuarioDTO::fromEntity);
    }
    

    @Override
    public UsuarioDTO guardarUsuario(@Valid UsuarioCrearDTO usuarioCrearDTO, MultipartFile avatarFile) {
    	//comprobar si ya existe un usuario con ese email
        boolean existe = usuarioRepositorio.existsByEmail(usuarioCrearDTO.getEmail());
        if (existe) {
            throw new IllegalArgumentException("Ya existe un usuario con este email");
        }
        
        //convertir DTO a entidad
        Usuario usuario = usuarioCrearDTO.toEntity();
        
        //subimos el avatar del usuario
        if (avatarFile != null && !avatarFile.isEmpty()) {
            ProcessedImage processed = imageProcessingService.process(avatarFile, ImageVariant.USER_AVATAR, "avatarFile");
            usuario.setAvatar(guardarImagenProcesada(processed, "avatars"));
        } else {
            //si el usuario no sube un avatar le ponemos el por defecto
            usuario.setAvatar(DEFAULT_AVATAR);
        }

        //cifrar la contraseña
        usuario.setPassword(passwordEncoder.encode(usuarioCrearDTO.getPassword()));

        //asignar rol y fecha de registro
        usuario.setRol(RolUsuario.USER);
        usuario.setFechaRegistro(new Date());
        usuario.setUltimaConexion(new Date());

        //guardar en base de datos
        Usuario usuarioGuardado = usuarioRepositorio.save(usuario);

        //devolver DTO
        return UsuarioDTO.fromEntity(usuarioGuardado);
    }

    @Override
    public UsuarioDTO modificarUsuario(Integer id, @Valid UsuarioDTO usuarioDTO, MultipartFile avatarFile) {
        Usuario usuarioExistente = usuarioRepositorio.findById(id)
                .orElseThrow(() -> 
                    new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado")
                );
        
        // Comprobar si el nuevo email ya está en uso por otro usuario
        if (!usuarioExistente.getEmail().equals(usuarioDTO.getEmail()) 
                && usuarioRepositorio.existsByEmail(usuarioDTO.getEmail())) {
            throw new IllegalArgumentException("Ya existe un usuario con este email");
        }

        // Actualizamos solo campos permitidos
        usuarioExistente.setNombre(usuarioDTO.getNombre());
        usuarioExistente.setEmail(usuarioDTO.getEmail());

        // Actualizamos el avatar si se proporciona uno nuevo
        if (avatarFile != null && !avatarFile.isEmpty()) {
            String anterior = usuarioExistente.getAvatar();
            ProcessedImage processed = imageProcessingService.process(avatarFile, ImageVariant.USER_AVATAR, "avatarFile");
            usuarioExistente.setAvatar(guardarImagenProcesada(processed, "avatars"));
            eliminarAvatarAnterior(anterior, DEFAULT_AVATAR);
        }
        // Si no se proporciona avatar nuevo, se conserva el que ya tiene

        Usuario usuarioActualizado = usuarioRepositorio.save(usuarioExistente);
        return UsuarioDTO.fromEntity(usuarioActualizado);
    }
    
    @Override
    public UsuarioDTO cambiarRol(Integer id, String rol) {
        Usuario usuario = usuarioRepositorio.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));

        usuario.setRol(RolUsuario.valueOf(rol));
        return UsuarioDTO.fromEntity(usuarioRepositorio.save(usuario));
    }
    
    public void actualizarUltimaConexion(LoginDTO loginDTO) {
    	// Actualizamos la ultima conexion
    	usuarioRepositorio.findByNombre(loginDTO.getNombre())
        .ifPresent(usuario -> {
            usuario.setUltimaConexion(new Date());
            usuarioRepositorio.save(usuario);
        });
    }

    @Override
    public void actualizarUltimaConexion(Integer usuarioId) {
        usuarioRepositorio.findById(usuarioId)
            .ifPresent(usuario -> {
                usuario.setUltimaConexion(new Date());
                usuarioRepositorio.save(usuario);
            });
    }

    @Override
    @Transactional
    public void eliminarCuentaPropia(Integer id, String password) {
        Usuario usuario = usuarioRepositorio.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));

        if (password == null || password.isBlank()) {
            throw new BadRequestException("Debes introducir tu contraseña para eliminar la cuenta");
        }
        if (!passwordEncoder.matches(password, usuario.getPassword())) {
            throw new AccessDeniedException("Contraseña incorrecta");
        }

        eliminarUsuario(id);
    }

    @Override
    @Transactional
    public void eliminarUsuario(Integer id) {
        Usuario usuario = usuarioRepositorio.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));

        List<PerfilPersonaje> personajes = personajeRepositorio.findByUserId_UserId(id);
        List<Integer> personajeIds = personajes.stream()
                .map(PerfilPersonaje::getIdPersonaje)
                .collect(Collectors.toList());

        // Denuncias y baneos globales que dependen del usuario o de sus personajes
        denunciaRepositorio.deleteByDenuncianteUsuario(id);
        if (!personajeIds.isEmpty()) {
            denunciaRepositorio.deleteByDenunciantePersonajes(personajeIds);
            baneoGlobalRepositorio.deleteByPersonajes(personajeIds);
        }
        baneoGlobalRepositorio.deleteByUsuario(id);
        denunciaRepositorio.desvincularResueltoPor(id);

        // Sesiones de personaje activas del usuario
        sesionRepositorio.deleteByUsuarioUserId(id);

        // Guardados de anuncios (por cuenta) y guardados hechos por otros sobre sus anuncios
        anuncioGuardadoRepositorio.deleteByUsuarioId(id);
        List<Integer> anuncioIdsUsuario = personajeIds.isEmpty() ? List.of()
                : personajeIds.stream()
                        .flatMap(pid -> anuncioRepositorio.findByPersonajeId(pid).stream())
                        .map(com.playrole.model.Anuncio::getIdAnuncio)
                        .toList();
        if (!anuncioIdsUsuario.isEmpty()) {
            anuncioGuardadoRepositorio.deleteByAnuncioIds(anuncioIdsUsuario);
        }

        // Amistades
        solicitudRepositorio.deleteByUsuarioId(id);

        // Avatar del usuario
        if (usuario.getAvatar() != null && !DEFAULT_AVATAR.equals(usuario.getAvatar())) {
            eliminarArchivoImagen(usuario.getAvatar());
        }

        // Contenido de cada personaje del usuario
        for (PerfilPersonaje personaje : personajes) {
            eliminarContenidoPersonaje(personaje);
        }

        // Guardados residuales sobre anuncios del usuario (defensa ante datos huérfanos/caché)
        if (!anuncioIdsUsuario.isEmpty()) {
            anuncioGuardadoRepositorio.deleteByAnuncioIds(anuncioIdsUsuario);
        }

        // Los borrados en lote no descartan las entidades gestionadas: sin este
        // flush/clear, al marcar el usuario como eliminado Hibernate detecta
        // personajes en memoria que aún referencian una entidad "transient".
        entityManager.flush();
        entityManager.clear();

        usuarioRepositorio.deleteById(id);
    }

    private void eliminarContenidoPersonaje(PerfilPersonaje personaje) {
        Integer pid = personaje.getIdPersonaje();

        // Canales creados por el personaje (con todo su contenido)
        canalRepositorio.findByCreadorIdPersonaje(pid).forEach(this::eliminarCanalYContenido);

        // Baneos y membresías de canal del personaje
        baneoCanalRepositorio.deleteByPersonajeId(pid);
        miembroRepositorio.deleteByPersonajeId(pid);

        // Mensajes de canal: desvincular respuestas ajenas antes de borrar
        mensajeRepositorio.desvincularRespuestasDePersonaje(pid);
        mensajeRepositorio.deleteByPersonajeId(pid);

        // Mensajes privados
        mensajePrivadoRepositorio.deleteByPersonajeId(pid);
        conversacionCerradaRepositorio.deleteByPersonajeIdOrOtroPersonajeId(pid, pid);

        // Invitaciones a canales enviadas o recibidas por el personaje
        invitacionCanalRepositorio.deleteByPersonajeId(pid);

        // Imágenes de la galería (filas + archivos)
        imagenRepositorio.findByIdPersonaje_IdPersonajeOrderByOrdenAscFechaSubidaAsc(pid)
                .forEach(img -> eliminarArchivoImagen(img.getUrl()));
        imagenRepositorio.deleteByPersonajeId(pid);

        // Anuncios RP: primero sus categorías y después los anuncios (orden por FKs)
        List<Integer> anuncioIds = anuncioRepositorio.findByPersonajeId(pid).stream()
                .map(com.playrole.model.Anuncio::getIdAnuncio).toList();
        if (!anuncioIds.isEmpty()) {
            anuncioGuardadoRepositorio.deleteByAnuncioIds(anuncioIds);
        }
        anuncioCategoriaRepositorio.deleteByPersonajeId(pid);
        anuncioRepositorio.deleteByPersonajeId(pid);

        // Relaciones con categorías
        personajeCategoriaRepositorio.deleteByPersonajeId(pid);

        // Avatar del personaje
        if (personaje.getAvatar() != null && !personaje.getAvatar().startsWith("/images/")) {
            eliminarArchivoImagen(personaje.getAvatar());
        }

        // Sesiones abiertas con este personaje
        sesionRepositorio.deleteByPersonajeIdPersonaje(pid);

        personajeRepositorio.deleteByIdDirect(pid);
    }

    private void eliminarCanalYContenido(Canal canal) {
        if (canal.getImagenUrl() != null) {
            eliminarArchivoImagen(canal.getImagenUrl());
        }
        eliminarInvitacionesDeCanal(canal.getIdCanal());
        baneoCanalRepositorio.deleteByCanalId(canal.getIdCanal());
        mensajeRepositorio.deleteByCanalId(canal.getIdCanal());
        List<MiembroCanal> miembros = miembroRepositorio.findByCanalIdCanal(canal.getIdCanal());
        miembroRepositorio.deleteAll(miembros);
        canalRepositorio.delete(canal);
    }

    /**
     * Borra las invitaciones del canal y los mensajes privados que las
     * transportan antes de eliminar el canal.
     */
    private void eliminarInvitacionesDeCanal(Integer canalId) {
        List<InvitacionCanal> invitaciones = invitacionCanalRepositorio.findByCanalIdCanal(canalId);
        if (invitaciones.isEmpty()) {
            return;
        }
        List<Integer> ids = invitaciones.stream()
                .map(InvitacionCanal::getIdInvitacion)
                .toList();
        mensajePrivadoRepositorio.deleteByInvitacionIds(ids);
        invitacionCanalRepositorio.deleteAll(invitaciones);
    }

    private String guardarImagenProcesada(ProcessedImage processed, String carpeta) {
        try {
            Path uploadPath = Paths.get(System.getProperty("user.dir"), "uploads", carpeta);
            Files.createDirectories(uploadPath);
            String filename = UUID.randomUUID() + "." + processed.extension();
            Path destination = uploadPath.resolve(filename);
            Files.write(destination, processed.bytes());
            return "/uploads/" + carpeta + "/" + filename;
        } catch (IOException e) {
            log.error("Error al guardar la imagen procesada", e);
            throw new RuntimeException("Error al guardar la imagen", e);
        }
    }

    private void eliminarAvatarAnterior(String anterior, String porDefecto) {
        if (anterior == null || anterior.equals(porDefecto) || !anterior.startsWith("/uploads/")) {
            return;
        }
        eliminarArchivoImagen(anterior);
    }

    private void eliminarArchivoImagen(String imageUrl) {
        if (imageUrl == null || !imageUrl.startsWith("/uploads/")) {
            return;
        }
        try {
            String relative = imageUrl.substring("/uploads/".length());
            Path filePath = Paths.get(System.getProperty("user.dir"), "uploads", relative);
            Files.deleteIfExists(filePath);
        } catch (IOException e) {
            log.warn("No se pudo eliminar archivo de imagen: {}", e.getMessage());
        }
    }
}
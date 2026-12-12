package com.pawcare.web.service;

import com.pawcare.web.model.Role;
import com.pawcare.web.model.User;
import com.pawcare.web.model.VetDocument;
import com.pawcare.web.model.VetProfile;
import com.pawcare.web.model.VetStatus;
import com.pawcare.web.repository.VetDocumentInfo;
import com.pawcare.web.repository.VetDocumentRepository;
import com.pawcare.web.repository.VetProfileRepository;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class VetService {
    private static final Set<String> DOC_TYPES = Set.of("application/pdf", "image/jpeg", "image/png");
    private static final int MAX_DOCS = 3;
    private static final long MAX_DOC_BYTES = 5 * 1024 * 1024;

    private final VetProfileRepository vetProfileRepository;
    private final VetDocumentRepository vetDocumentRepository;
    private final UserService userService;
    private final AppointmentService appointmentService;

    public VetService(VetProfileRepository vetProfileRepository, VetDocumentRepository vetDocumentRepository,
                      UserService userService, AppointmentService appointmentService) {
        this.vetProfileRepository = vetProfileRepository;
        this.vetDocumentRepository = vetDocumentRepository;
        this.userService = userService;
        this.appointmentService = appointmentService;
    }

    /** Crea la cuenta en estado "en revisión": no recibe citas hasta que un administrador la apruebe. */
    @Transactional
    public User register(String fullName, String email, String rawPassword,
                         String licenseNumber, String specialty, List<MultipartFile> documents) {
        if (licenseNumber == null || licenseNumber.isBlank()) {
            throw new IllegalArgumentException("Ingresa tu número de tarjeta profesional.");
        }
        List<MultipartFile> files = documents == null ? List.of()
            : documents.stream().filter(f -> !f.isEmpty()).toList();
        if (files.isEmpty()) {
            throw new IllegalArgumentException("Adjunta al menos un documento que acredite tu profesión.");
        }
        if (files.size() > MAX_DOCS) {
            throw new IllegalArgumentException("Puedes adjuntar máximo " + MAX_DOCS + " documentos.");
        }
        List<byte[]> contents = new ArrayList<>();
        for (MultipartFile file : files) {
            contents.add(readDocument(file));
        }

        User user = userService.register(fullName, email, rawPassword, Role.VET);
        vetProfileRepository.save(new VetProfile(user, licenseNumber.trim(),
            specialty == null || specialty.isBlank() ? null : specialty.trim()));
        for (int i = 0; i < files.size(); i++) {
            vetDocumentRepository.save(new VetDocument(user, cleanFileName(files.get(i)),
                files.get(i).getContentType(), contents.get(i)));
        }
        return user;
    }

    @Transactional(readOnly = true)
    public List<VetProfile> availableVets() {
        return vetProfileRepository.findByStatusAndUserBlockedFalseOrderByUserFullNameAsc(VetStatus.APROBADO);
    }

    @Transactional(readOnly = true)
    public List<VetProfile> pendingVets() {
        return vetProfileRepository.findByStatusOrderByUserCreatedAtAsc(VetStatus.PENDIENTE);
    }

    @Transactional(readOnly = true)
    public Optional<VetProfile> profileOf(User user) {
        return vetProfileRepository.findById(user.getId());
    }

    @Transactional(readOnly = true)
    public Map<Long, VetProfile> profilesByUserId() {
        return vetProfileRepository.findAll().stream().collect(Collectors.toMap(VetProfile::getId, Function.identity()));
    }

    @Transactional(readOnly = true)
    public Map<Long, List<VetDocumentInfo>> documentsByVet() {
        return vetDocumentRepository.findAllInfo().stream().collect(Collectors.groupingBy(VetDocumentInfo::getVetId));
    }

    @Transactional(readOnly = true)
    public Optional<VetDocument> document(Long id) {
        return vetDocumentRepository.findById(id);
    }

    @Transactional
    public void approve(Long vetId) {
        profile(vetId).approve();
    }

    @Transactional
    public void reject(Long vetId, String note) {
        VetProfile profile = profile(vetId);
        boolean wasApproved = profile.isApproved();
        profile.reject(note == null || note.isBlank() ? null : note.trim());
        if (wasApproved) {
            appointmentService.cancelOpenForVet(profile.getUser(),
                "El veterinario ya no está disponible en PawCare. Agenda con otro profesional.");
        }
    }

    private VetProfile profile(Long vetId) {
        return vetProfileRepository.findById(vetId)
            .orElseThrow(() -> new IllegalArgumentException("El veterinario no existe."));
    }

    private static byte[] readDocument(MultipartFile file) {
        if (!DOC_TYPES.contains(file.getContentType())) {
            throw new IllegalArgumentException("Los documentos deben ser PDF, JPG o PNG.");
        }
        if (file.getSize() > MAX_DOC_BYTES) {
            throw new IllegalArgumentException("Cada documento puede pesar máximo 5 MB.");
        }
        byte[] data;
        try {
            data = file.getBytes();
        } catch (IOException ex) {
            throw new IllegalArgumentException("No se pudo leer uno de los documentos. Intenta de nuevo.");
        }
        // El tipo lo declara el navegador: se confirma con los primeros bytes del archivo.
        if (!matchesType(data, file.getContentType())) {
            throw new IllegalArgumentException("El archivo " + cleanFileName(file) + " no es un PDF, JPG o PNG válido.");
        }
        return data;
    }

    private static boolean matchesType(byte[] d, String type) {
        return switch (type) {
            case "application/pdf" -> d.length > 4 && d[0] == '%' && d[1] == 'P' && d[2] == 'D' && d[3] == 'F';
            case "image/png" -> d.length > 4 && (d[0] & 0xFF) == 0x89 && d[1] == 'P' && d[2] == 'N' && d[3] == 'G';
            case "image/jpeg" -> d.length > 3 && (d[0] & 0xFF) == 0xFF && (d[1] & 0xFF) == 0xD8 && (d[2] & 0xFF) == 0xFF;
            default -> false;
        };
    }

    private static String cleanFileName(MultipartFile file) {
        String name = file.getOriginalFilename();
        name = name == null || name.isBlank() ? "documento" : name.replaceAll(".*[/\\\\]", "");
        return name.length() > 150 ? name.substring(name.length() - 150) : name;
    }
}

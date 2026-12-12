package com.pawcare.web.service;

import com.pawcare.web.model.Pet;
import com.pawcare.web.model.PetPhoto;
import com.pawcare.web.repository.AppointmentRepository;
import com.pawcare.web.repository.PetPhotoRepository;
import com.pawcare.web.repository.PetRepository;
import java.io.IOException;
import java.util.Optional;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class PetService {
    // Sin SVG: se sirve desde nuestro dominio y podría ejecutar scripts.
    private static final Set<String> PHOTO_TYPES = Set.of("image/jpeg", "image/png", "image/webp", "image/gif");
    private static final long MAX_PHOTO_BYTES = 5 * 1024 * 1024;

    private final PetRepository petRepository;
    private final PetPhotoRepository petPhotoRepository;
    private final AppointmentRepository appointmentRepository;

    public PetService(PetRepository petRepository, PetPhotoRepository petPhotoRepository,
                      AppointmentRepository appointmentRepository) {
        this.petRepository = petRepository;
        this.petPhotoRepository = petPhotoRepository;
        this.appointmentRepository = appointmentRepository;
    }

    @Transactional
    public Pet create(Pet pet, MultipartFile photo) {
        boolean hasPhoto = photo != null && !photo.isEmpty();
        if (hasPhoto && !PHOTO_TYPES.contains(photo.getContentType())) {
            throw new IllegalArgumentException("La foto debe ser JPG, PNG, WebP o GIF.");
        }
        if (hasPhoto && photo.getSize() > MAX_PHOTO_BYTES) {
            throw new IllegalArgumentException("La foto no puede superar 5 MB.");
        }
        petRepository.save(pet);
        if (hasPhoto) {
            try {
                petPhotoRepository.save(new PetPhoto(pet, photo.getContentType(), photo.getBytes()));
            } catch (IOException ex) {
                throw new IllegalArgumentException("No se pudo leer la foto. Intenta con otra imagen.");
            }
        }
        return pet;
    }

    /** La foto la ve el dueño y cualquier veterinario con quien la mascota tenga o haya tenido una cita. */
    @Transactional(readOnly = true)
    public Optional<PetPhoto> findPhoto(Long petId, String viewerEmail) {
        return petPhotoRepository.findById(petId)
            .filter(photo -> photo.getPet().getOwner().getEmail().equals(viewerEmail)
                || appointmentRepository.existsByPetIdAndVetEmail(petId, viewerEmail));
    }
}

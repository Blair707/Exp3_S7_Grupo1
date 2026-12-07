package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.entity.Mascota;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.exception.RecursoNoEncontradoException;
import com.petsalud.backendpetsalud.repository.MascotaRepository;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class MascotaServiceImpl implements MascotaService {

    @Autowired
    private MascotaRepository mascotaRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Override
    public Mascota registrarMascota(Mascota mascota, Long propietarioId) {
        Usuario propietario = usuarioRepository.findById(propietarioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Propietario no encontrado con id " + propietarioId));

        validarCamposObligatorios(mascota);
        mascota.setPropietario(propietario);
        return mascotaRepository.save(mascota);
    }

    @Override
    public Optional<Mascota> obtenerMascotaPorId(Long id) {
        return mascotaRepository.findById(id);
    }

    @Override
    public List<Mascota> listarMascotas() {
        return mascotaRepository.findAll();
    }

    @Override
    public Mascota actualizarMascota(Long id, Mascota mascotaActualizada) {
        validarCamposObligatorios(mascotaActualizada);
        return mascotaRepository.findById(id).map(mascota -> {
            mascota.setNombre(mascotaActualizada.getNombre());
            mascota.setEspecie(mascotaActualizada.getEspecie());
            mascota.setRaza(mascotaActualizada.getRaza());
            mascota.setFechaNacimiento(mascotaActualizada.getFechaNacimiento());
            mascota.setSexo(mascotaActualizada.getSexo());
            return mascotaRepository.save(mascota);
        }).orElseThrow(() -> new RecursoNoEncontradoException("Mascota no encontrada con id " + id));
    }

    @Override
    public Mascota actualizarParcialMascota(Long id, Mascota cambios) {
        return mascotaRepository.findById(id).map(mascota -> {
            if (cambios.getNombre() != null) {
                mascota.setNombre(cambios.getNombre());
            }
            if (cambios.getEspecie() != null) {
                mascota.setEspecie(cambios.getEspecie());
            }
            if (cambios.getRaza() != null) {
                mascota.setRaza(cambios.getRaza());
            }
            if (cambios.getFechaNacimiento() != null) {
                mascota.setFechaNacimiento(cambios.getFechaNacimiento());
            }
            if (cambios.getSexo() != null) {
                mascota.setSexo(cambios.getSexo());
            }
            return mascotaRepository.save(mascota);
        }).orElseThrow(() -> new RecursoNoEncontradoException("Mascota no encontrada con id " + id));
    }

    @Override
    public void eliminarMascota(Long id) {
        if (!mascotaRepository.existsById(id)) {
            throw new RecursoNoEncontradoException("Mascota no encontrada con id " + id);
        }
        mascotaRepository.deleteById(id);
    }

    @Override
    public List<Mascota> listarMascotasPorPropietario(Long propietarioId) {
        return mascotaRepository.findByPropietarioId(propietarioId);
    }

    private void validarCamposObligatorios(Mascota mascota) {
        if (mascota.getNombre() == null || mascota.getNombre().isBlank()) {
            throw new IllegalArgumentException("El nombre de la mascota es obligatorio");
        }
        if (mascota.getEspecie() == null || mascota.getEspecie().isBlank()) {
            throw new IllegalArgumentException("La especie de la mascota es obligatoria");
        }
    }
}

package com.petsalud.backendpetsalud.config;

import com.petsalud.backendpetsalud.entity.Cita;
import com.petsalud.backendpetsalud.entity.Mascota;
import com.petsalud.backendpetsalud.entity.Rol;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.repository.CitaRepository;
import com.petsalud.backendpetsalud.repository.MascotaRepository;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Configuration
@Profile("h2")
public class DatosInicialesH2 {

    @Bean
    public CommandLineRunner cargarDatosIniciales(UsuarioRepository usuarioRepository,
                                                  MascotaRepository mascotaRepository,
                                                  CitaRepository citaRepository,
                                                  PasswordEncoder passwordEncoder) {
        return args -> {
            usuarioRepository.save(Usuario.builder()
                    .email("admin@petsalud.cl")
                    .password(passwordEncoder.encode("admin123"))
                    .nombre("Andrea")
                    .apellido("Muñoz")
                    .rol(Rol.ADMIN)
                    .build());

            Usuario veterinario = usuarioRepository.save(Usuario.builder()
                    .email("veterinario@petsalud.cl")
                    .password(passwordEncoder.encode("vet123"))
                    .nombre("Matías")
                    .apellido("González")
                    .telefono("+56987654321")
                    .direccion("Clínica PetSalud, Santiago")
                    .rol(Rol.VETERINARIO)
                    .build());

            Usuario cliente = usuarioRepository.save(Usuario.builder()
                    .email("cliente@petsalud.cl")
                    .password(passwordEncoder.encode("cliente123"))
                    .nombre("Camila")
                    .apellido("Rojas")
                    .telefono("+56912345678")
                    .direccion("Av. Providencia 1234, Santiago")
                    .rol(Rol.CLIENTE)
                    .build());

            Mascota firulais = mascotaRepository.save(Mascota.builder()
                    .nombre("Firulais")
                    .especie("Perro")
                    .raza("Labrador")
                    .fechaNacimiento(LocalDate.of(2021, 5, 14))
                    .sexo("Macho")
                    .propietario(cliente)
                    .build());

            mascotaRepository.save(Mascota.builder()
                    .nombre("Michi")
                    .especie("Gato")
                    .raza("Siamés")
                    .fechaNacimiento(LocalDate.of(2022, 9, 2))
                    .sexo("Hembra")
                    .propietario(cliente)
                    .build());

            citaRepository.save(Cita.builder()
                    .fechaHora(LocalDateTime.of(2026, 12, 10, 10, 30))
                    .estado("Agendada")
                    .motivo("Control anual y vacuna antirrábica")
                    .mascota(firulais)
                    .veterinario(veterinario)
                    .build());
        };
    }
}

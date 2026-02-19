package br.com.locadora.service;

import br.com.locadora.dto.FilmeRequestDTO;
import br.com.locadora.dto.FilmeResponseDTO;
import br.com.locadora.exception.ResourceNotFoundException;
import br.com.locadora.model.Filme;
import br.com.locadora.repository.FilmeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FilmeServiceTest {

    @Mock
    private FilmeRepository filmeRepository;

    @InjectMocks
    private FilmeService filmeService;

    private Filme sampleFilme;
    private FilmeRequestDTO sampleRequest;

    @BeforeEach
    void setUp() {
        sampleFilme = new Filme("Matrix", "Wachowski", 1999, "Sci-Fi");
        sampleFilme.setId(1L);

        sampleRequest = new FilmeRequestDTO("Matrix", "Wachowski", 1999, "Sci-Fi", true);
    }

    @Test
    void findAllShouldReturnList() {
        when(filmeRepository.findAll()).thenReturn(List.of(sampleFilme));

        List<FilmeResponseDTO> result = filmeService.findAll();

        assertEquals(1, result.size());
        assertEquals("Matrix", result.get(0).getTitulo());
        verify(filmeRepository).findAll();
    }

    @Test
    void findAllShouldReturnEmptyList() {
        when(filmeRepository.findAll()).thenReturn(List.of());

        List<FilmeResponseDTO> result = filmeService.findAll();

        assertTrue(result.isEmpty());
    }

    @Test
    void findByIdShouldReturnFilme() {
        when(filmeRepository.findById(1L)).thenReturn(Optional.of(sampleFilme));

        FilmeResponseDTO result = filmeService.findById(1L);

        assertEquals("Matrix", result.getTitulo());
        assertEquals(1L, result.getId());
    }

    @Test
    void findByIdShouldThrowWhenNotFound() {
        when(filmeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> filmeService.findById(99L));
    }

    @Test
    void createShouldSaveAndReturnFilme() {
        when(filmeRepository.save(any(Filme.class))).thenReturn(sampleFilme);

        FilmeResponseDTO result = filmeService.create(sampleRequest);

        assertEquals("Matrix", result.getTitulo());
        verify(filmeRepository).save(any(Filme.class));
    }

    @Test
    void updateShouldModifyAndReturnFilme() {
        when(filmeRepository.findById(1L)).thenReturn(Optional.of(sampleFilme));
        when(filmeRepository.save(any(Filme.class))).thenReturn(sampleFilme);

        FilmeRequestDTO updateRequest = new FilmeRequestDTO("Matrix Reloaded", "Wachowski", 2003, "Sci-Fi", true);
        FilmeResponseDTO result = filmeService.update(1L, updateRequest);

        assertNotNull(result);
        verify(filmeRepository).save(any(Filme.class));
    }

    @Test
    void updateShouldThrowWhenNotFound() {
        when(filmeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> filmeService.update(99L, sampleRequest));
    }

    @Test
    void deleteShouldRemoveFilme() {
        when(filmeRepository.findById(1L)).thenReturn(Optional.of(sampleFilme));

        filmeService.delete(1L);

        verify(filmeRepository).delete(sampleFilme);
    }

    @Test
    void deleteShouldThrowWhenNotFound() {
        when(filmeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> filmeService.delete(99L));
    }

    @ParameterizedTest
    @CsvSource({
            "1888, true",
            "2000, true",
            "2025, true",
            "2031, true",
            "2032, false",
            "9999, false"
    })
    void yearValidationShouldEnforce(int year, boolean shouldSucceed) {
        FilmeRequestDTO request = new FilmeRequestDTO("Test", "Director", year, "Genre", true);

        if (shouldSucceed) {
            when(filmeRepository.save(any(Filme.class))).thenReturn(sampleFilme);
            assertDoesNotThrow(() -> filmeService.create(request));
        } else {
            assertThrows(IllegalArgumentException.class, () -> filmeService.create(request));
        }
    }

    @Test
    void createShouldSetDisponivelFromDto() {
        FilmeRequestDTO request = new FilmeRequestDTO("Test", "Director", 2020, "Genre", false);
        Filme savedFilme = new Filme("Test", "Director", 2020, "Genre");
        savedFilme.setDisponivel(false);
        savedFilme.setId(2L);

        when(filmeRepository.save(any(Filme.class))).thenReturn(savedFilme);

        FilmeResponseDTO result = filmeService.create(request);

        assertFalse(result.getDisponivel());
    }
}

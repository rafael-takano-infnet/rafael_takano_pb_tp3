package br.com.locadora.service;

import br.com.locadora.dto.FilmeRequestDTO;
import br.com.locadora.dto.FilmeResponseDTO;
import br.com.locadora.exception.ResourceNotFoundException;
import br.com.locadora.model.Filme;
import br.com.locadora.repository.FilmeRepository;
import org.springframework.stereotype.Service;

import java.time.Year;
import java.util.List;

@Service
public class FilmeService {

    private final FilmeRepository filmeRepository;

    public FilmeService(FilmeRepository filmeRepository) {
        this.filmeRepository = filmeRepository;
    }

    public List<FilmeResponseDTO> findAll() {
        return filmeRepository.findAll()
                .stream()
                .map(FilmeResponseDTO::new)
                .toList();
    }

    public FilmeResponseDTO findById(Long id) {
        Filme filme = filmeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Filme não encontrado com id: " + id));
        return new FilmeResponseDTO(filme);
    }

    public FilmeResponseDTO create(FilmeRequestDTO dto) {
        validateYear(dto.getAno());
        Filme filme = new Filme();
        mapDtoToEntity(dto, filme);
        Filme saved = filmeRepository.save(filme);
        return new FilmeResponseDTO(saved);
    }

    public FilmeResponseDTO update(Long id, FilmeRequestDTO dto) {
        validateYear(dto.getAno());
        Filme filme = filmeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Filme não encontrado com id: " + id));
        mapDtoToEntity(dto, filme);
        Filme saved = filmeRepository.save(filme);
        return new FilmeResponseDTO(saved);
    }

    public void delete(Long id) {
        Filme filme = filmeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Filme não encontrado com id: " + id));
        filmeRepository.delete(filme);
    }

    private void validateYear(Integer ano) {
        int maxYear = Year.now().getValue() + 5;
        if (ano > maxYear) {
            throw new IllegalArgumentException("Ano não pode ser superior a " + maxYear);
        }
    }

    private void mapDtoToEntity(FilmeRequestDTO dto, Filme filme) {
        filme.setTitulo(dto.getTitulo());
        filme.setDiretor(dto.getDiretor());
        filme.setAno(dto.getAno());
        filme.setGenero(dto.getGenero());
        filme.setDisponivel(dto.getDisponivel());
    }
}

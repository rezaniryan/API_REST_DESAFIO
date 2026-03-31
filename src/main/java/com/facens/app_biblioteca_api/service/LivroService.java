package com.facens.app_biblioteca_api.service;

import com.facens.app_biblioteca_api.model.Livro;
import com.facens.app_biblioteca_api.repository.LivroRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
public class LivroService {

    private final LivroRepository livroRepository;

    public LivroService(LivroRepository livroRepository) {
        this.livroRepository = livroRepository;
    }

    public List<Livro> listarTodos() {
        return livroRepository.findAll();
    }

    public Livro buscarPorId(Long id) {
        return livroRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Livro não encontrado"));
    }

    public Livro criar(Livro livro) {
        livro.setId(null);

        if (livro.getEmprestado() == null) {
            livro.setEmprestado(false);
        }

        if (Boolean.FALSE.equals(livro.getEmprestado())) {
            livro.setDataEmprestimo(null);
        }

        return livroRepository.save(livro);
    }

    public Livro atualizar(Long id, Livro livroAtualizado) {
    Livro livroExistente = buscarPorId(id);

    // Atualiza campos básicos
    livroExistente.setTitulo(livroAtualizado.getTitulo());
    livroExistente.setAutor(livroAtualizado.getAutor());

    // Atualiza status de empréstimo (se vier no request)
    if (livroAtualizado.getEmprestado() != null) {
        livroExistente.setEmprestado(livroAtualizado.getEmprestado());
    }

    // Regras de negócio
    if (Boolean.TRUE.equals(livroExistente.getEmprestado())) {
        // Se está emprestado
        if (livroAtualizado.getDataEmprestimo() != null) {
            livroExistente.setDataEmprestimo(livroAtualizado.getDataEmprestimo());
        } else {
            livroExistente.setDataEmprestimo(LocalDate.now());
        }
    } else {
        // Se NÃO está emprestado
        livroExistente.setDataEmprestimo(null);
    }

    return livroRepository.save(livroExistente);
}

public void deletar(Long id) {
    Livro livro = buscarPorId(id);
    livroRepository.delete(livro);
}

public Livro emprestar(Long id) {
    Livro livro = buscarPorId(id);
    if (Boolean.TRUE.equals(livro.getEmprestado())){
        throw new ResponseStatusException(HttpStatus.CONFLICT, "Livro já está emprestado");
    }

    livro.setEmprestado(true);
    livro.setDataEmprestimo(LocalDate.now());
    return livroRepository.save(livro);
}

public Livro devolver(Long id) {
    Livro livro = buscarPorId(id);

    // Só lança erro se NÃO estiver emprestado
    if (!Boolean.TRUE.equals(livro.getEmprestado())) {
        throw new ResponseStatusException(HttpStatus.CONFLICT, "Livro não está emprestado");
    }

    livro.setEmprestado(false);
    livro.setDataEmprestimo(null); // limpa a data do empréstimo
    return livroRepository.save(livro);
}
}
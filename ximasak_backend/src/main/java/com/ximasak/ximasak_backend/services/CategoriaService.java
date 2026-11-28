package com.ximasak.ximasak_backend.services;

import com.ximasak.ximasak_backend.exceptions.RecursoNoEncontradoException;
import com.ximasak.ximasak_backend.exceptions.ReglaNegocioException;
import com.ximasak.ximasak_backend.models.CategoriaModel;
import com.ximasak.ximasak_backend.repositories.ICategoriaRepository;
import com.ximasak.ximasak_backend.repositories.IProductoRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoriaService {

    private final ICategoriaRepository categoriaRepository;
    private final IProductoRepository productoRepository;

    public CategoriaService(ICategoriaRepository categoriaRepository,
                            IProductoRepository productoRepository) {
        this.categoriaRepository = categoriaRepository;
        this.productoRepository = productoRepository;
    }

    public List<CategoriaModel> listar() {
        return categoriaRepository.findAll();
    }

    public List<CategoriaModel> listarActivas() {
        return categoriaRepository.findByActivoTrue();
    }

    public CategoriaModel buscar(Integer id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la categoria con id " + id));
    }

    public CategoriaModel registrar(CategoriaModel categoria) {
        categoria.setIdCategoria(null);

        if (categoriaRepository.existsByNombre(categoria.getNombre())) {
            throw new ReglaNegocioException("Ya existe una categoria con el nombre " + categoria.getNombre());
        }
        if (categoria.getActivo() == null) {
            categoria.setActivo(Boolean.TRUE);
        }
        return categoriaRepository.save(categoria);
    }

    public CategoriaModel actualizar(Integer id, CategoriaModel categoria) {
        CategoriaModel registrada = buscar(id);

        if (!categoria.getNombre().equalsIgnoreCase(registrada.getNombre())
                && categoriaRepository.existsByNombre(categoria.getNombre())) {
            throw new ReglaNegocioException("Ya existe una categoria con el nombre " + categoria.getNombre());
        }

        registrada.setNombre(categoria.getNombre());
        registrada.setDescripcion(categoria.getDescripcion());
        registrada.setActivo(categoria.getActivo() == null ? Boolean.TRUE : categoria.getActivo());

        return categoriaRepository.save(registrada);
    }

    public void eliminar(Integer id) {
        CategoriaModel categoria = buscar(id);

        if (!productoRepository.findByIdCategoria(id).isEmpty()) {
            throw new ReglaNegocioException(
                    "No se puede eliminar la categoria porque tiene productos asociados.");
        }

        categoriaRepository.delete(categoria);
    }
}

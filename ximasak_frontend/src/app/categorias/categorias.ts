import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Categoria, CategoriaService } from '../services/categoria';

@Component({
  selector: 'app-categorias',
  imports: [FormsModule],
  templateUrl: './categorias.html'
})
export class Categorias implements OnInit {

  private categoriaService = inject(CategoriaService);
  private cdr = inject(ChangeDetectorRef);

  categorias: Categoria[] = [];

  nuevaCategoria: Categoria = this.categoriaVacia();
  categoriaEditando: Categoria | null = null;

  mensajeExito = '';
  mensajeError = '';

  ngOnInit(): void {
    this.listar();
  }

  listar(): void {
    this.categoriaService.listar().subscribe({
      next: (datos) => {
        this.categorias = datos;
        this.cdr.detectChanges();
      },
      error: () => this.mostrarError('No se pudieron cargar las categorías.')
    });
  }

  registrar(): void {
    this.limpiarMensajes();

    if (!this.nuevaCategoria.nombre.trim()) {
      this.mostrarError('El nombre de la categoría es obligatorio.');
      return;
    }

    this.categoriaService.registrar(this.nuevaCategoria).subscribe({
      next: (guardada) => {
        this.categorias = [...this.categorias, guardada];
        this.nuevaCategoria = this.categoriaVacia();
        this.mostrarExito('Categoría registrada correctamente.');
      },
      error: (error) => this.mostrarError(this.textoError(error, 'No se pudo registrar la categoría.'))
    });
  }

  editar(categoria: Categoria): void {
    this.categoriaEditando = { ...categoria };
    this.limpiarMensajes();
  }

  actualizar(): void {
    if (!this.categoriaEditando || this.categoriaEditando.idCategoria == null) {
      return;
    }

    const id = this.categoriaEditando.idCategoria;
    this.limpiarMensajes();

    this.categoriaService.actualizar(id, this.categoriaEditando).subscribe({
      next: (actualizada) => {
        this.categorias = this.categorias.map(categoria =>
          categoria.idCategoria === id ? actualizada : categoria);
        this.categoriaEditando = null;
        this.mostrarExito('Categoría actualizada correctamente.');
      },
      error: (error) => this.mostrarError(this.textoError(error, 'No se pudo actualizar la categoría.'))
    });
  }

  cancelarEdicion(): void {
    this.categoriaEditando = null;
    this.cdr.detectChanges();
  }

  eliminar(categoria: Categoria): void {
    if (categoria.idCategoria == null) {
      return;
    }

    if (!confirm(`¿Eliminar la categoría ${categoria.nombre}?`)) {
      return;
    }

    this.limpiarMensajes();

    this.categoriaService.eliminar(categoria.idCategoria).subscribe({
      next: () => {
        this.categorias = this.categorias.filter(item => item.idCategoria !== categoria.idCategoria);
        this.mostrarExito('Categoría eliminada correctamente.');
      },
      error: (error) => this.mostrarError(this.textoError(error, 'No se pudo eliminar la categoría.'))
    });
  }

  private categoriaVacia(): Categoria {
    return { nombre: '', descripcion: '', activo: true };
  }

  private textoError(error: any, porDefecto: string): string {
    return error?.error?.mensaje ?? porDefecto;
  }

  private mostrarExito(mensaje: string): void {
    this.mensajeExito = mensaje;
    this.mensajeError = '';
    this.cdr.detectChanges();
  }

  private mostrarError(mensaje: string): void {
    this.mensajeError = mensaje;
    this.mensajeExito = '';
    this.cdr.detectChanges();
  }

  private limpiarMensajes(): void {
    this.mensajeExito = '';
    this.mensajeError = '';
  }
}

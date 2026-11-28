import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Producto, ProductoService } from '../services/producto';
import { Categoria, CategoriaService } from '../services/categoria';

@Component({
  selector: 'app-productos',
  imports: [FormsModule],
  templateUrl: './productos.html'
})
export class Productos implements OnInit {

  private productoService = inject(ProductoService);
  private categoriaService = inject(CategoriaService);
  private cdr = inject(ChangeDetectorRef);

  productos: Producto[] = [];
  categorias: Categoria[] = [];

  filtro = '';
  soloStockBajo = false;

  nuevoProducto: Producto = this.productoVacio();
  productoEditando: Producto | null = null;

  mensajeExito = '';
  mensajeError = '';

  campoActivo: 'codigo' | 'nombre' | 'marca' | null = null;

  ngOnInit(): void {
    this.listarCategorias();
    this.listar();
  }

  listar(): void {
    this.productoService.listar().subscribe({
      next: (datos) => {
        this.productos = datos;
        this.cdr.detectChanges();
      },
      error: () => this.mostrarError('No se pudieron cargar los productos.')
    });
  }

  listarCategorias(): void {
    this.categoriaService.listar().subscribe({
      next: (datos) => {
        this.categorias = datos;
        this.cdr.detectChanges();
      },
      error: () => this.mostrarError('No se pudieron cargar las categorías.')
    });
  }

  get productosFiltrados(): Producto[] {
    const texto = this.filtro.trim().toLowerCase();

    return this.productos.filter(producto => {
      const coincide = !texto
        || `${producto.codigo} ${producto.nombre} ${producto.marca ?? ''}`
            .toLowerCase().includes(texto);

      const stockBajo = !this.soloStockBajo || producto.stockActual <= producto.stockMinimo;

      return coincide && stockBajo;
    });
  }

  sugerencias(campo: 'codigo' | 'nombre' | 'marca'): string[] {
    const valor = this.nuevoProducto[campo] ?? '';
    const clave = this.normalizarClave(valor);

    if (clave.length < 1) return [];

    const unicos = new Map<string, string>();
    for (const producto of this.productos) {
      const texto = producto[campo];
      if (typeof texto !== 'string' || !texto.trim()) continue;

      const normalizado = this.normalizarClave(texto);
      if (normalizado.includes(clave) && !unicos.has(normalizado)) {
        unicos.set(normalizado, texto.trim());
      }
    }

    return [...unicos.values()]
      .filter(texto => this.normalizarClave(texto) !== clave)
      .slice(0, 8);
  }

  seleccionarSugerencia(campo: 'codigo' | 'nombre' | 'marca', valor: string): void {
    this.nuevoProducto[campo] = valor;
    this.campoActivo = null;
    this.cdr.markForCheck();
  }

  cerrarSugerencias(): void {
    this.campoActivo = null;
  }

  nombreCategoria(idCategoria?: number | null): string {
    if (idCategoria == null) {
      return 'Sin categoría';
    }

    const categoria = this.categorias.find(item => item.idCategoria === idCategoria);
    return categoria ? categoria.nombre : 'Sin categoría';
  }

  situacion(producto: Producto): string {
    if (producto.stockActual === 0) {
      return 'Sin stock';
    }
    if (producto.stockActual <= producto.stockMinimo) {
      return 'Stock bajo';
    }
    return 'Disponible';
  }

  registrar(): void {
    this.limpiarMensajes();

    if (!this.nuevoProducto.codigo.trim() || !this.nuevoProducto.nombre.trim()) {
      this.mostrarError('El código y el nombre del producto son obligatorios.');
      return;
    }

    if (this.codigoDuplicado(this.nuevoProducto.codigo)) {
      this.mostrarError('Ya existe un producto con ese código. Selecciona otro código.');
      return;
    }

    if (this.productoDuplicado(this.nuevoProducto.nombre, this.nuevoProducto.marca)) {
      this.mostrarError('Ya existe un producto con el mismo nombre y marca. Revisa el inventario antes de registrarlo.');
      return;
    }

    if (this.nuevoProducto.precioUnitario < 0 || this.nuevoProducto.stockActual < 0
        || this.nuevoProducto.stockMinimo < 0) {
      this.mostrarError('El precio y las cantidades de stock no pueden ser negativos.');
      return;
    }

    this.productoService.registrar(this.nuevoProducto).subscribe({
      next: (guardado) => {
        this.productos = [...this.productos, guardado];
        this.nuevoProducto = this.productoVacio();
        this.campoActivo = null;
        this.mostrarExito('Producto registrado correctamente.');
      },
      error: (error) => this.mostrarError(this.textoError(error, 'No se pudo registrar el producto.'))
    });
  }

  editar(producto: Producto): void {
    this.productoEditando = { ...producto };
    this.limpiarMensajes();
  }

  actualizar(): void {
    if (!this.productoEditando || this.productoEditando.idProducto == null) {
      return;
    }

    const id = this.productoEditando.idProducto;
    this.limpiarMensajes();

    if (this.codigoDuplicado(this.productoEditando.codigo, id)) {
      this.mostrarError('Ya existe otro producto con ese código.');
      return;
    }

    if (this.productoDuplicado(this.productoEditando.nombre, this.productoEditando.marca, id)) {
      this.mostrarError('Ya existe otro producto con el mismo nombre y marca.');
      return;
    }

    this.productoService.actualizar(id, this.productoEditando).subscribe({
      next: (actualizado) => {
        this.productos = this.productos.map(producto =>
          producto.idProducto === id ? actualizado : producto);
        this.productoEditando = null;
        this.mostrarExito('Producto actualizado correctamente.');
      },
      error: (error) => this.mostrarError(this.textoError(error, 'No se pudo actualizar el producto.'))
    });
  }

  cancelarEdicion(): void {
    this.productoEditando = null;
    this.cdr.detectChanges();
  }

  eliminar(producto: Producto): void {
    if (producto.idProducto == null) {
      return;
    }

    if (!confirm(`¿Eliminar el producto ${producto.nombre}?`)) {
      return;
    }

    this.limpiarMensajes();

    this.productoService.eliminar(producto.idProducto).subscribe({
      next: () => {
        this.productos = this.productos.filter(item => item.idProducto !== producto.idProducto);
        this.mostrarExito('Producto eliminado correctamente.');
      },
      error: (error) => this.mostrarError(this.textoError(error, 'No se pudo eliminar el producto.'))
    });
  }

  codigoDuplicado(codigo: string, idIgnorado?: number): boolean {
    const clave = this.normalizarClave(codigo);
    if (!clave) return false;

    return this.productos.some(producto =>
      producto.idProducto !== idIgnorado &&
      this.normalizarClave(producto.codigo) === clave
    );
  }

  productoDuplicado(nombre: string, marca?: string | null, idIgnorado?: number): boolean {
    const nombreNormalizado = this.normalizarClave(nombre);
    const marcaNormalizada = this.normalizarClave(marca ?? '');
    if (!nombreNormalizado) return false;

    return this.productos.some(producto =>
      producto.idProducto !== idIgnorado
      && this.normalizarClave(producto.nombre) === nombreNormalizado
      && this.normalizarClave(producto.marca ?? '') === marcaNormalizada
    );
  }

  private normalizarClave(valor: string | null | undefined): string {
    return (valor ?? '').replace(/\s+/gu, ' ').trim().toLowerCase();
  }

  private productoVacio(): Producto {
    return {
      codigo: '',
      nombre: '',
      descripcion: '',
      idCategoria: null,
      marca: '',
      precioUnitario: 0,
      stockActual: 0,
      stockMinimo: 0,
      activo: true
    };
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

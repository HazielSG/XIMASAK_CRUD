import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { DatePipe } from '@angular/common';
import { MovimientoStock, MovimientoStockService } from '../services/movimiento';
import { Producto, ProductoService } from '../services/producto';
import { ServicioTecnico, ServicioTecnicoService } from '../services/servicio';

@Component({
  selector: 'app-movimientos',
  imports: [FormsModule, DatePipe],
  templateUrl: './movimientos.html'
})
export class Movimientos implements OnInit {

  private movimientoService = inject(MovimientoStockService);
  private productoService = inject(ProductoService);
  private servicioService = inject(ServicioTecnicoService);
  private cdr = inject(ChangeDetectorRef);

  movimientos: MovimientoStock[] = [];
  productos: Producto[] = [];
  servicios: ServicioTecnico[] = [];

  tipos = ['ENTRADA', 'SALIDA'];
  filtroTipo = '';

  nuevoMovimiento: MovimientoStock = this.movimientoVacio();
  movimientoEditando: MovimientoStock | null = null;

  mensajeExito = '';
  mensajeError = '';

  ngOnInit(): void {
    this.cargarProductos();

    this.servicioService.listar().subscribe({
      next: (datos) => {
        this.servicios = datos;
        this.cdr.detectChanges();
      },
      error: () => this.mostrarError('No se pudieron cargar los servicios técnicos.')
    });

    this.listar();
  }

  cargarProductos(): void {
    this.productoService.listar().subscribe({
      next: (datos) => {
        this.productos = datos;
        this.cdr.detectChanges();
      },
      error: () => this.mostrarError('No se pudieron cargar los productos.')
    });
  }

  listar(): void {
    this.movimientoService.listar().subscribe({
      next: (datos) => {
        this.movimientos = datos;
        this.cdr.detectChanges();
      },
      error: () => this.mostrarError('No se pudieron cargar los movimientos de stock.')
    });
  }

  get movimientosFiltrados(): MovimientoStock[] {
    if (!this.filtroTipo) {
      return this.movimientos;
    }
    return this.movimientos.filter(movimiento => movimiento.tipoMovimiento === this.filtroTipo);
  }

  nombreProducto(idProducto?: number | null): string {
    const producto = this.productos.find(item => item.idProducto === idProducto);
    return producto ? `${producto.codigo} - ${producto.nombre}` : '-';
  }

  stockDisponible(idProducto?: number | null): number | null {
    const producto = this.productos.find(item => item.idProducto === idProducto);
    return producto ? producto.stockActual : null;
  }

  registrar(): void {
    this.limpiarMensajes();

    if (!this.nuevoMovimiento.idProducto) {
      this.mostrarError('Debe seleccionar un producto.');
      return;
    }

    if (!this.nuevoMovimiento.cantidad || this.nuevoMovimiento.cantidad < 1) {
      this.mostrarError('La cantidad debe ser mayor que cero.');
      return;
    }

    this.movimientoService.registrar(this.nuevoMovimiento).subscribe({
      next: () => {
        this.nuevoMovimiento = this.movimientoVacio();
        this.cargarProductos();
        this.listar();
        this.mostrarExito('Movimiento registrado y stock actualizado.');
      },
      error: (error) => this.mostrarError(this.textoError(error, 'No se pudo registrar el movimiento.'))
    });
  }

  editar(movimiento: MovimientoStock): void {
    this.movimientoEditando = { ...movimiento };
    this.limpiarMensajes();
  }

  actualizar(): void {
    if (!this.movimientoEditando || this.movimientoEditando.idMovimiento == null) {
      return;
    }

    const id = this.movimientoEditando.idMovimiento;
    this.limpiarMensajes();

    this.movimientoService.actualizar(id, this.movimientoEditando).subscribe({
      next: () => {
        this.movimientoEditando = null;
        this.cargarProductos();
        this.listar();
        this.mostrarExito('Movimiento actualizado y stock recalculado.');
      },
      error: (error) => this.mostrarError(this.textoError(error, 'No se pudo actualizar el movimiento.'))
    });
  }

  cancelarEdicion(): void {
    this.movimientoEditando = null;
    this.cdr.detectChanges();
  }

  eliminar(movimiento: MovimientoStock): void {
    if (movimiento.idMovimiento == null) {
      return;
    }

    if (!confirm('¿Eliminar el movimiento? El stock del producto se recalculará.')) {
      return;
    }

    this.limpiarMensajes();

    this.movimientoService.eliminar(movimiento.idMovimiento).subscribe({
      next: () => {
        this.movimientos = this.movimientos
          .filter(item => item.idMovimiento !== movimiento.idMovimiento);
        this.cargarProductos();
        this.mostrarExito('Movimiento eliminado y stock recalculado.');
      },
      error: (error) => this.mostrarError(this.textoError(error, 'No se pudo eliminar el movimiento.'))
    });
  }

  private movimientoVacio(): MovimientoStock {
    return {
      idProducto: null,
      idServicio: null,
      tipoMovimiento: 'ENTRADA',
      cantidad: 1,
      motivo: '',
      usuarioRegistro: 'admin'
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

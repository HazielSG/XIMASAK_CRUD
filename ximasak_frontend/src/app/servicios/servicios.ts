import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ServicioTecnico, ServicioTecnicoService } from '../services/servicio';
import { Cliente, ClienteService } from '../services/cliente';
import { Tecnico, TecnicoService } from '../services/tecnico';
import { Cita, CitaService } from '../services/cita';

@Component({
  selector: 'app-servicios',
  imports: [FormsModule],
  templateUrl: './servicios.html'
})
export class Servicios implements OnInit {

  private servicioService = inject(ServicioTecnicoService);
  private clienteService = inject(ClienteService);
  private tecnicoService = inject(TecnicoService);
  private citaService = inject(CitaService);
  private cdr = inject(ChangeDetectorRef);

  servicios: ServicioTecnico[] = [];
  clientes: Cliente[] = [];
  tecnicos: Tecnico[] = [];
  citas: Cita[] = [];

  estados = ['Pendiente', 'En proceso', 'Finalizado', 'Entregado', 'Cancelado'];
  filtroEstado = '';

  nuevoServicio: ServicioTecnico = this.servicioVacio();
  servicioEditando: ServicioTecnico | null = null;

  mensajeExito = '';
  mensajeError = '';

  ngOnInit(): void {
    this.clienteService.listar().subscribe({
      next: (datos) => {
        this.clientes = datos;
        this.cdr.detectChanges();
      },
      error: () => this.mostrarError('No se pudieron cargar los clientes.')
    });

    this.tecnicoService.listar().subscribe({
      next: (datos) => {
        this.tecnicos = datos;
        this.cdr.detectChanges();
      },
      error: () => this.mostrarError('No se pudieron cargar los técnicos.')
    });

    this.citaService.listar().subscribe({
      next: (datos) => {
        this.citas = datos;
        this.cdr.detectChanges();
      },
      error: () => this.mostrarError('No se pudieron cargar las citas.')
    });

    this.listar();
  }

  listar(): void {
    this.servicioService.listar().subscribe({
      next: (datos) => {
        this.servicios = datos;
        this.cdr.detectChanges();
      },
      error: () => this.mostrarError('No se pudieron cargar los servicios técnicos.')
    });
  }

  get serviciosFiltrados(): ServicioTecnico[] {
    if (!this.filtroEstado) {
      return this.servicios;
    }
    return this.servicios.filter(servicio => servicio.estado === this.filtroEstado);
  }

  // Solo muestra las citas del cliente seleccionado
  citasDisponibles(idCliente: number | null | undefined): Cita[] {
    if (idCliente == null) {
      return [];
    }
    return this.citas.filter(cita => cita.idCliente === idCliente);
  }

  nombreCliente(idCliente?: number | null): string {
    const cliente = this.clientes.find(item => item.idCliente === idCliente);
    return cliente ? `${cliente.nombres} ${cliente.apellidos}` : '-';
  }

  nombreTecnico(idTecnico?: number | null): string {
    if (idTecnico == null) {
      return 'Sin asignar';
    }
    const tecnico = this.tecnicos.find(item => item.idTecnico === idTecnico);
    return tecnico ? `${tecnico.nombres} ${tecnico.apellidos}` : 'Sin asignar';
  }

  claseEstado(estado: string): string {
    switch (estado) {
      case 'Pendiente':  return 'naranja';
      case 'En proceso': return 'azul';
      case 'Finalizado': return 'verde';
      case 'Entregado':  return 'verde';
      case 'Cancelado':  return 'roja';
      default:           return 'gris';
    }
  }

  // Al cambiar de cliente se limpia la cita elegida
  clienteCambiado(servicio: ServicioTecnico): void {
    servicio.idCita = null;
  }

  registrar(): void {
    this.limpiarMensajes();

    if (!this.nuevoServicio.idCliente) {
      this.mostrarError('Debe seleccionar un cliente.');
      return;
    }

    if (!this.nuevoServicio.equipo.trim()) {
      this.mostrarError('Debe indicar el equipo que ingresa al servicio.');
      return;
    }

    this.servicioService.registrar(this.normalizar(this.nuevoServicio)).subscribe({
      next: (guardado) => {
        this.servicios = [guardado, ...this.servicios];
        this.nuevoServicio = this.servicioVacio();
        this.mostrarExito('Servicio técnico registrado correctamente.');
      },
      error: (error) => this.mostrarError(this.textoError(error, 'No se pudo registrar el servicio.'))
    });
  }

  editar(servicio: ServicioTecnico): void {
    this.servicioEditando = { ...servicio };
    this.limpiarMensajes();
  }

  actualizar(): void {
    if (!this.servicioEditando || this.servicioEditando.idServicio == null) {
      return;
    }

    const id = this.servicioEditando.idServicio;
    this.limpiarMensajes();

    this.servicioService.actualizar(id, this.normalizar(this.servicioEditando)).subscribe({
      next: (actualizado) => {
        this.servicios = this.servicios.map(servicio =>
          servicio.idServicio === id ? actualizado : servicio);
        this.servicioEditando = null;
        this.mostrarExito('Servicio técnico actualizado correctamente.');
      },
      error: (error) => this.mostrarError(this.textoError(error, 'No se pudo actualizar el servicio.'))
    });
  }

  cancelarEdicion(): void {
    this.servicioEditando = null;
    this.cdr.detectChanges();
  }

  eliminar(servicio: ServicioTecnico): void {
    if (servicio.idServicio == null) {
      return;
    }

    if (!confirm(`¿Eliminar el servicio #${servicio.idServicio}?`)) {
      return;
    }

    this.limpiarMensajes();

    this.servicioService.eliminar(servicio.idServicio).subscribe({
      next: () => {
        this.servicios = this.servicios.filter(item => item.idServicio !== servicio.idServicio);
        this.mostrarExito('Servicio técnico eliminado correctamente.');
      },
      error: (error) => this.mostrarError(this.textoError(error, 'No se pudo eliminar el servicio.'))
    });
  }

  // Convierte las cadenas vacías de los campos de fecha en null
  private normalizar(servicio: ServicioTecnico): ServicioTecnico {
    return {
      ...servicio,
      fechaInicio: servicio.fechaInicio ? servicio.fechaInicio : null,
      fechaFin: servicio.fechaFin ? servicio.fechaFin : null
    };
  }

  private servicioVacio(): ServicioTecnico {
    return {
      idCita: null,
      idCliente: null,
      idTecnico: null,
      equipo: '',
      diagnostico: '',
      solucion: '',
      estado: 'Pendiente',
      fechaInicio: null,
      fechaFin: null,
      costoServicio: 0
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

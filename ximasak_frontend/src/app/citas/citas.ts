import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Cita, CitaService } from '../services/cita';
import { Cliente, ClienteService } from '../services/cliente';
import { Tecnico, TecnicoService } from '../services/tecnico';

@Component({
  selector: 'app-citas',
  imports: [FormsModule],
  templateUrl: './citas.html'
})
export class Citas implements OnInit {

  private citaService = inject(CitaService);
  private clienteService = inject(ClienteService);
  private tecnicoService = inject(TecnicoService);
  private cdr = inject(ChangeDetectorRef);

  citas: Cita[] = [];
  clientes: Cliente[] = [];
  tecnicos: Tecnico[] = [];

  estados = ['Programada', 'Reprogramada', 'Atendida', 'Cancelada'];

  tiposServicio = [
    'Instalación de internet',
    'Reparación de equipo',
    'Mantenimiento',
    'Configuración de red',
    'Cambio de equipo',
    'Soporte a domicilio'
  ];

  filtroEstado = '';

  nuevaCita: Cita = this.citaVacia();
  citaEditando: Cita | null = null;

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

    this.listar();
  }

  listar(): void {
    this.citaService.listar().subscribe({
      next: (datos) => {
        this.citas = datos;
        this.cdr.detectChanges();
      },
      error: () => this.mostrarError('No se pudieron cargar las citas.')
    });
  }

  get citasFiltradas(): Cita[] {
    if (!this.filtroEstado) {
      return this.citas;
    }
    return this.citas.filter(cita => cita.estado === this.filtroEstado);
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
      case 'Programada':   return 'azul';
      case 'Reprogramada': return 'naranja';
      case 'Atendida':     return 'verde';
      case 'Cancelada':    return 'roja';
      default:             return 'gris';
    }
  }

  registrar(): void {
    this.limpiarMensajes();

    if (!this.nuevaCita.idCliente) {
      this.mostrarError('Debe seleccionar un cliente.');
      return;
    }

    if (!this.nuevaCita.fechaCita || !this.nuevaCita.horaCita || !this.nuevaCita.tipoServicio) {
      this.mostrarError('La fecha, la hora y el tipo de servicio son obligatorios.');
      return;
    }

    this.citaService.registrar(this.nuevaCita).subscribe({
      next: (guardada) => {
        this.citas = [guardada, ...this.citas];
        this.nuevaCita = this.citaVacia();
        this.mostrarExito(`Cita ${guardada.codigoCita ?? ''} programada correctamente.`);
      },
      error: (error) => this.mostrarError(this.textoError(error, 'No se pudo programar la cita.'))
    });
  }

  editar(cita: Cita): void {
    this.citaEditando = { ...cita };
    this.limpiarMensajes();
  }

  actualizar(): void {
    if (!this.citaEditando || this.citaEditando.idCita == null) {
      return;
    }

    const id = this.citaEditando.idCita;
    this.limpiarMensajes();

    this.citaService.actualizar(id, this.citaEditando).subscribe({
      next: (actualizada) => {
        this.citas = this.citas.map(cita => cita.idCita === id ? actualizada : cita);
        this.citaEditando = null;
        this.mostrarExito('Cita actualizada correctamente.');
      },
      error: (error) => this.mostrarError(this.textoError(error, 'No se pudo actualizar la cita.'))
    });
  }

  cancelarEdicion(): void {
    this.citaEditando = null;
    this.cdr.detectChanges();
  }

  cambiarEstado(cita: Cita, estado: string): void {
    if (cita.idCita == null) {
      return;
    }

    this.limpiarMensajes();

    this.citaService.cambiarEstado(cita.idCita, estado).subscribe({
      next: (actualizada) => {
        this.citas = this.citas.map(item => item.idCita === cita.idCita ? actualizada : item);
        this.mostrarExito(`La cita pasó al estado "${estado}".`);
      },
      error: (error) => this.mostrarError(this.textoError(error, 'No se pudo cambiar el estado de la cita.'))
    });
  }

  eliminar(cita: Cita): void {
    if (cita.idCita == null) {
      return;
    }

    if (!confirm(`¿Eliminar la cita ${cita.codigoCita ?? cita.idCita}?`)) {
      return;
    }

    this.limpiarMensajes();

    this.citaService.eliminar(cita.idCita).subscribe({
      next: () => {
        this.citas = this.citas.filter(item => item.idCita !== cita.idCita);
        this.mostrarExito('Cita eliminada correctamente.');
      },
      error: (error) => this.mostrarError(this.textoError(error,
        'No se pudo eliminar la cita. Verifique que no tenga un servicio técnico asociado.'))
    });
  }

  private citaVacia(): Cita {
    return {
      idCliente: null,
      idTecnico: null,
      fechaCita: '',
      horaCita: '',
      tipoServicio: '',
      descripcionProblema: '',
      estado: 'Programada'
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

import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Cliente, ClienteService } from '../services/cliente';

@Component({
  selector: 'app-clientes',
  imports: [FormsModule],
  templateUrl: './clientes.html'
})
export class Clientes implements OnInit {

  private clienteService = inject(ClienteService);
  private cdr = inject(ChangeDetectorRef);

  clientes: Cliente[] = [];
  filtro = '';

  nuevoCliente: Cliente = this.clienteVacio();
  clienteEditando: Cliente | null = null;

  mensajeExito = '';
  mensajeError = '';

  ngOnInit(): void {
    this.listar();
  }

  listar(): void {
    this.clienteService.listar().subscribe({
      next: (datos) => {
        this.clientes = datos;
        this.cdr.detectChanges();
      },
      error: () => this.mostrarError('No se pudieron cargar los clientes.')
    });
  }

  get clientesFiltrados(): Cliente[] {
    const texto = this.filtro.trim().toLowerCase();

    if (!texto) {
      return this.clientes;
    }

    return this.clientes.filter(cliente =>
      `${cliente.nombres} ${cliente.apellidos} ${cliente.dni ?? ''}`
        .toLowerCase()
        .includes(texto)
    );
  }

  registrar(): void {
    this.limpiarMensajes();

    if (!this.nuevoCliente.nombres.trim() || !this.nuevoCliente.apellidos.trim()) {
      this.mostrarError('Los nombres y apellidos son obligatorios.');
      return;
    }

    if (!this.telefonoValido(this.nuevoCliente.telefono)) {
      this.mostrarError('El teléfono debe contener entre 7 y 15 dígitos. Solo se permiten números y símbolos telefónicos como +, espacios, guiones y paréntesis.');
      return;
    }

    this.clienteService.registrar(this.nuevoCliente).subscribe({
      next: (guardado) => {
        this.clientes = [...this.clientes, guardado];
        this.nuevoCliente = this.clienteVacio();
        this.mostrarExito('Cliente registrado correctamente.');
      },
      error: (error) => this.mostrarError(this.textoError(error, 'No se pudo registrar el cliente.'))
    });
  }

  editar(cliente: Cliente): void {
    this.clienteEditando = { ...cliente };
    this.limpiarMensajes();
  }

  actualizar(): void {
    if (!this.clienteEditando || this.clienteEditando.idCliente == null) {
      return;
    }

    const id = this.clienteEditando.idCliente;
    this.limpiarMensajes();

    if (!this.telefonoValido(this.clienteEditando.telefono)) {
      this.mostrarError('El teléfono debe contener entre 7 y 15 dígitos. Solo se permiten números y símbolos telefónicos como +, espacios, guiones y paréntesis.');
      return;
    }

    this.clienteService.actualizar(id, this.clienteEditando).subscribe({
      next: (actualizado) => {
        this.clientes = this.clientes.map(cliente =>
          cliente.idCliente === id ? actualizado : cliente);
        this.clienteEditando = null;
        this.mostrarExito('Cliente actualizado correctamente.');
      },
      error: (error) => this.mostrarError(this.textoError(error, 'No se pudo actualizar el cliente.'))
    });
  }

  cancelarEdicion(): void {
    this.clienteEditando = null;
    this.cdr.detectChanges();
  }

  eliminar(cliente: Cliente): void {
    if (cliente.idCliente == null) {
      return;
    }

    if (!confirm(`¿Eliminar al cliente ${cliente.nombres} ${cliente.apellidos}?`)) {
      return;
    }

    this.limpiarMensajes();

    this.clienteService.eliminar(cliente.idCliente).subscribe({
      next: () => {
        this.clientes = this.clientes.filter(item => item.idCliente !== cliente.idCliente);
        this.mostrarExito('Cliente eliminado correctamente.');
      },
      error: (error) => this.mostrarError(this.textoError(error,
        'No se pudo eliminar el cliente. Verifique que no tenga citas o servicios registrados.'))
    });
  }

  private clienteVacio(): Cliente {
    return {
      nombres: '',
      apellidos: '',
      dni: '',
      telefono: '',
      correo: '',
      direccion: '',
      activo: true
    };
  }

  filtrarTelefono(valor: string | null | undefined): string {
    return (valor ?? '')
      .replace(/[^0-9+().\-\s]/g, '')
      .replace(/(?!^)\+/g, '')
      .slice(0, 20);
  }

  private telefonoValido(valor: string | null | undefined): boolean {
    if (!valor || !valor.trim()) return true;
    const normalizado = valor.trim().replace(/[\s().-]/g, '');
    return /^\+?[0-9]{7,15}$/.test(normalizado);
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

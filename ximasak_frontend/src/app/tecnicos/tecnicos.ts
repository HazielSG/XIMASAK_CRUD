import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Tecnico, TecnicoService } from '../services/tecnico';

@Component({
  selector: 'app-tecnicos',
  imports: [FormsModule],
  templateUrl: './tecnicos.html'
})
export class Tecnicos implements OnInit {

  private tecnicoService = inject(TecnicoService);
  private cdr = inject(ChangeDetectorRef);

  tecnicos: Tecnico[] = [];

  nuevoTecnico: Tecnico = this.tecnicoVacio();
  tecnicoEditando: Tecnico | null = null;

  mensajeExito = '';
  mensajeError = '';

  ngOnInit(): void {
    this.listar();
  }

  listar(): void {
    this.tecnicoService.listar().subscribe({
      next: (datos) => {
        this.tecnicos = datos;
        this.cdr.detectChanges();
      },
      error: () => this.mostrarError('No se pudieron cargar los técnicos.')
    });
  }

  registrar(): void {
    this.limpiarMensajes();

    if (!this.nuevoTecnico.nombres.trim() || !this.nuevoTecnico.apellidos.trim()) {
      this.mostrarError('Los nombres y apellidos son obligatorios.');
      return;
    }

    if (!this.telefonoValido(this.nuevoTecnico.telefono)) {
      this.mostrarError('El teléfono debe contener entre 7 y 15 dígitos. Solo se permiten números y símbolos telefónicos como +, espacios, guiones y paréntesis.');
      return;
    }

    this.tecnicoService.registrar(this.nuevoTecnico).subscribe({
      next: (guardado) => {
        this.tecnicos = [...this.tecnicos, guardado];
        this.nuevoTecnico = this.tecnicoVacio();
        this.mostrarExito('Técnico registrado correctamente.');
      },
      error: (error) => this.mostrarError(this.textoError(error, 'No se pudo registrar el técnico.'))
    });
  }

  editar(tecnico: Tecnico): void {
    this.tecnicoEditando = { ...tecnico };
    this.limpiarMensajes();
  }

  actualizar(): void {
    if (!this.tecnicoEditando || this.tecnicoEditando.idTecnico == null) {
      return;
    }

    const id = this.tecnicoEditando.idTecnico;
    this.limpiarMensajes();

    if (!this.telefonoValido(this.tecnicoEditando.telefono)) {
      this.mostrarError('El teléfono debe contener entre 7 y 15 dígitos. Solo se permiten números y símbolos telefónicos como +, espacios, guiones y paréntesis.');
      return;
    }

    this.tecnicoService.actualizar(id, this.tecnicoEditando).subscribe({
      next: (actualizado) => {
        this.tecnicos = this.tecnicos.map(tecnico =>
          tecnico.idTecnico === id ? actualizado : tecnico);
        this.tecnicoEditando = null;
        this.mostrarExito('Técnico actualizado correctamente.');
      },
      error: (error) => this.mostrarError(this.textoError(error, 'No se pudo actualizar el técnico.'))
    });
  }

  cancelarEdicion(): void {
    this.tecnicoEditando = null;
    this.cdr.detectChanges();
  }

  eliminar(tecnico: Tecnico): void {
    if (tecnico.idTecnico == null) {
      return;
    }

    if (!confirm(`¿Eliminar al técnico ${tecnico.nombres} ${tecnico.apellidos}?`)) {
      return;
    }

    this.limpiarMensajes();

    this.tecnicoService.eliminar(tecnico.idTecnico).subscribe({
      next: () => {
        this.tecnicos = this.tecnicos.filter(item => item.idTecnico !== tecnico.idTecnico);
        this.mostrarExito('Técnico eliminado correctamente.');
      },
      error: (error) => this.mostrarError(this.textoError(error,
        'No se pudo eliminar el técnico. Verifique que no tenga citas o servicios asignados.'))
    });
  }

  private tecnicoVacio(): Tecnico {
    return {
      nombres: '',
      apellidos: '',
      especialidad: '',
      telefono: '',
      correo: '',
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

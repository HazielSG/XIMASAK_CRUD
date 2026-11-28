import { ChangeDetectorRef, Component, DestroyRef, OnInit, inject } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { CommonModule, DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { EMPTY, Subject, catchError, merge, switchMap, tap, timeout, timer } from 'rxjs';
import { AuditoriaService, RegistroAuditoria } from '../services/auditoria';
import { AuthService } from '../services/auth';

@Component({
  selector: 'app-auditoria',
  standalone: true,
  imports: [CommonModule, FormsModule, DatePipe],
  templateUrl: './auditoria.html',
  styleUrl: './auditoria.css'
})
export class Auditoria implements OnInit {
  private service = inject(AuditoriaService);
  private cdr = inject(ChangeDetectorRef);
  private destroyRef = inject(DestroyRef);
  private solicitarActualizacion$ = new Subject<void>();

  auth = inject(AuthService);
  registros: RegistroAuditoria[] = [];
  cargando = true;
  actualizando = false;
  error = '';
  ultimaActualizacion: Date | null = null;

  filtroUsuario = '';
  filtroAccion = '';
  filtroModulo = '';
  fechaDesde = '';
  fechaHasta = '';

  ngOnInit(): void {
    // Primera carga inmediata y actualización automática cada 30 segundos.
    // El botón Actualizar puede solicitar una consulta adicional.
    merge(timer(0, 30000), this.solicitarActualizacion$)
      .pipe(
        switchMap(() => this.service.listar().pipe(
          timeout({ first: 15000 }),
          tap(registros => {
            this.registros = registros ?? [];
            this.cargando = false;
            this.actualizando = false;
            this.error = '';
            this.ultimaActualizacion = new Date();
            this.cdr.markForCheck();
          }),
          catchError(error => {
            console.error('Error al cargar auditoría:', error);
            this.cargando = false;
            this.actualizando = false;
            this.error = 'No se pudo cargar la auditoría. Verifique que el backend esté iniciado y que su sesión siga activa.';
            this.cdr.markForCheck();
            return EMPTY;
          })
        )),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe();
  }

  actualizarAhora(): void {
    this.actualizando = true;
    this.error = '';
    this.cdr.markForCheck();
    this.solicitarActualizacion$.next();
  }

  get filtrados(): RegistroAuditoria[] {
    return this.registros.filter(registro =>
      (!this.filtroUsuario || registro.username.toLowerCase().includes(this.filtroUsuario.toLowerCase())) &&
      (!this.filtroAccion || registro.accion === this.filtroAccion) &&
      (!this.filtroModulo || registro.modulo === this.filtroModulo) &&
      (!this.fechaDesde || registro.fechaHora.slice(0, 10) >= this.fechaDesde) &&
      (!this.fechaHasta || registro.fechaHora.slice(0, 10) <= this.fechaHasta)
    );
  }

  fecha(valor: string): string {
    return valor
      ? new Date(valor).toLocaleString('es-PE', { timeZone: 'America/Lima' })
      : '-';
  }

  limpiar(): void {
    this.filtroUsuario = '';
    this.filtroAccion = '';
    this.filtroModulo = '';
    this.fechaDesde = '';
    this.fechaHasta = '';
    // Limpiar solo quita filtros; nunca es necesario para cargar registros.
    this.cdr.markForCheck();
  }
}

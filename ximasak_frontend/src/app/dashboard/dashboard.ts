import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ReporteService, ResumenGeneral } from '../services/reporte';
import { Producto } from '../services/producto';

@Component({
  selector: 'app-dashboard',
  imports: [RouterLink],
  templateUrl: './dashboard.html'
})
export class Dashboard implements OnInit {

  private reporteService = inject(ReporteService);
  private cdr = inject(ChangeDetectorRef);

  resumen: ResumenGeneral | null = null;
  stockBajo: Producto[] = [];
  citasPorEstado: { estado: string; cantidad: number }[] = [];
  serviciosPorEstado: { estado: string; cantidad: number }[] = [];

  mensajeError = '';

  ngOnInit(): void {
    this.reporteService.resumen().subscribe({
      next: (datos) => {
        this.resumen = datos;
        this.cdr.detectChanges();
      },
      error: () => {
        this.mensajeError = 'No se pudo conectar con el servidor. Verifique que el backend esté iniciado.';
        this.cdr.detectChanges();
      }
    });

    this.reporteService.stockBajo().subscribe({
      next: (datos) => {
        this.stockBajo = datos;
        this.cdr.detectChanges();
      },
      error: () => undefined
    });

    this.reporteService.citasPorEstado().subscribe({
      next: (datos) => {
        this.citasPorEstado = Object.keys(datos)
          .map(estado => ({ estado, cantidad: datos[estado] }));
        this.cdr.detectChanges();
      },
      error: () => undefined
    });

    this.reporteService.serviciosPorEstado().subscribe({
      next: (datos) => {
        this.serviciosPorEstado = Object.keys(datos)
          .map(estado => ({ estado, cantidad: datos[estado] }));
        this.cdr.detectChanges();
      },
      error: () => undefined
    });
  }
}

import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_URL } from './api';
import { Producto } from './producto';

export interface ResumenGeneral {
  totalClientes: number;
  totalTecnicos: number;
  totalProductos: number;
  totalCitas: number;
  citasProgramadas: number;
  citasAtendidas: number;
  citasCanceladas: number;
  serviciosPendientes: number;
  serviciosEnProceso: number;
  serviciosFinalizados: number;
  totalMovimientos: number;
  productosStockBajo: number;
  valorInventario: number;
}

@Injectable({ providedIn: 'root' })
export class ReporteService {

  private http = inject(HttpClient);
  private apiUrl = `${API_URL}/reportes`;

  resumen(): Observable<ResumenGeneral> {
    return this.http.get<ResumenGeneral>(`${this.apiUrl}/resumen`);
  }

  stockBajo(): Observable<Producto[]> {
    return this.http.get<Producto[]>(`${this.apiUrl}/stock-bajo`);
  }

  citasPorEstado(): Observable<Record<string, number>> {
    return this.http.get<Record<string, number>>(`${this.apiUrl}/citas-por-estado`);
  }

  serviciosPorEstado(): Observable<Record<string, number>> {
    return this.http.get<Record<string, number>>(`${this.apiUrl}/servicios-por-estado`);
  }
}

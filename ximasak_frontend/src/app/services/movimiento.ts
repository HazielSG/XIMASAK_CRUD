import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_URL } from './api';

export interface MovimientoStock {
  idMovimiento?: number;
  idProducto: number | null;
  idServicio?: number | null;
  tipoMovimiento: string;
  cantidad: number;
  motivo?: string | null;
  fechaMovimiento?: string;
  usuarioRegistro?: string | null;
}

@Injectable({ providedIn: 'root' })
export class MovimientoStockService {

  private http = inject(HttpClient);
  private apiUrl = `${API_URL}/movimientos`;

  listar(): Observable<MovimientoStock[]> {
    return this.http.get<MovimientoStock[]>(this.apiUrl);
  }

  listarPorProducto(idProducto: number): Observable<MovimientoStock[]> {
    return this.http.get<MovimientoStock[]>(`${this.apiUrl}/producto/${idProducto}`);
  }

  buscar(id: number): Observable<MovimientoStock> {
    return this.http.get<MovimientoStock>(`${this.apiUrl}/${id}`);
  }

  registrar(movimiento: MovimientoStock): Observable<MovimientoStock> {
    return this.http.post<MovimientoStock>(this.apiUrl, movimiento);
  }

  actualizar(id: number, movimiento: MovimientoStock): Observable<MovimientoStock> {
    return this.http.put<MovimientoStock>(`${this.apiUrl}/${id}`, movimiento);
  }

  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}

import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_URL } from './api';

export interface ServicioTecnico {
  idServicio?: number;
  idCita?: number | null;
  idCliente: number | null;
  idTecnico?: number | null;
  equipo: string;
  diagnostico?: string | null;
  solucion?: string | null;
  estado: string;
  fechaInicio?: string | null;
  fechaFin?: string | null;
  costoServicio: number;
}

@Injectable({ providedIn: 'root' })
export class ServicioTecnicoService {

  private http = inject(HttpClient);
  private apiUrl = `${API_URL}/servicios`;

  listar(): Observable<ServicioTecnico[]> {
    return this.http.get<ServicioTecnico[]>(this.apiUrl);
  }

  listarPorEstado(estado: string): Observable<ServicioTecnico[]> {
    return this.http.get<ServicioTecnico[]>(`${this.apiUrl}/estado/${estado}`);
  }

  buscar(id: number): Observable<ServicioTecnico> {
    return this.http.get<ServicioTecnico>(`${this.apiUrl}/${id}`);
  }

  registrar(servicio: ServicioTecnico): Observable<ServicioTecnico> {
    return this.http.post<ServicioTecnico>(this.apiUrl, servicio);
  }

  actualizar(id: number, servicio: ServicioTecnico): Observable<ServicioTecnico> {
    return this.http.put<ServicioTecnico>(`${this.apiUrl}/${id}`, servicio);
  }

  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}

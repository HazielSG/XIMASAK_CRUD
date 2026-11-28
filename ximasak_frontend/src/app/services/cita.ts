import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_URL } from './api';

export interface Cita {
  idCita?: number;
  codigoCita?: string | null;
  idCliente: number | null;
  idTecnico?: number | null;
  fechaCita: string;
  horaCita: string;
  tipoServicio: string;
  descripcionProblema?: string | null;
  estado: string;
  fechaRegistro?: string;
}

@Injectable({ providedIn: 'root' })
export class CitaService {

  private http = inject(HttpClient);
  private apiUrl = `${API_URL}/citas`;

  listar(): Observable<Cita[]> {
    return this.http.get<Cita[]>(this.apiUrl);
  }

  listarPorEstado(estado: string): Observable<Cita[]> {
    return this.http.get<Cita[]>(`${this.apiUrl}/estado/${estado}`);
  }

  listarPorFecha(fecha: string): Observable<Cita[]> {
    return this.http.get<Cita[]>(`${this.apiUrl}/fecha?fecha=${fecha}`);
  }

  buscar(id: number): Observable<Cita> {
    return this.http.get<Cita>(`${this.apiUrl}/${id}`);
  }

  registrar(cita: Cita): Observable<Cita> {
    return this.http.post<Cita>(this.apiUrl, cita);
  }

  actualizar(id: number, cita: Cita): Observable<Cita> {
    return this.http.put<Cita>(`${this.apiUrl}/${id}`, cita);
  }

  cambiarEstado(id: number, estado: string): Observable<Cita> {
    return this.http.patch<Cita>(`${this.apiUrl}/${id}/estado`, { estado });
  }

  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}

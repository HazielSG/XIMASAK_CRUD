import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_URL } from './api';

export interface Tecnico {
  idTecnico?: number;
  nombres: string;
  apellidos: string;
  especialidad?: string | null;
  telefono?: string | null;
  correo?: string | null;
  activo: boolean;
}

@Injectable({ providedIn: 'root' })
export class TecnicoService {

  private http = inject(HttpClient);
  private apiUrl = `${API_URL}/tecnicos`;

  listar(): Observable<Tecnico[]> {
    return this.http.get<Tecnico[]>(this.apiUrl);
  }

  listarActivos(): Observable<Tecnico[]> {
    return this.http.get<Tecnico[]>(`${this.apiUrl}/activos`);
  }

  buscar(id: number): Observable<Tecnico> {
    return this.http.get<Tecnico>(`${this.apiUrl}/${id}`);
  }

  registrar(tecnico: Tecnico): Observable<Tecnico> {
    return this.http.post<Tecnico>(this.apiUrl, tecnico);
  }

  actualizar(id: number, tecnico: Tecnico): Observable<Tecnico> {
    return this.http.put<Tecnico>(`${this.apiUrl}/${id}`, tecnico);
  }

  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}

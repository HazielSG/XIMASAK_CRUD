import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_URL } from './api';
export interface RegistroAuditoria { id:number; username:string; rol:string; accion:string; modulo:string; descripcion:string; fechaHora:string; }
@Injectable({providedIn:'root'})
export class AuditoriaService {
  private http=inject(HttpClient);
  listar():Observable<RegistroAuditoria[]>{return this.http.get<RegistroAuditoria[]>(`${API_URL}/auditoria`);}
}

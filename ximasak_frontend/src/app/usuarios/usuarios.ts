import { Component, OnInit, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { FormsModule } from '@angular/forms';
import { API_URL } from '../services/api';
import { AuthService } from '../services/auth';

interface UsuarioFila {
  idUsuario: number;
  username: string;
  rol: string;
  idTecnico: number | null;
  activo: boolean;
  ultimoAcceso: string | null;
}

interface TecnicoOpcion {
  idTecnico: number;
  nombres: string;
  apellidos: string;
}

@Component({
  selector: 'app-usuarios',
  imports: [FormsModule],
  templateUrl: './usuarios.html',
  styleUrl: './usuarios.css'
})
export class Usuarios implements OnInit {

  private http = inject(HttpClient);
  auth = inject(AuthService);

  usuarios = signal<UsuarioFila[]>([]);
  tecnicos = signal<TecnicoOpcion[]>([]);
  mensaje = signal('');
  error = signal('');

  nuevo = { username: '', password: '', rol: 'TECNICO', idTecnico: null as number | null };

  ngOnInit(): void {
    this.cargar();
    this.http.get<TecnicoOpcion[]>(`${API_URL}/tecnicos`).subscribe({
      next: (t) => this.tecnicos.set(t),
      error: () => this.error.set('No se pudo cargar la lista de técnicos.')
    });
  }

  cargar(): void {
    this.http.get<UsuarioFila[]>(`${API_URL}/usuarios`).subscribe({
      next: (u) => this.usuarios.set(u),
      error: () => this.error.set('No se pudo cargar la lista de usuarios.')
    });
  }

  crear(): void {
    this.mensaje.set('');
    this.error.set('');

    this.http.post(`${API_URL}/usuarios`, this.nuevo).subscribe({
      next: () => {
        this.mensaje.set(`Usuario "${this.nuevo.username}" creado.`);
        this.nuevo = { username: '', password: '', rol: 'TECNICO', idTecnico: null };
        this.cargar();
      },
      error: (e) => this.error.set(e.error?.mensaje ?? e.error?.message ?? 'No se pudo crear el usuario.')
    });
  }

  cambiarActivo(u: UsuarioFila): void {
    this.http.patch(`${API_URL}/usuarios/${u.idUsuario}/activo`, { activo: !u.activo }).subscribe({
      next: () => this.cargar(),
      error: () => this.error.set('No se pudo cambiar el estado del usuario.')
    });
  }

  nombreTecnico(id: number | null): string {
    if (id === null) return '—';
    const t = this.tecnicos().find((x) => x.idTecnico === id);
    return t ? `${t.nombres} ${t.apellidos}` : `Técnico ${id}`;
  }
}

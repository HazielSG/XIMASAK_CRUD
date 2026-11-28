import { Routes } from '@angular/router';
import { Login } from './login/login';
import { Dashboard } from './dashboard/dashboard';
import { Clientes } from './clientes/clientes';
import { Tecnicos } from './tecnicos/tecnicos';
import { Categorias } from './categorias/categorias';
import { Productos } from './productos/productos';
import { Citas } from './citas/citas';
import { Servicios } from './servicios/servicios';
import { Movimientos } from './movimientos/movimientos';
import { Usuarios } from './usuarios/usuarios';
import { Auditoria } from './auditoria/auditoria';
import { authGuard, rolGuard } from './guards/auth-guard';

export const routes: Routes = [
  { path: 'login', component: Login, title: 'Iniciar sesión' },
  { path: '', redirectTo: 'dashboard', pathMatch: 'full' },

  // Solo administrador
  { path: 'dashboard',  component: Dashboard,  title: 'Panel de control', canActivate: [rolGuard('ADMIN')] },
  { path: 'tecnicos',   component: Tecnicos,   title: 'Técnicos',         canActivate: [rolGuard('ADMIN')] },
  { path: 'categorias', component: Categorias, title: 'Categorías',       canActivate: [rolGuard('ADMIN')] },
  { path: 'usuarios',   component: Usuarios,   title: 'Usuarios',         canActivate: [rolGuard('ADMIN')] },
  { path: 'auditoria', component: Auditoria, title: 'Auditoría', canActivate: [authGuard] },

  // Administrador y técnico
  { path: 'citas',       component: Citas,       title: 'Citas',                 canActivate: [authGuard] },
  { path: 'servicios',   component: Servicios,   title: 'Servicios técnicos',    canActivate: [authGuard] },
  { path: 'clientes',    component: Clientes,    title: 'Clientes',              canActivate: [authGuard] },
  { path: 'productos',   component: Productos,   title: 'Productos y repuestos', canActivate: [authGuard] },
  { path: 'movimientos', component: Movimientos, title: 'Movimientos de stock',  canActivate: [authGuard] },

  { path: '**', redirectTo: 'dashboard' }
];

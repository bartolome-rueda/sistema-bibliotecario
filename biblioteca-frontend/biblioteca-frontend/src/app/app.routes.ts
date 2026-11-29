import { inject } from '@angular/core';
import { Router, Routes } from '@angular/router';
import { authGuard } from './core/guards/auth.guard';

import { Layout } from './core/components/layout/layout';
import { GestionUsuarios } from './features/components/gestion-usuarios/gestion-usuarios';
import { GestionAreas } from './features/components/gestion-areas/gestion-areas';
import { GestionEditoriales } from './features/components/gestion-editoriales/gestion-editoriales';
import { GestionTipos } from './features/components/gestion-tipos/gestion-tipos';
import { GestionAutores } from './features/components/gestion-autores/gestion-autores';
import { GestionTextos } from './features/components/gestion-textos/gestion-textos';
import { GestionEjemplares } from './features/components/gestion-ejemplares/gestion-ejemplares';
import { GestionPrestamos } from './features/components/gestion-prestamos/gestion-prestamos';
import { GestionDevoluciones } from './features/components/gestion-devoluciones/gestion-devoluciones';
import { AnulacionDevoluciones } from './features/components/anulacion-devoluciones/anulacion-devoluciones';
import { GestionRoles } from './features/components/gestion-roles/gestion-roles';
import { GestionMenus } from './features/components/gestion-menus/gestion-menus';
import { AsignarProcesosMenu } from './features/components/asignar-procesos-menu/asignar-procesos-menu';
import { AsignarMenusRol } from './features/components/asignar-menus-rol/asignar-menus-rol';
import { AsignarRolesUsuario } from './features/components/asignar-roles-usuario/asignar-roles-usuario';
import { Portada } from './features/components/portada/portada';
import { VisorEjemplar } from './features/components/visor-ejemplar/visor-ejemplar';


export const routes: Routes = [
  {
    path: '',
    component: Layout,
      children: [
      { path: '', component: Portada, pathMatch: 'full' },
      {
        path: 'gestion-usuarios',
        component: GestionUsuarios,
        canActivate: [authGuard]
      },
      {
        path: 'gestion-areas',
        component: GestionAreas,
        canActivate: [authGuard]
      },
      {
        path: 'gestion-editoriales',
        component: GestionEditoriales,
        canActivate: [authGuard]
      },
      {
        path: 'gestion-tipos',
        component: GestionTipos,
        canActivate: [authGuard]
      },
      {
        path: 'gestion-autores',
        component: GestionAutores,
        canActivate: [authGuard]
      },
      {
        path: 'gestion-textos',
        component: GestionTextos,
        canActivate: [authGuard]
      },
      {
        path: 'gestion-ejemplares',
        component: GestionEjemplares,
        canActivate: [authGuard]
      },
      { path: 'gestion-prestamos',      component: GestionPrestamos,      canActivate: [authGuard] },
      { path: 'gestion-devoluciones',   component: GestionDevoluciones,   canActivate: [authGuard] },
      { path: 'anulacion-devoluciones', component: AnulacionDevoluciones, canActivate: [authGuard] },
      { path: 'gestion-roles', component: GestionRoles, canActivate: [authGuard] },
      { path: 'gestion-menus', component: GestionMenus, canActivate: [authGuard] },
      { path: 'asignar-procesos-menu', component: AsignarProcesosMenu, canActivate: [authGuard] },
      { path: 'asignar-menus-rol',     component: AsignarMenusRol,     canActivate: [authGuard] },
      { path: 'asignar-roles-usuario', component: AsignarRolesUsuario, canActivate: [authGuard] },
      { path: 'ejemplar-digital/:codt/:codtipo', component: VisorEjemplar },
    ]
  },
  {
    path: '**',
    redirectTo: () =>
      inject(Router).createUrlTree(['/'], { queryParams: { aviso: 'ruta' } })
  }
  
];


import { Routes } from '@angular/router';
import { authGuard } from './core/auth/auth.guard';

export const routes: Routes = [
	{
		path: 'login',
		loadComponent: () => import('./features/auth/login.component').then((m) => m.LoginComponent)
	},
	{
		path: 'pessoas',
		canActivate: [authGuard],
		children: [
			{
				path: '',
				loadComponent: () =>
					import('./features/pessoas/pessoa-list.component').then((m) => m.PessoaListComponent)
			},
			{
				path: 'novo',
				loadComponent: () =>
					import('./features/pessoas/pessoa-form.component').then((m) => m.PessoaFormComponent)
			},
			{
				path: ':id',
				loadComponent: () =>
					import('./features/pessoas/pessoa-detail.component').then((m) => m.PessoaDetailComponent)
			},
			{
				path: ':id/editar',
				loadComponent: () =>
					import('./features/pessoas/pessoa-form.component').then((m) => m.PessoaFormComponent)
			}
		]
	},
	{ path: '', pathMatch: 'full', redirectTo: 'pessoas' },
	{ path: '**', redirectTo: 'pessoas' }
];

import { Component, Input } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { TranslocoPipe } from '@jsverse/transloco';

export interface SubNavTab {
  label: string;
  labelKey?: string;
  route: string;
  exact?: boolean;
}

/**
 * Dumb Component para navegação por abas secundárias em páginas de contexto (ex: Clientes, Insumos).
 * Suporta rolagem horizontal fluida em telas pequenas.
 */
@Component({
  selector: 'app-sub-nav',
  imports: [RouterLink, RouterLinkActive, TranslocoPipe],
  templateUrl: './sub-nav.component.html',
  styleUrl: './sub-nav.component.scss',
})
export class SubNavComponent {
  @Input({ required: true }) tabs: SubNavTab[] = [];
}

import { CommonModule } from '@angular/common';
import { Component } from '@angular/core';
import { ClientListComponent } from './components/client-list/client-list.component';
import { PobranieFormComponent } from './components/pobranie-form/pobranie-form.component';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, ClientListComponent, PobranieFormComponent],
  templateUrl: './app.component.html',
  styleUrl: './app.component.css'
})
export class AppComponent {
  title = 'frontend';
  activeTab: 'clients' | 'pobranie' = 'clients';
}

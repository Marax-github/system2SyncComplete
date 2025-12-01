import { Component } from '@angular/core';
import { ClientService } from '../../services/client.service';
import { Clients } from '../../common/clients';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Expenses } from '../../common/expenses';

@Component({
  selector: 'app-client-list',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './client-list.component.html',
  styleUrl: './client-list.component.css'
})
export class ClientListComponent {

  clients: Clients[] = [];
  query = '';
  page = 0;
  size = 10;
  totalElements = 0;
  totalPages = 0;
  loading = false;
  error: string | null = null;

  selectedClient: Clients | null = null;
  expenses: Expenses[] = [];
  expPage = 0;
  expSize = 10;
  expTotalElements = 0;
  expTotalPages = 0;
  expSort = 'issueDate,desc';
  loadingExp = false;
  errorExp: string | null = null;

  constructor(private clientService: ClientService) {}

  ngOnInit(): void {
    this.loadClients();
  }

  loadClients(page = 0): void {
    this.loading = true;
    this.error = null;

    this.clientService.search(this.query, page, this.size).subscribe({
      next: (res) => {
        this.clients = res.content;
        this.page = res.number;
        this.totalElements = res.totalElements;
        this.totalPages = res.totalPages;
        // reset wyboru jeśli aktualna strona nie ma zaznaczonego klienta
        if (this.selectedClient && !this.clients.find(c => c.extId === this.selectedClient?.extId)) {
          this.clearSelection();
        }
      },
      error: (err) => {
        this.error = 'Nie udało się pobrać klientów';
        console.error(err);
        this.loading = false;
      },
      complete: () => {
        this.loading = false;
      }
    });
  }

  onSearch(): void {
    this.loadClients(0);
  }

  prev(): void {
    if (this.page > 0) {
      this.loadClients(this.page - 1);
    }
  }

  next(): void {
    if (this.page + 1 < this.totalPages) {
      this.loadClients(this.page + 1);
    }
  }

  selectClient(client: Clients): void {
    this.selectedClient = client;
    this.loadExpenses(0);
  }

  clearSelection(): void {
    this.selectedClient = null;
    this.expenses = [];
    this.expTotalElements = 0;
    this.expTotalPages = 0;
  }

  loadExpenses(page = 0): void {
    if (!this.selectedClient) return;
    this.loadingExp = true;
    this.errorExp = null;

    this.clientService.getExpensesByClient(this.selectedClient.extId, page, this.expSize, this.expSort)
      .subscribe({
        next: (res) => {
          this.expenses = res.content;
          this.expPage = res.number;
          this.expTotalElements = res.totalElements;
          this.expTotalPages = res.totalPages;
        },
        error: (err) => {
          this.errorExp = 'Nie udało się pobrać faktur klienta';
          console.error(err);
          this.loadingExp = false;
        },
        complete: () => {
          this.loadingExp = false;
        }
      });
  }

  expPrev(): void {
    if (this.expPage > 0) {
      this.loadExpenses(this.expPage - 1);
    }
  }

  expNext(): void {
    if (this.expPage + 1 < this.expTotalPages) {
      this.loadExpenses(this.expPage + 1);
    }
  }
}

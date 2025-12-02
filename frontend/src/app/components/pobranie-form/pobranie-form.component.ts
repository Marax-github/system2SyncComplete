import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Clients } from '../../common/clients';
import { Expenses } from '../../common/expenses';
import { ClientService } from '../../services/client.service';
import { ExpenseService } from '../../services/expense.service';

@Component({
  selector: 'app-pobranie-form',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './pobranie-form.component.html',
  styleUrl: './pobranie-form.component.css'
})
export class PobranieFormComponent implements OnInit {

  expenses: Expenses[] = [];
  expQuery = '';
  expPage = 0;
  expSize = 10;
  expTotalElements = 0;
  expTotalPages = 0;
  expLoading = false;
  expError: string | null = null;
  onlyUnassigned = true;
  selectedExpense: Expenses | null = null;

  clients: Clients[] = [];
  clientQuery = '';
  clientPage = 0;
  clientSize = 10;
  clientTotalElements = 0;
  clientTotalPages = 0;
  clientLoading = false;
  clientError: string | null = null;
  selectedClient: Clients | null = null;

  collectionAmount: number | null = null;
  collectionCurrency = '';
  collectionNote = '';

  assigning = false;
  assignMessage: string | null = null;
  assignError: string | null = null;

  constructor(
    private expenseService: ExpenseService,
    private clientService: ClientService
  ) {}

  ngOnInit(): void {
    this.loadExpenses();
    this.loadClients();
  }

  loadExpenses(page = 0): void {
    this.expLoading = true;
    this.expError = null;

    const query = this.expQuery.trim();
    this.expenseService.searchLocal(query, page, this.expSize, this.onlyUnassigned).subscribe({
      next: (res) => {
        this.expenses = res.content;
        this.expPage = res.number;
        this.expTotalElements = res.totalElements;
        this.expTotalPages = res.totalPages;
        if (this.selectedExpense) {
          const stillHere = this.expenses.find(e => e.extId === this.selectedExpense?.extId);
          this.selectedExpense = stillHere ?? null;
        }
      },
      error: (err) => {
        this.expError = 'Nie udało się pobrać faktur kosztowych';
        console.error(err);
        this.expLoading = false;
      },
      complete: () => {
        this.expLoading = false;
      }
    });
  }

  onExpenseSearch(): void {
    this.loadExpenses(0);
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

  selectExpense(expense: Expenses): void {
    this.selectedExpense = expense;
    this.assignMessage = null;
    this.assignError = null;
    this.collectionAmount = null;
    this.collectionNote = '';
    if (!this.collectionCurrency && expense.currency) {
      this.collectionCurrency = expense.currency;
    }
  }

  loadClients(page = 0): void {
    this.clientLoading = true;
    this.clientError = null;

    this.clientService.search(this.clientQuery.trim(), page, this.clientSize).subscribe({
      next: (res) => {
        this.clients = res.content;
        this.clientPage = res.number;
        this.clientTotalElements = res.totalElements;
        this.clientTotalPages = res.totalPages;

        if (this.selectedClient) {
          const stillHere = this.clients.find(c => c.extId === this.selectedClient?.extId);
          this.selectedClient = stillHere ?? null;
        }
      },
      error: (err) => {
        this.clientError = 'Nie udało się pobrać klientów';
        console.error(err);
        this.clientLoading = false;
      },
      complete: () => {
        this.clientLoading = false;
      }
    });
  }

  onClientSearch(): void {
    this.loadClients(0);
  }

  clientPrev(): void {
    if (this.clientPage > 0) {
      this.loadClients(this.clientPage - 1);
    }
  }

  clientNext(): void {
    if (this.clientPage + 1 < this.clientTotalPages) {
      this.loadClients(this.clientPage + 1);
    }
  }

  selectClient(client: Clients): void {
    this.selectedClient = client;
    this.assignMessage = null;
    this.assignError = null;
  }

  attachClient(): void {
    if (!this.selectedExpense || !this.selectedClient) {
      return;
    }

    const normalizedAmount = this.collectionAmount === null || Number.isNaN(this.collectionAmount)
      ? null
      : this.collectionAmount;
    const normalizedCurrency = (this.collectionCurrency || this.selectedExpense.currency || '').trim().toUpperCase();
    const normalizedNote = (this.collectionNote || '').trim();

    if (normalizedAmount !== null && !normalizedCurrency) {
      this.assignError = 'Podaj walutę dla kwoty pobrania';
      return;
    }

    this.assigning = true;
    this.assignError = null;
    this.assignMessage = null;

    this.expenseService.attachClient(this.selectedExpense.extId, {
      clientExtId: this.selectedClient.extId,
      collectionAmount: normalizedAmount,
      collectionCurrency: normalizedCurrency || null,
      collectionNote: normalizedNote || null
    }).subscribe({
      next: (updated) => {
        this.assignMessage = 'Klient oraz dane pobrania zostały zapisane.';
        const newClientExtId = updated.clientExtId ?? this.selectedClient!.extId;
        this.selectedExpense = { ...this.selectedExpense!, clientExtId: newClientExtId };
        this.expenses = this.expenses.map(e => e.extId === updated.extId ? { ...e, clientExtId: newClientExtId } : e);
        if (this.onlyUnassigned) {
          this.loadExpenses(this.expPage);
        }
      },
      error: (err) => {
        this.assignError = 'Nie udało się przypisać klienta';
        console.error(err);
        this.assigning = false;
      },
      complete: () => {
        this.assigning = false;
      }
    });
  }
}

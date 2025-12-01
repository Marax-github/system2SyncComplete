export interface Clients {
  id: number;
  extId: number;              // w JSON widzę extId jako liczba
  clientId: string | null;    // w JSON masz null
  name: string;

  taxNo?: string | null;
  postCode?: string | null;
  city?: string | null;
  street?: string | null;

  firstName?: string | null;
  lastName?: string | null;
  country?: string | null;
  email?: string | null;
  phone?: string | null;
  www?: string | null;

  createdAtApi?: string | null;
  createdAt?: string | null;
  updatedAt?: string | null;

  kind?: string | null;
  shortcut?: string | null;
  note?: string | null;

  useDeliveryAddress?: boolean | null;  // w JSON masz false
  deliveryAddress?: string | null;

  company?: boolean | null;             // w JSON masz true
  mobilePhone?: string | null;

  taxNoCheck?: string | null;
  balance?: string | number | null;

  insertedAt?: string | null;
  updatedAtRow?: string | null;
}
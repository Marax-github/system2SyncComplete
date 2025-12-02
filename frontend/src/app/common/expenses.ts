export class Expenses {
  constructor(
    public id: number = 0,
    public extId: number = 0,
    public userId: number | null = null,
    public clientExtId: number | null = null,
    public number: string = '',
    public buyerName: string = '',
    public sellDate: Date | string | null = null,
    public issueDate: Date | string | null = null,
    public createdAtApi: Date | string | null = null,
    public priceGross: number = 0,
    public currency: string = '',
    public viewUrl: string = '',
    public insertedAt: Date | string | null = null,
    public updatedAt: Date | string | null = null
  ) {}
}

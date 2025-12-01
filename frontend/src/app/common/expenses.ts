export class Expenses {

    constructor(
    public id: number,
      public extId: number,
      public userId: number,
      public clientExtId: number,
      public number: string,
      public buyerName: string,
      public sellDate: Date,
      public issueDate: Date,
      public createdAtApi: Date,
      public priceGross: number,
      public currency: string,
      public viewUrl: string,
      public insertedAt: Date,
      public updatedAt: Date
    ) {}
}

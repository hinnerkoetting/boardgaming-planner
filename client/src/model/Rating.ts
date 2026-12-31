export class Rating {
  constructor(
    public myRating: number | null,
    readonly averageRating: number | null,
    readonly numberOfVotes: number,
    readonly existsVeto: boolean
  ) { }
}

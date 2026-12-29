import type { RatedGame } from "@/model/Game"

export class SortService {  

  loadSortSettings(): SortGamesSettings | undefined {
      const item = localStorage.getItem('sort-settings')
      if (!item) {
        return undefined
      }
      try {
        return JSON.parse(item)
      } catch (e) {
        console.error(e)
      }
      return undefined
    }
  
    saveSortSettings(settings: SortGamesSettings) {
      localStorage.setItem('sort-settings', JSON.stringify(settings))
    }
  
    sortWithStoredSettings(allGames: RatedGame[]): RatedGame[] {
      const sorter = this.loadSortSettings()
      if (!sorter) {
        return allGames
      }
      return allGames.sort((a: RatedGame, b: RatedGame) => {
        return this.compareGames(a, b, sorter.sortType)
      })
    }
  
    compareGames(
      a: RatedGame,
      b: RatedGame,
      sortType: SortType
    ): number {      
      switch (sortType) {
        case 'AVERAGE_RATING':
          const difference = (b.rating.averageRating || 0) - (a.rating.averageRating || 0);
          if (difference !== 0) {
            return difference;
          }
          // If both are rated the same, the better rated game is the one with more votes. If both have the same rating and the same number of votes, the better rated game is the one that has a rating of 5 or more. If both have the same rating, the same number of votes, and both are rated below 5, then the better rated game is the one with fewer votes.
          if (a.rating.averageRating || 0 > 5) {
            return b.rating.numberOfVotes - a.rating.numberOfVotes
          } else {
            return a.rating.numberOfVotes - b.rating.numberOfVotes
          }
        case 'NUMBER_OF_VOTES':
          return b.rating.numberOfVotes - a.rating.numberOfVotes;
        case 'PLAYING_TIME':
          return (a.playingTimeMinutes || 0) - (b.playingTimeMinutes || 0);
          case 'ALPHABETICAL':
          return a.name.localeCompare(b.name);
        case 'DATE_ADDED':
          if (a.addedToGameGroupDate && b.addedToGameGroupDate) {
            return (b.addedToGameGroupDate || 0) - (a.addedToGameGroupDate || 0);
          } else {
            return (b.id || 0) - (a.id || 0);
          }           
      }
    }
}


export class SortGamesSettings {
  constructor(
    readonly sortType: SortType
  ) {}
}

export type SortType = 'AVERAGE_RATING' | 'NUMBER_OF_VOTES' | 'PLAYING_TIME' | 'ALPHABETICAL' | 'DATE_ADDED'
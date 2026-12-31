import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { RatedGame, TagWrapper } from '@/model/Game'
import { Rating } from '@/model/Rating'
import { SortGamesSettings, SortService } from './SortService'
import type { SortType } from './SortService'

function makeGame(options: {
  id?: number
  name?: string
  averageRating?: number
  numberOfVotes?: number
  playingTimeMinutes?: number
  addedToGameGroupDate?: number
} = {}): RatedGame {
  const {
    id = 1,
    name = 'Test game',
    averageRating,
    numberOfVotes = 0,
    playingTimeMinutes = 60,
    addedToGameGroupDate
  } = options

  return new RatedGame(
    id,
    name,
    '',
    '',
    '',
    1,
    4,
    playingTimeMinutes,
    undefined,
    new TagWrapper([], [], []),
    new Rating(null, averageRating !== undefined ? averageRating : null, numberOfVotes, false),
    [],
    [],
    addedToGameGroupDate
  )
}

describe('SortService', () => {
  const service = new SortService()

  beforeEach(() => {
    localStorage.clear()
  })

  afterEach(() => {
    vi.restoreAllMocks()
  })

  describe('sort settings storage', () => {
    it('returns undefined when settings are missing', () => {
      expect(service.loadSortSettings()).toBeUndefined()
    })

    it('saves and loads sort settings', () => {
      const settings = new SortGamesSettings('ALPHABETICAL')

      service.saveSortSettings(settings)

      expect(localStorage.getItem('sort-settings')).toBe('{"sortType":"ALPHABETICAL"}')
      expect(service.loadSortSettings()).toEqual(settings)
    })

    it('returns undefined and logs an error for invalid stored JSON', () => {
      vi.spyOn(console, 'error').mockImplementation(() => {})
      localStorage.setItem('sort-settings', '{')

      expect(service.loadSortSettings()).toBeUndefined()
      expect(console.error).toHaveBeenCalledWith(expect.any(SyntaxError))
    })
  })

  describe('sortWithStoredSettings', () => {
    it('returns the original games unchanged when settings are missing', () => {
      const games = [makeGame({ name: 'Beta' }), makeGame({ name: 'Alpha' })]

      expect(service.sortWithStoredSettings(games)).toBe(games)
      expect(games.map((game) => game.name)).toEqual(['Beta', 'Alpha'])
    })

    it.each([
      {
        sortType: 'AVERAGE_RATING',
        games: [
          makeGame({ name: 'Low', averageRating: 2 }),
          makeGame({ name: 'High', averageRating: 4 }),
          makeGame({ name: 'Unrated' })
        ],
        expected: ['High', 'Low', 'Unrated']
      },
      {
        sortType: 'NUMBER_OF_VOTES',
        games: [
          makeGame({ name: 'Few', numberOfVotes: 2 }),
          makeGame({ name: 'Many', numberOfVotes: 10 }),
          makeGame({ name: 'Some', numberOfVotes: 5 })
        ],
        expected: ['Many', 'Some', 'Few']
      },
      {
        sortType: 'PLAYING_TIME',
        games: [
          makeGame({ name: 'Long', playingTimeMinutes: 120 }),
          makeGame({ name: 'Short', playingTimeMinutes: 30 }),
          makeGame({ name: 'Medium', playingTimeMinutes: 60 })
        ],
        expected: ['Short', 'Medium', 'Long']
      },
      {
        sortType: 'ALPHABETICAL',
        games: [
          makeGame({ name: 'Zelda' }),
          makeGame({ name: 'Alpha' }),
          makeGame({ name: 'Middle' })
        ],
        expected: ['Alpha', 'Middle', 'Zelda']
      },
      {
        sortType: 'DATE_ADDED',
        games: [
          makeGame({ id: 1, name: 'Older', addedToGameGroupDate: 10 }),
          makeGame({ id: 2, name: 'Newer', addedToGameGroupDate: 30 }),
          makeGame({ id: 3, name: 'Between', addedToGameGroupDate: 20 })
        ],
        expected: ['Newer', 'Between', 'Older']
      },
      {
        sortType: 'DATE_ADDED',
        games: [
          makeGame({ id: 2, name: 'Lower ID', addedToGameGroupDate: 50 }),
          makeGame({ id: 7, name: 'Missing date' }),
          makeGame({ id: 4, name: 'Higher date', addedToGameGroupDate: 100 })
        ],
        expected: ['Missing date', 'Higher date', 'Lower ID']
      }
    ] as { sortType: SortType; games: RatedGame[]; expected: string[] }[])(
      'sorts by $sortType',
      ({ sortType, games, expected }) => {
        service.saveSortSettings(new SortGamesSettings(sortType))

        const sortedGames = service.sortWithStoredSettings(games)

        expect(sortedGames).toBe(games)
        expect(sortedGames.map((game) => game.name)).toEqual(expected)
      }
    )
  })
})

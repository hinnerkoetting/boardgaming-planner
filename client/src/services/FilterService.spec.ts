import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import {
  FilterGamesSettings,
  FilterService,
  PlayerTagSelection,
  TagSelection
} from './FilterService'
import { PlayerTagInGameGroup, RatedGame, TagInGameGroup, TagWrapper } from '@/model/Game'
import { Rating } from '@/model/Rating'
import { Player } from '@/model/Player/Player'

const players = [new Player(1, 'Alice'), new Player(2, 'Bob')]

function makeGame(
  options: {
    minPlayers?: number
    maxPlayers?: number
    playingTimeMinutes?: number
    recommendedNumberOfPlayers?: number[]
    bestNumberOfPlayers?: number[]
    globalTagIds?: number[]
    groupTagIds?: number[]
    playerTagIds?: number[]
    myRating?: number
    existsVeto?: boolean
  } = {}
): RatedGame {
  const {
    minPlayers = 1,
    maxPlayers = 4,
    playingTimeMinutes = 60,
    recommendedNumberOfPlayers = [],
    bestNumberOfPlayers = [],
    globalTagIds = [],
    groupTagIds = [],
    playerTagIds = [],
    myRating,
    existsVeto = false
  } = options

  return new RatedGame(
    1,
    'Test game',
    '',
    '',
    '',
    minPlayers,
    maxPlayers,
    playingTimeMinutes,
    undefined,
    new TagWrapper(
      globalTagIds.map((id) => new TagInGameGroup(id, `Tag ${id}`)),
      groupTagIds.map((id) => new TagInGameGroup(id, `Tag ${id}`)),
      playerTagIds.map((id) => new PlayerTagInGameGroup(id, `Tag ${id}`, 1))
    ),
    new Rating(myRating !== undefined ? myRating : null, null, 0, existsVeto),
    recommendedNumberOfPlayers,
    bestNumberOfPlayers,
    undefined
  )
}

function makeFilter(
  overrides: Partial<{
    nonPlayerTags: TagSelection[]
    playerTags: PlayerTagSelection[]
    numberOfPlayers: number | undefined
    minPlayingTime: number
    maxPlayingTime: number
    playerFilterType: 'OFF' | 'PLAYABLE' | 'RECOMMENDED' | 'BEST'
    notRatedYet: boolean
    noVetoes: boolean
  }> = {}
): FilterGamesSettings {
  return new FilterGamesSettings(
    overrides.nonPlayerTags ?? [],
    overrides.playerTags ?? [],
    overrides.numberOfPlayers,
    overrides.minPlayingTime ?? 0,
    overrides.maxPlayingTime ?? 240,
    overrides.playerFilterType ?? 'OFF',
    overrides.notRatedYet ?? false,
    overrides.noVetoes ?? false
  )
}

describe('FilterService', () => {
  const service = new FilterService()

  beforeEach(() => {
    localStorage.clear()
  })

  afterEach(() => {
    vi.restoreAllMocks()
  })

  describe('filter settings storage', () => {
    it('returns undefined when settings are missing', () => {
      expect(service.loadFilterSettings()).toBeUndefined()
    })

    it('loads saved settings and returns undefined for invalid JSON', () => {
      const filter = makeFilter({ numberOfPlayers: 3 })
      service.saveFilterSettings(filter)
      expect(service.loadFilterSettings()).toEqual(filter)

      vi.spyOn(console, 'error').mockImplementation(() => {})
      localStorage.setItem('filter-settings', '{')

      expect(service.loadFilterSettings()).toBeUndefined()
      expect(console.error).toHaveBeenCalledWith(expect.any(SyntaxError))
    })
  })

  describe('filtering games', () => {
    it('returns all games unchanged when there are no stored settings', () => {
      const games = [makeGame(), makeGame({ playingTimeMinutes: 90 })]

      expect(service.filterWithStoredSettings(games, players)).toBe(games)
    })

    it('filters using stored settings', () => {
      service.saveFilterSettings(makeFilter({ maxPlayingTime: 60 }))
      const games = [makeGame(), makeGame({ playingTimeMinutes: 90 })]

      expect(service.filterWithStoredSettings(games, players)).toEqual([games[0]])
    })

    it('saves supplied settings and filters by inclusive playing-time bounds', () => {
      const filter = makeFilter({ minPlayingTime: 30, maxPlayingTime: 60 })
      const games = [
        makeGame({ playingTimeMinutes: 29 }),
        makeGame({ playingTimeMinutes: 30 }),
        makeGame({ playingTimeMinutes: 60 }),
        makeGame({ playingTimeMinutes: 61 }),
        makeGame({ playingTimeMinutes: undefined })
      ]

      expect(service.filterGames(games, filter, players)).toEqual([
        games[1],
        games[2],
        games[4]
      ])
      expect(service.loadFilterSettings()).toEqual(filter)
    })

    it('filters playable games by the player-count range', () => {
      const games = [
        makeGame({ minPlayers: 2, maxPlayers: 5 }),
        makeGame({ minPlayers: 4, maxPlayers: 5 }),
        makeGame({ minPlayers: 1, maxPlayers: 2 })
      ]

      expect(
        service.filterGames(games, makeFilter({
          numberOfPlayers: 3,
          playerFilterType: 'PLAYABLE'
        }), players)
      ).toEqual([games[0]])
    })

    it('allows games with either recommended or best player count for RECOMMENDED', () => {
      const games = [
        makeGame({ recommendedNumberOfPlayers: [3] }),
        makeGame({ bestNumberOfPlayers: [3] }),
        makeGame({ recommendedNumberOfPlayers: [2], bestNumberOfPlayers: [4] })
      ]

      expect(
        service.filterGames(games, makeFilter({
          numberOfPlayers: 3,
          playerFilterType: 'RECOMMENDED'
        }), players)
      ).toEqual([games[0], games[1]])
    })

    it('filters BEST games by best player count', () => {
      const games = [
        makeGame({ bestNumberOfPlayers: [3] }),
        makeGame({ recommendedNumberOfPlayers: [3] })
      ]

      expect(
        service.filterGames(games, makeFilter({
          numberOfPlayers: 3,
          playerFilterType: 'BEST'
        }), players)
      ).toEqual([games[0]])
    })

    it('filters global and group tags with include and exclude selections', () => {
      const games = [
        makeGame({ globalTagIds: [1] }),
        makeGame({ groupTagIds: [2] }),
        makeGame()
      ]

      expect(
        service.filterGames(games, makeFilter({
          nonPlayerTags: [
            new TagSelection('Include tag', 1, 'FILTER_WITH'),
            new TagSelection('Exclude tag', 2, 'FILTER_WITHOUT')
          ]
        }), players)
      ).toEqual([games[0]])
    })

    it('applies player-tag selections for anyone, everyone, and nobody', () => {
      const games = [
        makeGame({ playerTagIds: [7, 7] }),
        makeGame({ playerTagIds: [7] }),
        makeGame()
      ]

      expect(
        service.filterGames(games, makeFilter({
          playerTags: [new PlayerTagSelection('Tag', 7, 'FILTER_ANYONE')]
        }), players)
      ).toEqual([games[0], games[1]])

      expect(
        service.filterGames(games, makeFilter({
          playerTags: [new PlayerTagSelection('Tag', 7, 'FILTER_EVERYONE')]
        }), players)
      ).toEqual([games[0]])

      expect(
        service.filterGames(games, makeFilter({
          playerTags: [new PlayerTagSelection('Tag', 7, 'FILTER_NOBODY')]
        }), players)
      ).toEqual([games[2]])
    })

    it('can exclude rated games and games with vetoes', () => {
      const games = [
        makeGame({ myRating: 4 }),
        makeGame({ existsVeto: true }),
        makeGame()
      ]

      expect(
        service.filterGames(games, makeFilter({
          notRatedYet: true,
          noVetoes: true
        }), players)
      ).toEqual([games[2]])
    })
  })
})

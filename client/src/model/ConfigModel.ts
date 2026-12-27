export class ConfigModel {
  constructor(
    readonly key: ConfigKey,
    public value: string
  ) { }
}

export type ConfigKey = 'bgg.importVideoLanguages' | 'bgg.importVideoCategories';
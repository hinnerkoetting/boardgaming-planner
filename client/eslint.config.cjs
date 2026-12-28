const { defineConfig } = require('eslint/config')
const pluginVue = require('eslint-plugin-vue')
const tsParser = require('@typescript-eslint/parser')

module.exports = defineConfig([
  {
    files: ['**/*.{ts,tsx,mts,cts}'],
    languageOptions: {
      parser: tsParser
    }
  },
  {
    files: ['src/**/*.vue'],
    extends: [pluginVue.configs['flat/strongly-recommended']],
    languageOptions: {
      parserOptions: {
        parser: tsParser
      }
    },
    rules: {
      'max-lines': ['error', { max: 900 }]
    }
  }
])
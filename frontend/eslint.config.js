// @ts-check
const eslint = require('@eslint/js');
const { defineConfig } = require('eslint/config');
const tseslint = require('typescript-eslint');
const angular = require('angular-eslint');
const boundaries = require('eslint-plugin-boundaries');
const prettier = require('eslint-config-prettier');
const factory = require('./eslint-rules/index.js');

const FEATURE = 'src/app/features/*';

module.exports = defineConfig([
  { ignores: ['src/generated/**'] },
  {
    linterOptions: { noInlineConfig: true, reportUnusedDisableDirectives: 'error' },
  },
  {
    files: ['src/**/*.ts'],
    extends: [
      eslint.configs.recommended,
      tseslint.configs.strictTypeChecked,
      tseslint.configs.stylisticTypeChecked,
      angular.configs.tsRecommended,
      prettier,
    ],
    languageOptions: { parserOptions: { projectService: true, tsconfigRootDir: __dirname } },
    processor: angular.processInlineTemplates,
    plugins: { factory, boundaries },
    settings: {
      'import/resolver': { typescript: { alwaysTryTypes: true } },
      'boundaries/elements': [
        { type: 'domain', pattern: `${FEATURE}/domain/**`, partialMatch: false },
        { type: 'application', pattern: `${FEATURE}/application/**`, partialMatch: false },
        { type: 'infrastructure', pattern: `${FEATURE}/infrastructure/**`, partialMatch: false },
        { type: 'ui', pattern: `${FEATURE}/ui/**`, partialMatch: false },
        { type: 'generated', pattern: 'src/generated/**', partialMatch: false },
        { type: 'shell', pattern: 'src' },
      ],
    },
    rules: {
      'factory/stepdown': 'error',
      'factory/no-comments': 'error',
      'arrow-body-style': ['error', 'always'],
      'max-classes-per-file': ['error', 1],
      'prefer-const': 'error',
      'no-param-reassign': 'error',
      'no-restricted-syntax': [
        'error',
        {
          selector: ':function > AssignmentPattern, TSParameterProperty > AssignmentPattern',
          message:
            'Rule no-default-parameters: pass every argument explicitly, or write a second function.',
        },
        {
          selector: 'PropertyDefinition[readonly!=true]',
          message:
            'Rule immutability: declare class properties readonly; hold changing state in a signal.',
        },
      ],
      '@typescript-eslint/explicit-function-return-type': ['error', { allowExpressions: true }],
      '@typescript-eslint/prefer-readonly': 'error',
      '@typescript-eslint/no-extraneous-class': ['error', { allowWithDecorator: true }],
      '@angular-eslint/prefer-on-push-component-change-detection': 'error',
      '@angular-eslint/prefer-signals': 'error',
      '@angular-eslint/directive-selector': [
        'error',
        { type: 'attribute', prefix: 'app', style: 'camelCase' },
      ],
      '@angular-eslint/component-selector': [
        'error',
        { type: 'element', prefix: 'app', style: 'kebab-case' },
      ],
      'boundaries/dependencies': [
        'error',
        {
          default: 'disallow',
          message:
            'Skill angular-hexagonal: {{ from.element.types.[0] }} must not import {{ to.element.types.[0] }}.',
          policies: [
            {
              from: { element: { type: 'domain' } },
              allow: { to: { element: { type: 'domain' } } },
            },
            {
              from: { element: { type: 'application' } },
              allow: { to: { element: { types: ['domain', 'application'] } } },
            },
            {
              from: { element: { type: 'infrastructure' } },
              allow: {
                to: {
                  element: { types: ['domain', 'application', 'infrastructure', 'generated'] },
                },
              },
            },
            {
              from: { element: { type: 'ui' } },
              allow: { to: { element: { types: ['domain', 'application', 'ui'] } } },
            },
            {
              from: { element: { type: 'shell' } },
              allow: {
                to: { element: { types: ['application', 'infrastructure', 'ui', 'shell'] } },
              },
            },
          ],
        },
      ],
    },
  },
  {
    files: ['src/**/*.html'],
    extends: [angular.configs.templateRecommended, angular.configs.templateAccessibility],
  },
]);

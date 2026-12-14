'use strict';

module.exports = {
  meta: { name: 'factory' },
  rules: {
    stepdown: require('./stepdown.js'),
    'no-comments': require('./no-comments.js'),
  },
};

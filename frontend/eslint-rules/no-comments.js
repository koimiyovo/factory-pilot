'use strict';

const ALLOWED_LINE_COMMENTS = [/^Why: \S/, /^(Given|When|Then)$/];

function isAllowed(comment) {
  const text = comment.value.trim();
  const isTripleSlashDirective =
    comment.type === 'Line' && comment.value.startsWith('/ <reference');
  const isAllowedLine =
    comment.type === 'Line' &&
    ALLOWED_LINE_COMMENTS.some((pattern) => {
      return pattern.test(text);
    });
  return isTripleSlashDirective || isAllowedLine;
}

module.exports = {
  meta: {
    type: 'suggestion',
    docs: {
      description: 'No comments except a one-line "// Why: " and the Given/When/Then test markers.',
    },
    messages: {
      comment:
        'Rule no-comments: rename or extract instead; only a one-line "// Why: " comment is allowed.',
    },
    schema: [],
  },
  create(context) {
    return {
      Program() {
        context.sourceCode
          .getAllComments()
          .filter((comment) => {
            return !isAllowed(comment);
          })
          .forEach((comment) => {
            context.report({ loc: comment.loc, messageId: 'comment' });
          });
      },
    };
  },
};
